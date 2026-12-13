package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TrackingMap_size_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh backing map and a TrackingMap that wraps it before each test
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination
        trackingMap = null;
        backingMap = null;
    }

    // ---------- Basic functionality group ----------
//     private static Stream<Arguments> basicFunctionalityProvider() {
//         return Stream.of(// 1. newly created map – already covered, but kept for completeness
//         Arguments.of((Runnable) () -> {
//             // nothing to do, just check size
//         }, 0, "Newly created map should have size 0"), // 2. three puts
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("one", 1);
//             trackingMap.put("two", 2);
//             trackingMap.put("three", 3);
//         }, 3, "After three distinct puts size should be 3"), // 3. clear after puts
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("a", 1);
//             trackingMap.put("b", 2);
//             trackingMap.clear();
//         }, 0, "After clear size should be 0"), // 4. remove one of three entries
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("x", 10);
//             trackingMap.put("y", 20);
//             trackingMap.put("z", 30);
//             trackingMap.remove("y");
//         }, 2, "After removing one of three entries size should be 2"), // 5. setWrappedMap with two‑entry map
//         Arguments.of((Runnable) () -> {
//             Map<String, Integer> newMap = new HashMap<>();
//             newMap.put("p", 1);
//             newMap.put("q", 2);
//             trackingMap.setWrappedMap(newMap);
//         }, 2, "setWrappedMap with a map of two entries should report size 2"), // 6. putAll with five entries
//         Arguments.of((Runnable) () -> {
//             Map<String, Integer> five = new HashMap<>();
//             five.put("a", 1);
//             five.put("b", 2);
//             five.put("c", 3);
//             five.put("d", 4);
//             five.put("e", 5);
//             trackingMap.putAll(five);
//         }, 5, "putAll with five entries should result in size 5"), // 7. null key insertion (HashMap permits it)
//         Arguments.of((Runnable) () -> {
//             trackingMap.put(null, 42);
//         }, 1, "Inserting a null key should increase size to 1"));
//     }

    // ---------- Edge & advanced scenarios ----------
