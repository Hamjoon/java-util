package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TrackingMap_values_Test {

    /**
     * The underlying map that {@link TrackingMap} delegates to.
     */
    private Map<String, Integer> underlyingMap;

    /**
     * The instance under test.
     */
    private TrackingMap<String, Integer> trackingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh underlying map for each test to guarantee isolation.
        underlyingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(underlyingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        underlyingMap.clear();
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// empty map
        Arguments.of("Empty map returns empty collection", Collections.emptyMap(), Collections.emptyList(), true, false), // two entries
        Arguments.of("Map with two entries contains both values", Map.of("k1", "apple", "k2", "banana"), List.of("apple", "banana"), false, false), // addition after first call (live view)
        Arguments.of("Live view reflects newly added entry", Map.of("k1", "apple", "k2", "banana"), List.of("apple", "banana", "cherry"), false, false), // unmodifiable addition test
        Arguments.of("Attempt to add via values collection throws", Map.of("k1", "val"), List.of("val"), false, true));
    }

    @Test
    @DisplayName("constructor throws IllegalArgumentException when supplied null map")
    void constructorRejectsNullMap() {
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new TrackingMap<String, Integer>(null));
        assertEquals("Cannot construct a TrackingMap() with null", ex.getMessage());
    }

    @Test
    @DisplayName("values() handles null values correctly")
    void valuesHandlesNullValue() {
        // given
        TrackingMap<String, String> mapWithNull = new TrackingMap<>(new HashMap<>());
        mapWithNull.put("nullKey", null);
        Collection<String> values = mapWithNull.values();
        // then
        assertEquals(1, values.size());
        assertTrue(values.contains(null), "Values collection must contain the null element");
    }

    // cases; kept separate from the explicit tests above for readability.
    @ParameterizedTest
    @MethodSource("basicBehaviorProvider")
    @DisplayName("basic values() behavior driven by parameters")
    void basicValuesBehavior(String description, Map<String, String> initial, List<String> expectedValues, boolean expectEmpty, boolean expectExceptionOnAdd) {
        // Setup map with supplied initial entries
        TrackingMap<String, String> map = new TrackingMap<>(new HashMap<>());
        if (initial != null) {
            map.putAll(initial);
        }
        // Obtain the live view before any further modifications
        Collection<String> values = map.values();
        // If the expected list contains values that are not yet present,
        // add them now to verify the "live view" behaviour.
        if (!expectEmpty && expectedValues.size() > map.size()) {
            for (String v : expectedValues) {
                if (!map.containsValue(v)) {
                    // generate a unique key for the missing value
                    String newKey = "autoKey_" + v + "_" + UUID.randomUUID();
                    map.put(newKey, v);
                }
            }
        }
        // Verify expected content
        if (expectEmpty) {
            assertTrue(values.isEmpty(), description);
        } else {
            assertEquals(expectedValues.size(), values.size(), description);
            assertTrue(values.containsAll(expectedValues), description);
        }
        // Verify that addition is unsupported when required
        if (expectExceptionOnAdd) {
            assertThrows(UnsupportedOperationException.class, () -> values.add("newValue"), description);
        }
    }
}
