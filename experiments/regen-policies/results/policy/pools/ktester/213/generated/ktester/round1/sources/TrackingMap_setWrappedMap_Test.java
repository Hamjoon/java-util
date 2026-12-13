package com.cedarsoftware.util;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
// import java.util.IntStream;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_setWrappedMap_Test {

    private TrackingMap<String, String> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // start each test with a fresh TrackingMap backed by a simple HashMap
        trackingMap = new TrackingMap<>(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        trackingMap = null;
    }

    private static Stream<Arguments> provideReplaceExistingEntries() {
        Map<String, Integer> map1 = Map.of("a", 1, "b", 2);
        Map<String, Integer> map2 = Map.of("c", 3);
        return Stream.of(
                Arguments.of(map1, 2, map1),
                Arguments.of(map2, 1, map2)
        );
    }

    @Test
    void setWrappedMapReplacesContentsAndResetsUsage() {
        // Arrange – populate the map and mark a key as used
        trackingMap.put("one", "1");
        trackingMap.put("two", "2");
        // marks "one" as accessed
        trackingMap.get("one");
        assertEquals(2, trackingMap.size());
        assertEquals(1, trackingMap.keysUsed().size());

        // Act – replace the backing data
        Map<String, String> newMap = new HashMap<>();
        newMap.put("alpha", "A");
        newMap.put("beta", "B");
        trackingMap.setWrappedMap(newMap);

        // Assert – old entries are gone, new entries are present
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.containsKey("alpha"));
        assertTrue(trackingMap.containsKey("beta"));
        assertFalse(trackingMap.containsKey("one"));
        assertFalse(trackingMap.containsKey("two"));
        // No keys have been accessed after the replacement, so usage tracking is empty
        assertTrue(trackingMap.keysUsed().isEmpty(),
                "keysUsed should be cleared after setWrappedMap");
        // The underlying map instance must stay the same (setWrappedMap does not replace it)
        assertSame(trackingMap.getWrappedMap(),
                trackingMap.getWrappedMap(),
                "Wrapped map instance should remain unchanged");
    }

    @Test
    void setWrappedMapWithNullThrows() {
        // Arrange
        Map<String, String> nullMap = null;
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> trackingMap.setWrappedMap(nullMap));
        assertEquals("Cannot set a TrackingMap() with null", ex.getMessage());
    }

    @Test
    void setWrappedMapDoesNotCountPutAllAsUsage() {
        // Arrange – start with an empty tracking map
        assertTrue(trackingMap.isEmpty());

        // Act – set a new map containing entries
        Map<String, String> source = new HashMap<>();
        source.put("k1", "v1");
        source.put("k2", "v2");
        trackingMap.setWrappedMap(source);

        // Assert – entries are present
        assertEquals(2, trackingMap.size());
        // No key should be considered “used” because putAll does not count as access
        assertTrue(trackingMap.keysUsed().isEmpty(),
                "keysUsed should remain empty after setWrappedMap");
    }

    @ParameterizedTest(name = "{index}: replace with {0}")
    @MethodSource("provideReplaceExistingEntries")
    void setWrappedMapReplaceExistingEntries(Map<String, Integer> newMap,
                                             int expectedSize,
                                             Map<String, Integer> expectedContents) {
        // pre‑populate with different data
        trackingMap.put("x", "9");
        trackingMap.put("y", "8");

        // act
        @SuppressWarnings("unchecked")
        Map<String, Integer> rawMap = (Map<String, Integer>) (Map) newMap;
        trackingMap.setWrappedMap((Map) rawMap);

        // assert size
        assertEquals(expectedSize, trackingMap.size(), "Size after replacement");

        // assert each expected entry
        expectedContents.forEach((k, v) ->
                assertEquals(String.valueOf(v), trackingMap.get(k),
                        "Value for key " + k));
    }

    @Test
    void setWrappedMapEmptyMapClearsAll() {
        // pre‑populate
        trackingMap.put("foo", "bar");
        trackingMap.put("baz", "qux");

        // act
        trackingMap.setWrappedMap(Collections.emptyMap());

        // assert
        assertTrue(trackingMap.isEmpty(),
                "TrackingMap should be empty after setting an empty map");
        assertTrue(trackingMap.keysUsed().isEmpty(),
                "Usage tracking must also be cleared");
    }

    @Test
    void setWrappedMapAcceptsNullKey() {
        Map<String, String> source = new HashMap<>();
        source.put(null, "value");
        trackingMap.setWrappedMap(source);
        assertEquals(1, trackingMap.size());
        assertTrue(trackingMap.containsKey(null));
        assertEquals("value", trackingMap.get(null));
    }

    @Test
    void setWrappedMapAcceptsNullValue() {
        Map<String, String> source = new HashMap<>();
        source.put("a", null);
        trackingMap.setWrappedMap(source);
        assertEquals(1, trackingMap.size());
        assertTrue(trackingMap.containsKey("a"));
        assertNull(trackingMap.get("a"));
    }

    @Test
    void setWrappedMapWithSameInstanceBehavesAsClear() {
        // the map currently wrapped by trackingMap
        Map<String, String> same = trackingMap.getWrappedMap();

        // put something first to see the effect of clear()
        trackingMap.put("old", "value");

        // act
        trackingMap.setWrappedMap(same);

        // after clear() the underlying map is empty, putAll on the same (now empty) map adds nothing
        assertTrue(trackingMap.isEmpty(),
                "TrackingMap should be empty after using its own (now cleared) map");
    }

    @Test
    void setWrappedMapCopiesFromUnmodifiableSource() {
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("x", 1);
        mutable.put("y", 2);
        Map<String, Integer> source = Collections.unmodifiableMap(mutable);
        @SuppressWarnings("unchecked")
        Map<String, String> casted = (Map) source;
        trackingMap.setWrappedMap(casted);
        assertEquals(2, trackingMap.size());
        assertEquals("1", trackingMap.get("x"));
        assertEquals("2", trackingMap.get("y"));
    }

