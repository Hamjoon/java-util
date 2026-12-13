package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.lang.reflect.Constructor;

@ExtendWith(MockitoExtension.class)
class TTLCache_containsKey_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Create a fresh cache for each test. The TTL is deliberately short so that we can
     * verify expiration behaviour without slowing the test suite.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ttl = 200 ms, no size limit, cleanup interval = 50 ms
        ttlCache = new TTLCache<>(200L, -1, 50L);
    }

    /**
     * Clean the cache after each test to avoid cross‑test interference.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the shared background thread once all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Helper to set the private {@code cacheMap} field via reflection.
     */
    private void setCacheMap(ConcurrentMap<?, ?> map) throws Exception {
        Field f = TTLCache.class.getDeclaredField("cacheMap");
        f.setAccessible(true);
        f.set(ttlCache, map);
    }

    /**
     * Helper to directly manipulate an entry's expiry time.
     */
    private void setExpiryTime(Object key, long newExpiry) throws Exception {
        ConcurrentMap<?, ?> map = getCacheMap();
        Object entry = map.get(key);
        if (entry == null) {
            throw new IllegalStateException("No entry found for key: " + key);
        }
        // CacheEntry is a private inner class; obtain it via reflection.
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Field expiryField = entryClass.getDeclaredField("expiryTime");
        expiryField.setAccessible(true);
        expiryField.setLong(entry, newExpiry);
    }

    @Test
    void containsKey_returnsTrueWhenKeyIsPresentAndNotExpired() {
        ttlCache.put(1, "one");
        ttlCache.put(2, "two");
        assertTrue(ttlCache.containsKey(1), "Key 1 should be present");
        assertTrue(ttlCache.containsKey(2), "Key 2 should be present");
        assertEquals(2, ttlCache.size(), "Cache size should be 2");
    }

    @Test
    void containsKey_returnsFalseWhenKeyIsAbsent() {
        ttlCache.put(10, "ten");
        assertFalse(ttlCache.containsKey(99), "Non‑existent key should return false");
        assertTrue(ttlCache.containsKey(10), "Existing key should still return true");
    }

    @Test
    void containsKey_removesEntryWhenExpired() throws InterruptedException {
        ttlCache.put(5, "five");
        // Verify the entry is initially present
        assertTrue(ttlCache.containsKey(5));
        assertEquals(1, ttlCache.size());
        // Wait longer than the TTL so the entry expires
        // > 200 ms TTL
        Thread.sleep(300L);
        // containsKey should now return false and the entry must have been removed
        assertFalse(ttlCache.containsKey(5), "Expired key should return false");
        assertEquals(0, ttlCache.size(), "Expired entry should have been removed from the cache");
    }

    @Test
    void containsKey_handlesNullKeyGracefully() {
        // The cache permits null keys (sentinel handling inside TTLCache)
        ttlCache.put(null, "nullValue");
        assertTrue(ttlCache.containsKey(null), "Null key should be reported as present");
        assertEquals("nullValue", ttlCache.get(null));
        // Remove the entry and verify the behavior again
        ttlCache.remove(null);
        assertFalse(ttlCache.containsKey(null), "After removal, null key should not be present");
    }

    /**
     * Helper to obtain the private {@code cacheMap} field via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private ConcurrentMap<Integer, TTLCache.CacheEntry<Integer, String>> getCacheMap() throws Exception {
//         Field f = TTLCache.class.getDeclaredField("cacheMap");
//         f.setAccessible(true);
//         return (ConcurrentMap<Object, Object>) f.get(ttlCache);
//     }

    @Test
    void containsKey_keyAbsentInCache_returnsFalse() {
        // No entry for "missingKey"
        assertFalse(ttlCache.containsKey("missingKey"));
    }

    @Test
    void containsKey_keyPresentAndNotExpired_returnsTrue() {
        ttlCache.put(42, "theAnswer");
        assertTrue(ttlCache.containsKey(42));
    }

    @Test
    void containsKey_keyPresentButExpired_returnsFalseAndRemovesEntry() throws Exception {
        ttlCache.put(99, "stale");
        // Force expiry to the past
        setExpiryTime(99, System.currentTimeMillis() - 1);
        assertFalse(ttlCache.containsKey(99), "Expired entry should cause containsKey to return false");
        // Verify removal
        assertFalse(ttlCache.containsKey(99), "After eviction the key must no longer be present");
        assertEquals(0, ttlCache.size(), "Cache size should be zero after removal");
    }

    @Test
    void containsKey_nullKey_throwsNullPointerException() throws Exception {
        // The underlying ConcurrentMap (ConcurrentHashMap) does not accept null keys.
        // We bypass the sentinel handling by directly accessing the internal map.
        // sentinel entry is stored, but we now replace the map with a real one.
        ttlCache.put(null, "nullValue");
        ConcurrentMap<?, ?> realMap = new ConcurrentHashMap<>();
        // now the cache uses a map that rejects null
        setCacheMap(realMap);
        assertThrows(NullPointerException.class, () -> ttlCache.containsKey(null), "Calling containsKey with null should throw NPE when the underlying map does not support null keys");
    }

    @Test
    void containsKey_keyWithExpiryExactlyNow_returnsTrue() throws Exception {
        ttlCache.put(1, "edge");
        long now = System.currentTimeMillis();
        // expiry == now
        setExpiryTime(1, now);
        // Slight delay to ensure System.currentTimeMillis() is >= now but not < now
        Thread.sleep(1);
        assertTrue(ttlCache.containsKey(1), "Entry with expiry == now should be considered not expired");
    }

    @Test
    void containsKey_keyJustPastNow_isExpired() throws Exception {
        ttlCache.put(2, "justExpired");
        long past = System.currentTimeMillis() - 1;
        setExpiryTime(2, past);
        assertFalse(ttlCache.containsKey(2), "Entry with expiry < now must be expired");
        // subsequent call must still be false (already removed)
        assertFalse(ttlCache.containsKey(2), "After eviction the key must remain absent");
    }

    @Test
    void containsKey_keyOfIncompatibleType_returnsFalse() {
        // Populate with an Integer key (generic type is Integer)
        ttlCache.put(123, "stringKey");
        // Use reflection to insert a String key entry directly into the internal map
        try {
            ConcurrentMap rawMap = (ConcurrentMap) getCacheMap();
            Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
            Constructor<?> ctor = entryClass.getDeclaredConstructor(Object.class, Object.class, long.class);
            ctor.setAccessible(true);
            Object entry = ctor.newInstance("stringKey", "value", System.currentTimeMillis() + 1000);
            rawMap.put("stringKey", entry);
        } catch (Exception e) {
            fail("Failed to inject incompatible key entry via reflection", e);
        }
        // Now query with an Integer key that does not match the stored String key
        assertFalse(ttlCache.containsKey(123), "Incompatible key type should result in false");
    }

    @Test
    void containsKey_neverExpiringEntry_returnsTrue() throws Exception {
        ttlCache.put(777, "eternal");
        // Set expiry to Long.MAX_VALUE
        setExpiryTime(777, Long.MAX_VALUE);
        assertTrue(ttlCache.containsKey(777), "Entry with Long.MAX_VALUE expiry must never be considered expired");
    }

    @Test
    void containsKey_internalCacheMapIsNull_throwsNullPointerException() throws Exception {
        // Set the internal cacheMap to null via reflection
        setCacheMap(null);
        assertThrows(NullPointerException.class, () -> ttlCache.containsKey("anyKey"), "Calling containsKey when internal cacheMap is null should throw NPE");
    }

    @Test
    void containsKey_ClassCastExceptionWhenKeyTypeMismatchesEntry() throws Exception {
        // Create a cache that expects String keys
        TTLCache<String, String> stringCache = new TTLCache<>(200L, -1, 50L);
        // Replace its internal map with a raw ConcurrentHashMap that we can populate with an Integer key
        ConcurrentMap rawMap = new ConcurrentHashMap();
        // Insert a CacheEntry with an Integer key (bypassing generics)
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Constructor<?> ctor = entryClass.getDeclaredConstructor(Object.class, Object.class, long.class);
        ctor.setAccessible(true);
        Object entry = ctor.newInstance(123, "value", System.currentTimeMillis() + 1000);
        rawMap.put(123, entry);
        // Inject the raw map
        Field f = TTLCache.class.getDeclaredField("cacheMap");
        f.setAccessible(true);
        f.set(stringCache, rawMap);
        // Now invoke containsKey with an Integer key – the map will find the entry,
        // but the subsequent cast to K (String) inside removeEntry will trigger ClassCastException.
        assertThrows(ClassCastException.class, () -> stringCache.containsKey(123), "Mismatched key type should cause a ClassCastException during removal");
    }
}