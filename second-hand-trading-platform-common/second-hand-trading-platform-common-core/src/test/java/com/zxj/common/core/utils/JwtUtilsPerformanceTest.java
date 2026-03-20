package com.zxj.common.core.utils;

import com.zxj.common.core.contains.JwtConstants;
import org.junit.jupiter.api.Test;

import com.sun.management.OperatingSystemMXBean;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtUtilsPerformanceTest {

    @Test
    void parseToken_shouldCount_andProvideBasicGcStats() {
        System.setProperty("zxj.jwt.parse.metrics.enabled", "true");
        try {
            JwtUtils.resetParseTokenCalls();

            Map<String, Object> claims = new HashMap<>();
            claims.put(JwtConstants.LOGIN_USER_ID, 1L);
            claims.put(JwtConstants.LOGIN_USER_KEY, "key-1");

            String secret = "perfSecret";
            String token = JwtUtils.createToken(claims, secret);

            long gcCountBefore = totalGcCount();
            long gcTimeBefore = totalGcTimeMs();
            long cpuTimeBeforeNs = processCpuTimeNs();
            long startNs = System.nanoTime();

            int n = 2000;
            for (int i = 0; i < n; i++) {
                JwtUtils.parseToken(token, secret);
            }

            long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
            long gcCountAfter = totalGcCount();
            long gcTimeAfter = totalGcTimeMs();
            long cpuTimeAfterNs = processCpuTimeNs();

            assertEquals(n, JwtUtils.getParseTokenCalls());

            System.out.println("JwtUtils.parseToken performance:");
            System.out.println("  n=" + n);
            System.out.println("  elapsedMs=" + elapsedMs);
            System.out.println("  gcCountDelta=" + (gcCountAfter - gcCountBefore));
            System.out.println("  gcTimeMsDelta=" + (gcTimeAfter - gcTimeBefore));
            System.out.println("  processCpuTimeMsDelta=" + ((cpuTimeAfterNs - cpuTimeBeforeNs) / 1_000_000));
        } finally {
            System.clearProperty("zxj.jwt.parse.metrics.enabled");
        }
    }

    private static long totalGcCount() {
        long total = 0;
        List<GarbageCollectorMXBean> beans = ManagementFactory.getGarbageCollectorMXBeans();
        for (GarbageCollectorMXBean bean : beans) {
            long c = bean.getCollectionCount();
            if (c > 0) {
                total += c;
            }
        }
        return total;
    }

    private static long totalGcTimeMs() {
        long total = 0;
        List<GarbageCollectorMXBean> beans = ManagementFactory.getGarbageCollectorMXBeans();
        for (GarbageCollectorMXBean bean : beans) {
            long t = bean.getCollectionTime();
            if (t > 0) {
                total += t;
            }
        }
        return total;
    }

    private static long processCpuTimeNs() {
        try {
            java.lang.management.OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof OperatingSystemMXBean) {
                return ((OperatingSystemMXBean) osBean).getProcessCpuTime();
            }
        } catch (Exception ignored) {
            // ignore
        }
        return 0;
    }
}

