package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.personalsite.common.BusinessException;
import com.personalsite.domain.dto.AdminAboutDto;
import com.personalsite.domain.entity.*;
import com.personalsite.mapper.*;
import com.personalsite.util.JsonUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AdminContentService {

    private final ProjectMapper projectMapper;
    private final PostMapper postMapper;
    private final AboutProfileMapper aboutProfileMapper;
    private final ContactMessageMapper contactMessageMapper;
    private final TagMapper tagMapper;
    private final TimelineEventMapper timelineEventMapper;
    private final SkillGroupMapper skillGroupMapper;
    private final SkillItemMapper skillItemMapper;
    private final MediaMapper mediaMapper;

    public AdminContentService(
            ProjectMapper projectMapper,
            PostMapper postMapper,
            AboutProfileMapper aboutProfileMapper,
            ContactMessageMapper contactMessageMapper,
            TagMapper tagMapper,
            TimelineEventMapper timelineEventMapper,
            SkillGroupMapper skillGroupMapper,
            SkillItemMapper skillItemMapper,
            MediaMapper mediaMapper
    ) {
        this.projectMapper = projectMapper;
        this.postMapper = postMapper;
        this.aboutProfileMapper = aboutProfileMapper;
        this.contactMessageMapper = contactMessageMapper;
        this.tagMapper = tagMapper;
        this.timelineEventMapper = timelineEventMapper;
        this.skillGroupMapper = skillGroupMapper;
        this.skillItemMapper = skillItemMapper;
        this.mediaMapper = mediaMapper;
    }

    public List<ProjectEntity> listProjects() {
        return projectMapper.selectList(
                new LambdaQueryWrapper<ProjectEntity>().orderByAsc(ProjectEntity::getSortOrder)
        );
    }

    public Map<String, Object> getProjectDetail(Long id) {
        ProjectEntity entity = getProject(id);
        return projectPayload(entity);
    }

    @Transactional
    public Map<String, Object> createProject(Map<String, Object> payload) {
        ProjectEntity entity = mapProject(payload, new ProjectEntity());
        if (entity.getSlug() == null || entity.getSlug().isBlank()) {
            throw badRequest("slug 不能为空");
        }
        projectMapper.insert(entity);
        syncProjectTags(entity.getId(), payload.get("tags"));
        return projectPayload(projectMapper.selectById(entity.getId()));
    }

    @Transactional
    public Map<String, Object> updateProject(Long id, Map<String, Object> payload) {
        ProjectEntity existing = getProject(id);
        ProjectEntity entity = mapProject(payload, existing);
        entity.setId(id);
        projectMapper.updateById(entity);
        if (payload.containsKey("tags")) {
            syncProjectTags(id, payload.get("tags"));
        }
        return projectPayload(projectMapper.selectById(id));
    }

    @Transactional
    public void deleteProject(Long id) {
        if (projectMapper.deleteById(id) == 0) {
            throw notFound("项目不存在");
        }
    }

    public List<PostEntity> listPosts() {
        return postMapper.selectList(
                new LambdaQueryWrapper<PostEntity>().orderByDesc(PostEntity::getPublishedAt)
        );
    }

    public Map<String, Object> getPostDetail(Long id) {
        PostEntity entity = getPost(id);
        return postPayload(entity);
    }

    @Transactional
    public Map<String, Object> createPost(Map<String, Object> payload) {
        PostEntity entity = mapPost(payload, new PostEntity());
        if (entity.getSlug() == null || entity.getSlug().isBlank()) {
            throw badRequest("slug 不能为空");
        }
        postMapper.insert(entity);
        syncPostTags(entity.getId(), payload.get("tags"));
        return postPayload(postMapper.selectById(entity.getId()));
    }

    @Transactional
    public Map<String, Object> updatePost(Long id, Map<String, Object> payload) {
        PostEntity existing = getPost(id);
        PostEntity entity = mapPost(payload, existing);
        entity.setId(id);
        postMapper.updateById(entity);
        if (payload.containsKey("tags")) {
            syncPostTags(id, payload.get("tags"));
        }
        return postPayload(postMapper.selectById(id));
    }

    @Transactional
    public void deletePost(Long id) {
        if (postMapper.deleteById(id) == 0) {
            throw notFound("文章不存在");
        }
    }

    public AdminAboutDto getAboutDetail() {
        AboutProfileEntity profile = getAbout();
        String avatarUrl = null;
        if (profile.getAvatarMediaId() != null) {
            MediaEntity media = mediaMapper.selectById(profile.getAvatarMediaId());
            avatarUrl = media != null ? media.getUrl() : null;
        }

        List<AdminAboutDto.TimelineItemDto> timeline = timelineEventMapper.selectList(
                        new LambdaQueryWrapper<TimelineEventEntity>().orderByAsc(TimelineEventEntity::getSortOrder)
                ).stream()
                .map(e -> new AdminAboutDto.TimelineItemDto(
                        e.getId(), e.getTitle(), e.getKind(), e.getStartLabel(), e.getEndLabel(), e.getSortOrder()
                ))
                .toList();

        List<SkillGroupEntity> groups = skillGroupMapper.selectList(
                new LambdaQueryWrapper<SkillGroupEntity>().orderByAsc(SkillGroupEntity::getSortOrder)
        );
        List<AdminAboutDto.SkillGroupItemDto> skills = new ArrayList<>();
        for (SkillGroupEntity group : groups) {
            List<AdminAboutDto.SkillItemDto> items = skillItemMapper.selectList(
                            new LambdaQueryWrapper<SkillItemEntity>()
                                    .eq(SkillItemEntity::getGroupId, group.getId())
                                    .orderByAsc(SkillItemEntity::getSortOrder)
                    ).stream()
                    .map(i -> new AdminAboutDto.SkillItemDto(i.getId(), i.getName(), i.getSortOrder()))
                    .toList();
            skills.add(new AdminAboutDto.SkillGroupItemDto(group.getId(), group.getCategory(), group.getSortOrder(), items));
        }

        return new AdminAboutDto(
                profile.getBio(),
                profile.getResumeUrl(),
                profile.getAvatarMediaId(),
                avatarUrl,
                timeline,
                skills
        );
    }

    @Transactional
    public AdminAboutDto updateAboutDetail(Map<String, Object> payload) {
        AboutProfileEntity entity = getAbout();
        if (payload.containsKey("bio")) {
            entity.setBio(String.valueOf(payload.get("bio")));
        }
        if (payload.containsKey("resumeUrl")) {
            entity.setResumeUrl(String.valueOf(payload.get("resumeUrl")));
        }
        if (payload.containsKey("avatarMediaId")) {
            entity.setAvatarMediaId(asLongOrNull(payload.get("avatarMediaId")));
        }
        aboutProfileMapper.updateById(entity);

        if (payload.containsKey("timeline")) {
            replaceTimeline(payload.get("timeline"));
        }
        if (payload.containsKey("skills")) {
            replaceSkills(payload.get("skills"));
        }
        return getAboutDetail();
    }

    public List<ContactMessageEntity> listContactMessages() {
        return contactMessageMapper.selectList(
                new LambdaQueryWrapper<ContactMessageEntity>().orderByDesc(ContactMessageEntity::getCreatedAt)
        );
    }

    @Transactional
    public ContactMessageEntity updateContactStatus(Long id, String status) {
        ContactMessageEntity entity = contactMessageMapper.selectById(id);
        if (entity == null) {
            throw notFound("留言不存在");
        }
        entity.setStatus(status);
        contactMessageMapper.updateById(entity);
        return entity;
    }

    private ProjectEntity mapProject(Map<String, Object> payload, ProjectEntity entity) {
        putString(payload, "slug", entity::setSlug);
        putString(payload, "type", entity::setType);
        putString(payload, "title", entity::setTitle);
        putString(payload, "summary", entity::setSummary);
        putString(payload, "role", entity::setRole);
        putString(payload, "status", entity::setStatus);
        if (payload.containsKey("year")) {
            entity.setYear(asInt(payload.get("year")));
        }
        if (payload.containsKey("featured")) {
            entity.setFeatured(Boolean.TRUE.equals(payload.get("featured")) ? 1 : 0);
        }
        if (payload.containsKey("sortOrder")) {
            entity.setSortOrder(asInt(payload.get("sortOrder")));
        }
        if (payload.containsKey("body")) {
            entity.setBodyJson(JsonUtils.writeJson(payload.get("body")));
        }
        if (payload.containsKey("links")) {
            entity.setLinksJson(JsonUtils.writeJson(payload.get("links")));
        }
        if (payload.containsKey("coverMediaId")) {
            entity.setCoverMediaId(asLongOrNull(payload.get("coverMediaId")));
        }
        if (payload.containsKey("published") && Boolean.TRUE.equals(payload.get("published"))) {
            entity.setStatus("published");
            if (entity.getPublishedAt() == null) {
                entity.setPublishedAt(LocalDateTime.now());
            }
        }
        if (entity.getStatus() == null) {
            entity.setStatus("draft");
        }
        if (entity.getViewCount() == null) {
            entity.setViewCount(0);
        }
        return entity;
    }

    private PostEntity mapPost(Map<String, Object> payload, PostEntity entity) {
        putString(payload, "slug", entity::setSlug);
        putString(payload, "title", entity::setTitle);
        putString(payload, "excerpt", entity::setExcerpt);
        putString(payload, "contentMd", entity::setContentMd);
        putString(payload, "contentHtml", entity::setContentHtml);
        putString(payload, "status", entity::setStatus);
        if (payload.containsKey("readingMinutes")) {
            entity.setReadingMinutes(asInt(payload.get("readingMinutes")));
        }
        if (payload.containsKey("featured")) {
            entity.setFeatured(Boolean.TRUE.equals(payload.get("featured")) ? 1 : 0);
        }
        if (payload.containsKey("coverMediaId")) {
            entity.setCoverMediaId(asLongOrNull(payload.get("coverMediaId")));
        }
        if (payload.containsKey("published") && Boolean.TRUE.equals(payload.get("published"))) {
            entity.setStatus("published");
            if (entity.getPublishedAt() == null) {
                entity.setPublishedAt(LocalDateTime.now());
            }
        }
        if (entity.getStatus() == null) {
            entity.setStatus("draft");
        }
        if (entity.getViewCount() == null) {
            entity.setViewCount(0);
        }
        return entity;
    }

    private void putString(Map<String, Object> payload, String key, java.util.function.Consumer<String> setter) {
        if (payload.containsKey(key) && payload.get(key) != null) {
            setter.accept(String.valueOf(payload.get(key)));
        }
    }

    private Integer asInt(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private Long asLongOrNull(Object value) {
        if (value == null || "".equals(String.valueOf(value))) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    private BusinessException notFound(String message) {
        return new BusinessException("NOT_FOUND", message, HttpStatus.NOT_FOUND);
    }

    private BusinessException badRequest(String message) {
        return new BusinessException("BAD_REQUEST", message, HttpStatus.BAD_REQUEST);
    }

    public ProjectEntity getProject(Long id) {
        ProjectEntity entity = projectMapper.selectById(id);
        if (entity == null) {
            throw notFound("项目不存在");
        }
        return entity;
    }

    public PostEntity getPost(Long id) {
        PostEntity entity = postMapper.selectById(id);
        if (entity == null) {
            throw notFound("文章不存在");
        }
        return entity;
    }

    private AboutProfileEntity getAbout() {
        return aboutProfileMapper.selectList(new LambdaQueryWrapper<AboutProfileEntity>()
                        .orderByAsc(AboutProfileEntity::getId)
                        .last("LIMIT 1"))
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    AboutProfileEntity profile = new AboutProfileEntity();
                    profile.setBio("");
                    profile.setResumeUrl("#");
                    aboutProfileMapper.insert(profile);
                    return profile;
                });
    }

    private Map<String, Object> projectPayload(ProjectEntity entity) {
        Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("id", entity.getId());
        payload.put("slug", entity.getSlug());
        payload.put("type", entity.getType());
        payload.put("title", entity.getTitle());
        payload.put("summary", entity.getSummary());
        payload.put("bodyJson", entity.getBodyJson());
        payload.put("year", entity.getYear());
        payload.put("role", entity.getRole());
        payload.put("status", entity.getStatus());
        payload.put("featured", entity.getFeatured());
        payload.put("sortOrder", entity.getSortOrder());
        payload.put("viewCount", entity.getViewCount());
        payload.put("coverMediaId", entity.getCoverMediaId());
        payload.put("linksJson", entity.getLinksJson());
        payload.put("publishedAt", entity.getPublishedAt());
        payload.put("tags", tagMapper.findNamesByProjectId(entity.getId()));
        return payload;
    }

    private Map<String, Object> postPayload(PostEntity entity) {
        Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("id", entity.getId());
        payload.put("slug", entity.getSlug());
        payload.put("title", entity.getTitle());
        payload.put("excerpt", entity.getExcerpt());
        payload.put("contentMd", entity.getContentMd());
        payload.put("contentHtml", entity.getContentHtml());
        payload.put("readingMinutes", entity.getReadingMinutes());
        payload.put("featured", entity.getFeatured());
        payload.put("status", entity.getStatus());
        payload.put("viewCount", entity.getViewCount());
        payload.put("coverMediaId", entity.getCoverMediaId());
        payload.put("publishedAt", entity.getPublishedAt());
        payload.put("tags", tagMapper.findNamesByPostId(entity.getId()));
        return payload;
    }

    private void syncProjectTags(Long projectId, Object rawTags) {
        tagMapper.deleteProjectTagLinks(projectId);
        for (String name : parseTagNames(rawTags)) {
            Long tagId = resolveTagId(name, "project");
            tagMapper.insertProjectTag(projectId, tagId);
        }
    }

    private void syncPostTags(Long postId, Object rawTags) {
        tagMapper.deletePostTagLinks(postId);
        for (String name : parseTagNames(rawTags)) {
            Long tagId = resolveTagId(name, "post");
            tagMapper.insertPostTag(postId, tagId);
        }
    }

    private List<String> parseTagNames(Object rawTags) {
        if (rawTags == null) {
            return List.of();
        }
        if (rawTags instanceof List<?> list) {
            return list.stream()
                    .map(String::valueOf)
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .distinct()
                    .toList();
        }
        String text = String.valueOf(rawTags).trim();
        if (text.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(text.split("[,，]"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .distinct()
                .toList();
    }

    private Long resolveTagId(String name, String type) {
        TagEntity existing = tagMapper.selectOne(new LambdaQueryWrapper<TagEntity>()
                .eq(TagEntity::getName, name)
                .eq(TagEntity::getType, type)
                .last("LIMIT 1"));
        if (existing != null) {
            return existing.getId();
        }
        TagEntity created = new TagEntity();
        created.setName(name);
        created.setType(type);
        tagMapper.insert(created);
        return created.getId();
    }

    private void replaceTimeline(Object raw) {
        if (!(raw instanceof List<?> list)) {
            return;
        }
        timelineEventMapper.delete(new LambdaQueryWrapper<>());
        int order = 1;
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> map)) {
                continue;
            }
            TimelineEventEntity event = new TimelineEventEntity();
            event.setTitle(String.valueOf(map.get("title")));
            event.setKind(map.containsKey("kind") ? String.valueOf(map.get("kind")) : "work");
            event.setStartLabel(String.valueOf(map.get("startLabel")));
            Object end = map.get("endLabel");
            event.setEndLabel(end == null ? null : String.valueOf(end));
            event.setSortOrder(map.containsKey("sortOrder") ? asInt(map.get("sortOrder")) : order++);
            timelineEventMapper.insert(event);
        }
    }

    private void replaceSkills(Object raw) {
        if (!(raw instanceof List<?> list)) {
            return;
        }
        List<SkillItemEntity> existingItems = skillItemMapper.selectList(new LambdaQueryWrapper<>());
        for (SkillItemEntity item : existingItems) {
            skillItemMapper.deleteById(item.getId());
        }
        skillGroupMapper.delete(new LambdaQueryWrapper<>());
        int groupOrder = 1;
        for (Object groupRaw : list) {
            if (!(groupRaw instanceof Map<?, ?> groupMap)) {
                continue;
            }
            SkillGroupEntity group = new SkillGroupEntity();
            group.setCategory(String.valueOf(groupMap.get("category")));
            group.setSortOrder(groupMap.containsKey("sortOrder") ? asInt(groupMap.get("sortOrder")) : groupOrder++);
            skillGroupMapper.insert(group);
            Object itemsRaw = groupMap.get("items");
            if (!(itemsRaw instanceof List<?> items)) {
                continue;
            }
            int itemOrder = 1;
            for (Object itemRaw : items) {
                String name = itemRaw instanceof Map<?, ?> itemMap
                        ? String.valueOf(itemMap.get("name"))
                        : String.valueOf(itemRaw);
                if (name.isBlank()) {
                    continue;
                }
                SkillItemEntity item = new SkillItemEntity();
                item.setGroupId(group.getId());
                item.setName(name.trim());
                item.setSortOrder(itemOrder++);
                skillItemMapper.insert(item);
            }
        }
    }
}
