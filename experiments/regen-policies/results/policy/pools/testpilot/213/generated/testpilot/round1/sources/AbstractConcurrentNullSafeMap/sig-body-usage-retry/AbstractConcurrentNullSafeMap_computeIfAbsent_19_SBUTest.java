package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests the {@code computeIfAbsent} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_computeIfAbsent_19_SBUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a plain {@link ConcurrentHashMap} as its backing store.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        public TestMap() {
            // The AbstractConcurrentNullSafeMap constructor expects a raw ConcurrentMap,
            // so we cast the generic ConcurrentHashMap accordingly.
            super((ConcurrentMap) new ConcurrentHashMap<K, V>());
        }
    }

    @Test
    public void testComputeIfAbsent() {
        AbstractConcurrentNullSafeMap<String, Integer> map = new TestMap<>();

        // -----------------------------------------------------------------
        // 1. Key absent – mapping function should be invoked and result stored.
        // -----------------------------------------------------------------
        AtomicInteger callCount = new AtomicInteger(0);
        Integer result1 = map.computeIfAbsent("absent", k -> {
            callCount.incrementAndGet();
            return 42;
        });
        assertEquals(Integer.valueOf(42), result1);
        assertEquals(Integer.valueOf(42), map.get("absent"));
        assertEquals(1, callCount.get());

        // -----------------------------------------------------------------
        // 2. Key present with a non‑null value – mapping function must NOT be invoked.
        // -----------------------------------------------------------------
        callCount.set(0);
        Integer result2 = map.computeIfAbsent("absent", k -> {
            callCount.incrementAndGet();
            return 99;
        });
        assertEquals(Integer.valueOf(42), result2);
        assertEquals(0, callCount.get());

        // -----------------------------------------------------------------
        // 3. Key present but mapped to null (via null‑safe putIfAbsent) – mapping function should run.
        // -----------------------------------------------------------------
        map.putIfAbsent("nullKey", null);
        assertNull(map.get("nullKey"));
        callCount.set(0);
        Integer result3 = map.computeIfAbsent("nullKey", k -> {
            callCount.incrementAndGet();
            return 7;
        });
        assertEquals(Integer.valueOf(7), result3);
        assertEquals(Integer.valueOf(7), map.get("nullKey"));
        assertEquals(1, callCount.get());

        // -----------------------------------------------------------------
        // 4. Mapping function returns null – the entry must be removed (or stay absent).
        // -----------------------------------------------------------------
        map.put("toBeRemoved", 123);
        assertTrue(map.containsKey("toBeRemoved"));
        Integer result4 = map.computeIfAbsent("toBeRemoved", k -> null);
        assertNull(result4);
        assertFalse(map.containsKey("toBeRemoved"));
    }
}