//     private static Stream<Arguments> edgeScenariosProvider() {
//         return Stream.of(// 1. duplicate key replacement
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("a", 1);
//             trackingMap.put("a", 2);
//         }, 1, "Replacing an existing key should not change size"), // 2. null value
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("a", null);
//         }, 1, "A key with a null value still counts towards size"), // 3. remove non‑existent key
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("x", 10);
//             trackingMap.put("y", 20);
//             trackingMap.remove("doesNotExist");
//         }, 2, "Removing a non‑existent key leaves size unchanged"), // 4. putAll merging with overlapping key
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("a", 1);
//             trackingMap.put("b", 2);
//             Map<String, Integer> extra = new HashMap<>();
//             extra.put("b", 3);
//             extra.put("c", 4);
//             trackingMap.putAll(extra);
//         }, 3, "putAll with overlapping keys should result in three unique keys"), // 5. putAll with empty map
//         Arguments.of((Runnable) () -> {
//             trackingMap.put("solo", 99);
//             trackingMap.putAll(Collections.emptyMap());
//         }, 1, "putAll with an empty map must not change size"), // 6. setWrappedMap to empty map
//         Arguments.of((Runnable) () -> {
//             Map<String, Integer> empty = new HashMap<>();
//             trackingMap.setWrappedMap(empty);
//         }, 0, "Replacing internal map with an empty map should yield size 0"), // 7. clear on already empty map
//         Arguments.of((Runnable) () -> {
//             trackingMap.clear();
//         }, 0, "clear on an empty map should keep size at 0"), // 8. large number of entries (1,000)
//         Arguments.of((Runnable) () -> {
//             for (int i = 0; i < 1000; i++) {
//                 trackingMap.put("k" + i, i);
//             }
//         }, 1000, "Inserting 1,000 distinct entries should report size 1000"));
//     }

    @Test
    void initialSizeIsZero() {
        assertEquals(0, trackingMap.size(), "A newly created TrackingMap should have size 0");
        assertTrue(trackingMap.isEmpty(), "A newly created TrackingMap should be empty");
    }

    @Test
    void sizeReflectsNumberOfPutEntries() {
        trackingMap.put("one", 1);
        trackingMap.put("two", 2);
        trackingMap.put("three", 3);
        assertEquals(3, trackingMap.size(), "Size should equal number of entries put into the map");
    }

    @Test
    void sizeDecreasesAfterRemove() {
        trackingMap.put("a", 10);
        trackingMap.put("b", 20);
        assertEquals(2, trackingMap.size());
        trackingMap.remove("a");
        assertEquals(1, trackingMap.size(), "Size should decrease after removing an entry");
    }

    @Test
    void sizeIsZeroAfterClear() {
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        assertEquals(2, trackingMap.size());
        trackingMap.clear();
        assertEquals(0, trackingMap.size(), "Size should be zero after clear()");
        assertTrue(trackingMap.isEmpty());
    }

    @Test
    void expungeUnusedWithoutAccessEmptiesMap() {
        trackingMap.put("alpha", 1);
        trackingMap.put("beta", 2);
        trackingMap.put("gamma", 3);
        // No get/containsKey calls → all keys are considered unused
        trackingMap.expungeUnused();
        assertEquals(0, trackingMap.size(), "All entries should be removed when none were accessed");
        assertTrue(trackingMap.isEmpty());
    }

    @Test
    void expungeUnusedKeepsAccessedEntries() {
        trackingMap.put("first", 1);
        trackingMap.put("second", 2);
        trackingMap.put("third", 3);
        // Access only "second"
        trackingMap.get("second");
        trackingMap.expungeUnused();
        assertEquals(1, trackingMap.size(), "Only the accessed entry should remain after expungeUnused()");
        assertEquals(2, trackingMap.get("second"));
        assertTrue(trackingMap.containsKey("second"));
    }

    @Test
    void sizeReflectsDirectChangesToBackingMap() {
        // Directly manipulate the wrapped map
        Map<String, Integer> raw = trackingMap.getWrappedMap();
        raw.put("rawKey1", 111);
        raw.put("rawKey2", 222);
        assertEquals(2, trackingMap.size(), "Size should reflect changes made directly to the wrapped map");
        assertTrue(trackingMap.containsKey("rawKey1"));
        assertTrue(trackingMap.containsKey("rawKey2"));
    }

    @Test
    void sizeAfterMultipleAccessesAndExpunge() {
        trackingMap.put("k1", 10);
        trackingMap.put("k2", 20);
        trackingMap.put("k3", 30);
        trackingMap.put("k4", 40);
        // Access a subset repeatedly
        trackingMap.get("k2");
        trackingMap.containsKey("k2");
        trackingMap.get("k4");
        trackingMap.expungeUnused();
        assertEquals(2, trackingMap.size(), "Only accessed keys (k2, k4) should remain");
        assertTrue(trackingMap.containsKey("k2"));
        assertTrue(trackingMap.containsKey("k4"));
        assertFalse(trackingMap.containsKey("k1"));
        assertFalse(trackingMap.containsKey("k3"));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicFunctionalityProvider")
    void sizeBasicFunctionality(Runnable setup, int expectedSize, String description) {
        // Execute the scenario‑specific setup
        setup.run();
        // Verify size matches expectation
        assertEquals(expectedSize, trackingMap.size(), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeScenariosProvider")
    void sizeEdgeAndAdvancedScenarios(Runnable setup, int expectedSize, String description) {
        setup.run();
        assertEquals(expectedSize, trackingMap.size(), description);
    }

    // ---------- Exception scenarios ----------
    @Test
    void sizeThrowsWhenInternalMapIsNullViaReflection() throws Exception {
        // Force internalMap to null using reflection
        Field field = TrackingMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(trackingMap, null);
        assertThrows(NullPointerException.class, trackingMap::size, "Calling size() when internalMap is null should throw NullPointerException");
    }

    @Test
    void sizeThrowsAfterSetWrappedMapNull() {
        // setWrappedMap(null) is expected to make internalMap null
        trackingMap.setWrappedMap(null);
        assertThrows(NullPointerException.class, trackingMap::size, "Calling size() after setWrappedMap(null) should throw NullPointerException");
    }
}