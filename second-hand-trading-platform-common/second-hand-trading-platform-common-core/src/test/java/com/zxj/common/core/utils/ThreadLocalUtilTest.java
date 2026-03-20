package com.zxj.common.core.utils;

import com.zxj.common.core.contains.Constants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThreadLocalUtilTest {

    @AfterEach
    void cleanup() {
        ThreadLocalUtil.remove();
    }

    @Test
    void remove_shouldClearAllKeys_andGetShouldReturnNull() {
        ThreadLocalUtil.setUserId(1L);
        ThreadLocalUtil.setUserKey("key-1");

        assertEquals(1L, ThreadLocalUtil.getUserId());
        assertEquals("key-1", ThreadLocalUtil.getUserKey());
        assertNotNull(ThreadLocalUtil.getLocalMap());

        ThreadLocalUtil.remove();

        assertNull(ThreadLocalUtil.getUserId());
        assertNull(ThreadLocalUtil.getUserKey());
        assertNull(ThreadLocalUtil.getLocalMap());
    }

    @Test
    void setNull_shouldRemoveKey() {
        ThreadLocalUtil.set(Constants.USER_ID, 1L);
        assertEquals(1L, ThreadLocalUtil.getUserId());

        ThreadLocalUtil.set(Constants.USER_ID, null);
        assertNull(ThreadLocalUtil.getUserId());
    }
}

