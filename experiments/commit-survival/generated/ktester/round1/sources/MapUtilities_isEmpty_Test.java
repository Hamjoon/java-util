package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapUtilities_isEmpty_Test {

    /**
     * A map that will be reused for the "empty" case.
     */
    private Map<String, Integer> emptyMap;

    /**
     * A map that will be reused for the "non‑empty" case.
     */
    private Map<String, Integer> nonEmptyMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise fresh map instances before each test to avoid cross‑test contamination.
        emptyMap = new HashMap<>();
        nonEmptyMap = new HashMap<>();
        nonEmptyMap.put("one", 1);
        nonEmptyMap.put("two", 2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent.
        emptyMap = null;
        nonEmptyMap = null;
    }

    /**
     * Provides a stream of arguments for the generic isEmpty tests.
     *
     * Each argument consists of:
     *   1. The map instance to test.
     *   2. The expected boolean result.
     *
     * The maps are built directly in Java (no reflection needed) to match the
     * JSON descriptions.
     */
    private static Stream<Arguments> provideMapsForIsEmpty() {
        // 1. null map – already covered by a dedicated test, but we include it here for completeness.
        Map<?, ?> nullMap = null;
        // 2. empty HashMap
        Map<String, Integer> empty = new HashMap<>();
        // 3. map with a single entry
        Map<String, String> singleEntry = new HashMap<>();
        singleEntry.put("key1", "value1");
        // 4. unmodifiable empty map
        Map<String, Integer> unmodifiableEmpty = Collections.emptyMap();
        // 5. unmodifiable non‑empty map
        Map<String, Integer> mutable = new HashMap<>();
        mutable.put("a", 1);
        Map<String, Integer> unmodifiableNonEmpty = Collections.unmodifiableMap(mutable);
        // 6. map containing a null key
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "value");
        // 7. map containing a null value
        Map<String, String> nullValueMap = new HashMap<>();
        nullValueMap.put("key", null);
        // 8. LinkedHashMap with multiple entries
        Map<String, Integer> linkedHashMapWithEntries = new LinkedHashMap<>();
        linkedHashMapWithEntries.put("first", 1);
        linkedHashMapWithEntries.put("second", 2);
        // 9. Custom AbstractMap delegating to a populated HashMap (non‑empty)
        Map<String, Integer> customNonEmpty = new AbstractMap<String, Integer>() {

            private final Map<String, Integer> delegate = new HashMap<>();

            {
                delegate.put("x", 10);
            }

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return delegate.entrySet();
            }
        };
        // 10. Custom AbstractMap that reports an empty entry set (empty)
        Map<String, Integer> customEmpty = new AbstractMap<String, Integer>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Collections.emptySet();
            }
        };
        return Stream.of(Arguments.of(nullMap, true, "null map"), Arguments.of(empty, true, "empty HashMap"), Arguments.of(singleEntry, false, "map with one entry"), Arguments.of(unmodifiableEmpty, true, "unmodifiable empty map"), Arguments.of(unmodifiableNonEmpty, false, "unmodifiable non‑empty map"), Arguments.of(nullKeyMap, false, "map with null key"), Arguments.of(nullValueMap, false, "map with null value"), Arguments.of(linkedHashMapWithEntries, false, "LinkedHashMap with entries"), Arguments.of(customNonEmpty, false, "custom AbstractMap delegating to populated map"), Arguments.of(customEmpty, true, "custom AbstractMap reporting empty entry set"));
    }

    @Test
    @DisplayName("isEmpty returns true when the map reference is null")
    void testIsEmptyWithNullMap() {
        // given
        Map<?, ?> map = null;
        // when
        boolean result = MapUtilities.isEmpty(map);
        // then
        assertTrue(result, "isEmpty should return true for a null map");
    }

    @Test
    @DisplayName("isEmpty returns true for an empty map")
    void testIsEmptyWithEmptyMap() {
        // given
        // freshly created empty map
        Map<String, Integer> map = emptyMap;
        // when
        boolean result = MapUtilities.isEmpty(map);
        // then
        assertTrue(result, "isEmpty should return true for an empty map");
    }

    @Test
    @DisplayName("isEmpty returns false for a map that contains entries")
    void testIsEmptyWithNonEmptyMap() {
        // given
        // map with two entries
        Map<String, Integer> map = nonEmptyMap;
        // when
        boolean result = MapUtilities.isEmpty(map);
        // then
        assertFalse(result, "isEmpty should return false for a map that has entries");
    }

    @Test
    @DisplayName("isEmpty works with different Map implementations")
    void testIsEmptyWithVariousMapImplementations() {
        // given
        Map<String, String> linkedHashMap = new LinkedHashMap<>();
        Map<Integer, Set<String>> hashMapOfSets = new HashMap<>();
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        hashMapOfSets.put(1, set);
        // when / then
        assertTrue(MapUtilities.isEmpty(linkedHashMap), "LinkedHashMap with no entries should be considered empty");
        assertFalse(MapUtilities.isEmpty(hashMapOfSets), "Map containing a non‑empty Set should not be considered empty");
    }

    @ParameterizedTest(name = "isEmpty should return {1} for {2}")
    @MethodSource("provideMapsForIsEmpty")
    void testIsEmptyParameterized(Map<?, ?> map, boolean expected, String description) {
        // when
        boolean result = MapUtilities.isEmpty(map);
        // then
        assertEquals(expected, result, () -> "isEmpty returned " + result + " for case: " + description);
    }

    @Test
    @DisplayName("isEmpty propagates RuntimeException thrown by map.isEmpty()")
    void testIsEmptyPropagatesRuntimeException() {
        // given: a custom map whose isEmpty() deliberately throws
        Map<String, Integer> throwingMap = new AbstractMap<String, Integer>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Collections.emptySet();
            }

            @Override
            public boolean isEmpty() {
                throw new RuntimeException("isEmpty failure");
            }
        };
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapUtilities.isEmpty(throwingMap), "Expected RuntimeException to propagate from map.isEmpty()");
        assertEquals("isEmpty failure", ex.getMessage(), "Exception message should match the one thrown by the map implementation");
    }
}