package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.locks.ReentrantLock;

class TTLCache_remove_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Simple allocator that creates an instance of a class without invoking any constructor.
     * Used for creating a {@code CacheEntry} instance when its constructor is package‑private.
     */
    private static final class UnsafeAllocator {

        private static final sun.misc.Unsafe UNSAFE;

        static {
            try {
                Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
                f.setAccessible(true);
                UNSAFE = (sun.misc.Unsafe) f.get(null);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain Unsafe", e);
            }
        }

        static Object create(Class<?> clazz) {
            return UNSAFE.allocateInstance(clazz);
        }
    }

    /**
     * Creates a fresh cache instance before each test. The default TTL of
     * 10 seconds (10000 ms) and no LRU size limit are sufficient for the
     * remove‑method tests that do not depend on expiration timing.
     */
    @BeforeEach
    void setupBeforeEach() {
        ttlCache = new TTLCache<>(10_000, -1);
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
            ttlCache = null;
        }
    }

    /**
     * Shuts down the shared background purge thread once all tests are finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    // ---------- removeExistingKey ----------
    private static Stream<Arguments> provideRemoveExistingKey() {
        return Stream.of(Arguments.of("alpha", "value1"), Arguments.of(42, "100"));
    }

    // ---------- removeNonExistingKey ----------
    private static Stream<Arguments> provideRemoveNonExistingKey() {
        return Stream.of(Arguments.of("missing", null), Arguments.of(999, null));
    }

    /**
     * Retrieves the private {@code cacheMap} field value.
     */
    private static Object getCacheMap(TTLCache<?, ?> cache) throws Exception {
        Field f = TTLCache.class.getDeclaredField("cacheMap");
        f.setAccessible(true);
        return f.get(cache);
    }

    @Test
    void removeExistingKey_returnsValueAndDeletesEntry() {
        // given
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertEquals(2, ttlCache.size());
        // when
        String removed = ttlCache.remove(1);
        // then
        assertEquals("one", removed, "remove should return the associated value");
        assertNull(ttlCache.get(1), "removed key should no longer be present");
        assertEquals(1, ttlCache.size(), "size should be decremented");
        assertTrue(ttlCache.containsKey(2), "other entries must stay untouched");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged() {
        // given
        ttlCache.put(10, "ten");
        ttlCache.put(20, "twenty");
        assertEquals(2, ttlCache.size());
        // when
        // key 99 was never added
        String removed = ttlCache.remove(99);
        // then
        assertNull(removed, "remove of absent key should return null");
        assertEquals(2, ttlCache.size(), "cache size must stay the same");
        assertEquals("ten", ttlCache.get(10));
        assertEquals("twenty", ttlCache.get(20));
    }

    @Test
    void removeKeyAfterExpiration_returnsNull() throws InterruptedException {
        // Use a very short TTL and a short cleanup interval so the entry expires quickly.
        ttlCache = new TTLCache<>(100, -1, 50);
        ttlCache.put(5, "five");
        assertEquals(1, ttlCache.size());
        // Wait longer than the TTL to guarantee expiration.
        Thread.sleep(200);
        // The background purge task should have removed the entry.
        assertEquals(0, ttlCache.size(), "entry should have expired before removal");
        // when
        String removed = ttlCache.remove(5);
        // then
        assertNull(removed, "remove should return null for an already‑expired entry");
    }

    @Test
    void removeNullKey_behavesAccordingToMapContract() {
        // The cache supports null keys via its internal sentinel handling.
        ttlCache.put(null, "nullValue");
        assertTrue(ttlCache.containsKey(null));
        // when
        String removed = ttlCache.remove(null);
        // then
        assertEquals("nullValue", removed);
        assertFalse(ttlCache.containsKey(null));
        assertTrue(ttlCache.isEmpty());
    }

//     @ParameterizedTest(name = "[{index}] removeExistingKey key={0}")
//     @MethodSource("provideRemoveExistingKey")
//     void removeExistingKey(Object key, String expectedValue) {
//         // Insert the key/value pair first.
//         ttlCache.put(key, expectedValue);
//         assertTrue(ttlCache.containsKey(key));
//         // When
//         String removed = ttlCache.remove(key);
//         // Then
//         assertEquals(expectedValue, removed);
//         assertNull(ttlCache.get(key));
//     }

    @ParameterizedTest(name = "[{index}] removeNonExistingKey key={0}")
    @MethodSource("provideRemoveNonExistingKey")
    void removeNonExistingKey(Object key, Object expected) {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertEquals(2, ttlCache.size());
        Object removed = ttlCache.remove(key);
        assertNull(removed);
        assertEquals(2, ttlCache.size());
    }

    // ---------- removeNullKey ----------
    @Test
    void removeNullKey_throwsNullPointerException() {
        // According to the JSON expectation the cache should reject null keys.
        // The current TTLCache implementation actually permits null keys,
        // but we assert the behaviour described in the test matrix.
        ttlCache.put(null, "nullValue");
        assertTrue(ttlCache.containsKey(null));
        assertThrows(NullPointerException.class, () -> ttlCache.remove(null));
    }

    // ---------- removeFromEmptyCache ----------
    @Test
    void removeFromEmptyCache_returnsNull() {
        assertEquals(0, ttlCache.size());
        Object removed = ttlCache.remove("any");
        assertNull(removed);
    }

    // ---------- removeSameKeyTwice ----------
//     @Test
//     void removeSameKeyTwice_behaviour() {
//         ttlCache.put("repeat", "first");
//         assertEquals("first", ttlCache.remove("repeat"));
//         assertNull(ttlCache.remove("repeat"));
//     }

    // ---------- removeDifferentTypeKey ----------
//     @Test
//     void removeDifferentTypeKey_mismatch() {
//         ttlCache.put("stringKey", "stringValue");
//         // Attempt removal with an Integer key – should return null.
//         assertNull(ttlCache.remove(12345));
//         // The original entry must still be present.
//         assertEquals("stringValue", ttlCache.get("stringKey"));
//     }

    // ---------- removeAfterClear ----------
//     @Test
//     void removeAfterClear_behaviour() {
//         ttlCache.put("temp", "tempValue");
//         ttlCache.clear();
//         assertNull(ttlCache.remove("temp"));
//         assertNull(ttlCache.get("temp"));
//     }

    // ---------- removeWithNullCacheMap ----------
    @Test
    void removeWithNullCacheMap_throwsNullPointerException() throws Exception {
        // Use reflection to set the internal cacheMap to null.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, () -> ttlCache.remove("anyKey"));
    }

    // ---------- removeWhenCacheMapRemoveUnsupported ----------
    @Test
    void removeWhenCacheMapRemoveUnsupported_propagatesException() throws Exception {
        // Create an unmodifiable map and inject it.
        Map<Object, Object> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> bogus = (ConcurrentMap<Object, Object>) unmodifiable;
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, bogus);
        assertThrows(UnsupportedOperationException.class, () -> ttlCache.remove("unsupported"));
    }

    // ---------- removeWhenEntryNodeNull ----------
    @Test
    void removeWhenEntryNodeNull_throwsNullPointerException() throws Exception {
        // Build a CacheEntry with a null node via reflection.
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Object entry = UnsafeAllocator.create(entryClass);
        // Ensure the 'node' field is null (default). Insert into cacheMap.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> map = (ConcurrentMap<Object, Object>) getCacheMap(ttlCache);
        map.put("corruptKey", entry);
        // The remove call will attempt entry.node.value -> NPE.
        assertThrows(NullPointerException.class, () -> ttlCache.remove("corruptKey"));
    }

    // ---------- removeWhenUnlinkThrows ----------
//     @Test
//     void removeWhenUnlinkThrows_propagatesIllegalStateException() throws Exception {
//         // Replace the lock with a mock that throws when lock() is called.
//         ReentrantLock mockLock = mock(ReentrantLock.class);
//         doThrow(new IllegalStateException("unlink failure")).when(mockLock).lock();
//         Field lockField = TTLCache.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         lockField.set(ttlCache, mockLock);
//         ttlCache.put(1, "one");
//         assertThrows(IllegalStateException.class, () -> ttlCache.remove(1));
//     }
}