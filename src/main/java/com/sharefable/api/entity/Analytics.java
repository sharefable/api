package com.sharefable.api.entity;

import com.sharefable.api.transport.resp.RespAnalytics;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "analytics_tour_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder(toBuilder = true)
@TransportObjRef(cls = RespAnalytics.class)
public class Analytics extends EntityBase {
    @Column(nullable = false)
    private String dateYmd;

    @Column(nullable = false)
    private String entryDurationType;

    @Column(nullable = false)
    private long tourId;

    @Column(nullable = false, name = "views_unique")
    private long uniqueViews;

    @Column(nullable = false, name = "views_all")
    private long allViews;
}
