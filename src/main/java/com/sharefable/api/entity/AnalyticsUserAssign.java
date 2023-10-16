package com.sharefable.api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "analytics_user_assign")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@SuperBuilder(toBuilder = true)
public class AnalyticsUserAssign extends EntityBase {
    @Column(nullable = false)
    private String aid;

    @Column(nullable = false)
    private String sid;

    @Column(nullable = false)
    private String userEmail;
}
