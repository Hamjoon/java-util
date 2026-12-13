package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.Executors;

@ExtendWith(MockitoExtension.class)
class LRUCache_toString_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            // ensure any background threads are stopped
            cache.shutdown();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared thread pool used by the threaded strategy.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provide both strategy types for the parameterized tests.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper that injects a custom {@link Map} into the private {@code strategy} field.
     */
    private static void injectStrategy(LRUCache<?, ?> cache, Map<?, ?> strategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, strategy);
    }

    /**
     * Helper that injects {@code null} into the private {@code strategy} field.
     */
    private static void injectNullStrategy(LRUCache<?, ?> cache) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, null);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringContainsAllEntries(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(5, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        String s = cache.toString();
        assertTrue(s.contains("1=A"), "toString should contain entry 1=A");
        assertTrue(s.contains("2=B"), "toString should contain entry 2=B");
        assertTrue(s.contains("3=C"), "toString should contain entry 3=C");
        // The string representation should start with a curly brace and end with one,
        // matching the typical Map.toString() format.
        assertTrue(s.startsWith("{") && s.endsWith("}"), "toString should be wrapped in braces like a normal Map");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringWithNullKeyAndValue(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(5, strategy);
        cache.put(null, null);
        cache.put(1, null);
        cache.put(null, "value");
        String s = cache.toString();
        assertTrue(s.contains("null=null"), "toString should contain null key and null value");
        assertTrue(s.contains("1=null"), "toString should contain key 1 with null value");
        assertTrue(s.contains("null=value"), "toString should contain null key with value");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testToStringReflectsEviction(LRUCache.StrategyType strategy) {
        // Capacity 2 to force eviction quickly.
        cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // Access 1 to make it most-recently used.
        cache.get(1);
        // Adding a third entry should evict key 2.
        cache.put(3, "C");
        // Give the threaded strategy a moment to clean up if needed.
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        String s = cache.toString();
        assertTrue(s.contains("1=A"), "Entry 1 should still be present");
        assertTrue(s.contains("3=C"), "Entry 3 should be present");
        assertFalse(s.contains("2=B"), "Entry 2 should have been evicted");
    }

    /**
     * ---------- Standard Map strategy ----------
     */
    @Test
    void testStandardMapEmpty() throws Exception {
        // Build a cache backed by a plain HashMap (empty)
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        // replace strategy with empty map
        injectStrategy(cache, new HashMap<>());
        assertEquals("{}", cache.toString(), "Empty underlying map should produce \"{}\"");
    }

    @Test
    void testStandardMapSingleEntry() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectStrategy(cache, map);
        assertEquals("{key1=value1}", cache.toString(), "Single entry map should be represented exactly");
    }

    @Test
    void testStandardMapMultipleEntries() throws Exception {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        // The cache is generic, we need a raw cast to satisfy the compiler.
        @SuppressWarnings("unchecked")
        LRUCache<String, Integer> rawCache = (LRUCache) cache;
        injectStrategy(rawCache, map);
        String result = rawCache.toString();
        // HashMap order is undefined – accept either ordering.
        boolean ok = result.equals("{a=1, b=2}") || result.equals("{b=2, a=1}");
        assertTrue(ok, "Map string should contain both entries in any order");
    }

    /**
     * ---------- Custom strategy toString behavior ----------
     */
    @Test
    void testCustomStrategyConstantString() throws Exception {
        Map<String, String> custom = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public String toString() {
                return "CustomStrategyString";
            }
        };
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectStrategy(cache, custom);
        assertEquals("CustomStrategyString", cache.toString(), "Cache should delegate to the custom map's toString()");
    }

    @Test
    void testCustomStrategyThrowsRuntimeException() throws Exception {
        Map<String, String> exploding = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public String toString() {
                throw new RuntimeException("strategy toString failure");
            }
        };
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectStrategy(cache, exploding);
        RuntimeException ex = assertThrows(RuntimeException.class, cache::toString, "Exception from underlying map should propagate");
        assertEquals("strategy toString failure", ex.getMessage());
    }

    /**
     * ---------- Null strategy handling ----------
     */
    @Test
    void testNullStrategyThrowsNPE() throws Exception {
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectNullStrategy(cache);
        assertThrows(NullPointerException.class, cache::toString, "Calling toString when strategy is null should throw NPE");
    }

    /**
     * ---------- Dynamic modifications ----------
     */
    @Test
    void testDynamicPutReflectsInToString() throws Exception {
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        // start with empty map
        injectStrategy(cache, new HashMap<>());
        // using Integer keys for the test cache
        cache.put(1, "X");
        assertEquals("{1=X}", cache.toString(), "After put, toString should show the new entry");
    }

    @Test
    void testDynamicRemoveReflectsInToString() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("a", "1");
        map.put("b", "2");
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        LRUCache<String, String> rawCache = (LRUCache) cache;
        injectStrategy(rawCache, map);
        rawCache.remove("a");
        String s = rawCache.toString();
        assertTrue(s.contains("b=2") && !s.contains("a=1"), "After removing 'a', only entry b=2 should remain");
    }

    @Test
    void testDynamicClearReflectsInToString() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        LRUCache<String, String> rawCache = (LRUCache) cache;
        injectStrategy(rawCache, map);
        rawCache.clear();
        assertEquals("{}", rawCache.toString(), "After clear, cache should be empty");
    }

    /**
     * ---------- Null key/value handling ----------
     */
    @Test
    void testNullKey() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put(null, "value");
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        LRUCache<String, String> rawCache = (LRUCache) cache;
        injectStrategy(rawCache, map);
        assertEquals("{null=value}", rawCache.toString(), "Map with null key should be represented correctly");
    }

    @Test
    void testNullValue() throws Exception {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        LRUCache<String, String> rawCache = (LRUCache) cache;
        injectStrategy(rawCache, map);
        assertEquals("{key=null}", rawCache.toString(), "Map with null value should be represented correctly");
    }

    /**
     * ---------- Custom strategy with null toString ----------
     */
    @Test
    void testCustomStrategyReturnsNull() throws Exception {
        Map<String, String> nullReturning = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public String toString() {
                return null;
            }
        };
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectStrategy(cache, nullReturning);
        assertNull(cache.toString(), "If underlying map's toString returns null, cache should return null");
    }

    /**
     * ---------- ThreadedLRUCacheStrategy representation ----------
     */
    @Test
    void testThreadedStrategyToStringContainsClassName() {
        cache = new LRUCache<>(10, LRUCache.StrategyType.THREADED);
        String s = cache.toString();
        assertTrue(s.contains(ThreadedLRUCacheStrategy.class.getSimpleName()), "Threaded strategy toString should contain class name");
    }

    /**
     * ---------- LockingLRUCacheStrategy representation ----------
     */
    @Test
    void testLockingStrategyToStringContainsClassName() {
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        String s = cache.toString();
        assertTrue(s.contains(LockingLRUCacheStrategy.class.getSimpleName()), "Locking strategy toString should contain class name");
    }

    /**
     * ---------- Strategy throws IllegalStateException ----------
     */
    @Test
    void testStrategyThrowsIllegalStateException() throws Exception {
        Map<String, String> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public String toString() {
                throw new IllegalStateException("illegal state in toString");
            }
        };
        cache = new LRUCache<>(5, LRUCache.StrategyType.LOCKING);
        injectStrategy(cache, badMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::toString, "IllegalStateException should propagate unchanged");
        assertEquals("illegal state in toString", ex.getMessage());
    }
}
