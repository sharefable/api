interface Event_CmnParams {
  aid: string;
  sid: string;
  evtt: number; // event_time
  tz: string;
  eni: number; // entity_id
  ent: 100 | 101; // entity_type enum
  enc: 'ac' | 'acdt' // event category is either [ac]tivity or acdt -> activity with time info
  offset: number; // this  is different for each event. Read per event description for this field.
}

export interface Event_DemoOpened extends Event_CmnParams {
  event: 'demo_opened';
  payload: {};
  enc: 'ac';
  offset: 0; // this is when the demos starts. So we can mark it as zero.
}

export interface Event_CtaClicked extends Event_CmnParams {
  event: 'cta_clicked';
  payload: {
    source: 'ann-btn' | 'module-cta' | 'site-header-cta' | 'demo-hub';
    btnId?: string;
    sourceId: string;
    sourceType: 'ann';
    btnText: string;
    url: string;
  };
  enc: 'ac';
}

export interface Event_UserAssign extends Event_CmnParams {
  event: 'user_assign';
  payload: {
    pk_val: string;
    pk_field: string;
    given_name?: string;
    family_name?: string;
    email?: string;
    phone?: string;
    company?: string;
  };
  enc: 'ac';
}

export interface Event_TimeSpentInAnn extends Event_CmnParams {
    event: 'time_spent_in_ann';
    payload: {
        annType: 'video' | 'text' | 'leadform' | 'audio';
        annId: string;
    };
    offset: number;
    enc: 'acdt';
    targetId: string;
}

export interface Event_Completion extends Event_CmnParams {
    event: 'completion';
    payload: { };
    offset: number;
    enc: 'acdt';
    targetId: string;
}