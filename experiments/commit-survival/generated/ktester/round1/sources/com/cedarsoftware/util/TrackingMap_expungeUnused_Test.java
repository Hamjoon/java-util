package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TrackingMap_expungeUnused_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real HashMap so we can inspect the contents after expungeUnused()
        backingMap = new HashMap<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        trackingMap = null;
        backingMap = null;
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the “retains only keys that were read” group
     * ------------------------------------------------------------- */
    private static Stream<Arguments> retainOnlyReadKeysProvider() {
        return Stream.of(// case 1 – keep a and c
        Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), setOf("a", "c"), mapOf(entry("a", 1), entry("c", 3)), "retain a and c"), // case 2 – empty read set => empty map
        Arguments.of(mapOf(entry("a", 1), entry("b", 2)), Collections.emptySet(), Collections.emptyMap(), "empty read set"), // case 3 – read set contains extra key d (not present)
        Arguments.of(mapOf(entry("a", 1), entry("b", 2)), setOf("a", "b", "d"), mapOf(entry("a", 1), entry("b", 2)), "extra key in read set"), // case 4 – original map empty, any read set => empty
        Arguments.of(Collections.emptyMap(), setOf("x", "y"), Collections.emptyMap(), "empty backing map"), // case 5 – null value retained when key is read
        Arguments.of(mapOf(entry("a", null)), setOf("a"), mapOf(entry("a", null)), "null value retained"));
    }

    /* -------------------------------------------------------------
     *  Helper utilities for readability
     * ------------------------------------------------------------- */
    private static <K, V> Map.Entry<K, V> entry(K k, V v) {
        return new AbstractMap.SimpleEntry<>(k, v);
    }

    @Test
    void expungeUnused_keepsOnlyKeysMarkedAsRead() {
        // GIVEN: we mark "a" and "c" as used via informAdditionalUsage
        Collection<String> usedKeys = Arrays.asList("a", "c");
        trackingMap.informAdditionalUsage(usedKeys);
        // WHEN: we expunge the unused entries
        trackingMap.expungeUnused();
        // THEN: only the used keys remain in the underlying map
        assertEquals(2, trackingMap.size(), "Map should contain exactly two entries after expunge");
        assertTrue(trackingMap.containsKey("a"));
        assertTrue(trackingMap.containsKey("c"));
        assertFalse(trackingMap.containsKey("b"));
        assertEquals(Integer.valueOf(1), trackingMap.get("a"));
        assertEquals(Integer.valueOf(3), trackingMap.get("c"));
    }

    @Test
    void expungeUnused_clearsMapWhenNoKeysAreMarkedAsRead() {
        // GIVEN: no keys have been marked as read (readKeys set is empty)
        // WHEN: we expunge the unused entries
        trackingMap.expungeUnused();
        // THEN: the underlying map should be empty
        assertTrue(trackingMap.isEmpty(), "Map should be empty after expunge with no read keys");
        assertEquals(0, trackingMap.size());
    }

    @ParameterizedTest(name = "expungeUnused {3}")
    @MethodSource("retainOnlyReadKeysProvider")
    void expungeUnused_retainsOnlyKeysThatWereRead(Map<String, Integer> initialMap, Set<String> readKeys, Map<String, Integer> expectedMap, String description) {
        // GIVEN: a TrackingMap built on a fresh copy of the supplied initial map
        backingMap.clear();
        backingMap.putAll(initialMap);
        trackingMap = new TrackingMap<>(backingMap);
        // mark the supplied keys as “read”
        trackingMap.informAdditionalUsage(readKeys);
        // WHEN
        trackingMap.expungeUnused();
        // THEN
        assertEquals(expectedMap.size(), trackingMap.size(), "Size mismatch after expungeUnused for case: " + description);
        assertEquals(expectedMap, trackingMap.getWrappedMap(), "Map contents differ after expungeUnused for case: " + description);
    }

    /* -------------------------------------------------------------
     *  Null‑key handling
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_retainsNullKeyWhenRead() {
        // GIVEN: map contains a null key
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put(null, 42);
        trackingMap = new TrackingMap<>(mutable);
        trackingMap.informAdditionalUsage(Collections.singleton(null));
        // WHEN
        trackingMap.expungeUnused();
        // THEN
        assertEquals(1, trackingMap.size());
        assertTrue(trackingMap.containsKey(null));
        assertEquals(Integer.valueOf(42), trackingMap.get(null));
    }

    @Test
    void expungeUnused_removesNullKeyWhenNotRead() {
        // GIVEN: map contains a null key but read set is empty
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put(null, 42);
        trackingMap = new TrackingMap<>(mutable);
        // no informAdditionalUsage call → readKeys empty
        // WHEN
        trackingMap.expungeUnused();
        // THEN
        assertTrue(trackingMap.isEmpty(), "Map should be empty after expunge when null key not read");
    }

    /* -------------------------------------------------------------
     *  Idempotence
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_isIdempotent() {
        // GIVEN
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        trackingMap = new TrackingMap<>(backingMap);
        trackingMap.informAdditionalUsage(Collections.singleton("a"));
        // first expunge
        trackingMap.expungeUnused();
        Map<String, Integer> afterFirst = new HashMap<>(trackingMap.getWrappedMap());
        // WHEN: expunge again
        trackingMap.expungeUnused();
        Map<String, Integer> afterSecond = new HashMap<>(trackingMap.getWrappedMap());
        // THEN
        assertEquals(mapOf(entry("a", 1)), afterFirst, "First expunge should leave only key a");
        assertEquals(afterFirst, afterSecond, "Second expunge must not change the map");
    }

    /* -------------------------------------------------------------
     *  readKeys collection must stay unchanged
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_doesNotAlterReadKeysSet() throws Exception {
        // GIVEN
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        trackingMap = new TrackingMap<>(backingMap);
        Set<String> originalReadKeys = new HashSet<>(Arrays.asList("a"));
        trackingMap.informAdditionalUsage(originalReadKeys);
        // capture readKeys via reflection before expunge
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> before = new HashSet<>((Set<String>) readKeysField.get(trackingMap));
        // WHEN
        trackingMap.expungeUnused();
        // capture after
        @SuppressWarnings("unchecked")
        Set<String> after = new HashSet<>((Set<String>) readKeysField.get(trackingMap));
        // THEN
        assertEquals(before, after, "readKeys set must remain unchanged after expungeUnused");
        assertTrue(after.contains("a"));
        assertFalse(after.contains("b"));
    }

    /* -------------------------------------------------------------
     *  All keys read – map unchanged
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_withAllKeysRead_keepsMapUnchanged() {
        // GIVEN
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        trackingMap = new TrackingMap<>(backingMap);
        trackingMap.informAdditionalUsage(setOf("a", "b"));
        // WHEN
        trackingMap.expungeUnused();
        // THEN
        assertEquals(2, trackingMap.size());
        assertEquals(mapOf(entry("a", 1), entry("b", 2)), trackingMap.getWrappedMap());
    }

    /* -------------------------------------------------------------
     *  No overlapping keys – map becomes empty
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_withNoOverlappingKeys_resultsInEmptyMap() {
        // GIVEN
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        trackingMap = new TrackingMap<>(backingMap);
        trackingMap.informAdditionalUsage(setOf("c", "d"));
        // WHEN
        trackingMap.expungeUnused();
        // THEN
        assertTrue(trackingMap.isEmpty(), "Map should be empty when no read keys overlap");
    }

    /* -------------------------------------------------------------
     *  NullPointerException when readKeys is null
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_throwsNPE_whenReadKeysIsNull() throws Exception {
        // GIVEN a normal map
        backingMap.put("x", 9);
        trackingMap = new TrackingMap<>(backingMap);
        // Force readKeys to null via reflection
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> trackingMap.expungeUnused(), "expungeUnused should throw NPE when readKeys is null");
    }

    /* -------------------------------------------------------------
     *  NullPointerException when internalMap is null
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_throwsNPE_whenInternalMapIsNull() throws Exception {
        // GIVEN a TrackingMap with a valid readKeys set
        trackingMap = new TrackingMap<>(new HashMap<>());
        trackingMap.informAdditionalUsage(setOf("any"));
        // Force internalMap to null via reflection
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> trackingMap.expungeUnused(), "expungeUnused should throw NPE when internalMap is null");
    }

    /* -------------------------------------------------------------
     *  UnsupportedOperationException for unmodifiable internal map
     * ------------------------------------------------------------- */
    @Test
    void expungeUnused_throwsUnsupportedOperation_whenInternalMapUnmodifiable() {
        // GIVEN an unmodifiable map
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("a", 1);
        mutable.put("b", 2);
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(mutable);
        trackingMap = new TrackingMap<>(unmodifiable);
        // read key a
        trackingMap.informAdditionalUsage(setOf("a"));
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.expungeUnused(), "expungeUnused should propagate UnsupportedOperationException from unmodifiable map");
    }

    @SafeVarargs
    private static <K, V> Map<K, V> mapOf(Map.Entry<K, V>... entries) {
        Map<K, V> map = new HashMap<>();
        for (Map.Entry<K, V> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
        return map;
    }

    @SafeVarargs
    private static <T> Set<T> setOf(T... elements) {
        return new HashSet<>(Arrays.asList(elements));
    }
}