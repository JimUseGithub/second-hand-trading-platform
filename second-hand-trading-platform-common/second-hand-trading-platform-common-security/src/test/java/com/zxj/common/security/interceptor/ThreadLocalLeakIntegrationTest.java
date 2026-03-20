package com.zxj.common.security.interceptor;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.common.security.service.TokenService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest(
        classes = ThreadLocalLeakIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "zxj.jwt.token.secret=testSecret",
                // 让线程池复用可预测：同一工作线程处理串联请求
                "server.tomcat.threads.max=1",
                "server.tomcat.threads.min-spare=1",
                // 本模块集成测试只关注 MVC + 拦截器 + ThreadLocal，不依赖外部存储
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration"
        }
)
class ThreadLocalLeakIntegrationTest {

    @MockBean
    private TokenService tokenService;

    @Autowired
    private TestRestTemplate restTemplate;

    @AfterEach
    void cleanup() {
        ThreadLocalUtil.remove();
    }

    @Test
    void concurrentRequests_shouldNotLeakThreadLocal_toExcludedPath() throws Exception {
        ConcurrentHashMap<Claims, Long> userIdByClaims = new ConcurrentHashMap<>();
        ConcurrentHashMap<Claims, String> userKeyByClaims = new ConcurrentHashMap<>();

        when(tokenService.getClaimsFromToken(anyString(), eq("testSecret"))).thenAnswer(invocation -> {
            String token = invocation.getArgument(0);
            Claims claims = mock(Claims.class);
            long userId = Long.parseLong(token.substring(1)); // t1 -> 1
            userIdByClaims.put(claims, userId);
            userKeyByClaims.put(claims, "key-" + userId);
            return claims;
        });

        when(tokenService.getUserId(any(Claims.class))).thenAnswer(invocation ->
                userIdByClaims.get(invocation.getArgument(0))
        );
        when(tokenService.getUserKey(any(Claims.class))).thenAnswer(invocation ->
                userKeyByClaims.get(invocation.getArgument(0))
        );

        // extendToken 不需要在此处执行任何逻辑
        doNothing().when(tokenService).extendToken(any(Claims.class));

        int n = 20;
        ExecutorService executor = Executors.newFixedThreadPool(8);
        List<Future<ThreadLocalView>> futures = new ArrayList<>(n);

        try {
            for (int i = 1; i <= n; i++) {
                final int userId = i;
                futures.add(executor.submit(() -> {
                    HttpHeaders headers = new HttpHeaders();
                    headers.add(HttpConstants.AUTHENTICATION, HttpConstants.PREFIX + "t" + userId);
                    HttpEntity<Void> entity = new HttpEntity<>(headers);

                    ResponseEntity<ThreadLocalView> resp = restTemplate.exchange(
                            "/test/threadlocal",
                            HttpMethod.GET,
                            entity,
                            ThreadLocalView.class
                    );
                    ThreadLocalView body = resp.getBody();
                    assertNotNull(body);
                    assertEquals((long) userId, body.userId());
                    assertEquals("key-" + userId, body.userKey());
                    return body;
                }));
            }

            for (Future<ThreadLocalView> f : futures) {
                // 会在 Future 内部抛出 AssertionError，导致 get() 失败
                f.get();
            }
        } finally {
            executor.shutdownNow();
        }

        // /**/login 在拦截器注册中被排除：此处不走 TokenInterceptor
        // 若 afterCompletion 未 remove，则可能读到上一轮请求残留的 ThreadLocal
        ThreadLocalView excludedView = restTemplate.getForObject("/test/login", ThreadLocalView.class);
        assertNotNull(excludedView);
        assertNull(excludedView.userId());
        assertNull(excludedView.userKey());
    }

    record ThreadLocalView(Long userId, String userKey) {
    }

    @RestController
    static class ThreadLocalDebugController {

        @GetMapping("/test/threadlocal")
        public ThreadLocalView viewThreadLocal() {
            return new ThreadLocalView(ThreadLocalUtil.getUserId(), ThreadLocalUtil.getUserKey());
        }

        @GetMapping("/test/login")
        public ThreadLocalView viewThreadLocalOnExcludedPath() {
            return new ThreadLocalView(ThreadLocalUtil.getUserId(), ThreadLocalUtil.getUserKey());
        }
    }

    @SpringBootApplication
    static class TestApplication {
    }
}

