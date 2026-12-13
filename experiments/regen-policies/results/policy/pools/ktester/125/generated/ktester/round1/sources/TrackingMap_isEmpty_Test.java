package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@DisplayName("TrackingMap.isEmpty() behaviour")
class TrackingMap_isEmpty_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    /**
     * Executed before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the underlying map – it is sufficient for the
        // isEmpty() contract and does not require any external libraries.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    /**
     * Executed after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared so that a failing test does not affect the next one.
        trackingMap.clear();
    }

    private static Stream<Arguments> initialStateProvider() {
        return Stream.of(Arguments.of("newly created TrackingMap wrapping an empty HashMap", Collections.emptyMap(), true), Arguments.of("TrackingMap constructed with a pre‑populated map (one entry)", Collections.singletonMap("key1", 1), false));
    }

    private static Stream<Arguments> afterOperationsProvider() {
        return Stream.of(// put a single entry → not empty
        Arguments.of("After putting a single entry into an initially empty TrackingMap", Collections.emptyMap(), List.of(Map.of("action", "put", "key", "A", "value", 10)), false), // put then remove same key → empty
        Arguments.of("Putting a key and then removing the same key leaves the map empty", Collections.emptyMap(), List.of(Map.of("action", "put", "key", "B", "value", 20), Map.of("action", "remove", "key", "B")), true), // putAll multiple entries → not empty
        Arguments.of("putAll with multiple entries creates a non‑empty map", Collections.emptyMap(), List.of(Map.of("action", "putAll", "entries", Map.of("x", 1, "y", 2, "z", 3))), false), // clear after pre‑populated map → empty
        Arguments.of("Calling clear() on a map that previously contained entries empties it", Map.of("k1", 1, "k2", 2), List.of(Map.of("action", "clear")), true));
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly created TrackingMap")
    void newlyCreatedMapIsEmpty() {
        assertTrue(trackingMap.isEmpty(), "A brand‑new TrackingMap should be empty");
        assertEquals(0, trackingMap.size(), "Size should be zero for an empty map");
    }

    @Test
    @DisplayName("isEmpty() returns true after putting entries and expunging unused ones")
    void putThenExpungeUnusedLeavesMapEmpty() {
        trackingMap.put("a", 1);
        trackingMap.put("b", 2);
        // No key has been accessed, so expungeUnused() should remove everything.
        trackingMap.expungeUnused();
        assertTrue(trackingMap.isEmpty(), "Map should be empty after expunging unused entries");
        assertEquals(0, trackingMap.size(), "Size should be zero after expungeUnused");
    }

    @Test
    @DisplayName("isEmpty() returns false when at least one entry was accessed")
    void accessedKeyPreventsExpunge() {
        trackingMap.put("x", 10);
        trackingMap.put("y", 20);
        // Access one key – this marks it as used.
        trackingMap.get("x");
        trackingMap.expungeUnused();
        assertFalse(trackingMap.isEmpty(), "Map should not be empty because 'x' was accessed");
        assertEquals(1, trackingMap.size(), "Only the accessed entry should remain");
        assertEquals(10, trackingMap.get("x"));
    }

    @Test
    @DisplayName("isEmpty() reflects the state after clear()")
    void clearMakesMapEmpty() {
        trackingMap.put("k1", 100);
        trackingMap.put("k2", 200);
        // Ensure map is not empty before clearing.
        assertFalse(trackingMap.isEmpty(), "Map should not be empty before clear");
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map should be empty after clear()");
        assertEquals(0, trackingMap.size(), "Size should be zero after clear");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing all entries individually")
    void removeAllEntriesOneByOne() {
        trackingMap.put("p", 5);
        trackingMap.put("q", 6);
        trackingMap.put("r", 7);
        // Remove each key.
        trackingMap.remove("p");
        trackingMap.remove("q");
        trackingMap.remove("r");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after all entries are removed");
        assertEquals(0, trackingMap.size(), "Size should be zero after removals");
    }

    @Test
    @DisplayName("isEmpty() works correctly when underlying map is empty but keys have been accessed")
    void accessNonExistentKeyDoesNotCreateEntry() {
        // Access a key that does not exist – it should be recorded as used but not added.
        trackingMap.containsKey("nonexistent");
        trackingMap.expungeUnused();
        // No entry should have been added, therefore the map stays empty.
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after accessing a non‑existent key");
        assertEquals(0, trackingMap.size(), "Size should stay zero");
    }

    /**
     * Test the initial state of a TrackingMap built from a supplied backing map.
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>empty backing map → {@code isEmpty()} must be {@code true}</li>
     *   <li>pre‑populated backing map → {@code isEmpty()} must be {@code false}</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("initialStateProvider")
    @DisplayName("isEmpty() – initial state")
    void isEmpty_initialState(String description, Map<String, Integer> initialMap, boolean expected) {
        // Build a TrackingMap with the supplied initial map.
        TrackingMap<String, Integer> map = new TrackingMap<>(initialMap);
        assertEquals(expected, map.isEmpty(), () -> "Expected isEmpty() to be " + expected + " for: " + description);
    }

    /**
     * Test {@code isEmpty()} after a series of operations.
     *
     * <p>The operations are described in the JSON test data and include
     * {@code put}, {@code remove}, {@code putAll} and {@code clear}.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterOperationsProvider")
    @DisplayName("isEmpty() – after a sequence of operations")
    void isEmpty_afterOperations(String description, Map<String, Integer> initialMap, List<Map<String, Object>> operations, boolean expected) {
        TrackingMap<String, Integer> map = new TrackingMap<>(initialMap);
        // Apply each operation in order.
        for (Map<String, Object> op : operations) {
            String action = (String) op.get("action");
            switch(action) {
                case "put":
                    @SuppressWarnings("unchecked")
                    String key = (String) op.get("key");
                    Integer value = (Integer) op.get("value");
                    map.put(key, value);
                    break;
                case "remove":
                    map.remove((String) op.get("key"));
                    break;
                case "putAll":
                    @SuppressWarnings("unchecked")
                    Map<String, Integer> entries = (Map<String, Integer>) op.get("entries");
                    map.putAll(entries);
                    break;
                case "clear":
                    map.clear();
                    break;
                default:
                    fail("Unsupported action in test data: " + action);
            }
        }
        assertEquals(expected, map.isEmpty(), () -> "After operations, expected isEmpty() to be " + expected + " for: " + description);
    }

    @Test
    @DisplayName("isEmpty() throws NullPointerException when internalMap is null")
    void isEmpty_nullInternalMap_throwsNPE() throws Exception {
        // Construct a normal TrackingMap first.
        TrackingMap<String, Integer> map = new TrackingMap<>(new HashMap<>());
        // Use reflection to set the final field 'internalMap' to null.
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // The call should now throw NPE because the delegate map is null.
        assertThrows(NullPointerException.class, map::isEmpty, "Calling isEmpty() when internalMap is null must throw NullPointerException");
    }

    @Test
    @DisplayName("isEmpty() propagates UnsupportedOperationException from backing map")
    void isEmpty_unsupportedOperation_propagatesException() {
        // Create a mock Map that throws UnsupportedOperationException on isEmpty().
        @SuppressWarnings("unchecked")
        Map<String, Integer> throwingMap = Mockito.mock(Map.class);
        Mockito.when(throwingMap.isEmpty()).thenThrow(new UnsupportedOperationException("isEmpty not supported"));
        // Wrap the mock with TrackingMap.
        TrackingMap<String, Integer> map = new TrackingMap<>(throwingMap);
        // The exception should be propagated unchanged.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, map::isEmpty, "TrackingMap.isEmpty() must propagate UnsupportedOperationException from the delegate map");
        assertEquals("isEmpty not supported", ex.getMessage());
    }
}
