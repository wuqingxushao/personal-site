package com.personalsite.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.dto.SiteDto;
import com.personalsite.domain.dto.SiteHomeDto;
import com.personalsite.domain.dto.SiteNavModuleDto;
import com.personalsite.domain.dto.SiteThemeDto;
import com.personalsite.domain.entity.SiteSettingsEntity;
import com.personalsite.mapper.SiteSettingsMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class SiteSettingsService {

    private static final long SETTINGS_ID = 1L;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final SiteSettingsMapper siteSettingsMapper;
    private final AppProperties appProperties;

    public SiteSettingsService(SiteSettingsMapper siteSettingsMapper, AppProperties appProperties) {
        this.siteSettingsMapper = siteSettingsMapper;
        this.appProperties = appProperties;
    }

    public SiteDto getSite() {
        SiteSettingsEntity entity = requireSettings();
        return toDto(entity);
    }

    @Transactional
    public SiteDto update(Map<String, Object> payload) {
        SiteSettingsEntity entity = requireSettings();
        if (payload.containsKey("name")) {
            entity.setName(String.valueOf(payload.get("name")));
        }
        if (payload.containsKey("tagline")) {
            entity.setTagline(String.valueOf(payload.get("tagline")));
        }
        if (payload.containsKey("email")) {
            entity.setEmail(String.valueOf(payload.get("email")));
        }
        if (payload.containsKey("available")) {
            entity.setAvailable(Boolean.TRUE.equals(payload.get("available")) ? 1 : 0);
        }
        if (payload.containsKey("social")) {
            entity.setSocialJson(com.personalsite.util.JsonUtils.writeJson(payload.get("social")));
        }
        if (payload.containsKey("navModules")) {
            entity.setNavModulesJson(com.personalsite.util.JsonUtils.writeJson(payload.get("navModules")));
        }
        if (payload.containsKey("theme")) {
            entity.setThemeJson(com.personalsite.util.JsonUtils.writeJson(payload.get("theme")));
        }
        if (payload.containsKey("home")) {
            entity.setHomeJson(com.personalsite.util.JsonUtils.writeJson(payload.get("home")));
        }
        siteSettingsMapper.updateById(entity);
        return toDto(siteSettingsMapper.selectById(SETTINGS_ID));
    }

    private SiteSettingsEntity requireSettings() {
        SiteSettingsEntity entity = siteSettingsMapper.selectById(SETTINGS_ID);
        if (entity != null) {
            ensureExtendedColumns(entity);
            return entity;
        }
        return seedFromYaml();
    }

    private void ensureExtendedColumns(SiteSettingsEntity entity) {
        boolean dirty = false;
        if (entity.getNavModulesJson() == null || entity.getNavModulesJson().isBlank()) {
            entity.setNavModulesJson(com.personalsite.util.JsonUtils.writeJson(defaultNavModules()));
            dirty = true;
        }
        if (entity.getThemeJson() == null || entity.getThemeJson().isBlank()) {
            entity.setThemeJson(com.personalsite.util.JsonUtils.writeJson(defaultThemeMap()));
            dirty = true;
        }
        if (entity.getHomeJson() == null || entity.getHomeJson().isBlank()) {
            entity.setHomeJson(com.personalsite.util.JsonUtils.writeJson(defaultHomeMap()));
            dirty = true;
        }
        if (dirty) {
            siteSettingsMapper.updateById(entity);
        }
    }

    private SiteSettingsEntity seedFromYaml() {
        AppProperties.Site site = appProperties.getSite();
        SiteSettingsEntity entity = new SiteSettingsEntity();
        entity.setId(SETTINGS_ID);
        entity.setName(site.getName());
        entity.setTagline(site.getTagline());
        entity.setEmail(site.getEmail());
        entity.setAvailable(site.isAvailable() ? 1 : 0);
        List<Map<String, String>> social = site.getSocial().stream()
                .map(s -> Map.of("label", s.getLabel(), "href", s.getHref()))
                .toList();
        entity.setSocialJson(com.personalsite.util.JsonUtils.writeJson(social));
        entity.setNavModulesJson(com.personalsite.util.JsonUtils.writeJson(defaultNavModules()));
        entity.setThemeJson(com.personalsite.util.JsonUtils.writeJson(defaultThemeMap()));
        entity.setHomeJson(com.personalsite.util.JsonUtils.writeJson(defaultHomeMap()));
        siteSettingsMapper.insert(entity);
        return entity;
    }

    private SiteDto toDto(SiteSettingsEntity entity) {
        List<SiteDto.SocialLinkDto> social = parseSocial(entity.getSocialJson());
        return new SiteDto(
                entity.getName(),
                entity.getTagline(),
                entity.getEmail(),
                entity.getAvailable() != null && entity.getAvailable() == 1,
                social,
                parseNavModules(entity.getNavModulesJson()),
                parseTheme(entity.getThemeJson()),
                parseHome(entity.getHomeJson())
        );
    }

    private List<SiteDto.SocialLinkDto> parseSocial(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            List<Map<String, String>> raw = MAPPER.readValue(json, new TypeReference<>() {
            });
            List<SiteDto.SocialLinkDto> out = new ArrayList<>();
            for (Map<String, String> item : raw) {
                out.add(new SiteDto.SocialLinkDto(item.get("label"), item.get("href")));
            }
            return out;
        } catch (Exception ex) {
            throw new BusinessException("INVALID_SETTINGS", "站点社交链接配置无效", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private List<SiteNavModuleDto> parseNavModules(String json) {
        if (json == null || json.isBlank()) {
            return defaultNavModules();
        }
        try {
            List<SiteNavModuleDto> modules = MAPPER.readValue(json, new TypeReference<>() {
            });
            return modules.stream()
                    .sorted(Comparator.comparingInt(SiteNavModuleDto::order))
                    .toList();
        } catch (Exception ex) {
            return defaultNavModules();
        }
    }

    private SiteThemeDto parseTheme(String json) {
        if (json == null || json.isBlank()) {
            return defaultThemeDto();
        }
        try {
            JsonNode root = MAPPER.readTree(json);
            return new SiteThemeDto(
                    parseThemeScope(root.path("admin")),
                    parseThemeScope(root.path("public"))
            );
        } catch (Exception ex) {
            return defaultThemeDto();
        }
    }

    private static SiteThemeDto.SiteThemeScopeDto parseThemeScope(JsonNode node) {
        if (node == null || node.isMissingNode()) {
            return defaultThemeScope();
        }
        String text = textOrDefault(node.path("textColor").asText(null), "#e8eaed");
        String muted = textOrDefault(node.path("mutedColor").asText(null), "#c4c8d0");
        String fontSize = textOrDefault(node.path("fontSizeBase").asText(null), "16px");
        return new SiteThemeDto.SiteThemeScopeDto(text, muted, fontSize);
    }

    private static String textOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    static List<SiteNavModuleDto> defaultNavModules() {
        return List.of(
                new SiteNavModuleDto("home", "首页", "/", "home", true, 0),
                new SiteNavModuleDto("writing", "日志", "/writing", "writing", true, 1),
                new SiteNavModuleDto("work", "作品", "/work", "work", true, 2),
                new SiteNavModuleDto("lab", "实验室", "/lab", "lab", true, 3),
                new SiteNavModuleDto("contact", "联系", "/contact", "contact", true, 4)
        );
    }

    static Map<String, Object> defaultThemeMap() {
        return Map.of(
                "admin", Map.of("textColor", "#e8eaed", "mutedColor", "#c4c8d0", "fontSizeBase", "16px"),
                "public", Map.of("textColor", "#e8eaed", "mutedColor", "#c4c8d0", "fontSizeBase", "16px")
        );
    }

    private static SiteThemeDto defaultThemeDto() {
        SiteThemeDto.SiteThemeScopeDto scope = defaultThemeScope();
        return new SiteThemeDto(scope, scope);
    }

    private static SiteThemeDto.SiteThemeScopeDto defaultThemeScope() {
        return new SiteThemeDto.SiteThemeScopeDto("#e8eaed", "#c4c8d0", "16px");
    }

    private SiteHomeDto parseHome(String json) {
        if (json == null || json.isBlank()) {
            return defaultHomeDto();
        }
        try {
            JsonNode root = MAPPER.readTree(json);
            return new SiteHomeDto(
                    textOrDefault(root.path("heroEyebrow").asText(null), defaultHomeDto().heroEyebrow()),
                    textOrDefault(root.path("heroQuote").asText(null), defaultHomeDto().heroQuote()),
                    textOrDefault(root.path("heroMotto").asText(null), defaultHomeDto().heroMotto()),
                    parseHomeCta(root.path("primaryCta"), defaultHomeDto().primaryCta()),
                    parseHomeCta(root.path("secondaryCta"), defaultHomeDto().secondaryCta()),
                    parseHomeSection(root.path("recentLogs"), defaultHomeDto().recentLogs()),
                    parseHomeSection(root.path("featuredWorks"), defaultHomeDto().featuredWorks()),
                    textOrDefault(root.path("availableLabel").asText(null), defaultHomeDto().availableLabel())
            );
        } catch (Exception ex) {
            return defaultHomeDto();
        }
    }

    private static SiteHomeDto.SiteHomeCtaDto parseHomeCta(JsonNode node, SiteHomeDto.SiteHomeCtaDto fallback) {
        if (node == null || node.isMissingNode()) {
            return fallback;
        }
        return new SiteHomeDto.SiteHomeCtaDto(
                textOrDefault(node.path("label").asText(null), fallback.label()),
                textOrDefault(node.path("path").asText(null), fallback.path())
        );
    }

    private static SiteHomeDto.SiteHomeSectionDto parseHomeSection(
            JsonNode node,
            SiteHomeDto.SiteHomeSectionDto fallback
    ) {
        if (node == null || node.isMissingNode()) {
            return fallback;
        }
        int limit = node.path("limit").asInt(fallback.limit());
        if (limit < 1) {
            limit = fallback.limit();
        }
        if (limit > 12) {
            limit = 12;
        }
        return new SiteHomeDto.SiteHomeSectionDto(
                textOrDefault(node.path("title").asText(null), fallback.title()),
                textOrDefault(node.path("linkLabel").asText(null), fallback.linkLabel()),
                limit
        );
    }

    static Map<String, Object> defaultHomeMap() {
        SiteHomeDto home = defaultHomeDto();
        return Map.of(
                "heroEyebrow", home.heroEyebrow(),
                "heroQuote", home.heroQuote(),
                "heroMotto", home.heroMotto(),
                "primaryCta", Map.of("label", home.primaryCta().label(), "path", home.primaryCta().path()),
                "secondaryCta", Map.of("label", home.secondaryCta().label(), "path", home.secondaryCta().path()),
                "recentLogs", Map.of(
                        "title", home.recentLogs().title(),
                        "linkLabel", home.recentLogs().linkLabel(),
                        "limit", home.recentLogs().limit()
                ),
                "featuredWorks", Map.of(
                        "title", home.featuredWorks().title(),
                        "linkLabel", home.featuredWorks().linkLabel(),
                        "limit", home.featuredWorks().limit()
                ),
                "availableLabel", home.availableLabel()
        );
    }

    static SiteHomeDto defaultHomeDto() {
        return new SiteHomeDto(
                "你好，我是",
                "在持续下雨的互联网里，我记录还没被遗忘的东西。",
                "代码是我在这个世界留下的痕迹。",
                new SiteHomeDto.SiteHomeCtaDto("查看作品", "/work"),
                new SiteHomeDto.SiteHomeCtaDto("阅读日志", "/writing"),
                new SiteHomeDto.SiteHomeSectionDto("最近日志", "查看全部", 3),
                new SiteHomeDto.SiteHomeSectionDto("精选作品", "查看全部", 2),
                "可合作"
        );
    }
}
