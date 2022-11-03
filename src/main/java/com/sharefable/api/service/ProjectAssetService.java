package com.sharefable.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharefable.api.common.UpdateLog;
import com.sharefable.api.common.Utils;
import com.sharefable.api.common.content.BaseAssetBodyParser;
import com.sharefable.api.common.content.ContentTypeParser;
import com.sharefable.api.common.content.FileNameResolver;
import com.sharefable.api.common.req.AssetContentBody;
import com.sharefable.api.common.req.NewProxyAssetReqBodyParsed;
import com.sharefable.api.common.req.QueryProxyAssetReqBody;
import com.sharefable.api.common.req.ReqParamMissingException;
import com.sharefable.api.common.resp.ProxyAssetMappingResp;
import com.sharefable.api.entity.AssetContent;
import com.sharefable.api.entity.AssetMapping;
import com.sharefable.api.entity.EndpointConfig;
import com.sharefable.api.entity.Project;
import com.sharefable.api.repo.ProjectRepo;
import com.sharefable.api.repo.ProxyAssetRepo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class ProjectAssetService {
    private final ObjectMapper mapper = new ObjectMapper();

    private final ProjectRepo projectRepo;

    private final ProxyAssetRepo proxyAssetRepo;


    private final List<Project.FieldRef> updatableFields = Project.UPDATABLE_FIELDS;

    private final S3Service s3Service;

    private final ESService esService;

    @Autowired
    public ProjectAssetService(ProjectRepo projectRepo, ProxyAssetRepo proxyAssetRepo, S3Service s3Service, ESService esService) {
        this.projectRepo = projectRepo;
        this.proxyAssetRepo = proxyAssetRepo;
        this.s3Service = s3Service;
        this.esService = esService;
    }

    @Transactional
    public Project newProject(String displayName, String origin, String title) {
        String name = Utils.normalizeProjectName(displayName);

        Project project = Project.builder()
            .name(name)
            .displayName(displayName)
            .origin(origin)
            .title(title)
            .rootAssetId(-1L)
            .assetVersion(0L)
            .build();

        return projectRepo.save(project);
    }

    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        return Streamable.of(projectRepo.findAll(Sort.by(Sort.Direction.DESC, "updatedAt"))).toList();
    }

    public Project getProjectById(Long projectId) {
        return projectRepo.findById(projectId).orElse(null);
    }

    @Transactional
    public Optional<Project> updateProject(Long projectId,
                                           Map<UpdateLog.UpdateType,
                                           List<UpdateLog<Project.FieldRef>>> updateLogCollection) {
        List<UpdateLog<Project.FieldRef>> updateLogImgProp =
            updateLogCollection.getOrDefault(UpdateLog.UpdateType.Img, new ArrayList<>());
        List<UpdateLog<Project.FieldRef>> updateLogTxtProp =
            updateLogCollection.getOrDefault(UpdateLog.UpdateType.Txt, new ArrayList<>());

        Optional<Project> projectWrap = projectRepo.findById(projectId);
        if (updateLogImgProp.size() + updateLogTxtProp.size() == 0) {
            return projectWrap;
        }

        // Upload the image content to s3 and replace the image content with filename
        List<UpdateLog<Project.FieldRef>> updateLogsWithImgLoc = new ArrayList<>();
        for (UpdateLog<Project.FieldRef> log : updateLogImgProp) {
            String randomFileName = UUID.randomUUID().toString();
            String qualifiedFileName = "project/" + projectId + "/" + randomFileName;
            BaseAssetBodyParser imgParser = ContentTypeParser.parse(new MediaType("image/webp"), new FileNameResolver() {
                @Override
                protected String generateFileName() {
                    return qualifiedFileName;
                }
            }, new AssetContentBody(true, log.getValue()));
            s3Service.upload(qualifiedFileName, "img", imgParser.getContent());
            updateLogsWithImgLoc.add(UpdateLog.clone(log, randomFileName));
        }

        // Merge the Str update stream and image stream which now contains the filename uploaded to s3
        Stream<UpdateLog<Project.FieldRef>> changeLog =
            Stream.concat(updateLogTxtProp.stream(), updateLogsWithImgLoc.stream());
        List<UpdateLog<Project.FieldRef>> collection = changeLog.filter(log -> updatableFields.contains(log.getField()))
            .collect(Collectors.toList());

        if (projectWrap.isPresent()) {
            Project project = projectWrap.get();
            for (UpdateLog<Project.FieldRef> log : collection) {
                switch (log.getField()) {
                    case DisplayName:
                        project.setDisplayName((String) log.getValue());
                        break;

                    case Thumbnail:
                        project.setThumbnail((String) log.getValue());
                        break;

                    case RootAssetId:
                        project.setRootAssetId((Long) log.getValue());
                        break;

                    case AssetVersion:
                        project.setAssetVersion((Long) log.getValue());
                        break;

                    default:
                        break;
                }
            }
            return Optional.of(projectRepo.save(project));
        }
        return Optional.empty();
    }

    private AssetMapping findAssetMapping(Long projectId, String assetPath) {
        List<AssetMapping> mappings = proxyAssetRepo.findAssetMappingByProjectId(projectId);
        AssetMapping matchedMapping = null;
        for (AssetMapping mapping : mappings) {
            // For long assetPath (more than 255 chars) the assetName might be same
            if (mapping.getAssetPath().equals(assetPath)) {
                matchedMapping = mapping;
                break;
            }
        }
        return matchedMapping;
    }

    @Transactional
    @Nullable
    public AssetMapping createAssetMapping(Long projectId, NewProxyAssetReqBodyParsed body) throws ReqParamMissingException {
        Project project = projectRepo.findById(projectId).orElse(null);
        if (project == null) {
            log.error("Project with id={} does not exists", projectId);
            return null;
        }

        Map<UpdateLog.UpdateType, List<UpdateLog<Project.FieldRef>>> projectUpdatePropMap = new HashMap<>();
        ArrayList<UpdateLog<Project.FieldRef>> projectUpdatePropList = new ArrayList<>();

        String assetPath = Utils.getQualifiedAssetPath(body.getUrl(), body.isSameOrigin());
        String sourcePage = Utils.getQualifiedAssetPath(body.getSourcePage(), false);
        AssetMapping matchedMapping = findAssetMapping(projectId, assetPath);

        boolean newMappingCreated = false;
        if (matchedMapping == null) {
            // If a mapping is not found in db, then create a new mapping

            newMappingCreated = true;
            matchedMapping = AssetMapping.builder()
                .projectId(projectId)
                .assetPath(assetPath)
                .sourcePage(sourcePage)
                .urlOrigin(Utils.getOriginStr(body.getUrl()))
                .status(body.getStatus())
                .method(body.getMethod())
                .contentType(body.getContentType().toString())
                .meta(body.getMeta())
                // So far, by default all URLs are enabled
                .endpointConfig(EndpointConfig.builder().build())
                .build();

            matchedMapping = proxyAssetRepo.save(matchedMapping);

            // If the asset is root (index.html) and the project root is not set then set it.
            // If a document contains multiple iframe then there would be multiple root per page. This guards against
            // all those conditions
            // WARN this might create problems if the iframe htmls are received before the root html
            if (project.getRootAssetId() == -1 && body.isRoot()) {
                UpdateLog<Project.FieldRef> log = new UpdateLog<>();
                log.setType(UpdateLog.UpdateType.Txt);
                log.setField(Project.FieldRef.RootAssetId);
                log.setValue(matchedMapping.getId());
                projectUpdatePropList.add(log);
            }
            UpdateLog<Project.FieldRef> log = new UpdateLog<>();
            log.setType(UpdateLog.UpdateType.Txt);
            log.setField(Project.FieldRef.AssetVersion);
            log.setValue(project.getAssetVersion() + 1);
            projectUpdatePropList.add(log);
        }

        // If status != 302 then there would always be response body
        // If status == 302 there won't be any response body
        String fileName = null;
        if (body.getStatus() != HttpStatus.FOUND) {
            BaseAssetBodyParser parser = ContentTypeParser.parse(body);
            fileName = parser.fileName();
            String fullQualifiedFileName = "project/" + projectId + "/" + fileName;
            s3Service.upload(fullQualifiedFileName, body.getContentType().getType(), parser.getContent());
        }

        Map<String, String> queryParams;
        if (body.getQueryParams() == null || body.getQueryParams().size() == 0) {
            queryParams = null;
        } else {
            queryParams = body.getQueryParams();
        }
        String queryParamsStr = null;
        if (queryParams != null) {
            queryParamsStr = mapper.valueToTree(queryParams).toString();
        }

        AssetContent asset = AssetContent.builder()
            .assetId(matchedMapping.getId())
            .assetPath(assetPath)
            .method(body.getMethod().toString())
            .reqParams(queryParams)
            .reqParamsStr(queryParamsStr)
            .reqBodyStr(body.getReqBody())
            .reqHeaders(mapper.valueToTree(body.getReqHeaders()).toString())
            .respHeaders(mapper.valueToTree(body.getRespHeaders()).toString())
            .respDataUri(fileName)
            .build();


        if (newMappingCreated) {
            // If mapping is not found in db, means there won't be an entry in elasticsearch,
            // so we directly insert the document in elasticsearch
            esService.insertDocument(asset);
        } else {
            // Check if the document in elasticsearch, if not then insert a new document, if exists then update
            // the response file uri
            AssetContent exactDocument = esService.getExactDocument(asset);
            if (exactDocument == null) {
                esService.insertDocument(asset);
            } else {
                AssetContent updateDoc = AssetContent.builder()
                    .id(exactDocument.getId())
                    .respDataUri(fileName)
                    .build();
                esService.updateDocument(updateDoc);
            }
        }

        projectUpdatePropMap.put(UpdateLog.UpdateType.Txt, projectUpdatePropList);
        updateProject(projectId, projectUpdatePropMap);

        return matchedMapping;
    }

    @Transactional(readOnly = true)
    public List<AssetMapping> getProxyMap(Long projectId) {
        return proxyAssetRepo.findAssetMappingByProjectId(projectId);
    }

    @Nullable
    public AssetMapping getAssetById(Long assetId, Long projectId) {
        AssetMapping assetMapping = proxyAssetRepo.findById(assetId).orElse(null);
        if (assetMapping != null && !Objects.equals(assetMapping.getProjectId(), projectId)) {
            return null;
        }

        return assetMapping;
    }

    @Transactional(readOnly = true)
    public ProxyAssetMappingResp getAssetByName(AssetMapping asset, QueryProxyAssetReqBody body) {
        ProxyAssetMappingResp.ProxyAssetMappingRespBuilder proxyBuilder = ProxyAssetMappingResp.builder();

        AssetContent content = AssetContent.builder()
            .assetId(asset.getId())
            .assetPath(asset.getAssetPath())
            .method(asset.getMethod().toString())
            .reqParams(body.getQueryParams())
            .reqParamsStr(body.getQueryParams() == null ? null : mapper.valueToTree(body.getQueryParams()).toString())
            .reqBodyStr(body.getReqBody())
            .build();

        List<AssetContent> matchedDocuments = esService.getMatchedDocuments(content);
        if (matchedDocuments == null || matchedDocuments.size() == 0) {
            log.warn("Request for asset mapping is found but not matches of content. ReqAsset {} body {}", asset, body);
            return proxyBuilder.isFound(false).build();
        }

        proxyBuilder.isFound(true).proxy(asset).content(content);

        AssetContent target = matchedDocuments.get(0);
        String respLocation = target.getRespDataUri();
        byte[] bodyContent;
        if (!(respLocation == null || respLocation.equals(""))) {
            String fullQualifiedFileName = "project/" + asset.getProjectId() + "/" + respLocation;
            try {
                bodyContent = s3Service.getObjectContent(fullQualifiedFileName);
                proxyBuilder.body(bodyContent);
            } catch (IOException e) {
                log.error("Error while reading file from s3. Error: {}", e.getMessage());
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }

        return proxyBuilder.build();
    }
}
