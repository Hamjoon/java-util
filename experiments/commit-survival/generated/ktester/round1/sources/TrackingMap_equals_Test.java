package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class TrackingMap_equals_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> internalMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh internal map for each test and wrap it with TrackingMap.
        internalMap = new HashMap<>();
        internalMap.put("one", 1);
        internalMap.put("two", 2);
        trackingMap = new TrackingMap<>(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary.
        trackingMap = null;
        internalMap = null;
    }

    /**
     * Provides a stream of arguments for the parameterized equals test.
     * Each argument consists of:
     *   - a description (used as the display name)
     *   - an internal map that will be wrapped by TrackingMap
     *   - the "other" map to compare against (can be any Map implementation)
     *   - the expected boolean result of equals()
     */
    private static Stream<Arguments> equalsTestCases() {
        return Stream.of(// 1. Both maps empty
        Arguments.of("Both internal and other maps are empty", new HashMap<String, Object>(), new HashMap<String, Object>(), true), // 2. Singleton map equal
        Arguments.of("Both maps contain the same single entry", mapOf("key", "value"), Collections.singletonMap("key", "value"), true), // 3. Singleton map different key
        Arguments.of("Maps have same size but different keys", mapOf("key", "value"), Collections.singletonMap("otherKey", "value"), false), // 4. Two entries, same order
        Arguments.of("Both maps contain the same two entries (order does not matter)", mapOf("k1", "v1", "k2", "v2"), mapOf("k1", "v1", "k2", "v2"), true), // 5. Two entries, one different value
        Arguments.of("Same keys but a different value for one key", mapOf("k1", "v1", "k2", "v2"), mapOf("k1", "v1", "k2", "different"), false), // 6. TreeMap empty vs internal non‑empty
        Arguments.of("Supplied TreeMap is empty while internal map has entries", mapOf("one", 1, "two", 2), new TreeMap<String, Object>(), false), // 7. Internal two entries vs other three entries
        Arguments.of("Other map contains an extra entry", mapOf("k1", "v1", "k2", "v2"), mapOf("k1", "v1", "k2", "v2", "k3", "v3"), false), // 8. Internal empty vs other non‑empty
        Arguments.of("Internal map is empty while other map has one entry", new HashMap<String, Object>(), mapOf("onlyKey", "onlyValue"), false), // 9. Null key and null value
        Arguments.of("Both maps contain a single entry with null key and null value", mapOf(null, null), mapOf(null, null), true), //10. Null key with non‑null value
        Arguments.of("Both maps contain a null key mapped to a non‑null value", mapOf(null, "value"), mapOf(null, "value"), true), //11. Non‑null key with null value
        Arguments.of("Both maps contain a non‑null key with a null value", mapOf("key", null), mapOf("key", null), true), //12. Other map is another TrackingMap with same entries
        Arguments.of("Other map is a TrackingMap instance with identical entries", mapOf("a", "1", "b", "2"), new TrackingMap<>(mapOf("a", "1", "b", "2")), true), //13. LinkedHashMap with reverse insertion order
        Arguments.of("Order‑independent equality with LinkedHashMap (reverse order)", mapOf("k1", "v1", "k2", "v2"), linkedHashMapOf("k2", "v2", "k1", "v1"), true), //14. Different value types (String vs Integer)
        Arguments.of("Value type mismatch makes maps unequal", mapOf("k1", "v1", "k2", "v2"), mapOf("k1", 100, "k2", "v2"), false));
    }

    @Test
    void equals_ReturnsTrue_WhenOtherIsMapWithSameEntries() {
        // given
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        // when
        boolean result = trackingMap.equals(other);
        // then
        assertTrue(result, "TrackingMap should be equal to another Map with identical entries");
    }

    @Test
    void equals_ReturnsFalse_WhenOtherIsMapWithDifferentEntries() {
        // given
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        // different value
        other.put("two", 99);
        // when
        boolean result = trackingMap.equals(other);
        // then
        assertFalse(result, "TrackingMap should not be equal when the other Map differs");
    }

    @Test
    void equals_ReturnsFalse_WhenOtherIsNotAMap() {
        // given
        String notAMap = "I am not a map";
        // when
        boolean result = trackingMap.equals(notAMap);
        // then
        assertFalse(result, "TrackingMap should return false when compared with a non‑Map object");
    }

    @Test
    void equals_ReturnsFalse_WhenOtherIsNull() {
        // when
        boolean result = trackingMap.equals(null);
        // then
        assertFalse(result, "TrackingMap should return false when compared with null");
    }

    @Test
    void equals_ReturnsTrue_WhenBothMapsAreEmpty() {
        // given
        TrackingMap<String, Integer> emptyTrackingMap = new TrackingMap<>(new HashMap<>());
        Map<String, Integer> emptyOther = new HashMap<>();
        // when
        boolean result = emptyTrackingMap.equals(emptyOther);
        // then
        assertTrue(result, "Two empty maps should be considered equal");
    }

    /**
     * Parameterized test that iterates over the scenarios defined in {@link #equalsTestCases()}.
     *
     * @param description human‑readable description of the scenario
     * @param internal    the map that will be wrapped by {@link TrackingMap}
     * @param other       the map to compare against (may be any {@link Map} implementation)
     * @param expected    the expected result of {@code TrackingMap.equals(other)}
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("equalsTestCases")
    void equals_VariousScenarios(String description, Map<String, Object> internal, Map<String, Object> other, boolean expected) {
        // Re‑create the TrackingMap for each scenario to avoid cross‑test contamination.
        TrackingMap<String, Object> tm = new TrackingMap<>(internal);
        boolean result = tm.equals(other);
        assertEquals(expected, result, description);
    }

    /**
     * Creates a {@link HashMap} from a var‑args list of key/value pairs.
     * Example: {@code mapOf("a", 1, "b", 2)} creates a map with two entries.
     *
     * @param entries alternating keys and values; keys may be {@code null}
     * @return a populated {@link HashMap}
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> mapOf(Object... entries) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put((String) entries[i], entries[i + 1]);
        }
        return map;
    }

    /**
     * Creates a {@link LinkedHashMap} preserving insertion order,
     * useful for testing order‑independent equality.
     *
     * @param entries alternating keys and values
     * @return a populated {@link LinkedHashMap}
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> linkedHashMapOf(Object... entries) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put((String) entries[i], entries[i + 1]);
        }
        return map;
    }
}