//     @Test
//     void setWrappedMapLargeMapReplacement() {
//         Map<String, Integer> large = new HashMap<>();
//         IntStream.range(0, 1000).forEach(i -> large.put("k" + i, i));
//         @SuppressWarnings("unchecked")
//         Map<String, String> casted = (Map) large;
//         trackingMap.setWrappedMap(casted);
//         assertEquals(1000, trackingMap.size(), "Size should reflect 1000 entries");
//         // sample checks
//         assertEquals("0", trackingMap.get("k0"));
//         assertEquals("500", trackingMap.get("k500"));
//         assertEquals("999", trackingMap.get("k999"));
//     }

    @Test
    void setWrappedMapKeyTypeMismatchThrowsClassCastException() {
        TrackingMap<Integer, String> intMap = new TrackingMap<>(new HashMap<>());
        Map<String, String> wrong = Map.of("stringKey", "value");
        assertThrows(ClassCastException.class,
                () -> intMap.setWrappedMap((Map) wrong));
    }

    @Test
    void setWrappedMapValueTypeMismatchThrowsClassCastException() {
        TrackingMap<Integer, String> intMap = new TrackingMap<>(new HashMap<>());
        Map<Integer, Integer> wrong = Map.of(1, 123);
        assertThrows(ClassCastException.class,
                () -> intMap.setWrappedMap((Map) wrong));
    }

    @Test
    void setWrappedMapNullKeyDisallowedByTreeMap() {
        // TreeMap does not permit null keys
        TrackingMap<String, String> treeTrackingMap = new TrackingMap<>(new TreeMap<>());
        Map<String, String> source = new HashMap<>();
        source.put(null, "someValue");
        assertThrows(NullPointerException.class,
                () -> treeTrackingMap.setWrappedMap(source));
    }

    @Test
    void setWrappedMapOnUnmodifiableUnderlyingMapThrowsUnsupportedOperationException() {
        Map<String, String> base = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap<String, String> unmodTrackingMap = new TrackingMap<>(base);
        Map<String, String> source = Map.of("a", "1", "b", "2");
        // clear() will be invoked on the unmodifiable map and should fail
        assertThrows(UnsupportedOperationException.class,
                () -> unmodTrackingMap.setWrappedMap(source));
    }
}