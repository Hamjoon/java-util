package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TTLCache_containsKey_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Each test creates its own cache instance as needed.
        // The field is cleared to avoid accidental reuse.
        ttlCache = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any cache created in a test is cleared.
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    /**
     * Supplies arguments for the simple “present / absent / type‑mismatch” cases.
     */
    private static Stream<Arguments> simpleKeyScenarios() {
        return Stream.of(// group: Key not present in cache
        Arguments.of("missingKey", false, "Key not present – should return false immediately"), // group: Key present and not expired
        Arguments.of("validKey", true, "Key present and not expired – should return true"), // group: Key of incompatible type (cache holds String keys, we query with Integer)
        Arguments.of(12345, false, "Incompatible key type – cacheMap returns null, expect false"));
    }

    /**
     * Retrieves the private {@code cacheMap} field from a TTLCache instance.
     */
    private static Object getCacheMap(TTLCache<?, ?> cache) throws Exception {
        Field f = TTLCache.class.getDeclaredField("cacheMap");
        f.setAccessible(true);
        return f.get(cache);
    }

    /**
     * Replaces the private {@code cacheMap} field with the supplied map.
     */
    private static void setCacheMap(TTLCache<?, ?> cache, ConcurrentMap<?, ?> newMap) throws Exception {
        Field f = TTLCache.class.getDeclaredField("cacheMap");
        f.setAccessible(true);
        f.set(cache, newMap);
    }

    /**
     * Creates an instance of the private static inner class {@code CacheEntry}
     * with the given key, value and expiryTime.
     *
     * The constructor signature of {@code CacheEntry} is not part of the public API,
     * therefore we locate it via reflection and set the fields manually.
     */
    private static Object createCacheEntry(Object key, Object value, long expiryTime) throws Exception {
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        // Most implementations have a (K key, V value, long expiryTime) constructor,
        // but it may be private – we try to find any matching constructor.
        Object entry;
        try {
            entry = entryClass.getDeclaredConstructor(Object.class, Object.class, long.class).newInstance(key, value, expiryTime);
        } catch (NoSuchMethodException e) {
            // Fallback: use the default constructor and set fields directly.
            entry = entryClass.getDeclaredConstructor().newInstance();
            Field keyField = entryClass.getDeclaredField("key");
            Field valueField = entryClass.getDeclaredField("value");
            Field expiryField = entryClass.getDeclaredField("expiryTime");
            keyField.setAccessible(true);
            valueField.setAccessible(true);
            expiryField.setAccessible(true);
            keyField.set(entry, key);
            valueField.set(entry, value);
            expiryField.setLong(entry, expiryTime);
        }
        return entry;
    }

    @Test
    void testContainsKeyWhenPresent() {
        // 10‑second TTL, no size limit
        ttlCache = new TTLCache<>(10_000, -1);
        ttlCache.put(42, "Answer");
        assertTrue(ttlCache.containsKey(42), "Cache should contain the key that was just put");
    }

    @Test
    void testContainsKeyWhenAbsent() {
        ttlCache = new TTLCache<>(10_000, -1);
        ttlCache.put(1, "One");
        assertFalse(ttlCache.containsKey(2), "Cache should not contain a key that was never added");
    }

    @Test
    void testContainsKeyAfterExpiration() throws InterruptedException {
        // TTL of 200 ms, purge task runs every 50 ms
        ttlCache = new TTLCache<>(200, -1, 50);
        ttlCache.put(7, "Seven");
        assertTrue(ttlCache.containsKey(7), "Key should be present before expiration");
        // Wait longer than the TTL so the entry expires
        Thread.sleep(350);
        // The entry should be removed automatically; containsKey must return false
        assertFalse(ttlCache.containsKey(7), "Key should not be present after TTL expiry");
        assertEquals(0, ttlCache.size(), "Cache size should be zero after expiration");
    }

    @Test
    void testContainsKeyWithNullKey() {
        ttlCache = new TTLCache<>(10_000, -1);
        ttlCache.put(null, "nullValue");
        assertTrue(ttlCache.containsKey(null), "Cache should correctly handle a null key");
        assertEquals("nullValue", ttlCache.get(null), "Value associated with null key should be retrievable");
    }

    @Test
    void testContainsKeyWithNullKeyAfterExpiration() throws InterruptedException {
        ttlCache = new TTLCache<>(150, -1, 30);
        ttlCache.put(null, "nullValue");
        assertTrue(ttlCache.containsKey(null), "Null key should be present before expiration");
        // exceed TTL
        Thread.sleep(250);
        assertFalse(ttlCache.containsKey(null), "Null key should not be present after TTL expiry");
        assertEquals(0, ttlCache.size(), "Cache should be empty after null-key entry expires");
    }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("simpleKeyScenarios")
