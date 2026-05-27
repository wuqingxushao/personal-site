package com.personalsite;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full HTTP smoke test for every documented API endpoint (H2 in-memory DB).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ApiIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate rest;

    @Autowired
    ObjectMapper objectMapper;

    static String baseUrl;
    static String token;
    static Long contactMessageId;
    static Long createdProjectId;
    static Long createdPostId;
    static Long uploadedMediaId;

    @BeforeEach
    void enablePatchMethod() {
        rest.getRestTemplate().setRequestFactory(new HttpComponentsClientHttpRequestFactory());
    }

    String url(String path) {
        return baseUrl + path;
    }

    JsonNode getJson(String path) {
        ResponseEntity<String> res = rest.getForEntity(url(path), String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).as("GET %s status", path).isTrue();
        return parseEnvelope(res.getBody(), path);
    }

    JsonNode postJson(String path, Object body, HttpHeaders headers) {
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> res = rest.exchange(url(path), HttpMethod.POST, entity, String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).as("POST %s status", path).isTrue();
        return parseEnvelope(res.getBody(), path);
    }

    JsonNode putJson(String path, Object body, HttpHeaders headers) {
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> res = rest.exchange(url(path), HttpMethod.PUT, entity, String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).as("PUT %s status", path).isTrue();
        return parseEnvelope(res.getBody(), path);
    }

    JsonNode patchJson(String path, Object body, HttpHeaders headers) {
        HttpEntity<Object> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> res = rest.exchange(url(path), HttpMethod.PATCH, entity, String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).as("PATCH %s status", path).isTrue();
        return parseEnvelope(res.getBody(), path);
    }

    void delete(String path, HttpHeaders headers) {
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> res = rest.exchange(url(path), HttpMethod.DELETE, entity, String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).as("DELETE %s status", path).isTrue();
        parseEnvelope(res.getBody(), path);
    }

    HttpHeaders bearer() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        return headers;
    }

    JsonNode parseEnvelope(String body, String path) {
        try {
            JsonNode root = objectMapper.readTree(body);
            assertThat(root.path("success").asBoolean())
                    .as("%s success flag", path)
                    .isTrue();
            return root;
        } catch (Exception ex) {
            throw new AssertionError("Invalid JSON from " + path + ": " + body, ex);
        }
    }

    @Test
    @Order(1)
    void actuatorHealth() {
        baseUrl = "http://localhost:" + port;
        ResponseEntity<Map> res = rest.getForEntity(url("/actuator/health"), Map.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(res.getBody()).containsEntry("status", "UP");
    }

    @Test
    @Order(10)
    void publicSite() {
        JsonNode data = getJson("/api/v1/public/site").path("data");
        assertThat(data.path("name").asText()).isNotBlank();
        assertThat(data.path("social").isArray()).isTrue();
    }

    @Test
    @Order(11)
    void publicAbout() {
        JsonNode data = getJson("/api/v1/public/about").path("data");
        assertThat(data.path("bio").asText()).isNotBlank();
        assertThat(data.path("timeline").size()).isGreaterThan(0);
        assertThat(data.path("skills").size()).isGreaterThan(0);
    }

    @Test
    @Order(12)
    void publicProjectsWork() {
        JsonNode data = getJson("/api/v1/public/projects?type=work").path("data");
        assertThat(data.size()).isEqualTo(3);
    }

    @Test
    @Order(13)
    void publicProjectsWorkPaged() {
        JsonNode root = getJson("/api/v1/public/projects?type=work&page=1&size=2");
        assertThat(root.path("data").size()).isEqualTo(2);
        assertThat(root.path("meta").path("total").asLong()).isEqualTo(3);
    }

    @Test
    @Order(14)
    void publicProjectDetail() {
        JsonNode data = getJson("/api/v1/public/projects/quantum-notes?type=work").path("data");
        assertThat(data.path("slug").asText()).isEqualTo("quantum-notes");
        assertThat(data.path("body").isObject()).isTrue();
    }

    @Test
    @Order(15)
    void publicLab() {
        JsonNode data = getJson("/api/v1/public/lab").path("data");
        assertThat(data.size()).isEqualTo(2);
    }

    @Test
    @Order(16)
    void publicLabPaged() {
        JsonNode root = getJson("/api/v1/public/lab?page=1&size=1");
        assertThat(root.path("data").size()).isEqualTo(1);
        assertThat(root.path("meta").path("total").asLong()).isEqualTo(2);
    }

    @Test
    @Order(17)
    void publicPosts() {
        JsonNode data = getJson("/api/v1/public/posts").path("data");
        assertThat(data.size()).isEqualTo(3);
    }

    @Test
    @Order(18)
    void publicPostsPaged() {
        JsonNode root = getJson("/api/v1/public/posts?page=1&size=2");
        assertThat(root.path("data").size()).isEqualTo(2);
        assertThat(root.path("meta").path("total").asLong()).isEqualTo(3);
    }

    @Test
    @Order(19)
    void publicPostDetail() {
        JsonNode data = getJson("/api/v1/public/posts/weather-ui-not-forecast").path("data");
        assertThat(data.path("slug").asText()).isEqualTo("weather-ui-not-forecast");
        assertThat(data.path("contentMd").asText()).isNotBlank();
    }

    @Test
    @Order(20)
    void publicProjectView() {
        JsonNode data = postJson(
                "/api/v1/public/projects/quantum-notes/view?type=work",
                null,
                new HttpHeaders()
        ).path("data");
        assertThat(data.path("viewCount").asInt()).isGreaterThan(1240);
    }

    @Test
    @Order(21)
    void publicPostView() {
        JsonNode data = postJson(
                "/api/v1/public/posts/weather-ui-not-forecast/view",
                null,
                new HttpHeaders()
        ).path("data");
        assertThat(data.path("viewCount").asInt()).isGreaterThan(432);
    }

    @Test
    @Order(22)
    void publicContact() {
        Map<String, String> body = Map.of(
                "name", "测试用户",
                "email", "test@example.com",
                "subject", "API 集成测试",
                "body", "这是一条自动化测试留言。"
        );
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JsonNode data = postJson("/api/v1/public/contact", body, headers).path("data");
        contactMessageId = data.path("id").asLong();
        assertThat(data.path("status").asText()).isEqualTo("new");
    }

    @Test
    @Order(30)
    void authLogin() {
        Map<String, String> body = Map.of("username", "admin", "password", "admin123");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JsonNode data = postJson("/api/v1/auth/login", body, headers).path("data");
        token = data.path("token").asText();
        assertThat(token).isNotBlank();
        assertThat(data.path("username").asText()).isEqualTo("admin");
        assertThat(data.path("role").asText()).isEqualTo("ADMIN");
    }

    @Test
    @Order(31)
    void authMe() {
        JsonNode me = getJsonWithAuth("/api/v1/auth/me");
        assertThat(me.path("username").asText()).isEqualTo("admin");
        assertThat(me.path("role").asText()).isEqualTo("ADMIN");
    }

    @Test
    @Order(32)
    void authRegister() {
        Map<String, String> body = Map.of("username", "editor1", "password", "Editor123");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JsonNode data = postJson("/api/v1/auth/register", body, headers).path("data");
        assertThat(data.path("username").asText()).isEqualTo("editor1");
        assertThat(data.path("token").asText()).isNotBlank();
    }

    @Test
    @Order(33)
    void authChangePassword() {
        postJson(
                "/api/v1/auth/change-password",
                Map.of("currentPassword", "admin123", "newPassword", "Admin1234"),
                bearer()
        );
        Map<String, String> loginBody = Map.of("username", "admin", "password", "Admin1234");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JsonNode login = postJson("/api/v1/auth/login", loginBody, headers).path("data");
        token = login.path("token").asText();
        postJson(
                "/api/v1/auth/change-password",
                Map.of("currentPassword", "Admin1234", "newPassword", "admin123"),
                bearer()
        );
        JsonNode restored = postJson("/api/v1/auth/login", Map.of("username", "admin", "password", "admin123"), headers)
                .path("data");
        token = restored.path("token").asText();
    }

    @Test
    @Order(34)
    void adminRequiresAuth() {
        ResponseEntity<String> res = rest.getForEntity(url("/api/v1/admin/projects"), String.class);
        assertThat(res.getStatusCode().is4xxClientError()).isTrue();
    }

    @Test
    @Order(40)
    void adminListProjects() {
        JsonNode data = getJsonWithAuth("/api/v1/admin/projects");
        assertThat(data.size()).isGreaterThanOrEqualTo(5);
    }

    private JsonNode getJsonWithAuth(String path) {
        HttpHeaders headers = bearer();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<String> res = rest.exchange(url(path), HttpMethod.GET, entity, String.class);
        assertThat(res.getStatusCode().is2xxSuccessful()).isTrue();
        return parseEnvelope(res.getBody(), path).path("data");
    }

    @Test
    @Order(41)
    void adminProjectCrud() {
        Map<String, Object> create = Map.of(
                "slug", "api-test-project",
                "type", "work",
                "title", "API 测试项目",
                "summary", "集成测试创建",
                "year", 2026,
                "role", "测试",
                "published", true,
                "body", Map.of("problem", "p", "process", "pr", "outcome", "o"),
                "links", Map.of("demo", "#")
        );
        JsonNode created = postJson("/api/v1/admin/projects", create, bearer()).path("data");
        createdProjectId = created.path("id").asLong();
        assertThat(created.path("slug").asText()).isEqualTo("api-test-project");

        JsonNode fetched = getJsonWithAuth("/api/v1/admin/projects/" + createdProjectId);
        assertThat(fetched.path("title").asText()).isEqualTo("API 测试项目");

        Map<String, Object> update = Map.of("title", "API 测试项目（已更新）");
        JsonNode updated = putJson("/api/v1/admin/projects/" + createdProjectId, update, bearer()).path("data");
        assertThat(updated.path("title").asText()).isEqualTo("API 测试项目（已更新）");

        delete("/api/v1/admin/projects/" + createdProjectId, bearer());
    }

    @Test
    @Order(42)
    void adminListPosts() {
        JsonNode data = getJsonWithAuth("/api/v1/admin/posts");
        assertThat(data.size()).isEqualTo(3);
    }

    @Test
    @Order(43)
    void adminPostCrud() {
        Map<String, Object> create = Map.of(
                "slug", "api-test-post",
                "title", "API 测试文章",
                "excerpt", "摘要",
                "contentMd", "## 测试",
                "readingMinutes", 3,
                "published", true
        );
        JsonNode created = postJson("/api/v1/admin/posts", create, bearer()).path("data");
        createdPostId = created.path("id").asLong();

        putJson("/api/v1/admin/posts/" + createdPostId, Map.of("title", "API 测试文章（已更新）"), bearer());
        delete("/api/v1/admin/posts/" + createdPostId, bearer());
    }

    @Test
    @Order(44)
    void adminAbout() {
        JsonNode current = getJsonWithAuth("/api/v1/admin/about");
        assertThat(current.path("bio").asText()).isNotBlank();

        JsonNode updated = putJson(
                "/api/v1/admin/about",
                Map.of("bio", "集成测试更新简介", "resumeUrl", "#resume"),
                bearer()
        ).path("data");
        assertThat(updated.path("bio").asText()).isEqualTo("集成测试更新简介");
    }

    @Test
    @Order(45)
    void adminContactMessages() {
        JsonNode list = getJsonWithAuth("/api/v1/admin/contact-messages");
        assertThat(list.size()).isGreaterThanOrEqualTo(1);

        JsonNode updated = patchJson(
                "/api/v1/admin/contact-messages/" + contactMessageId + "/status",
                Map.of("status", "read"),
                bearer()
        ).path("data");
        assertThat(updated.path("status").asText()).isEqualTo("read");
    }

    @Test
    @Order(46)
    void adminMediaUpload() {
        byte[] png = new byte[]{
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0, 0, 0, 0x0D, 0x49, 0x48, 0x44, 0x52,
                0, 0, 0, 1, 0, 0, 0, 1, 8, 6, 0, 0, 0,
                (byte) 0x1F, (byte) 0x15, (byte) 0xC4, (byte) 0x89, 0, 0, 0, 0x0A,
                0x49, 0x44, 0x41, 0x54, 0x78, (byte) 0x9C, 0x63, 0, 1, 0, 0, 5, 0, 1,
                0x0D, 0x0A, 0x2D, (byte) 0xB4, 0, 0, 0, 0, 0x49, 0x45, 0x4E, 0x44,
                (byte) 0xAE, 0x42, 0x60, (byte) 0x82
        };
        ByteArrayResource resource = new ByteArrayResource(png) {
            @Override
            public String getFilename() {
                return "pixel.png";
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", resource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.setBearerAuth(token);

        HttpEntity<MultiValueMap<String, Object>> entity = new HttpEntity<>(body, headers);
        ResponseEntity<String> res = rest.exchange(
                url("/api/v1/admin/media/upload"),
                HttpMethod.POST,
                entity,
                String.class
        );
        assertThat(res.getStatusCode().is2xxSuccessful()).isTrue();
        JsonNode data = parseEnvelope(res.getBody(), "/api/v1/admin/media/upload").path("data");
        uploadedMediaId = data.path("id").asLong();
        assertThat(data.path("url").asText()).startsWith("/uploads/");
        assertThat(data.path("inUse").asBoolean()).isFalse();

        String publicUrl = data.path("url").asText();
        ResponseEntity<byte[]> served = rest.exchange(
                url(publicUrl),
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders()),
                byte[].class
        );
        assertThat(served.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(served.getBody()).isNotNull();
        assertThat(served.getBody().length).isGreaterThan(0);
        assertThat(served.getHeaders().getContentType()).isNotNull();
        assertThat(served.getHeaders().getContentType().toString()).startsWith("image/");
    }

    @Test
    @Order(47)
    void adminMediaList() {
        JsonNode list = getJsonWithAuth("/api/v1/admin/media");
        assertThat(list.size()).isGreaterThanOrEqualTo(1);

        HttpEntity<Void> entity = new HttpEntity<>(bearer());
        ResponseEntity<String> paged = rest.exchange(
                url("/api/v1/admin/media?page=1&size=10"),
                HttpMethod.GET,
                entity,
                String.class
        );
        JsonNode pageRoot = parseEnvelope(paged.getBody(), "/api/v1/admin/media?page=1&size=10");
        assertThat(pageRoot.path("data").size()).isGreaterThanOrEqualTo(1);
        assertThat(pageRoot.path("meta").path("total").asLong()).isGreaterThanOrEqualTo(1);
    }

    @Test
    @Order(48)
    void adminMediaGetAndPatch() {
        JsonNode item = getJsonWithAuth("/api/v1/admin/media/" + uploadedMediaId);
        assertThat(item.path("mimeType").asText()).startsWith("image/");

        JsonNode updated = patchJson(
                "/api/v1/admin/media/" + uploadedMediaId,
                Map.of("altText", "测试封面"),
                bearer()
        ).path("data");
        assertThat(updated.path("altText").asText()).isEqualTo("测试封面");
    }

    @Test
    @Order(49)
    void adminMediaDelete() {
        delete("/api/v1/admin/media/" + uploadedMediaId, bearer());
        ResponseEntity<String> res = rest.exchange(
                url("/api/v1/admin/media/" + uploadedMediaId),
                HttpMethod.GET,
                new HttpEntity<>(bearer()),
                String.class
        );
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Order(50)
    void publicNotFound() {
        ResponseEntity<String> res = rest.getForEntity(
                url("/api/v1/public/projects/no-such-slug?type=work"),
                String.class
        );
        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        JsonNode root = parseFailure(res.getBody());
        assertThat(root.path("success").asBoolean()).isFalse();
    }

    private JsonNode parseFailure(String body) {
        try {
            return objectMapper.readTree(body);
        } catch (Exception ex) {
            throw new AssertionError(ex);
        }
    }
}
