package com.zxj.common.security.interceptor;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.utils.ThreadLocalUtil;
import com.zxj.common.security.service.TokenService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenInterceptorTest {

    @Mock
    TokenService tokenService;

    private TokenInterceptor tokenInterceptor;

    @BeforeEach
    void setup() {
        tokenInterceptor = new TokenInterceptor(tokenService);
        ReflectionTestUtils.setField(tokenInterceptor, "secret", "testSecret");
        ThreadLocalUtil.remove();
    }

    @AfterEach
    void cleanup() {
        ThreadLocalUtil.remove();
    }

    @Test
    void preHandle_shouldWriteThreadLocal_and_afterCompletion_shouldRemove() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/test/threadlocal");
        request.addHeader(HttpConstants.AUTHENTICATION, HttpConstants.PREFIX + "t1");
        MockHttpServletResponse response = new MockHttpServletResponse();

        Claims claims = mock(Claims.class);
        when(tokenService.getClaimsFromToken("t1", "testSecret")).thenReturn(claims);
        when(tokenService.getUserId(claims)).thenReturn(1L);
        when(tokenService.getUserKey(claims)).thenReturn("key-1");

        boolean continueChain = tokenInterceptor.preHandle(request, response, null);
        assertTrue(continueChain);

        assertEquals(1L, ThreadLocalUtil.getUserId());
        assertEquals("key-1", ThreadLocalUtil.getUserKey());

        verify(tokenService, times(1)).getClaimsFromToken("t1", "testSecret");
        verify(tokenService, times(1)).extendToken(claims);
        verify(tokenService, times(1)).getUserId(claims);
        verify(tokenService, times(1)).getUserKey(claims);

        tokenInterceptor.afterCompletion(request, response, null, null);

        assertNull(ThreadLocalUtil.getUserId());
        assertNull(ThreadLocalUtil.getUserKey());
    }

    @Test
    void preHandle_emptyToken_shouldNotWriteThreadLocal() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/test/threadlocal");
        MockHttpServletResponse response = new MockHttpServletResponse();

        boolean continueChain = tokenInterceptor.preHandle(request, response, null);
        assertTrue(continueChain);

        assertNull(ThreadLocalUtil.getUserId());
        assertNull(ThreadLocalUtil.getUserKey());

        verify(tokenService, never()).getClaimsFromToken(any(), any());
        verify(tokenService, never()).extendToken(any());
    }
}