//     void testSimpleScenarios(Object key, boolean expectedResult, String description) {
//         // Use a String‑key cache for the first two cases; for the incompatible type case we still
//         // use the same cache – querying with an Integer will simply miss.
//         ttlCache = new TTLCache<>(10_000, -1);
//         ttlCache.put("validKey", "value");
//         // extra entry, not used here
//         ttlCache.put("boundaryNowKey", "now");
//         // extra entry, not used here
//         ttlCache.put("boundaryPastKey", "past");
//         // Act
//         boolean actual = ttlCache.containsKey(key);
//         // Assert
//         assertEquals(expectedResult, actual, description);
//     }

//     @Test
//     void testContainsKeyBoundaryNow() throws Exception {
//         ttlCache = new TTLCache<>(10_000, -1);
//         // Insert a dummy entry so that the internal map exists
//         ttlCache.put("dummy", "x");
//         // Create a CacheEntry with expiryTime == now
//         Object entry = createCacheEntry("boundaryNowKey", "nowValue", System.currentTimeMillis());
//         // Inject the entry directly into the private cacheMap
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> map = (ConcurrentMap<Object, Object>) getCacheMap(ttlCache);
//         map.put("boundaryNowKey", entry);
//         // containsKey should treat expiryTime == now as NOT expired (the code uses <)
//         assertTrue(ttlCache.containsKey("boundaryNowKey"), "Entry with expiryTime equal to now must be considered valid");
//     }

//     @Test
//     void testContainsKeyBoundaryPast() throws Exception {
//         ttlCache = new TTLCache<>(10_000, -1);
//         ttlCache.put("dummy", "x");
//         // expiryTime = now - 1 (already expired)
//         Object entry = createCacheEntry("boundaryPastKey", "pastValue", System.currentTimeMillis() - 1);
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> map = (ConcurrentMap<Object, Object>) getCacheMap(ttlCache);
//         map.put("boundaryPastKey", entry);
//         // containsKey should detect expiry, remove the entry and return false
//         assertFalse(ttlCache.containsKey("boundaryPastKey"), "Entry with expiryTime just before now must be considered expired");
//         // Verify removal
//         assertFalse(map.containsKey("boundaryPastKey"), "Expired entry should have been removed from the internal map");
//     }

    @Test
    void testContainsKeyNullKeyTriggersNPEFromUnderlyingMap() throws Exception {
        ttlCache = new TTLCache<>(10_000, -1);
        // Mock the internal ConcurrentMap
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.get(null)).thenThrow(new NullPointerException("null keys not allowed"));
        // Replace the real map with the mock via reflection
        setCacheMap(ttlCache, mockMap);
        // The method should propagate the NPE
        NullPointerException ex = assertThrows(NullPointerException.class, () -> ttlCache.containsKey(null), "containsKey should propagate NullPointerException from the underlying map");
        assertEquals("null keys not allowed", ex.getMessage());
    }

//     @Test
//     void testContainsKeyKeyRemovedConcurrently() throws Exception {
//         ttlCache = new TTLCache<>(10_000, -1);
//         ttlCache.put("concurrentRemovedKey", "value");
//         // Mock map: first call returns a valid entry, second call returns null.
//         // Since containsKey calls get only once, we simulate the “already removed”
//         // situation by making get return null directly.
//         @SuppressWarnings("unchecked")
//         ConcurrentMap<Object, Object> mockMap = mock(ConcurrentMap.class);
//         when(mockMap.get("concurrentRemovedKey")).thenReturn(null);
//         setCacheMap(ttlCache, mockMap);
//         // Expect false because the entry is not found (simulating concurrent removal)
//         assertFalse(ttlCache.containsKey("concurrentRemovedKey"), "If the entry disappears between lookup and check, containsKey must return false");
//     }
}