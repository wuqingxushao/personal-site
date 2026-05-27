package com.personalsite.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.personalsite.domain.entity.ApiRequestLogEntity;
import com.personalsite.service.ApiRequestLogService;
import com.personalsite.util.ClientIpResolver;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ApiRequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ApiRequestLoggingFilter.class);
    private static final int MAX_BODY_CHARS = 32_768;
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern CHARSET_IN_CONTENT_TYPE =
            Pattern.compile("charset=\\s*\"?([A-Za-z0-9._-]+)\"?", Pattern.CASE_INSENSITIVE);

    private final ApiRequestLogService apiRequestLogService;

    public ApiRequestLoggingFilter(ApiRequestLogService apiRequestLogService) {
        this.apiRequestLogService = apiRequestLogService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (!uri.startsWith("/api/")) {
            return true;
        }
        return uri.startsWith("/api/v1/admin/api-logs");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long started = System.currentTimeMillis();
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
        try {
            filterChain.doFilter(wrappedRequest, wrappedResponse);
        } finally {
            try {
                persist(wrappedRequest, wrappedResponse, System.currentTimeMillis() - started);
            } catch (Exception ex) {
                log.warn("Failed to persist API request log: {}", ex.toString());
            }
            wrappedResponse.copyBodyToResponse();
        }
    }

    private void persist(
            ContentCachingRequestWrapper request,
            ContentCachingResponseWrapper response,
            long durationMs
    ) throws Exception {
        ApiRequestLogEntity entity = new ApiRequestLogEntity();
        entity.setMethod(request.getMethod());
        entity.setUri(request.getRequestURI());
        entity.setQueryString(blankToNull(request.getQueryString()));
        entity.setRequestHeaders(MAPPER.writeValueAsString(sanitizeHeaders(request)));
        entity.setRequestBody(readRequestBody(request));
        entity.setResponseStatus(response.getStatus());
        entity.setResponseBody(readResponseBody(response));
        entity.setClientIp(ClientIpResolver.resolve(request));
        entity.setUsername(resolveUsername());
        entity.setDurationMs(durationMs);
        apiRequestLogService.save(entity);
    }

    private static Map<String, String> sanitizeHeaders(HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        var names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            String value = request.getHeader(name);
            if ("authorization".equalsIgnoreCase(name) && value != null) {
                headers.put(name, maskAuthorization(value));
            } else {
                headers.put(name, value);
            }
        }
        return headers;
    }

    private static String maskAuthorization(String value) {
        if (value.length() <= 16) {
            return "***";
        }
        return value.substring(0, 8) + "…" + value.substring(value.length() - 4);
    }

    private static String readRequestBody(ContentCachingRequestWrapper request) {
        if (isMultipart(request)) {
            return "[multipart body omitted]";
        }
        return truncate(decodeText(
                request.getContentAsByteArray(),
                request.getContentType(),
                request.getCharacterEncoding()
        ));
    }

    private static String readResponseBody(ContentCachingResponseWrapper response) {
        String contentType = response.getContentType();
        if (contentType != null && isBinaryContentType(contentType)) {
            return "[binary response omitted]";
        }
        return truncate(decodeText(
                response.getContentAsByteArray(),
                contentType,
                response.getCharacterEncoding()
        ));
    }

    private static boolean isMultipart(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().startsWith("multipart/");
    }

    private static boolean isBinaryContentType(String contentType) {
        String lower = contentType.toLowerCase(Locale.ROOT);
        if (lower.contains("json") || lower.contains("text") || lower.contains("xml")
                || lower.contains("javascript") || lower.contains("form-urlencoded")) {
            return false;
        }
        return lower.startsWith("image/") || lower.startsWith("video/") || lower.startsWith("audio/")
                || lower.contains("octet-stream") || lower.contains("pdf");
    }

    private static String decodeText(byte[] bytes, String contentType, String encoding) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        // 本站 API 一律 UTF-8 JSON；忽略 Tomcat 默认 ISO-8859-1，避免中文乱码入库
        String utf8 = decodeWithCharset(bytes, StandardCharsets.UTF_8);
        if (utf8 != null) {
            return utf8;
        }
        Charset charset = resolveCharset(contentType, encoding);
        if (charset.equals(StandardCharsets.ISO_8859_1)) {
            return "[binary or non-UTF-8 body omitted]";
        }
        String fallback = decodeWithCharset(bytes, charset);
        return fallback != null ? fallback : "[binary or non-UTF-8 body omitted]";
    }

    private static String decodeWithCharset(byte[] bytes, Charset charset) {
        CharsetDecoder decoder = charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        try {
            return decoder.decode(ByteBuffer.wrap(bytes)).toString();
        } catch (Exception ex) {
            return null;
        }
    }

    private static Charset resolveCharset(String contentType, String encoding) {
        if (contentType != null) {
            Matcher matcher = CHARSET_IN_CONTENT_TYPE.matcher(contentType);
            if (matcher.find()) {
                try {
                    return Charset.forName(matcher.group(1));
                } catch (Exception ignored) {
                    // fall through
                }
            }
            String lower = contentType.toLowerCase(Locale.ROOT);
            if (lower.contains("json") || lower.contains("text") || lower.contains("xml")
                    || lower.contains("javascript") || lower.contains("form-urlencoded")) {
                return StandardCharsets.UTF_8;
            }
        }
        if (encoding != null && !encoding.isBlank()) {
            String enc = encoding.trim();
            if (!enc.equalsIgnoreCase("ISO-8859-1") && !enc.equalsIgnoreCase("ISO_8859_1")) {
                try {
                    return Charset.forName(enc);
                } catch (Exception ignored) {
                    return StandardCharsets.UTF_8;
                }
            }
        }
        return StandardCharsets.UTF_8;
    }

    private static String truncate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        if (value.length() <= MAX_BODY_CHARS) {
            return value;
        }
        return value.substring(0, MAX_BODY_CHARS) + "…[truncated]";
    }

    private static String resolveUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        String name = auth.getName();
        if (name == null || name.isBlank() || "anonymousUser".equals(name)) {
            return null;
        }
        return name;
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
