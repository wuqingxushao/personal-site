package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.personalsite.common.BusinessException;
import com.personalsite.common.PageMeta;
import com.personalsite.domain.dto.*;
import com.personalsite.domain.entity.*;
import com.personalsite.mapper.*;
import com.personalsite.util.JsonUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class PublicContentService {

    private static final String STATUS_PUBLISHED = "published";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    private final SiteSettingsService siteSettingsService;
    private final ProjectMapper projectMapper;
    private final PostMapper postMapper;
    private final TagMapper tagMapper;
    private final MediaMapper mediaMapper;
    private final AboutProfileMapper aboutProfileMapper;
    private final TimelineEventMapper timelineEventMapper;
    private final SkillGroupMapper skillGroupMapper;
    private final SkillItemMapper skillItemMapper;

    public PublicContentService(
            SiteSettingsService siteSettingsService,
            ProjectMapper projectMapper,
            PostMapper postMapper,
            TagMapper tagMapper,
            MediaMapper mediaMapper,
            AboutProfileMapper aboutProfileMapper,
            TimelineEventMapper timelineEventMapper,
            SkillGroupMapper skillGroupMapper,
            SkillItemMapper skillItemMapper
    ) {
        this.siteSettingsService = siteSettingsService;
        this.projectMapper = projectMapper;
        this.postMapper = postMapper;
        this.tagMapper = tagMapper;
        this.mediaMapper = mediaMapper;
        this.aboutProfileMapper = aboutProfileMapper;
        this.timelineEventMapper = timelineEventMapper;
        this.skillGroupMapper = skillGroupMapper;
        this.skillItemMapper = skillItemMapper;
    }

    public SiteDto getSite() {
        return siteSettingsService.getSite();
    }

    public AboutDto getAbout() {
        AboutProfileEntity profile = aboutProfileMapper.selectList(new LambdaQueryWrapper<AboutProfileEntity>()
                        .orderByAsc(AboutProfileEntity::getId)
                        .last("LIMIT 1"))
                .stream()
                .findFirst()
                .orElse(null);

        String bio = profile != null ? profile.getBio() : "";
        String resumeUrl = profile != null ? profile.getResumeUrl() : "#";

        List<AboutDto.TimelineDto> timeline = timelineEventMapper.selectList(
                        new LambdaQueryWrapper<TimelineEventEntity>()
                                .orderByAsc(TimelineEventEntity::getSortOrder)
                ).stream()
                .map(e -> new AboutDto.TimelineDto(
                        e.getTitle(),
                        e.getKind(),
                        e.getStartLabel(),
                        e.getEndLabel()
                ))
                .toList();

        List<SkillGroupEntity> groups = skillGroupMapper.selectList(
                new LambdaQueryWrapper<SkillGroupEntity>().orderByAsc(SkillGroupEntity::getSortOrder)
        );
        List<AboutDto.SkillGroupDto> skills = new ArrayList<>();
        for (SkillGroupEntity group : groups) {
            List<String> items = skillItemMapper.selectList(
                            new LambdaQueryWrapper<SkillItemEntity>()
                                    .eq(SkillItemEntity::getGroupId, group.getId())
                                    .orderByAsc(SkillItemEntity::getSortOrder)
                    ).stream()
                    .map(SkillItemEntity::getName)
                    .toList();
            skills.add(new AboutDto.SkillGroupDto(group.getCategory(), items));
        }

        return new AboutDto(bio, resumeUrl, timeline, skills);
    }

    public List<ProjectDto> listProjects(String type) {
        LambdaQueryWrapper<ProjectEntity> query = publishedProjectQuery();
        if (type != null && !type.isBlank()) {
            query.eq(ProjectEntity::getType, type);
        }
        query.orderByAsc(ProjectEntity::getSortOrder);
        return projectMapper.selectList(query).stream()
                .map(this::toProjectDto)
                .toList();
    }

    public PagedResult<ProjectDto> listProjectsPaged(String type, long page, long size) {
        List<ProjectDto> all = listProjects(type);
        return slice(all, page, size);
    }

    public ProjectDetailDto getProject(String slug, String type) {
        ProjectEntity entity = findPublishedProject(slug, type);
        return toProjectDetailDto(entity);
    }

    public List<PostDto> listPosts() {
        return postMapper.selectList(
                        new LambdaQueryWrapper<PostEntity>()
                                .eq(PostEntity::getStatus, STATUS_PUBLISHED)
                                .orderByDesc(PostEntity::getPublishedAt)
                ).stream()
                .map(this::toPostDto)
                .toList();
    }

    public PagedResult<PostDto> listPostsPaged(long page, long size) {
        return slice(listPosts(), page, size);
    }

    public PostDetailDto getPost(String slug) {
        PostEntity entity = postMapper.selectOne(
                new LambdaQueryWrapper<PostEntity>()
                        .eq(PostEntity::getSlug, slug)
                        .eq(PostEntity::getStatus, STATUS_PUBLISHED)
        );
        if (entity == null) {
            throw notFound("POST_NOT_FOUND", "文章不存在");
        }
        return toPostDetailDto(entity);
    }

    @Transactional
    public ViewCountResponse incrementProjectViews(String slug, String type) {
        ProjectEntity entity = findPublishedProject(slug, type);
        entity.setViewCount(entity.getViewCount() + 1);
        projectMapper.updateById(entity);
        return new ViewCountResponse(entity.getSlug(), entity.getViewCount());
    }

    @Transactional
    public ViewCountResponse incrementPostViews(String slug) {
        PostEntity entity = postMapper.selectOne(
                new LambdaQueryWrapper<PostEntity>()
                        .eq(PostEntity::getSlug, slug)
                        .eq(PostEntity::getStatus, STATUS_PUBLISHED)
        );
        if (entity == null) {
            throw notFound("POST_NOT_FOUND", "文章不存在");
        }
        entity.setViewCount(entity.getViewCount() + 1);
        postMapper.updateById(entity);
        return new ViewCountResponse(entity.getSlug(), entity.getViewCount());
    }

    private ProjectEntity findPublishedProject(String slug, String type) {
        LambdaQueryWrapper<ProjectEntity> query = publishedProjectQuery().eq(ProjectEntity::getSlug, slug);
        if (type != null && !type.isBlank()) {
            query.eq(ProjectEntity::getType, type);
        }
        ProjectEntity entity = projectMapper.selectOne(query);
        if (entity == null) {
            throw notFound("PROJECT_NOT_FOUND", "项目不存在");
        }
        return entity;
    }

    private LambdaQueryWrapper<ProjectEntity> publishedProjectQuery() {
        return new LambdaQueryWrapper<ProjectEntity>().eq(ProjectEntity::getStatus, STATUS_PUBLISHED);
    }

    private ProjectDto toProjectDto(ProjectEntity entity) {
        return new ProjectDto(
                entity.getSlug(),
                entity.getType(),
                entity.getTitle(),
                entity.getSummary(),
                entity.getYear(),
                entity.getRole(),
                tagMapper.findNamesByProjectId(entity.getId()),
                entity.getFeatured() != null && entity.getFeatured() == 1,
                entity.getViewCount() != null ? entity.getViewCount() : 0,
                resolveCoverUrl(entity.getCoverMediaId()),
                readLinks(entity.getLinksJson())
        );
    }

    private ProjectDetailDto toProjectDetailDto(ProjectEntity entity) {
        Map<String, Object> body = JsonUtils.readMap(entity.getBodyJson());
        return new ProjectDetailDto(
                entity.getSlug(),
                entity.getType(),
                entity.getTitle(),
                entity.getSummary(),
                entity.getYear(),
                entity.getRole(),
                tagMapper.findNamesByProjectId(entity.getId()),
                entity.getFeatured() != null && entity.getFeatured() == 1,
                entity.getViewCount() != null ? entity.getViewCount() : 0,
                resolveCoverUrl(entity.getCoverMediaId()),
                readLinks(entity.getLinksJson()),
                body
        );
    }

    private PostDto toPostDto(PostEntity entity) {
        return new PostDto(
                entity.getSlug(),
                entity.getTitle(),
                entity.getExcerpt(),
                formatDate(entity),
                entity.getReadingMinutes() != null ? entity.getReadingMinutes() : 0,
                entity.getFeatured() != null && entity.getFeatured() == 1,
                tagMapper.findNamesByPostId(entity.getId()),
                entity.getViewCount() != null ? entity.getViewCount() : 0
        );
    }

    private PostDetailDto toPostDetailDto(PostEntity entity) {
        return new PostDetailDto(
                entity.getSlug(),
                entity.getTitle(),
                entity.getExcerpt(),
                formatDate(entity),
                entity.getReadingMinutes() != null ? entity.getReadingMinutes() : 0,
                entity.getFeatured() != null && entity.getFeatured() == 1,
                tagMapper.findNamesByPostId(entity.getId()),
                entity.getViewCount() != null ? entity.getViewCount() : 0,
                entity.getContentMd(),
                entity.getContentHtml()
        );
    }

    private String formatDate(PostEntity entity) {
        if (entity.getPublishedAt() == null) {
            return LocalDate.now().format(DATE_FMT);
        }
        return entity.getPublishedAt().toLocalDate().format(DATE_FMT);
    }

    private String resolveCoverUrl(Long mediaId) {
        if (mediaId == null) {
            return null;
        }
        MediaEntity media = mediaMapper.selectById(mediaId);
        return media != null ? media.getUrl() : null;
    }

    @SuppressWarnings("unchecked")
    private Map<String, String> readLinks(String linksJson) {
        Map<String, Object> raw = JsonUtils.readMap(linksJson);
        if (raw.isEmpty()) {
            return null;
        }
        Map<String, String> links = new LinkedHashMap<>();
        raw.forEach((key, value) -> links.put(key, value != null ? String.valueOf(value) : ""));
        return links;
    }

    private BusinessException notFound(String code, String message) {
        return new BusinessException(code, message, HttpStatus.NOT_FOUND);
    }

    private <T> PagedResult<T> slice(List<T> items, long page, long size) {
        long safePage = Math.max(page, 1);
        long safeSize = Math.min(Math.max(size, 1), 100);
        int from = (int) ((safePage - 1) * safeSize);
        if (from >= items.size()) {
            return new PagedResult<>(List.of(), new PageMeta(safePage, safeSize, items.size()));
        }
        int to = (int) Math.min(from + safeSize, items.size());
        return new PagedResult<>(items.subList(from, to), new PageMeta(safePage, safeSize, items.size()));
    }

    public record PagedResult<T>(List<T> items, PageMeta meta) {
    }
}
