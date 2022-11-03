package com.sharefable.api.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.hibernate.Hibernate;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
@Table(name = "project")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class Project {
    public enum FieldRef {DisplayName, Thumbnail, RootAssetId, AssetVersion}

    @JsonIgnore
    public static final List<FieldRef> UPDATABLE_FIELDS = Arrays.stream(new FieldRef[]{
        FieldRef.DisplayName,
        FieldRef.Thumbnail,
        FieldRef.RootAssetId,
        FieldRef.AssetVersion
    }).collect(Collectors.toList());

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(updatable = false, nullable = false)
    private Long id;

    @CreationTimestamp
    private Timestamp createdAt;

    @UpdateTimestamp
    private Timestamp updatedAt;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String displayName;

    private String thumbnail;

    @Column(nullable = false)
    private String origin;

    @Column(nullable = false)
    private String title;

    // Every time an asset gets updated / inserted this needs to be updated
    // with UTC timestamp
    @Column(name="asset_ver", nullable = false)
    private Long assetVersion = 0L;

    // For a project, rootAssetId is id of index.html file in asset mapping
    @Column(nullable = false)
    private Long rootAssetId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        Project project = (Project) o;
        return id != null && Objects.equals(id, project.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
