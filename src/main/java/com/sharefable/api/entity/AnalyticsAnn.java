package com.sharefable.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "analytics_tour_ann_clicks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder(toBuilder = true)
public class AnalyticsAnn extends EntityBase {
    @Column(nullable = false)
    private String dateYmd;

    @Column(nullable = false)
    private String entryDurationType;

    @Column(nullable = false)
    private long tourId;

    @Column(nullable = false)
    private long annId;

    @Column(nullable = false, name = "views_unique")
    private long uniqueViews;

    @Column(nullable = false, name = "views_all")
    private long allViews;

    @Column(nullable = false, name = "time_spent_dist")
    private String timeSpentDist;
}
