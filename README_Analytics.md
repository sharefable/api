Proposal to simplify analytics for building new feature, adding bug fix and maintenance.

Current analytics of s3 >> athena >> sql requires a lot of work for adding feature & bug fix. It's also slow since we
create lots of small parquet file. The old system read a lot of data out of s3 that has impact on cost.

The current system that is proposed

- still event driven
- requires front end to prepare a little bit more information per event
- only using postgres

# Monitoring scaling requirements

This proposed system is simplified for devex but is won't scale gracefully. Following are the things we should monitor
to understand aggravated performance of the pipeline.

- Time to complete a job
- Time for api req that directly goes to the analytics database
- cpu + disk

# Design

We are using postgres as an olap system here. No tuning has been done so far. We would look at the number and do further
tuning.

There are two tables that records raw data

- `activity`
- `activity_dt`

_All these data would be sent to s3 as well for additional layer of backup._

The metrics tables are prefixed with `d_` could be real tables or materialized views that gets refresh via job.

There are two kind of activity events (hence two activity tables). One kind of activity event is used to calculate time
related information.
Like _How long the user has spent on a module / annotation_. These type of events goes to `activity_dt`. Rest events
goes to `activity`

For `activity_dt` there is an additional field called `target_id` that tells on which entity user has spent time. For
example

- target_id = `{{ann_id}}` when user spent time on annotation
- target_id = `{{module_name}}` when user spent time on module
- target_id = `{{tour_id}}` for tour_completion

The reason for this separation is kind of safeguarding against the probable flooding of events that uses time based
activity data; as events like these are sent multiple time in increasing time order. More info about this
below `time_spent_in_ann` event.

### Filename convention

The data transformation and data loading ops are exposed as postgres functions. These functions are called from jobs.

These functions are ran as part of migration scripts. Following are the file name convention

- `V*_*__M_***` -> metric processing and loading
- `V*_*__O_***` -> general ops like data truncating / compaction functions

## `aid` <-> `pk_val` relationship

There might be `n <-> m` relationship between  `aid` and `pk_val`

1. If a user sees the same demo from different system then one `pk_val` would have different `aid`
2. If a user providers different `pk_val` from the same machine then one `aid` can have different `pk_val`

For case 1 we can aggregate when fetching data for pk_val.
For case 2 we should provide the max data.

## Frontend events

Common event parameters

```ts
interface CmnParams {
  aid: string;
  sid: string;
  evtt: number; // event_time
  tz: string;
  eni: number; // entity_id
  ent: number; // entity_type enum
  enc: 'ac' | 'acdt' // event category is either [ac]tivity or acdt -> activity with time info
  offset: number; // this  is different for each event. Read per event description for this field.
}
```

Whenever a demo is opened

```ts
interface E extends CmnParams {
  event: 'demo_opened';
  payload: {};
  ec: 'ac';
  offset: 0; // this is when the demos starts. So we can mark it as zero.
}
```

Whenever user is assigned via a lead form or query parameters

```ts
interface E extends CmnParams {
  event: 'user_assign';
  payload: {
    pk_val: string;
    pk_field: string;
    // ... all the other fields flattened
  };
  ec: 'ac';
}

```

Whenever we move to next annotation.
Note: Media next / prev irrespective of autoplay or manual could be figured out from here.

```ts
interface E extends CmnParams {
  event: 'go_to_next_ann';
  payload: {
    annId: string;
    source: 'next-btn' | 'autoplay';
    btnId?: string;
    annType: 'video' | 'text' | 'leadform' | 'audio';
  };
  ec: 'ac';
}
```

Whenever we move to previous annotation

```ts
interface E extends CmnParams {
  event: 'go_to_prev_ann';
  payload: {
    annId: string;
    source: 'prev-btn';
    btnId?: string;
    annType: 'video' | 'text' | 'leadform' | 'audio';
  };
  ec: 'ac';
}
```

Whenever a CTA is clicked.
A CTA is any custom CTA that has external link or next button that has external link.
External url is any url that does not have app.sharefable.com set as url host

```ts
interface E extends CmnPrams {
  event: 'cta_clicked';
  payload: {
    source: 'ann-btn' | 'module-cta' | 'site-header-cta' | 'demo-hub';
    btnId?: string;
    sourceId?: string;
    sourceType?: 'ann';
    btnText: string;
    url: string;
  };
  ec: 'ac';
}
```

Media actions like replayed / paused / played etc

```ts
interface E extends CmnPrams {
  event: 'media_actions';
  payload: {
    type: 'audio' | 'video';
    action: 'replayed' | 'paused' | 'played';
    sourceId: string;
    sourceType: 'ann';
  };
  ec: 'ac';
}
```

When module is switched by manually clicking module

```ts
interface E extends CmnPrams {
  event: 'module_switched';
  payload: {
    from: string;
    to: string;
  };
  ec: 'ac';
}
```

### Now we have events that provides time sensitive information.

These events are sent multiple times to ensure we control the data loss and provide accurate
information to a controlled error value.

Time spent in an annotation

```ts
interface E extends CmnParams {
  event: 'time_spent_in_ann';
  payload: {
    annType: 'video' | 'text' | 'leadform' | 'audio';
    annId: string;
  };
  offset: n;
  target_id: string;
  ec: 'acdt';
}
```

Let's say user moves to A -> B -> C annotation.

1. If the user is on `A` then every 5 seconds we send this event with offset value always increasing from the time they
   reached annotation A
