package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.ConcurrentMap;
import static org.mockito.Mockito.*;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class TTLCache_remove_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL and no LRU so entries do not expire during the test
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination
        ttlCache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the background purge thread used by TTLCache
        TTLCache.shutdown();
    }

    /**
     * Replaces the private {@code cacheMap} field of the current {@code ttlCache}
     * instance with the supplied map.
     */
//     private void setInternalCacheMap(ConcurrentMap<String, TTLCache.CacheEntry<String, String>> newMap) throws Exception {
//         Field mapField = TTLCache.class.getDeclaredField("cacheMap");
//         mapField.setAccessible(true);
//         mapField.set(ttlCache, newMap);
//     }

    /**
     * Retrieves the current value of the private {@code cacheMap} field.
     */
    private Object getInternalCacheMap() throws Exception {
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        return mapField.get(ttlCache);
    }

//     @Test
//     void testRemoveExistingKey() {
//         ttlCache.put("testKey", "testValue");
//         ttlCache.put("otherKey", "otherValue");
//         String removed = ttlCache.remove("testKey");
//         assertEquals("testValue", removed, "remove should return the associated value");
//         assertFalse(ttlCache.containsKey("testKey"), "key should no longer be present");
//         assertEquals(1, ttlCache.size(), "size should decrease after removal");
//         assertEquals("otherValue", ttlCache.get("otherKey"), "other entries must remain untouched");
//     }

    @Test
    void testRemoveNonExistingKey() {
        // given
        ttlCache.put(1, "A");
        // when
        String removed = ttlCache.remove(2);
        // then
        assertNull(removed, "remove should return null for a missing key");
        assertEquals(1, ttlCache.size(), "size must stay unchanged");
        assertTrue(ttlCache.containsKey(1), "existing entry must stay untouched");
    }

    @Test
    void testRemoveNullKey() {
        // given
        ttlCache.put(null, "nullValue");
        ttlCache.put(1, "A");
        // when
        String removed = ttlCache.remove(null);
        // then
        assertEquals("nullValue", removed, "remove should handle null keys");
        assertFalse(ttlCache.containsKey(null), "null key should be removed");
        assertEquals(1, ttlCache.size(), "only the non‑null entry should remain");
        assertEquals("A", ttlCache.get(1), "other entries must remain untouched");
    }

//     @ParameterizedTest(name = "[{index}] remove existing key ''{0}''")
//     @CsvSource({ "'testKey1','value1'", "'testKey2','value2'" })
//     void testRemoveExistingKeyParameterized(String key, String value) {
//         ttlCache.put(key, value);
//         ttlCache.put("stay", "stayValue");
//         String removed = ttlCache.remove(key);
//         assertEquals(value, removed, "remove should return the correct value");
//         assertFalse(ttlCache.containsKey(key), "removed key must be absent");
//         assertEquals(1, ttlCache.size(), "size should be reduced by one");
//         assertEquals("stayValue", ttlCache.get("stay"), "other entries must stay unchanged");
//     }

    @Test
    void testRemoveNullKeyThrowsNullPointerException() throws Exception {
        // Replace the internal cacheMap with a mock that throws NPE on remove(null)
        @SuppressWarnings("unchecked")
        ConcurrentMap mockMap = mock(ConcurrentMap.class);
        when(mockMap.remove(isNull())).thenThrow(new NullPointerException("null key not allowed"));
        setInternalCacheMap(mockMap);
        // The cache itself does not need any entries for this test
        assertThrows(NullPointerException.class, () -> ttlCache.remove(null), "remove(null) must propagate NullPointerException");
    }

//     @Test
//     void testRemoveAfterClear() {
//         ttlCache.put("someKey", "someValue");
//         ttlCache.clear();
//         String removed = ttlCache.remove("someKey");
//         assertNull(removed, "After clear, remove should return null for any key");
//         assertEquals(0, ttlCache.size(), "Cache must stay empty");
//     }

//     @Test
//     void testRemoveKeyWithNullValue() {
//         ttlCache.put("nullValueKey", null);
//         ttlCache.put("other", "value");
//         String removed = ttlCache.remove("nullValueKey");
//         assertNull(removed, "remove should return null when the stored value is null");
//         assertFalse(ttlCache.containsKey("nullValueKey"), "Entry with null value must be removed");
//         assertEquals(1, ttlCache.size(), "Only the other entry should remain");
//         assertEquals("value", ttlCache.get("other"));
//     }

    @Test
    void testRemoveCorruptedEntryThrowsNullPointerException() throws Exception {
        // Create a CacheEntry whose node field is null (corrupt entry)
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Constructor<?> ctor = entryClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object corruptEntry = ctor.newInstance();
        // Ensure the 'node' field is null (it is by default, but set explicitly for clarity)
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(corruptEntry, null);
        // Insert the corrupt entry directly into the internal map (raw map to avoid private type)
        @SuppressWarnings("unchecked")
        ConcurrentMap rawMap = (ConcurrentMap) getInternalCacheMap();
        rawMap.put("corruptKey", corruptEntry);
        // The call should hit a NPE when trying to read entry.node.value
        assertThrows(NullPointerException.class, () -> ttlCache.remove("corruptKey"), "Corrupt entry should cause NullPointerException");
    }

    @Test
    void testRemoveWhenInternalMapIsUnmodifiableThrowsUnsupportedOperationException() throws Exception {
        // Create an unmodifiable Map and treat it as a ConcurrentMap (raw type)
        Map<String, Object> baseMap = Collections.unmodifiableMap(new java.util.HashMap<>());
        @SuppressWarnings("unchecked")
        ConcurrentMap rawUnmodifiableMap = (ConcurrentMap) baseMap;
        // Wrap the map in a spy that throws on remove
        ConcurrentMap spyMap = spy(rawUnmodifiableMap);
        doThrow(new UnsupportedOperationException("remove not supported")).when(spyMap).remove(any());
        setInternalCacheMap(spyMap);
        assertThrows(UnsupportedOperationException.class, () -> ttlCache.remove("anyKey"), "remove should propagate UnsupportedOperationException from the internal map");
    }
}