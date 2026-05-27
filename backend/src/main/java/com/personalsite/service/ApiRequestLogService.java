package com.personalsite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.personalsite.common.BusinessException;
import com.personalsite.common.PageMeta;
import com.personalsite.domain.dto.ApiRequestLogDto;
import com.personalsite.domain.entity.ApiRequestLogEntity;
import com.personalsite.mapper.ApiRequestLogMapper;
import com.personalsite.util.TextEncodingRepair;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApiRequestLogService {

    private final ApiRequestLogMapper apiRequestLogMapper;

    public ApiRequestLogService(ApiRequestLogMapper apiRequestLogMapper) {
        this.apiRequestLogMapper = apiRequestLogMapper;
    }

    public void save(ApiRequestLogEntity entity) {
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        apiRequestLogMapper.insert(entity);
    }

    public ApiRequestLogListResult list(Long page, Long size) {
        long safePage = page == null ? 1 : Math.max(page, 1);
        long safeSize = size == null ? 30 : Math.min(Math.max(size, 1), 100);
        Page<ApiRequestLogEntity> result = apiRequestLogMapper.selectPage(
                new Page<>(safePage, safeSize),
                new LambdaQueryWrapper<ApiRequestLogEntity>()
                        .orderByDesc(ApiRequestLogEntity::getCreatedAt)
        );
        List<ApiRequestLogDto> items = result.getRecords().stream().map(this::toSummaryDto).toList();
        return new ApiRequestLogListResult(items, new PageMeta(safePage, safeSize, result.getTotal()));
    }

    public ApiRequestLogDto get(Long id) {
        ApiRequestLogEntity entity = apiRequestLogMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("API_LOG_NOT_FOUND", "日志不存在", HttpStatus.NOT_FOUND);
        }
        return toFullDto(entity);
    }

    private ApiRequestLogDto toSummaryDto(ApiRequestLogEntity entity) {
        return new ApiRequestLogDto(
                entity.getId(),
                entity.getMethod(),
                entity.getUri(),
                entity.getQueryString(),
                null,
                truncate(repair(entity.getRequestBody()), 280),
                entity.getResponseStatus() != null ? entity.getResponseStatus() : 0,
                truncate(repair(entity.getResponseBody()), 280),
                entity.getClientIp(),
                entity.getUsername(),
                entity.getDurationMs() != null ? entity.getDurationMs() : 0L,
                entity.getCreatedAt()
        );
    }

    private ApiRequestLogDto toFullDto(ApiRequestLogEntity entity) {
        return new ApiRequestLogDto(
                entity.getId(),
                entity.getMethod(),
                entity.getUri(),
                entity.getQueryString(),
                repair(entity.getRequestHeaders()),
                repair(entity.getRequestBody()),
                entity.getResponseStatus() != null ? entity.getResponseStatus() : 0,
                repair(entity.getResponseBody()),
                entity.getClientIp(),
                entity.getUsername(),
                entity.getDurationMs() != null ? entity.getDurationMs() : 0L,
                entity.getCreatedAt()
        );
    }

    private static String repair(String value) {
        return TextEncodingRepair.repairUtf8Mojibake(value);
    }

    private static String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max) + "…";
    }

    public record ApiRequestLogListResult(List<ApiRequestLogDto> items, PageMeta meta) {
    }
}
