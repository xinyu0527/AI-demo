package com.demo.user;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * user 服务接口集成测试（H2 内存库）。
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class UserApiIntegrationTest {

    private static final Random RANDOM = new Random();

    private RestTemplate restTemplate;

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpRestTemplate() {
        // 关闭输出流式写入，避免 JDK HttpURLConnection 在收到 401 时抛出 HttpRetryException
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setOutputStreaming(false);
        this.restTemplate = new RestTemplate(requestFactory);
        // 与 TestRestTemplate 一致：4xx/5xx 不抛异常，交由测试断言状态码
        this.restTemplate.setErrorHandler(new ResponseErrorHandler() {
            @Override
            public boolean hasError(ClientHttpResponse response) {
                return false;
            }

            @Override
            public void handleError(ClientHttpResponse response) {
            }
        });
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private ResponseEntity<String> post(String path, Object requestBody) {
        return restTemplate.exchange(url(path), HttpMethod.POST,
                new HttpEntity<>(requestBody, jsonHeaders()), String.class);
    }

    private ResponseEntity<String> get(String path, String token) {
        HttpHeaders headers = new HttpHeaders();
        if (token != null) {
            headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return restTemplate.exchange(url(path), HttpMethod.GET, new HttpEntity<>(headers), String.class);
    }

    private JsonNode body(ResponseEntity<String> response) throws Exception {
        return objectMapper.readTree(response.getBody());
    }

    private Map<String, Object> registerBody(String name, String phone) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("realName", "测试用户");
        body.put("password", "123456");
        body.put("phone", phone);
        body.put("email", name + "@example.com");
        body.put("orgId", 1001);
        body.put("avatar", "https://example.com/avatar.png");
        return body;
    }

    private String uniqueName() {
        return "u" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private String uniquePhone() {
        return "139" + String.format("%08d", RANDOM.nextInt(100000000));
    }

    private void register(String name, String phone) {
        ResponseEntity<String> response = post("/v1/users/register", registerBody(name, phone));
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
    }

    private String login(String name, String password) throws Exception {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        request.put("password", password);
        ResponseEntity<String> response = post("/v1/users/login", request);
        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        return body(response).path("data").path("token").asText();
    }

    @Test
    void register_should_return_unified_result_without_password() throws Exception {
        String name = uniqueName();
        String phone = uniquePhone();

        ResponseEntity<String> response = post("/v1/users/register", registerBody(name, phone));

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        JsonNode json = body(response);
        assertThat(json.path("code").asInt()).isEqualTo(200);
        assertThat(json.path("timestamp").asLong()).isPositive();
        JsonNode data = json.path("data");
        assertThat(data.path("name").asText()).isEqualTo(name);
        assertThat(data.path("userType").asInt()).isEqualTo(2);
        assertThat(data.path("email").asText()).isEqualTo(name + "@example.com");
        assertThat(data.path("orgId").asLong()).isEqualTo(1001L);
        assertThat(data.has("password")).isFalse();

        String storedPassword = jdbcTemplate.queryForObject(
                "select password from biz_user where name = ?", String.class, name);
        assertThat(storedPassword).startsWith("$2a$").isNotEqualTo("123456");
    }

    @Test
    void duplicate_name_should_return_business_code() throws Exception {
        String name = uniqueName();
        register(name, uniquePhone());

        ResponseEntity<String> response = post("/v1/users/register", registerBody(name, uniquePhone()));

        assertThat(response.getStatusCodeValue()).isEqualTo(409);
        assertThat(body(response).path("code").asInt()).isEqualTo(1001);
    }

    @Test
    void login_should_return_token_and_user() throws Exception {
        String name = uniqueName();
        register(name, uniquePhone());

        ResponseEntity<String> response = post("/v1/users/login", loginBody(name, "123456"));

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        JsonNode data = body(response).path("data");
        assertThat(data.path("token").asText()).isNotBlank();
        assertThat(data.path("tokenType").asText()).isEqualTo("Bearer");
        assertThat(data.path("expiresIn").asLong()).isPositive();
        assertThat(data.path("user").path("name").asText()).isEqualTo(name);
        assertThat(data.path("user").has("password")).isFalse();
    }

    @Test
    void wrong_password_should_return_401() throws Exception {
        String name = uniqueName();
        register(name, uniquePhone());

        ResponseEntity<String> response = post("/v1/users/login", loginBody(name, "wrong-password"));

        assertThat(response.getStatusCodeValue()).isEqualTo(401);
        assertThat(body(response).path("code").asInt()).isEqualTo(1003);
    }

    @Test
    void me_without_token_should_return_401() throws Exception {
        ResponseEntity<String> response = get("/v1/users/me", null);

        assertThat(response.getStatusCodeValue()).isEqualTo(401);
        assertThat(body(response).path("code").asInt()).isEqualTo(401);
    }

    @Test
    void me_with_token_should_return_current_user() throws Exception {
        String name = uniqueName();
        register(name, uniquePhone());
        String token = login(name, "123456");

        ResponseEntity<String> response = get("/v1/users/me", token);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        JsonNode data = body(response).path("data");
        assertThat(data.path("name").asText()).isEqualTo(name);
        assertThat(data.path("userType").asInt()).isEqualTo(2);
    }

    @Test
    void invalid_phone_should_return_400_with_field_message() throws Exception {
        Map<String, Object> request = registerBody(uniqueName(), "123");

        ResponseEntity<String> response = post("/v1/users/register", request);

        assertThat(response.getStatusCodeValue()).isEqualTo(400);
        JsonNode json = body(response);
        assertThat(json.path("code").asInt()).isEqualTo(400);
        assertThat(json.path("message").asText()).contains("phone");
    }

    @Test
    void page_should_return_records_and_limit_size() throws Exception {
        String name = uniqueName();
        register(name, uniquePhone());
        String token = login(name, "123456");

        ResponseEntity<String> response = get("/v1/users?current=1&size=500&keyword=" + name, token);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        JsonNode data = body(response).path("data");
        assertThat(data.path("size").asLong()).isEqualTo(100L);
        assertThat(data.path("records").size()).isEqualTo(1);
        assertThat(data.path("records").get(0).path("name").asText()).isEqualTo(name);
    }

    @Test
    void unknown_user_should_return_404() throws Exception {
        String name = uniqueName();
        register(name, uniquePhone());
        String token = login(name, "123456");

        ResponseEntity<String> response = get("/v1/users/99999999", token);

        assertThat(response.getStatusCodeValue()).isEqualTo(404);
        assertThat(body(response).path("code").asInt()).isEqualTo(1005);
    }

    @Test
    void advice_should_wrap_plain_response() throws Exception {
        ResponseEntity<String> response = get("/test/advice/map", null);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        JsonNode json = body(response);
        assertThat(json.path("code").asInt()).isEqualTo(200);
        assertThat(json.path("data").path("value").asText()).isEqualTo("ok");
    }

    @Test
    void string_response_should_not_be_wrapped() {
        ResponseEntity<String> response = get("/test/advice/string", null);

        assertThat(response.getStatusCodeValue()).isEqualTo(200);
        assertThat(response.getBody()).isEqualTo("plain");
    }

    @Test
    void raw_result_should_not_be_wrapped() throws Exception {
        ResponseEntity<String> response = get("/test/advice/raw", null);

        JsonNode json = body(response);
        assertThat(json.path("value").asText()).isEqualTo("raw");
        assertThat(json.has("code")).isFalse();
    }

    private Map<String, Object> loginBody(String name, String password) {
        Map<String, Object> request = new HashMap<>();
        request.put("name", name);
        request.put("password", password);
        return request;
    }
}
