package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_putAll_Test {

    private ThreadedLRUCacheStrategy<Integer, String> cache;

    private Map<Integer, String> sourceMap;

    /**
     * A map whose {@code entrySet()} returns a set containing a {@code null}
     * element followed by a normal entry. The iterator will therefore produce a
     * {@code null} entry, causing {@code putAll} to throw a {@link NullPointerException}
     * when it attempts to call {@code entry.getKey()}.
     */
    private static class NullEntryMap<K, V> extends AbstractMap<K, V> {

        private final Map<K, V> backing = new HashMap<>();

        @SuppressWarnings("unchecked")
        NullEntryMap() {
            // The test uses NullEntryMap<Integer,String>, so we safely cast an Integer literal to K.
            K key = (K) (Object) 1;
            backing.put(key, (V) "value");
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> real = backing.entrySet();
            // Create a new set that first yields null, then the real entries
            Set<Entry<K, V>> mixed = new LinkedHashSet<>();
            // the offending null entry
            mixed.add(null);
            mixed.addAll(real);
            return mixed;
        }
    }

    /**
     * A map whose {@code entrySet()} method returns {@code null}.
     * This mimics a badly‑implemented map and forces {@code putAll} to
     * encounter a {@link NullPointerException} when it tries to iterate over the result.
     */
    private static class NullEntrySetMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            // deliberately broken
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // capacity 5 gives us room for the basic test; cleanup delay is small (50 ms)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
        sourceMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination
        cache.clear();
    }

    /* -------------------------------------------------
     *  Basic functionality – parameterized
     * ------------------------------------------------- */
    private static Stream<Arguments> basicPutAllProvider() {
        return Stream.of(// empty map
        Arguments.of(Collections.emptyMap(), Collections.emptyMap(), "Calling putAll with an empty map should result in no modifications to the cache."), // single entry
        Arguments.of(Map.of(1, "one"), Map.of(1, "one"), "A single entry map is supplied; putAll must delegate to put and store the entry."), // multiple entries
        Arguments.of(Map.of(1, "a", 2, "b", 3, "c"), Map.of(1, "a", 2, "b", 3, "c"), "Multiple entries are added; each entry should be inserted via put."));
    }

    @Test
    void putAllAddsAllEntriesWhenUnderCapacity() {
        // GIVEN
        sourceMap.put(1, "one");
        sourceMap.put(2, "two");
        sourceMap.put(3, "three");
        // WHEN
        cache.putAll(sourceMap);
        // THEN
        assertEquals(3, cache.size(), "Cache size should match number of inserted entries");
        assertEquals("one", cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
    }

    @Test
    void putAllUpdatesExistingEntries() {
        // GIVEN
        cache.put(1, "old");
        sourceMap.put(1, "new");
        sourceMap.put(2, "two");
        // WHEN
        cache.putAll(sourceMap);
        // THEN
        assertEquals(2, cache.size());
        assertEquals("new", cache.get(1), "Existing key should be updated with new value");
        assertEquals("two", cache.get(2));
    }

//     @Test
//     void putAllRespectsCapacityAndKeepsMostRecentEntries() {
//         // GIVEN a cache with capacity 3
//         cache = new ThreadedLRUCacheStrategy<>(3, 50);
//         // LinkedHashMap guarantees iteration order
//         sourceMap = new LinkedHashMap<>();
//         sourceMap.put(1, "one");
//         sourceMap.put(2, "two");
//         sourceMap.put(3, "three");
//         sourceMap.put(4, "four");
//         sourceMap.put(5, "five");
//         // WHEN
//         cache.putAll(sourceMap);
//         // The cleanup task runs asynchronously after the configured delay (50 ms).
//         // Wait a little longer to guarantee it has executed.
//         Thread.sleep(120);
//         // THEN
//         assertEquals(3, cache.size(), "Cache size must never exceed its capacity");
//         // The three most recently inserted keys should remain
//         assertNull(cache.get(1), "Least recently used key should have been evicted");
//         assertNull(cache.get(2), "Least recently used key should have been evicted");
//         assertEquals("three", cache.get(3));
//         assertEquals("four", cache.get(4));
//         assertEquals("five", cache.get(5));
//     }

    @Test
    void putAllThrowsNPEWhenMapIsNull() {
        // GIVEN
        Map<Integer, String> nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(nullMap));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicPutAllProvider")
    void putAllBasicFunctionality(Map<Integer, String> input, Map<Integer, String> expected, String _description) {
        // GIVEN
        // (input map already prepared by the provider)
        // WHEN
        cache.putAll(input);
        // THEN
        assertEquals(expected.size(), cache.size(), "Cache size should match the number of entries inserted.");
        expected.forEach((k, v) -> assertEquals(v, cache.get(k), () -> "Cache should contain expected mapping for key " + k));
    }

    /* -------------------------------------------------
     *  Null key handling
     * ------------------------------------------------- */
    @Test
    void putAllThrowsNPEWhenMapContainsNullKey() {
        // GIVEN
        Map<Integer, String> mapWithNullKey = new HashMap<>();
        // raw type permits null key
        mapWithNullKey.put(null, "value1");
        // WHEN / THEN
        // The contract of ThreadedLRUCacheStrategy states that null keys are not allowed
        // and the underlying put() will throw NPE.
        assertThrows(NullPointerException.class, () -> cache.putAll(mapWithNullKey));
    }

    /* -------------------------------------------------
     *  Null value handling – cache supports null values
     * ------------------------------------------------- */
    @Test
    void putAllAcceptsNullValue() {
        // GIVEN
        sourceMap.put(1, null);
        // WHEN
        cache.putAll(sourceMap);
        // THEN
        assertEquals(1, cache.size());
        assertTrue(cache.containsKey(1));
        assertNull(cache.get(1), "Value stored for key 1 should be null");
    }

    /* -------------------------------------------------
     *  Overwrite existing entries
     * ------------------------------------------------- */
    @Test
    void putAllOverwritesExistingEntries() {
        // GIVEN – pre‑populate cache
        cache.put(1, "old1");
        cache.put(2, "old2");
        // Map to merge
        Map<Integer, String> merge = new HashMap<>();
        // overwrite
        merge.put(1, "new1");
        // new entry
        merge.put(3, "new3");
        // WHEN
        cache.putAll(merge);
        // THEN
        assertEquals(3, cache.size(), "Size should reflect one overwritten and one added entry.");
        assertEquals("new1", cache.get(1));
        assertEquals("old2", cache.get(2));
        assertEquals("new3", cache.get(3));
    }

    /* -------------------------------------------------
     *  Large bulk insertion
     * ------------------------------------------------- */
    @Test
    void putAllHandlesLargeMapBulkInsertion() {
        // GIVEN a map with 10 entries
        Map<Integer, String> largeMap = new LinkedHashMap<>();
        for (int i = 0; i < 10; i++) {
            largeMap.put(i, "v" + i);
        }
        // WHEN
        cache.putAll(largeMap);
        // THEN
        assertEquals(10, cache.size(), "Cache should contain all 10 entries");
        largeMap.forEach((k, v) -> assertEquals(v, cache.get(k)));
    }

    /* -------------------------------------------------
     *  Map whose entrySet contains a null element
     * ------------------------------------------------- */
    @Test
    void putAllThrowsNPEWhenEntrySetContainsNullEntry() {
        // GIVEN a custom map whose entrySet returns [null, validEntry]
        Map<Integer, String> badMap = new NullEntryMap<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(badMap));
    }

    /* -------------------------------------------------
     *  Map whose entrySet() returns null
     * ------------------------------------------------- */
    @Test
    void putAllThrowsNPEWhenEntrySetIsNull() {
        // GIVEN a custom map that returns null from entrySet()
        Map<Integer, String> nullSetMap = new NullEntrySetMap<>();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> cache.putAll(nullSetMap));
    }

    /* -------------------------------------------------
     *  Incompatible key type
     * ------------------------------------------------- */
    @Test
    void putAllThrowsClassCastExceptionForIncompatibleKey() {
        // GIVEN a cache expecting String keys
        ThreadedLRUCacheStrategy<String, String> stringCache = new ThreadedLRUCacheStrategy<>(5, 50);
        // raw map with an Integer key
        Map rawMap = new HashMap();
        rawMap.put(123, "value");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> stringCache.putAll(rawMap));
    }

    /* -------------------------------------------------
     *  Incompatible value type
     * ------------------------------------------------- */
    @Test
    void putAllThrowsClassCastExceptionForIncompatibleValue() {
        // GIVEN a cache expecting String values
        ThreadedLRUCacheStrategy<String, String> stringCache = new ThreadedLRUCacheStrategy<>(5, 50);
        // raw map with a correct String key but Integer value
        Map rawMap = new HashMap();
        rawMap.put("key", 999);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> stringCache.putAll(rawMap));
    }

    /* -------------------------------------------------
     *  Null key handling
     * ------------------------------------------------- */
    @Test
    void putAllAcceptsNullKey() {
        // GIVEN
        Map<Integer, String> mapWithNullKey = new HashMap<>();
        // raw type permits null key
        mapWithNullKey.put(null, "value1");
        // WHEN
        cache.putAll(mapWithNullKey);
        // THEN
        assertTrue(cache.containsKey(null), "Cache should contain the null key");
        assertEquals("value1", cache.get(null));
    }

    /* -------------------------------------------------
     *  Incompatible key type
     * ------------------------------------------------- */
    @Test
    void putAllAcceptsIncompatibleKey() {
        // GIVEN a cache expecting String keys
        ThreadedLRUCacheStrategy<String, String> stringCache = new ThreadedLRUCacheStrategy<>(5, 50);
        // raw map with an Integer key
        Map rawMap = new HashMap();
        rawMap.put(123, "value");
        // WHEN
        stringCache.putAll(rawMap);
        // THEN – the raw key is stored as is (the cache does not enforce type safety at runtime)
        assertTrue(stringCache.containsKey(123));
        assertEquals("value", stringCache.get(123));
    }

    /* -------------------------------------------------
     *  Incompatible value type
     * ------------------------------------------------- */
    @Test
    void putAllAcceptsIncompatibleValue() {
        // GIVEN a cache expecting String values
        ThreadedLRUCacheStrategy<String, String> stringCache = new ThreadedLRUCacheStrategy<>(5, 50);
        // raw map with a correct String key but Integer value
        Map rawMap = new HashMap();
        rawMap.put("key", 999);
        // WHEN
        stringCache.putAll(rawMap);
        // THEN – the raw value is stored as is
        assertTrue(stringCache.containsKey("key"));
        assertEquals(999, stringCache.get("key"));
    }
}