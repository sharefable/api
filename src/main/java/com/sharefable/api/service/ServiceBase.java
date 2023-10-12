package com.sharefable.api.service;

import com.sharefable.api.common.AssetFilePath;
import com.sharefable.api.common.ImageType;
import com.sharefable.api.common.Utils;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.EntityBaseWithOwnership;
import com.sharefable.api.entity.Screen;
import com.sharefable.api.entity.Tour;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.ScreenRepo;
import com.sharefable.api.repo.TourRepo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.javatuples.Pair;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
public abstract class ServiceBase {
    private static final String PATH_TO_SCHEMA_FILE_FOR_TOUR_INDEX = "/data-schema/v=%s/tour/index.json";
    private static final String PATH_TO_SCHEMA_FILE_FOR_TOUR_LOADER = "/data-schema/v=%s/tour/loader.json";
    private static final String PATH_TO_SCHEMA_FILE_FOR_SCREEN_EDIT = "/data-schema/v=%s/screen/edits.json";

    private final S3Service s3Service;
    private final S3Config s3Config;
    private final AppSettings settings;
    private final ScreenRepo screenRepo;
    private final TourRepo tourRepo;

    protected ServiceBase(AppSettings settings, S3Service s3Service, S3Config s3Config, ScreenRepo screenRepo, TourRepo tourRepo) {
        this.s3Service = s3Service;
        this.s3Config = s3Config;
        this.settings = settings;
        this.screenRepo = screenRepo;
        this.tourRepo = tourRepo;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Optional<AssetFilePath> uploadBase64ImageToS3(String imageData, S3Config.AssetType assetType) {
        if (imageData.isEmpty() || imageData.equals(" ")) {
            imageData = "data:image/png;base64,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";
        }
        Pair<byte[], ImageType> imgDataAndType = Utils.getImageDataFromBase64Str(imageData);

        if (imgDataAndType.getValue1() == ImageType.Unknown) {
            log.error("Can't find type from image data. Only allowed type is png. Skipping saving of image.");
            return Optional.empty();
        }

        String contentType = switch (imgDataAndType.getValue1()) {
            case PNG -> MediaType.IMAGE_PNG_VALUE;
            case JPEG -> MediaType.IMAGE_JPEG_VALUE;
            default -> MediaType.ALL_VALUE;
        };

        Map<String, String> userDefinedMetadata = new HashMap<>(1);
        userDefinedMetadata.put(HttpHeaders.CONTENT_TYPE, contentType);

        String filePath = UUID.randomUUID() + "." + imgDataAndType.getValue1().type;
        AssetFilePath assetFilePath = s3Config.getQualifiedPathFor(assetType, filePath);
        s3Service.upload(assetFilePath, imgDataAndType.getValue0(), userDefinedMetadata);
        return Optional.ofNullable(assetFilePath);
    }

    public TemplateFile getTemplateFileLocFor(DATA_FILE_TYPE type) {
        String schemaVersion = settings.currentSchemaVersion().toValue();
        return switch (type) {
            case TOUR_INDEX -> new TemplateFile(
                String.format(PATH_TO_SCHEMA_FILE_FOR_TOUR_INDEX, schemaVersion),
                S3Config.AssetType.Tour,
                S3Config.getEntityFiles().dataFile()
            );

            case TOUR_LOADER -> new TemplateFile(
                String.format(PATH_TO_SCHEMA_FILE_FOR_TOUR_LOADER, schemaVersion),
                S3Config.AssetType.Tour,
                S3Config.getEntityFiles().loaderFile()
            );

            case SCREEN_EDIT -> new TemplateFile(
                String.format(PATH_TO_SCHEMA_FILE_FOR_SCREEN_EDIT, schemaVersion),
                S3Config.AssetType.Screen,
                S3Config.getEntityFiles().editFile()
            );
        };
    }


    @Transactional(propagation = Propagation.MANDATORY)
    public AssetFilePath copyDataFileToS3(AssetFilePath fromEntityDataFile, String prefixHash, DATA_FILE_TYPE type) {
        TemplateFile tFile = getTemplateFileLocFor(type);
        AssetFilePath toEntityDataFile = s3Config.getQualifiedPathFor(tFile.type, prefixHash, tFile.toFile().filename());
        return s3Service.copy(fromEntityDataFile, toEntityDataFile);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public AssetFilePath uploadTemplateFileToS3(String prefixHash, DATA_FILE_TYPE type) {
        TemplateFile tFile = getTemplateFileLocFor(type);
        try (InputStream resourceAsStream = getClass().getResourceAsStream(tFile.fromPath())) {
            if (resourceAsStream == null) {
                log.error("No default data file is present while creating tour. Can't find schema file with path = {}", tFile.fromPath);
                throw new RuntimeException("Can't find schema file");
            }
            String fileContent = IOUtils.toString(resourceAsStream, StandardCharsets.UTF_8);
            return uploadDataFileToS3(fileContent, prefixHash, tFile.toFile(), tFile.type());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Transactional(propagation = Propagation.MANDATORY)
    public AssetFilePath uploadDataFileToS3(String content, String prefixHash, S3Config.FileConfig config, S3Config.AssetType assetType) {
        AssetFilePath assetFilePath = s3Config.getQualifiedPathFor(assetType, prefixHash, config.filename());
        Map<String, String> userDefinedMetadata = new HashMap<>(1);
        userDefinedMetadata.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        if (config.cachePolicy() == S3Config.DATA_FILE_CACHE_POLICY.NoCache) {
            userDefinedMetadata.put(HttpHeaders.CACHE_CONTROL, "max-age=0");
        }
        s3Service.upload(assetFilePath, content.getBytes(StandardCharsets.UTF_8), userDefinedMetadata);
        return assetFilePath;
    }

    protected <T extends EntityBaseWithOwnership> T getEntityByRIdWithAuthValidation(Class<T> cls, String rid, User user) {
        Optional<? extends EntityBaseWithOwnership> maybeEntity;
        String entityType;
        if (cls.isAssignableFrom(Screen.class)) {
            maybeEntity = screenRepo.findByRid(rid);
            entityType = "screen";
        } else if (cls.isAssignableFrom(Tour.class)) {
            maybeEntity = tourRepo.findByRid(rid);
            entityType = "tour";
        } else {
            throw new IllegalArgumentException("{} not yet supported" + cls.getName());
        }

        if (maybeEntity.isEmpty()) {
            log.error("Can't update edit for {} {} as it's not found", entityType, rid);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "");
        }
        EntityBaseWithOwnership entity = maybeEntity.get();
        if (!Objects.equals(entity.getBelongsToOrg(), user.getBelongsToOrg())) {
            log.error("Can't update edit for {} {} as it's belong to different org. Requested by user {}, belongs to org {}",
                entityType, rid, user.getId(), entity.getBelongsToOrg());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not enough permission");
        }
        return (T) entity;
    }

    public enum DATA_FILE_TYPE {
        TOUR_INDEX,
        TOUR_LOADER,
        SCREEN_EDIT
    }

    private record TemplateFile(String fromPath, S3Config.AssetType type, S3Config.FileConfig toFile) {
    }
}
