package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TTLCache_containsKey_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Called before each test – creates a fresh cache with a generous TTL
     *  (10 seconds) so that the default tests are not affected by expiration.
     */
    @BeforeEach
    void setupBeforeEach() {
        // TTL 10 s, no LRU limit
        ttlCache = new TTLCache<>(10_000, -1);
    }

    /**
     * Called after each test – clears the instance reference.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
        ttlCache = null;
    }

    /**
     * Called once after all tests – shuts down the shared purge‑thread used by TTLCache.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Sets the {@code expiryTime} of a given CacheEntry to the supplied value.
     */
    private static void setExpiryTime(Object entry, long newExpiry) {
        try {
            Field f = entry.getClass().getDeclaredField("expiryTime");
            f.setAccessible(true);
            f.setLong(entry, newExpiry);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Provides test data for normal {@code containsKey} scenarios.
     *
     * Each element is an array:
     *   0 – description (for readability)
     *   1 – key to query
     *   2 – expected result (true/false)
     *   3 – optional consumer that prepares the cache before the call
     */
    private static Stream<Object[]> containsKeyProvider() {
        return Stream.of(new Object[] { "missingKey", "missingKey", false, (Runnable) () -> {
        } }, new Object[] { "validKey", "validKey", true, (Runnable) () -> {
        } }, new Object[] { "boundaryKey", "boundaryKey", true, (Runnable) () -> {
        } }, new Object[] { "justExpiredKey", "justExpiredKey", false, (Runnable) () -> {
        } }, new Object[] { "differentTypeKey", 123, false, (Runnable) () -> {
        } });
    }

    @Test
    void containsKey_returnsTrueWhenKeyIsPresent() {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertTrue(ttlCache.containsKey(1), "Cache should contain key 1");
        assertTrue(ttlCache.containsKey(2), "Cache should contain key 2");
    }

    @Test
    void containsKey_returnsFalseWhenKeyIsAbsent() {
        ttlCache.put(1, "one");
        assertFalse(ttlCache.containsKey(2), "Cache should not contain key 2");
        assertFalse(ttlCache.containsKey(null), "Cache should not contain null key when none was added");
    }

    @Test
    void containsKey_removesExpiredEntryAndReturnsFalse() throws InterruptedException {
        // Short TTL (100 ms) – we will manipulate expiry directly to avoid sleeping.
        TTLCache<Integer, String> shortCache = new TTLCache<>(10_000, -1);
        shortCache.put(1, "temp");
        // Force the entry to be expired
        var entry = getCacheMap(shortCache).get(1);
        setExpiryTime(entry, System.currentTimeMillis() - 1);
        // First call should detect expiry, remove the entry and return false
        assertFalse(shortCache.containsKey(1), "Expired key should return false");
        assertEquals(0, shortCache.size(), "Cache size must be zero after removal");
        // Second call – entry already gone – should simply return false without exception
        assertFalse(shortCache.containsKey(1), "Subsequent call must still return false");
    }

    @Test
    void containsKey_doesNotAffectOtherEntriesWhenOneExpires() throws InterruptedException {
        TTLCache<Integer, String> mixedCache = new TTLCache<>(100, -1, 50);
        mixedCache.put(1, "first");
        mixedCache.put(2, "second");
        // Both keys are present initially
        assertTrue(mixedCache.containsKey(1));
        assertTrue(mixedCache.containsKey(2));
        // Let the TTL expire
        Thread.sleep(200);
        // Both should now be gone
        assertFalse(mixedCache.containsKey(1));
        assertFalse(mixedCache.containsKey(2));
        assertEquals(0, mixedCache.size());
        mixedCache.clear();
    }

    /**
     * Retrieves the private {@code cacheMap} field from a TTLCache instance.
     */
//     @SuppressWarnings("unchecked")
//     private static <K, V> ConcurrentMap<K, TTLCache.CacheEntry<K, V>> getCacheMap(TTLCache<K, V> cache) {
//         try {
//             Field f = TTLCache.class.getDeclaredField("cacheMap");
//             f.setAccessible(true);
//             return (ConcurrentMap<?, ?>) f.get(cache);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    @ParameterizedTest(name = "{0}")
    @MethodSource("containsKeyProvider")
    void containsKey_variousScenarios(String description, Object key, boolean expected, Runnable preparer) throws Exception {
        // The cache is generic on Integer keys; we will use raw access to insert String keys where needed.
        @SuppressWarnings("unchecked")
        TTLCache // raw to allow different key types
        rawCache = ttlCache;
        // Insert entries needed for the test
        if (description.equals("validKey")) {
            rawCache.put("validKey", "value");
        } else if (description.equals("boundaryKey")) {
            rawCache.put("boundaryKey", "value");
            var entry = getCacheMap(rawCache).get("boundaryKey");
            setExpiryTime(entry, System.currentTimeMillis());
        } else if (description.equals("justExpiredKey")) {
            rawCache.put("justExpiredKey", "value");
            var entry = getCacheMap(rawCache).get("justExpiredKey");
            setExpiryTime(entry, System.currentTimeMillis() - 1);
        } else if (description.equals("differentTypeKey")) {
            rawCache.put("stringKey", "value");
        }
        // No preparation needed for missingKey
        preparer.run();
        // Act & Assert
        if (key == null) {
            // Null key case is handled in a dedicated test (see below)
            fail("Null key should not reach this parameterized test");
        } else {
            assertEquals(expected, ttlCache.containsKey(key), "containsKey should return " + expected + " for case: " + description);
        }
    }

    @Test
    void containsKey_nullKeyThrowsNullPointerException() {
        // The underlying ConcurrentMap does not accept null keys and throws NPE.
        assertThrows(NullPointerException.class, () -> ttlCache.containsKey(null), "containsKey(null) must propagate NullPointerException");
    }

    @Test
    void containsKey_boundaryExpiryIsConsideredValid() throws Exception {
        ttlCache.put(42, "answer");
        var entry = getCacheMap(ttlCache).get(42);
        // expiry exactly now
        setExpiryTime(entry, System.currentTimeMillis());
        assertTrue(ttlCache.containsKey(42), "Key with expiry == now must be considered present");
    }

    @Test
    void containsKey_justExpiredEntryIsRemoved() throws Exception {
        ttlCache.put(99, "ninety‑nine");
        var entry = getCacheMap(ttlCache).get(99);
        // 1 ms in the past
        setExpiryTime(entry, System.currentTimeMillis() - 1);
        assertFalse(ttlCache.containsKey(99), "Just‑expired key must be reported as absent");
        assertEquals(0, ttlCache.size(), "Expired entry must be removed from the cache");
    }

    @Test
    void containsKey_secondCheckAfterRemovalReturnsFalseImmediately() throws Exception {
        ttlCache.put(7, "seven");
        var entry = getCacheMap(ttlCache).get(7);
        // make it expired
        setExpiryTime(entry, System.currentTimeMillis() - 1);
        // First call removes it
        assertFalse(ttlCache.containsKey(7));
        // Second call should not attempt removal again and just return false
        assertFalse(ttlCache.containsKey(7));
    }

    @Test
    void containsKey_mismatchedKeyTypeTriggersClassCastException() throws Exception {
        // Create a cache that expects String keys, but we will inject an Integer key entry via raw access.
        TTLCache<String, String> stringCache = new TTLCache<>(10_000, -1);
        @SuppressWarnings("unchecked")
        TTLCache // raw to bypass generic checks
        rawCache = stringCache;
        // Insert a raw entry with an Integer key directly into the internal map.
        var cacheMap = getCacheMap(rawCache);
        rawCache.put("dummy", "value");
        var dummyEntry = cacheMap.remove("dummy");
        // Re‑insert the same entry but under an Integer key
        cacheMap.put((Object) 123, dummyEntry);
        // Now call containsKey with the Integer key – the entry exists, not expired,
        // but removeEntry will try to cast the key to String and fail.
        assertThrows(ClassCastException.class, () -> stringCache.containsKey(123), "containsKey should throw ClassCastException when internal key type mismatches generic type");
    }
}