package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TrackingMap_putAll_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real HashMap as the underlying map – this keeps the test simple
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test starts with a clean state
        trackingMap.clear();
        backingMap.clear();
    }

    /**
     * Provides the basic putAll scenarios:
     *   1. empty source map
     *   2. normal map with two entries
     *   3. map that overwrites an existing key and adds a new one
     *   4. map containing a null key and/or null value (HashMap permits both)
     *   5. source map is unmodifiable
     */
    private static Stream<Arguments> basicPutAllProvider() {
        return Stream.of(// 1. empty map – size stays 0
        Arguments.of(Collections.emptyMap(), 0, Map.of(), "Calling putAll with an empty map should not modify the TrackingMap."), // 2. regular map – two entries added
        Arguments.of(Map.of("key1", 1, "key2", 2), 2, Map.of("key1", 1, "key2", 2), "putAll should copy all entries from the supplied map into the TrackingMap."), // 3. overwrite existing key and add new key
        Arguments.of(new HashMap<String, Integer>() {

            {
                // will overwrite
                put("key1", 100);
                // new entry
                put("key3", 300);
            }
        }, 3, Map.of("key1", 100, "key2", 2, "key3", 300), "If the supplied map contains keys that already exist, their values should be overwritten while new keys are added."), // 4. map with null key and null value (HashMap permits both)
        Arguments.of(new HashMap<String, Integer>() {

            {
                put(null, null);
                put("key4", null);
            }
        }, 4, Map.of(null, null, "key4", null, "key1", 1, "key2", 2), "Both a null key and a null value are accepted and stored."), // 5. unmodifiable source map – should still work because we only read from it
        Arguments.of(Collections.unmodifiableMap(Map.of("fixed", 42)), 1, Map.of("fixed", 42), "putAll should work with an unmodifiable source map because it only reads from it."));
    }

    @Test
    void putAllAddsAllEntriesFromSourceMap() {
        // given
        Map<String, Integer> source = new HashMap<>();
        source.put("one", 1);
        source.put("two", 2);
        source.put("three", 3);
        // when
        trackingMap.putAll(source);
        // then
        assertEquals(3, trackingMap.size(), "TrackingMap should contain three entries after putAll");
        assertTrue(trackingMap.containsKey("one"));
        assertTrue(trackingMap.containsKey("two"));
        assertTrue(trackingMap.containsKey("three"));
        assertEquals(1, trackingMap.get("one"));
        assertEquals(2, trackingMap.get("two"));
        assertEquals(3, trackingMap.get("three"));
    }

    @Test
    void putAllWithEmptyMapLeavesTrackingMapUnchanged() {
        // given
        // pre‑populate with a known entry
        trackingMap.put("existing", 99);
        Map<String, Integer> empty = new HashMap<>();
        // when
        trackingMap.putAll(empty);
        // then
        assertEquals(1, trackingMap.size(), "Size should remain unchanged when putting an empty map");
        assertEquals(99, trackingMap.get("existing"));
    }

    @Test
    void putAllOverridesExistingKeys() {
        // given
        trackingMap.put("key", 10);
        Map<String, Integer> source = new HashMap<>();
        // same key, different value
        source.put("key", 20);
        // when
        trackingMap.putAll(source);
        // then
        assertEquals(1, trackingMap.size(), "Size should stay the same when overriding an existing key");
        assertEquals(20, trackingMap.get("key"), "Value should be overwritten by putAll");
    }

    @Test
    void constructorRejectsNullBackingMap() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("basicPutAllProvider")
    void putAll_BasicScenarios(Map<String, Integer> source, int expectedSizeAfter, Map<String, Integer> expectedContent, String description) {
        // pre‑populate trackingMap for the overwrite scenario
        if (source.containsKey("key1") && source.get("key1") == 100) {
            trackingMap.put("key1", 10);
            trackingMap.put("key2", 2);
        }
        // when
        trackingMap.putAll(source);
        // then
        assertEquals(expectedSizeAfter, trackingMap.size(), "Size after putAll does not match expectation.");
        // verify each expected entry is present with the correct value
        expectedContent.forEach((k, v) -> assertEquals(v, trackingMap.get(k), () -> "Entry for key '" + k + "' does not match expected value."));
        // ensure no unexpected keys are present
        assertEquals(new HashSet<>(expectedContent.keySet()), trackingMap.keySet(), "TrackingMap contains unexpected keys.");
    }

    @Test
    void putAll_NullReference_ThrowsNullPointerException() {
        // given
        Map<String, Integer> nullMap = null;
        // when / then
        assertThrows(NullPointerException.class, () -> trackingMap.putAll(nullMap), "Passing a null reference to putAll should result in NullPointerException.");
    }

    @Test
    void putAll_SourceMapIsDefensivelyCopied() {
        // given
        Map<String, Integer> source = new HashMap<>();
        source.put("temp", 999);
        // when
        trackingMap.putAll(source);
        // mutate source after the call
        source.put("temp", 111);
        source.put("newKey", 222);
        // then
        assertEquals(1, trackingMap.size(), "TrackingMap size should reflect only the entries at the time of putAll.");
        assertEquals(999, trackingMap.get("temp"), "Value should be the one captured during putAll, not the mutated one.");
        assertNull(trackingMap.get("newKey"), "New entries added to source after putAll must not appear in TrackingMap.");
    }

    @Test
    void putAll_SelfReference_NoChange() {
        // given
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        int originalSize = trackingMap.size();
        // when
        // TrackingMap implements Map, so this is legal
        trackingMap.putAll(trackingMap);
        // then
        assertEquals(originalSize, trackingMap.size(), "Putting the map into itself must not change its size.");
        assertEquals(1, trackingMap.get("a"));
        assertEquals(2, trackingMap.get("b"));
    }

    @Test
    void putAll_IncompatibleKeyType_ThrowsClassCastException() {
        // given a TrackingMap backed by a TreeMap<Integer, String>
        Map<Integer, String> treeBacking = new TreeMap<>();
        TrackingMap<Integer, String> intStringMap = new TrackingMap<>(treeBacking);
        // source map with String keys (wrong type)
        Map<String, String> source = Map.of("stringKey", "value");
        // when / then
        assertThrows(ClassCastException.class, () -> intStringMap.putAll((Map) source), "Supplying a map with incompatible key types must cause ClassCastException.");
    }

    @Test
    void putAll_NullKeyNotAllowedByUnderlyingMap_ThrowsNullPointerException() {
        // given a TrackingMap backed by a TreeMap (null keys are prohibited)
        Map<String, Integer> treeBacking = new TreeMap<>();
        TrackingMap<String, Integer> map = new TrackingMap<>(treeBacking);
        // source map containing a null key
        Map<String, Integer> source = new HashMap<>();
        source.put(null, 123);
        // when / then
        assertThrows(NullPointerException.class, () -> map.putAll(source), "Putting a map containing a null key into a TreeMap‑backed TrackingMap must throw NullPointerException.");
    }

    @Test
    void putAll_UnmodifiableBackingMap_ThrowsUnsupportedOperationException() {
        // given an unmodifiable backing map
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap<String, Integer> map = new TrackingMap<>(unmodifiable);
        Map<String, Integer> source = Map.of("k", 1);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> map.putAll(source), "Attempting to modify an unmodifiable backing map must throw UnsupportedOperationException.");
    }
}
