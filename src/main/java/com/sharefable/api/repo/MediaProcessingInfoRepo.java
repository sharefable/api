package com.sharefable.api.repo;

import com.sharefable.api.entity.MediaProcessingInfo;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MediaProcessingInfoRepo extends CrudRepository<MediaProcessingInfo, Long> {
    Optional<MediaProcessingInfo> findFirstByQualifiedFilePath(String path);
}
