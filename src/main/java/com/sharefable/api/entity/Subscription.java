package com.sharefable.api.entity;

import com.sharefable.api.transport.JobProcessingInfo;
import com.sharefable.api.transport.resp.RespSubscription;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.Type;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder(toBuilder = true)
@TransportObjRef(cls = RespSubscription.class)
public class Subscription extends EntityBase {
    @Column(nullable = false)
    String chosenPaymentPlan;

    @Column(nullable = false)
    String chosenPaymentDuration;

    @Column(nullable = false)
    String preferredPaymentPlan;

    @Column(nullable = false)
    String preferredPaymentDuration;

    @Column(nullable = false)
    String cbCustomerId;

    @Column(nullable = false)
    String cbSubscriptionId;

    private Long orgId;

    @Type(JsonType.class)
    @Column(columnDefinition = "json")
    private JobProcessingInfo info;
}
