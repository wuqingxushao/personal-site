package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalsite.common.BusinessException;
import com.personalsite.config.AppProperties;
import com.personalsite.domain.dto.WeatherPreferencesDto;
import com.personalsite.domain.entity.MediaEntity;
import com.personalsite.domain.entity.WeatherCustomBackgroundEntity;
import com.personalsite.domain.entity.WeatherPresetBackgroundEntity;
import com.personalsite.domain.entity.WeatherPreferencesEntity;
import com.personalsite.service.MediaService;
import com.personalsite.domain.dto.MediaDto;
import com.personalsite.mapper.MediaMapper;
import com.personalsite.mapper.WeatherCustomBackgroundMapper;
import com.personalsite.mapper.WeatherPresetBackgroundMapper;
import com.personalsite.mapper.WeatherPreferencesMapper;
import com.personalsite.util.JsonUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class WeatherPreferencesService {

    private static final long PREFS_ID = 1L;
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final List<String> WEATHER_TYPES = List.of("rain", "snow", "clear", "fog");
    private static final Map<String, String> DEFAULT_BACKGROUND_IDS = Map.of(
            "rain", "uhd-full",
            "snow", "uhd-full",
            "clear", "uhd-full",
            "fog", "uhd-full"
    );
    private static final Set<String> VALID_PRESET_IDS = Set.of("uhd-full", "clean");

    private final WeatherPreferencesMapper preferencesMapper;
    private final WeatherCustomBackgroundMapper customBackgroundMapper;
    private final WeatherPresetBackgroundMapper presetBackgroundMapper;
    private final MediaMapper mediaMapper;
    private final MediaService mediaService;
    private final AppProperties appProperties;

    public WeatherPreferencesService(
            WeatherPreferencesMapper preferencesMapper,
            WeatherCustomBackgroundMapper customBackgroundMapper,
            WeatherPresetBackgroundMapper presetBackgroundMapper,
            MediaMapper mediaMapper,
            MediaService mediaService,
            AppProperties appProperties
    ) {
        this.preferencesMapper = preferencesMapper;
        this.customBackgroundMapper = customBackgroundMapper;
        this.presetBackgroundMapper = presetBackgroundMapper;
        this.mediaMapper = mediaMapper;
        this.mediaService = mediaService;
        this.appProperties = appProperties;
    }

    public WeatherPreferencesDto getPreferences() {
        return toDto(requirePreferences());
    }

    public AppProperties.Weather.DefaultLocation getFallbackLocation() {
        WeatherPreferencesEntity entity = requirePreferences();
        if (entity.getFallbackEnabled() != null && entity.getFallbackEnabled() == 1
                && entity.getFallbackLat() != null && entity.getFallbackLon() != null) {
            AppProperties.Weather.DefaultLocation loc = new AppProperties.Weather.DefaultLocation();
            loc.setEnabled(true);
            loc.setLat(entity.getFallbackLat());
            loc.setLon(entity.getFallbackLon());
            loc.setLabel(entity.getFallbackLabel() != null ? entity.getFallbackLabel() : "");
            return loc;
        }
        return appProperties.getWeather().getDefaultLocation();
    }

    @Transactional
    public WeatherPreferencesDto update(Map<String, Object> payload) {
        WeatherPreferencesEntity entity = requirePreferences();

        if (payload.containsKey("mode")) {
            entity.setMode(String.valueOf(payload.get("mode")));
        }
        if (payload.containsKey("customWeather")) {
            Object value = payload.get("customWeather");
            entity.setCustomWeather(value == null || "".equals(String.valueOf(value)) ? null : String.valueOf(value));
        }
        if (payload.containsKey("location")) {
            applyLocation(entity, payload.get("location"));
        }
        if (payload.containsKey("clearLocation") && Boolean.TRUE.equals(payload.get("clearLocation"))) {
            entity.setLocationLat(null);
            entity.setLocationLon(null);
            entity.setLocationLabel(null);
        }
        if (payload.containsKey("backgroundIds")) {
            entity.setBackgroundIdsJson(JsonUtils.writeJson(normalizeBackgroundIds(payload.get("backgroundIds"))));
        }
        if (payload.containsKey("fallback")) {
            applyFallback(entity, payload.get("fallback"));
        }
        if (payload.containsKey("customBackgrounds")) {
            syncCustomBackgrounds(payload.get("customBackgrounds"));
        }

        preferencesMapper.updateById(entity);
        return toDto(preferencesMapper.selectById(PREFS_ID));
    }

    @Transactional
    public WeatherPreferencesDto setCustomBackground(String weatherType, Long mediaId) {
        validateWeatherType(weatherType);
        if (mediaId == null) {
            customBackgroundMapper.deleteById(weatherType);
        } else {
            MediaEntity media = mediaMapper.selectById(mediaId);
            if (media == null) {
                throw new BusinessException("MEDIA_NOT_FOUND", "媒体文件不存在", HttpStatus.NOT_FOUND);
            }
            WeatherCustomBackgroundEntity row = new WeatherCustomBackgroundEntity();
            row.setWeatherType(weatherType);
            row.setMediaId(mediaId);
            if (customBackgroundMapper.selectById(weatherType) == null) {
                customBackgroundMapper.insert(row);
            } else {
                customBackgroundMapper.updateById(row);
            }
        }
        return toDto(requirePreferences());
    }

    @Transactional
    public WeatherPreferencesDto uploadCustomBackground(String weatherType, MultipartFile file) {
        validateWeatherType(weatherType);
        MediaDto media = mediaService.upload(file, "weather-" + weatherType);
        setCustomBackground(weatherType, media.id());
        return toDto(requirePreferences());
    }

    @Transactional
    public WeatherPreferencesDto clearCustomBackground(String weatherType) {
        validateWeatherType(weatherType);
        customBackgroundMapper.deleteById(weatherType);
        return toDto(requirePreferences());
    }

    @Transactional
    public WeatherPreferencesDto setPresetBackground(String weatherType, String presetId, Long mediaId) {
        validateWeatherType(weatherType);
        validatePresetId(presetId);
        if (mediaId == null) {
            return clearPresetBackground(weatherType, presetId);
        }
        MediaEntity media = mediaMapper.selectById(mediaId);
        if (media == null) {
            throw new BusinessException("MEDIA_NOT_FOUND", "媒体文件不存在", HttpStatus.NOT_FOUND);
        }
        String rowId = presetRowId(weatherType, presetId);
        WeatherPresetBackgroundEntity row = new WeatherPresetBackgroundEntity();
        row.setId(rowId);
        row.setWeatherType(weatherType);
        row.setPresetId(presetId);
        row.setMediaId(mediaId);
        if (presetBackgroundMapper.selectById(rowId) == null) {
            presetBackgroundMapper.insert(row);
        } else {
            presetBackgroundMapper.updateById(row);
        }
        return toDto(requirePreferences());
    }

    @Transactional
    public WeatherPreferencesDto clearPresetBackground(String weatherType, String presetId) {
        validateWeatherType(weatherType);
        validatePresetId(presetId);
        presetBackgroundMapper.deleteById(presetRowId(weatherType, presetId));
        return toDto(requirePreferences());
    }

    /**
     * 媒体库删除前：解除所有使用该媒体的天气自定义背景，并回退对应预设 ID。
     */
    @Transactional
    public void detachMediaReferences(Long mediaId) {
        if (mediaId == null) {
            return;
        }
        List<WeatherCustomBackgroundEntity> rows = customBackgroundMapper.selectList(
                new LambdaQueryWrapper<WeatherCustomBackgroundEntity>()
                        .eq(WeatherCustomBackgroundEntity::getMediaId, mediaId)
        );
        List<WeatherPresetBackgroundEntity> presetRows = presetBackgroundMapper.selectList(
                new LambdaQueryWrapper<WeatherPresetBackgroundEntity>()
                        .eq(WeatherPresetBackgroundEntity::getMediaId, mediaId)
        );
        for (WeatherPresetBackgroundEntity row : presetRows) {
            presetBackgroundMapper.deleteById(row.getId());
        }

        if (rows.isEmpty() && presetRows.isEmpty()) {
            return;
        }

        WeatherPreferencesEntity entity = requirePreferences();
        Map<String, String> backgroundIds = parseBackgroundIds(entity.getBackgroundIdsJson());
        boolean prefsChanged = false;

        for (WeatherCustomBackgroundEntity row : rows) {
            customBackgroundMapper.deleteById(row.getWeatherType());
            if (isCustomBackgroundId(backgroundIds.get(row.getWeatherType()))) {
                backgroundIds.put(
                        row.getWeatherType(),
                        DEFAULT_BACKGROUND_IDS.getOrDefault(row.getWeatherType(), "uhd-full")
                );
                prefsChanged = true;
            }
        }

        if (prefsChanged) {
            entity.setBackgroundIdsJson(JsonUtils.writeJson(backgroundIds));
            preferencesMapper.updateById(entity);
        }
    }

    private void syncCustomBackgrounds(Object raw) {
        if (!(raw instanceof Map<?, ?> map)) {
            return;
        }
        for (String weatherType : WEATHER_TYPES) {
            if (!map.containsKey(weatherType)) {
                continue;
            }
            Object value = map.get(weatherType);
            if (value == null || "".equals(String.valueOf(value))) {
                customBackgroundMapper.deleteById(weatherType);
                continue;
            }
            Long mediaId = Long.parseLong(String.valueOf(value));
            setCustomBackground(weatherType, mediaId);
        }
    }

    private void applyLocation(WeatherPreferencesEntity entity, Object raw) {
        if (!(raw instanceof Map<?, ?> map)) {
            return;
        }
        Object lat = map.get("lat");
        Object lon = map.get("lon");
        if (lat != null && lon != null) {
            entity.setLocationLat(Double.parseDouble(String.valueOf(lat)));
            entity.setLocationLon(Double.parseDouble(String.valueOf(lon)));
        }
        if (map.containsKey("label")) {
            entity.setLocationLabel(String.valueOf(map.get("label")));
        }
    }

    private void applyFallback(WeatherPreferencesEntity entity, Object raw) {
        if (!(raw instanceof Map<?, ?> map)) {
            return;
        }
        if (map.containsKey("enabled")) {
            entity.setFallbackEnabled(Boolean.TRUE.equals(map.get("enabled")) ? 1 : 0);
        }
        if (map.containsKey("lat")) {
            entity.setFallbackLat(asDoubleOrNull(map.get("lat")));
        }
        if (map.containsKey("lon")) {
            entity.setFallbackLon(asDoubleOrNull(map.get("lon")));
        }
        if (map.containsKey("label")) {
            entity.setFallbackLabel(String.valueOf(map.get("label")));
        }
    }

    private WeatherPreferencesEntity requirePreferences() {
        WeatherPreferencesEntity entity = preferencesMapper.selectById(PREFS_ID);
        if (entity != null) {
            return entity;
        }
        return seedDefaults();
    }

    private WeatherPreferencesEntity seedDefaults() {
        AppProperties.Weather.DefaultLocation fallback = appProperties.getWeather().getDefaultLocation();
        WeatherPreferencesEntity entity = new WeatherPreferencesEntity();
        entity.setId(PREFS_ID);
        entity.setMode("live");
        entity.setBackgroundIdsJson(JsonUtils.writeJson(DEFAULT_BACKGROUND_IDS));
        entity.setFallbackEnabled(fallback.isEnabled() ? 1 : 0);
        entity.setFallbackLat(fallback.getLat());
        entity.setFallbackLon(fallback.getLon());
        entity.setFallbackLabel(fallback.getLabel());
        preferencesMapper.insert(entity);
        return entity;
    }

    private WeatherPreferencesDto toDto(WeatherPreferencesEntity entity) {
        Map<String, String> backgroundIds = parseBackgroundIds(entity.getBackgroundIdsJson());
        Map<String, WeatherPreferencesDto.CustomBackgroundDto> customBackgrounds = loadCustomBackgrounds();
        Map<String, Map<String, WeatherPreferencesDto.CustomBackgroundDto>> presetBackgrounds =
                loadPresetBackgrounds();
        return new WeatherPreferencesDto(
                entity.getMode(),
                entity.getCustomWeather(),
                entity.getLocationLat(),
                entity.getLocationLon(),
                entity.getLocationLabel(),
                backgroundIds,
                customBackgrounds,
                presetBackgrounds,
                entity.getFallbackEnabled() != null && entity.getFallbackEnabled() == 1,
                entity.getFallbackLat(),
                entity.getFallbackLon(),
                entity.getFallbackLabel()
        );
    }

    private Map<String, WeatherPreferencesDto.CustomBackgroundDto> loadCustomBackgrounds() {
        Map<String, WeatherPreferencesDto.CustomBackgroundDto> out = new LinkedHashMap<>();
        for (WeatherCustomBackgroundEntity row : customBackgroundMapper.selectList(null)) {
            MediaEntity media = mediaMapper.selectById(row.getMediaId());
            if (media != null) {
                out.put(row.getWeatherType(), new WeatherPreferencesDto.CustomBackgroundDto(media.getId(), media.getUrl()));
            }
        }
        return out;
    }

    private Map<String, Map<String, WeatherPreferencesDto.CustomBackgroundDto>> loadPresetBackgrounds() {
        Map<String, Map<String, WeatherPreferencesDto.CustomBackgroundDto>> out = new LinkedHashMap<>();
        for (String weatherType : WEATHER_TYPES) {
            out.put(weatherType, new LinkedHashMap<>());
        }
        for (WeatherPresetBackgroundEntity row : presetBackgroundMapper.selectList(null)) {
            MediaEntity media = mediaMapper.selectById(row.getMediaId());
            if (media != null) {
                out.computeIfAbsent(row.getWeatherType(), key -> new LinkedHashMap<>())
                        .put(
                                row.getPresetId(),
                                new WeatherPreferencesDto.CustomBackgroundDto(media.getId(), media.getUrl())
                        );
            }
        }
        return out;
    }

    private Map<String, String> parseBackgroundIds(String json) {
        if (json == null || json.isBlank()) {
            return new HashMap<>(DEFAULT_BACKGROUND_IDS);
        }
        try {
            Map<String, String> parsed = MAPPER.readValue(json, new TypeReference<>() {
            });
            Map<String, String> out = new HashMap<>(DEFAULT_BACKGROUND_IDS);
            out.putAll(parsed);
            return out;
        } catch (Exception ex) {
            return new HashMap<>(DEFAULT_BACKGROUND_IDS);
        }
    }

    private static Double asDoubleOrNull(Object value) {
        if (value == null || "".equals(String.valueOf(value))) {
            return null;
        }
        return Double.parseDouble(String.valueOf(value));
    }

    private static void validateWeatherType(String weatherType) {
        if (!WEATHER_TYPES.contains(weatherType)) {
            throw new BusinessException("INVALID_WEATHER", "无效的天气类型", HttpStatus.BAD_REQUEST);
        }
    }

    private static void validatePresetId(String presetId) {
        if (!VALID_PRESET_IDS.contains(presetId)) {
            throw new BusinessException("INVALID_PRESET", "无效的背景预设", HttpStatus.BAD_REQUEST);
        }
    }

    private static String presetRowId(String weatherType, String presetId) {
        return weatherType + ":" + presetId;
    }

    private static Object normalizeBackgroundIds(Object raw) {
        if (!(raw instanceof Map<?, ?> map)) {
            return raw;
        }
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String weather = String.valueOf(entry.getKey());
            String id = String.valueOf(entry.getValue());
            if ("uploaded".equals(id)) {
                id = "custom";
            }
            out.put(weather, id);
        }
        return out;
    }

    private static boolean isCustomBackgroundId(String id) {
        return "custom".equals(id) || "uploaded".equals(id);
    }
}
