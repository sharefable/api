package com.sharefable.api.entity;

import com.sharefable.api.transport.SubscriptionMacroStatus;
import com.sharefable.api.transport.resp.RespOrg;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "org")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder(toBuilder = true)
@TransportObjRef(cls = RespOrg.class)
public class Org extends EntityBaseWithReadableId {
    @Column(nullable = false)
    private String displayName;

    private String thumbnail;

    @Column(nullable = false)
    private String domain;

    @Enumerated(EnumType.STRING)
    private SubscriptionMacroStatus subsStatus = SubscriptionMacroStatus.NOT_CREATED;
}
