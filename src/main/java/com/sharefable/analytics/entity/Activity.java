package com.sharefable.analytics.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.sql.Timestamp;

@Entity
@Table(name = "activity", schema = "al")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class Activity {
  @CreationTimestamp
  private Timestamp createdAt;

  @UpdateTimestamp
  private Timestamp updatedAt;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(updatable = false, nullable = false)
  private Long id;

  private Timestamp eventTime;

  private Timestamp ingestionTime;

  private Long encEntityId;

  private String event;

  private String aid;

  private String sid;

  private Integer clockOffset;

  private String tz;

  @Type(JsonType.class)
  @Column(columnDefinition = "json")
  private Object payload;
}
