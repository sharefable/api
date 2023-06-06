package com.sharefable.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sharefable.api.common.AssetFilePath;
import com.sharefable.api.common.Utils;
import com.sharefable.api.config.AppSettings;
import com.sharefable.api.config.S3Config;
import com.sharefable.api.entity.Screen;
import com.sharefable.api.entity.Tour;
import com.sharefable.api.entity.User;
import com.sharefable.api.repo.ScreenRepo;
import com.sharefable.api.repo.TourRepo;
import com.sharefable.api.transport.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ScreenService extends ServiceBase {
    private final ScreenRepo screenRepo;
    private final S3Config s3Config;
    private final S3Service s3Service;
    private final TourRepo tourRepo;
    ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public ScreenService(ScreenRepo screenRepo, S3Service s3Service, S3Config s3Config, TourRepo tourRepo, AppSettings settings) {
        super(settings, s3Service, s3Config);
        this.s3Service = s3Service;
        this.s3Config = s3Config;
        this.screenRepo = screenRepo;
        this.tourRepo = tourRepo;
    }

    @Transactional
    public RespScreen createNewScreen(ReqNewScreen req, User createdByUser) {
        String prefixHash = Utils.createUuidWord();
        Screen screen = Screen.builder()
                .rid(Utils.createReadableId(req.name()))
                .createdBy(createdByUser)
                .url(req.url().orElse(""))
                .displayName(req.name())
                .assetPrefixHash(prefixHash)
                .belongsToOrg(createdByUser.getBelongsToOrg())
                .icon(req.favIcon().orElse(""))
                .responsive(false)
                .parentScreenId(req.normalizedParentId())
                .build();

        if(req.type() == ScreenType.Img) {
            AssetFilePath assetFilePathForImgFile = s3Config.getQualifiedPathFor(S3Config.AssetType.Screen, prefixHash, S3Config.getEntityFiles().imgFile().filename());
            if(req.contentType().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Image screen must have information about the content-type ");
            }
            URL presignedUrlToUploadImageScreen = s3Service.preSignedUrl(assetFilePathForImgFile, req.contentType().get());
            screen.setType(ScreenType.Img);
            String docTree = updateDocTree(req.body(), assetFilePathForImgFile.getS3UriToFile());

            CompletableFuture<Optional<AssetFilePath>> uploadDocTree = CompletableFuture.supplyAsync(() -> Optional.ofNullable(uploadDataFileToS3(docTree, prefixHash, S3Config.getEntityFiles().dataFile(), S3Config.AssetType.Screen)));
            CompletableFuture<Screen> saveScreen = CompletableFuture.supplyAsync(() -> screenRepo.save(screen));

            CompletableFuture<Void> combinedFuture = CompletableFuture.allOf(uploadDocTree, saveScreen);
            combinedFuture.join();

            RespScreen respScreen = RespScreen.from(saveScreen.join());
            respScreen.setUploadUrl(Optional.ofNullable(presignedUrlToUploadImageScreen.toString()));
            return respScreen;
        }
        Callable<Optional<AssetFilePath>> screenFileUploader =
            () -> Optional.ofNullable(uploadDataFileToS3(req.body(), prefixHash, S3Config.getEntityFiles().dataFile(), S3Config.AssetType.Screen));

        Callable<Optional<AssetFilePath>> thumbnailUploader =
            () -> uploadBase64ImageToS3(req.thumbnail().orElse(""), S3Config.AssetType.Common);

        try {
            List<Optional<AssetFilePath>> assetFiles = Utils.runInParallel(screenFileUploader, thumbnailUploader);
            Optional<AssetFilePath> thumbnailFile = assetFiles.get(1);

            String thumbnailFilePath = null;
            if (thumbnailFile.isPresent()) {
                thumbnailFilePath = thumbnailFile.get().getFilePath();
            }
            screen.setType(ScreenType.SerDom);
            screen.setThumbnail(thumbnailFilePath);
            Screen storedScreen = screenRepo.save(screen);
            return RespScreen.from(storedScreen);
        } catch (Exception e) {
            log.error("Error while uploading file to s3. Message: {}", e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Something went wrong when saving screen");
        }
    }

    public String updateDocTree(String docTree, String imageScreenUrl) {
        JsonNode jsonNode;
        try {
            jsonNode = objectMapper.readTree(docTree);
            ((ObjectNode) jsonNode.path("docTree").path("chldrn").get(2).path("chldrn").get(1).path("attrs")).put("src", imageScreenUrl);
            return objectMapper.writeValueAsString(jsonNode);
        } catch (Exception e) {
            log.error("Error while reading the doc tree: {}", e.getMessage());
            throw new RuntimeException("Something went wrong while updating the doc tree");
        }
    }

    public RespScreen copyFromParentScreen(ReqCopyScreen body, User userEntity) {
        Long parentId = body.parentId();
        String tourRid = body.tourRid();

        Optional<Screen> maybeScreen = screenRepo.findById(parentId);
        Optional<Tour> maybeTour = tourRepo.findByRid(tourRid);

        if (maybeScreen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Screen with id %s not found", parentId));
        }
        if (maybeTour.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Tour with id %s not found", tourRid));
        }

        Tour tour = maybeTour.get();
        Set<Tour> tours = new HashSet<>();
        tours.add(tour);

        Screen parentScreen = maybeScreen.get();
        String prefixHash = Utils.createUuidWord();

        AssetFilePath fromScreenFilePath = s3Config.getQualifiedPathFor(
            S3Config.AssetType.Screen,
            parentScreen.getAssetPrefixHash(),
            S3Config.getEntityFiles().dataFile().filename());
        AssetFilePath fromThumbnailPath = s3Config.getQualifiedPathFor(
            S3Config.AssetType.Common, parentScreen.getThumbnail());

        AssetFilePath toScreenFilePath = s3Config.getQualifiedPathFor(
            S3Config.AssetType.Screen, prefixHash, S3Config.getEntityFiles().dataFile().filename());
        AssetFilePath toThumbnailPath = s3Config.getQualifiedPathFor(
            S3Config.AssetType.Common, UUID.randomUUID().toString());

        Callable<AssetFilePath> screenFileCopier = () -> s3Service.copy(fromScreenFilePath, toScreenFilePath);
        Callable<AssetFilePath> thumbnailCopier = () -> s3Service.copy(fromThumbnailPath, toThumbnailPath);
        Callable<AssetFilePath> editFileUploader = () -> uploadTemplateFileToS3(prefixHash, DATA_FILE_TYPE.SCREEN_EDIT);

        try {
            List<AssetFilePath> assetFiles = Utils.runInParallel(screenFileCopier, thumbnailCopier, editFileUploader);
            AssetFilePath thumbnailFile = assetFiles.get(1);

            Screen screen = Screen.builder()
                .rid(Utils.createReadableId(parentScreen.getDisplayName()))
                .createdBy(userEntity)
                .url(parentScreen.getUrl())
                .displayName(parentScreen.getDisplayName())
                .assetPrefixHash(prefixHash)
                .belongsToOrg(userEntity.getBelongsToOrg())
                .icon(parentScreen.getIcon())
                .responsive(parentScreen.getResponsive())
                .thumbnail(thumbnailFile.getFilePath())
                .tours(tours)
                .parentScreenId(parentId)
                .build();

            Screen storedScreen = screenRepo.save(screen);
            return RespScreen.from(storedScreen);
        } catch (Exception e) {
            log.error("Error while copying file from parent screen to child screen. Message: {}", e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Something went wrong when saving screen");
        }
    }

    public RespScreen resizeImage(ReqThumbnailCreation body, User user) {
        Optional<Screen> maybeScreen = screenRepo.findById(body.screenId());
        if (maybeScreen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Screen with id %s not found", body.screenId()));
        }
        Screen screen = maybeScreen.get();
        if(!Objects.equals(screen.getBelongsToOrg(), user.getBelongsToOrg())) {
            log.error("Can't create thumbnail for screen {} as it's belong to different org. Requested by user {}, belongs to org {}",
                    body.screenId(), user.getId(), screen.getBelongsToOrg());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not enough permission");
        }
        String prefixHash = screen.getAssetPrefixHash();
        String base64Prefix = "data:image/jpeg;base64,";
        int newWidth = 360;
        int newHeight = 240;
        byte[] resizedImageBytes;
        AssetFilePath pathToUploadImage = s3Config.getQualifiedPathFor(S3Config.AssetType.Screen, prefixHash, S3Config.getEntityFiles().imgFile().filename());

        try {
            byte[] imageContent = s3Service.getObjectContent(pathToUploadImage);
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(imageContent);
            BufferedImage originalImage = ImageIO.read(byteArrayInputStream);
            byteArrayInputStream.close();

            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resizedImage.createGraphics();
            g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g.dispose();

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(resizedImage, "jpeg", bos);
            resizedImageBytes = bos.toByteArray();
            bos.close();

            String base64StringOfThumbnail = base64Prefix+Base64.getEncoder().encodeToString(resizedImageBytes);
            Optional<AssetFilePath> uploadedThumbnailPath= uploadBase64ImageToS3(base64StringOfThumbnail, S3Config.AssetType.Common);
            if (uploadedThumbnailPath.isEmpty()) {
                throw new RuntimeException("Thumbnail file path is empty");
            }
            screen.setThumbnail(uploadedThumbnailPath.get().getFilePath());
            Screen storedScreen = screenRepo.save(screen);
            return RespScreen.from(storedScreen);
        } catch (IOException e) {
            log.error("Something is wrong while getting the image from s3{}", e.getMessage());
            throw new RuntimeException(e);
        } catch (Exception e) {
            log.error("Something is wrong while resizing the image {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public RespScreen assignScreenToTour(ReqScreenTour body, User user) {
        Long screenId = body.screenId();
        String tourRid = body.tourRid();

        Optional<Screen> maybeScreen = screenRepo.findById(screenId);
        Optional<Tour> maybeTour = tourRepo.findByRid(tourRid);
        if (maybeScreen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Screen with id %s not found", screenId));
        }
        if (maybeTour.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, String.format("Tour with Rid %s not found", tourRid));
        }
        Screen screen = maybeScreen.get();
        Tour tour = maybeTour.get();
        if(!Objects.equals(screen.getBelongsToOrg(), user.getBelongsToOrg()) || !Objects.equals(tour.getBelongsToOrg(), user.getBelongsToOrg())) {
            log.error("Can't assign screen {} for tour {} as it's belong to different org.Requested by user {}, belongs to org {}",
                    body.screenId(), body.tourRid(), user.getId(), user.getBelongsToOrg());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not enough permission");
        }
        Set<Tour> tours = new HashSet<>();
        tours.add(tour);
        screen.setTours(tours);
        Screen storedScreen = screenRepo.save(screen);
        return RespScreen.from(storedScreen);
    }

    public List<RespScreen> getAllScreensForOrg(Long orgId) {
        List<Screen> screens = screenRepo.findAllByBelongsToOrgOrderByUpdatedAtDesc(orgId);
        return screens.stream().map(RespScreen::from).collect(Collectors.toList());
    }

    public Optional<RespScreen> getScreenByRid(String rid) {
        Optional<Screen> maybeScreen = screenRepo.findByRid(rid);
        return maybeScreen.map(RespScreen::from);
    }

    public RespScreen updateEditForScreen(ReqRecordEdit body, User userEntity) {
        Optional<Screen> maybeScreen = screenRepo.findByRid(body.rid());
        if (maybeScreen.isEmpty()) {
            log.error("Can't update edit for screen {} as it's not found", body.rid());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "");
        }
        Screen screen = maybeScreen.get();
        if (!Objects.equals(screen.getBelongsToOrg(), userEntity.getBelongsToOrg())) {
            log.error("Can't update edit for screen {} as it's belong to different org. Requested by user {}, belongs to org {}",
                body.rid(), userEntity.getId(), screen.getBelongsToOrg());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not enough permission");
        }

        uploadDataFileToS3(
            body.editData(),
            screen.getAssetPrefixHash(),
            S3Config.getEntityFiles().editFile(),
            S3Config.AssetType.Screen);

        // Updates the updatedAt
        screen.setUpdatedAt(Utils.getCurrentUtcTimestamp());
        Screen updatedScreen = screenRepo.save(screen);
        return RespScreen.from(updatedScreen);
    }

    private Screen getScreenByRIdWithAuthValidation(String rid, User user) {
        Optional<Screen> maybeScreen = screenRepo.findByRid(rid);
        if (maybeScreen.isEmpty()) {
            log.error("Can't update edit for screen {} as it's not found", rid);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "");
        }
        Screen screen = maybeScreen.get();
        if (!Objects.equals(screen.getBelongsToOrg(), user.getBelongsToOrg())) {
            log.error("Can't update edit for screen {} as it's belong to different org. Requested by user {}, belongs to org {}",
                rid, user.getId(), screen.getBelongsToOrg());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not enough permission");
        }
        return screen;
    }

    public RespScreen renameScreen(ReqRenameGeneric body, User userEntity) {
        Screen screen = getScreenByRIdWithAuthValidation(body.rid(), userEntity);
        String newName = body.newName();
        screen.setDisplayName(newName);
        screen.setRid(Utils.createReadableId(newName));
        Screen savedScreen = screenRepo.save(screen);
        return RespScreen.from(savedScreen);
    }

    public RespScreen updateScreenProperty(ReqUpdateScreenProperty body, User userEntity) {
        Screen screen = getScreenByRIdWithAuthValidation(body.rid(), userEntity);
        if (body.propName().equals("responsive")) {
            screen.setResponsive((Boolean) body.propValue());
        }
        Screen updatedScreen = screenRepo.save(screen);
        return RespScreen.from(updatedScreen);
    }
}
