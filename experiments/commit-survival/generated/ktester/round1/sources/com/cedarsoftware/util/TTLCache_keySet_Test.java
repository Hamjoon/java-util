package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TTLCacheKeySetTest {

    private TTLCache<Integer, String> ttlCache;

    /* --------------------------------------------------------------------- */
    /**
     * Helper that creates an instance of a class without invoking its constructor.
     * Used in tests that need to instantiate {@code TTLCache$CacheEntry} without
     * calling its private constructor.
     */
    private static abstract class UnsafeAllocator {
        abstract Object newInstance(Class<?> c) throws Exception;

        static UnsafeAllocator create() {
            try {
                final Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                final Field f = unsafeClass.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                final Object unsafe = f.get(null);
                final java.lang.reflect.Method allocateInstance =
                        unsafeClass.getMethod("allocateInstance", Class.class);
                return new UnsafeAllocator() {
                    @Override
                    Object newInstance(Class<?> c) throws Exception {
                        return allocateInstance.invoke(unsafe, c);
                    }
                };
            } catch (Exception ignored) {
                return new UnsafeAllocator() {
                    @Override
                    Object newInstance(Class<?> c) throws Exception {
                        java.lang.reflect.Constructor<?> cons = c.getDeclaredConstructor();
                        cons.setAccessible(true);
                        return cons.newInstance();
                    }
                };
            }
        }
    }

    /* --------------------------------------------------------------------- */
    /**
     * Create a fresh cache for each test. The TTL is long enough that entries
     * do not expire unintentionally during the normal tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // 10‑second TTL, no size limit, 5‑second cleanup
        ttlCache = new TTLCache<>(10_000L, -1, 5_000L);
    }

    /**
     * Clear the cache after each test so that no state leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the shared purge thread once all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    private static Stream<Arguments> keySetScenarios() {
        return Stream.of(
                Arguments.of("Empty cache", Collections.emptySet()),
                Arguments.of("Single entry", Collections.singleton("alpha")),
                Arguments.of("Multiple entries", new HashSet<>(Arrays.asList("one", "two", "three"))),
                Arguments.of("Duplicate key insertion", Collections.singleton("dup")),
                Arguments.of("Removal of entry", Collections.singleton("keep")),
                Arguments.of("Clear after entries", Collections.emptySet()),
                Arguments.of("Large number of entries", new HashSet<>(Arrays.asList(
                        "k0", "k1", "k2", "k3", "k4", "k5", "k6", "k7", "k8", "k9")))
        );
    }

    @Test
    void keySetReturnsAllInsertedKeys() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");

        Set<Integer> keys = ttlCache.keySet();

        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expected, keys, "keySet should contain exactly the inserted keys");
    }

    @Test
    void keySetReflectsRemovedEntries() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        ttlCache.put(30, "Z");

        ttlCache.remove(20);
        Set<Integer> keys = ttlCache.keySet();

        Set<Integer> expected = new HashSet<>(Arrays.asList(10, 30));
        assertEquals(expected, keys, "keySet should not contain a key that has been removed");
    }

    @Test
    void keySetIsEmptyAfterAllEntriesExpire() throws InterruptedException {
        // Use a short TTL to let entries expire quickly
        TTLCache<Integer, String> shortTtlCache = new TTLCache<>(200L, -1, 100L);
        shortTtlCache.put(5, "E");
        shortTtlCache.put(6, "F");

        // Ensure the entries are present initially
        assertEquals(2, shortTtlCache.size());
        assertTrue(shortTtlCache.containsKey(5));
        assertTrue(shortTtlCache.containsKey(6));

        // Wait longer than the TTL so the purge task can remove them
        Thread.sleep(350L);

        Set<Integer> keys = shortTtlCache.keySet();

        assertTrue(keys.isEmpty(), "keySet should be empty after all entries have expired");
        assertEquals(0, shortTtlCache.size(), "Cache size should be zero after expiration");

        shortTtlCache.clear();
    }

    @Test
    void keySetIsIndependentCopy() {
        ttlCache.put(100, "Alpha");
        ttlCache.put(200, "Beta");

        Set<Integer> keys = ttlCache.keySet();

        // attempt to modify the returned set
        keys.remove(100);
        keys.add(999);

        // The cache itself must remain unchanged
        assertTrue(ttlCache.containsKey(100), "Original cache must still contain key 100");
        assertTrue(ttlCache.containsKey(200), "Original cache must still contain key 200");
        assertFalse(ttlCache.containsKey(999), "Original cache must not contain a key that was only added to the returned set");
        assertEquals(2, ttlCache.size(), "Cache size must remain unchanged after mutating the returned set");
    }

    @Test
    void keySetOnEmptyCacheReturnsEmptySet() {
        Set<Integer> keys = ttlCache.keySet();

        assertNotNull(keys, "keySet should never return null");
        assertTrue(keys.isEmpty(), "keySet of an empty cache should be empty");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("keySetScenarios")
    void keySetParameterized(String group, Set<String> expected) throws Exception {
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1, 5_000L);
        switch (group) {
            case "Empty cache":
                // nothing to insert
                break;
            case "Single entry":
                cache.put("alpha", 1);
                break;
            case "Multiple entries":
                cache.put("one", 1);
                cache.put("two", 2);
                cache.put("three", 3);
                break;
            case "Duplicate key insertion":
                cache.put("dup", 1);
                cache.put("dup", 2);
                break;
            case "Removal of entry":
                cache.put("remove", 1);
                cache.put("keep", 2);
                cache.remove("remove");
                break;
            case "Clear after entries":
                cache.put("a", 1);
                cache.put("b", 2);
                cache.put("c", 3);
                cache.clear();
                break;
            case "Large number of entries":
                for (int i = 0; i < 10; i++) {
                    cache.put("k" + i, i);
                }
                break;
            default:
                fail("Unexpected test group: " + group);
        }
        Set<String> actual = cache.keySet();
        assertEquals(expected, actual, "keySet for group '" + group + "' does not match expectation");
    }

    @Test
    void keySetContainsNullKeyWhenSupported() {
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1, 5_000L);
        cache.put(null, 42);
        cache.put("present", 1);
        Set<String> keys = cache.keySet();
        assertTrue(keys.contains(null), "keySet should contain null when a null key is inserted");
        assertTrue(keys.contains("present"));
        assertEquals(2, keys.size());
    }

    @Test
    void putNullKeyThrowsWhenNotSupported() {
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1, 5_000L);
        assertThrows(NullPointerException.class,
                () -> cache.put(null, 1),
                "Putting a null key should throw NullPointerException if the underlying map disallows it");
    }

    @Test
    void keySetThrowsWhenCacheEntryIsNull() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = Mockito.mock(ConcurrentMap.class);
        Collection<Object> values = Collections.singletonList(null);
        Mockito.when(mockMap.values()).thenReturn(values);

        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);

        assertThrows(NullPointerException.class, ttlCache::keySet,
                "Iterating over a null CacheEntry should result in NullPointerException");
    }

    @Test
    void keySetThrowsWhenCacheEntryNodeIsNull() throws Exception {
        // Load the private CacheEntry class
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        // Create an instance without invoking its constructor
        Object entryInstance = UnsafeAllocator.create().newInstance(entryClass);
        // Set the 'node' field to null
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(entryInstance, null);

        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = Mockito.mock(ConcurrentMap.class);
        Collection<Object> values = Collections.singletonList(entryInstance);
        Mockito.when(mockMap.values()).thenReturn(values);

        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);

        assertThrows(NullPointerException.class, ttlCache::keySet,
                "A CacheEntry with a null node should cause NullPointerException in keySet()");
    }
}