2. After sending the event 10times we would stop send this event.
3. If user in the meanwhile reaches `B` we send this event again for `A` with the latest value in offset.
4. Repeat the same process for B

Time spent in a module

```ts
interface E extends CmnParams {
  event: 'time_spent_in_module';
  payload: {
    moduleName: string;
  };
  target_id: string;
  offset: n;
  ec: 'acdt';
}
```

Completion percentage

```ts
interface E extends CmnParams {
  event: 'completion';
  payload: {};
  offset: n;
  target_id: string;
  ec: 'acdt';
}
```

The above pointers are valid. This event is sent every 10 seconds.

## Pipeline

- `activity` table is used to store all events with `event.ac === 'ac'`
- `activity_dt` table is used to store all events with `event.ac === 'acdt'`

One point to emphasize here, `activity_dt` will record events like following

```
event              offset
time_spent_in_an   5
time_spent_in_an   10
time_spent_in_an   12
```

In this cae only the last row is something we would be using. Also, as you can see this would
flood the tables at some point. Hence, we would be periodically cleaning this table and only keep
the latest row. The raw data is anyway saved in s3.

As you can see, although the table name is `activity_dt` and you might think that this is
appended only table, in reality it's a hybrid table that is appended only but get compacted
every 6 hours.

## Job

Similar to the current job for athena, we would have similar jobs here. Each job could have the
following states.

- Waiting
- InProgress
- Done
- Failed

Each job saves the following information

- id (unique id for a job run)
- query (query it's running)
- run_duration
- high_watermark
- low_watermark

The job has two timestamp fields `low_watermark` & `high_watermark`. `low_watermark` is inclusive but `high_watermark`
is used as exclusive range.

For incremental job `low_watermark` and `high_watermark` is used to run the query. The lowest time unit for job run is
1hour.

- For a current job check last successful run get the `high_watermark` of the last job. Set it as current
  job's `low_watermark`. Current job's `high_watermark` is end of last hour's data.
- If no successful job is found the `low_watermark` is 2023-01-01

## Calculation of metrics

For most of the time `activity` and `activity_dt` table is used to calculate metrics.

### `total_sessions` `unique_visitors` & `conversion`

This data is loaded into a materialized_view `entity_metrics` from `activity`.

Refer: `V*_*__M_Entity_Metrics.sql`

A job runs every hour that refreshes the materialized view.

### `time_spent_per_annotation` and `visit_per_annotation`

This data is loaded to `d_entity_subentity_metrics` table from `activity_dt` for a daily basis. We would scan past 3
months data
to populate this table.

`d_entity_subentity_metrics` is a generic table for metric calculation of entities and sub-entities like

- tour
    - annotation
    - module
    - tour
- demohub

Data processing and loading is done via `V*_*__M_Time_Per_Ann_And_Module_With_Completion.sql` script

### `completion` & `session_time`

session_time information is present for each annotation (sub-entity). While querying the data (vai OLTP workload) or in
the client side we can perform necessary computation to figure out over all session_time for a demo, as the data would
be very small.

### lead activity

We can run a simple query on `d_house_lead` to get all the user and associated aids and lead details.

Once aids are retrieved, we can directly query `activity` table to download activity.

For detail description of how each metric is calculated checkout `x*_*__M_House_Lead_Metrics.sql` file.

- session_created
- time_spent_in_sec
- last_interacted_at -- auto updated by a trigger
- completion_percentage
- cta_click_rate

## Tables

All the metric tables are prefixed with `d_`.

### What used to be `analtyics_tour_metric` -> is now `d_entity_metric`

Pretty straight forward. It's a postgres materialized view calculated from `acitivity`. The materialized view gets
updated every 1 hour via a job. Refer _x*_*__M_Entity_Metrics.sql_ file.

Entity for example is tour / demo_hub

We might be processing last n months data for this in the future.

A job (`job1`) would essentially refresh the materialized view every hour.

Notice, this view calculate absolute conversion. Conversion percentage to be calculated in client
side. `Math.floor(absolute_conversion / demo_opened * 100)`

### What used to be `analtyics_user_id_aid_mapping` + `lead_360` + `house_lead_info`  -> is now `d_house_lead`

Data gets loaded on this incrementally every hour from `activity_table` and from `activity_dt` table. (`job2`)

1. If a form is submitted and aid does not exist, we insert a new row into
   the house lead table.
2. If the aid exists for an org then we update the table where the
   json value is merged with the new values.
3. Anytime there is an activity on `activity` table we create a `trigger` to updated `last_interacted_at` column.

There would be a trigger set to `activity` that would update the `updated_at` field in this table if the data was
present.

A separate job (`job3`) would get all the entries with `last_interacted_at >= high_watermark` and calculate the metrics.

For each changed user the metric is calculated on the full data.

Although `job2` and `job3` are independent. We would try to make run `job3` after `job2` finishes.

### `activity_dt` table clean up

`activity_dt` table stores data that might be stale. Check [#pipeline] section above.

We can run a truncate job every 1 day that would only keep the latest data in `activity_dt` & delete the stale data. The
raw data is additionally backed up in s3, so we won't be loosing data.

### What used to be `analytics_tour_ann_clicks` -> is now `d_entity_subentity_metrics`

This data is populated from `activity_dt` table. We would only scan last 60 days of data to populate this table.

This is kind of a generic table to record stats about entity, and it's sub entity. For example

- tour is an entity & annotation is a sub entity
- demo hub is an entity & qualification step is a sub entity
- demo hub is an entity & step is a sub entity
