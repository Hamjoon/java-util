package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_clear_Test{

    /** The TrackingMap instance used in the tests. */
    private TrackingMap<String, String> trackingMap;

    /** A fresh backing map for each test. */
    private Map<String, String> backingMap;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple HashMap as the underlying storage.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        trackingMap = null;
        backingMap = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    /** 
     * Verify that {@code clear()} removes all entries from the wrapped map 
     * and also resets the set of keys that have been accessed.
     */
    @Test
    void clearRemovesAllEntriesAndReadKeys() {
        // given – populate the map and read a key
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        trackingMap.put("gamma", "C");

        // Access a key to make it part of the read‑keys set
        assertEquals("A", trackingMap.get("alpha"));

        // sanity check before clear
        assertEquals(3, trackingMap.size());
        assertFalse(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().contains("alpha"));
        assertEquals(1, trackingMap.keysUsed().size());

        // when – clear the map
        trackingMap.clear();

        // then – map is empty and no keys are recorded as used
        assertEquals(0, trackingMap.size(), "Map size should be zero after clear");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after clear");
        assertTrue(trackingMap.keysUsed().isEmpty(), "Read‑keys set should be empty after clear");
    }

    /**
     * Calling {@code clear()} on an already empty TrackingMap must not throw
     * and must leave the map in a consistent empty state.
     */
    @Test
    void clearOnEmptyMapIsNoOp() {
        // given – an empty map
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());

        // when – clear is invoked
        trackingMap.clear();

        // then – still empty and no keys used
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after clear");
        assertTrue(trackingMap.keysUsed().isEmpty(), "Read‑keys set should remain empty after clear");
    }

    /**
     * The {@code setWrappedMap} method is documented to call {@code clear()}
     * before swapping the underlying map. This test ensures that behaviour.
     */
    @Test
    void setWrappedMapInvokesClear() {
        // given – populate the map and record a read key
        trackingMap.put("one", "1");
        trackingMap.put("two", "2");
        trackingMap.get("one"); // marks "one" as read

        assertEquals(2, trackingMap.size());
        assertEquals(1, trackingMap.keysUsed().size());

        // when – replace the backing map
        Map<String, String> newBacking = new HashMap<>();
        newBacking.put("newKey", "newValue");
        trackingMap.setWrappedMap(newBacking);

        // then – the original entries are gone and read‑keys are cleared
        assertEquals(1, trackingMap.size(), "Only the entry from the new backing map should remain");
        assertTrue(trackingMap.containsKey("newKey"));
        assertFalse(trackingMap.containsKey("one"), "Old key should have been removed by clear()");
        assertTrue(trackingMap.keysUsed().isEmpty(), "Read‑keys set should be cleared by setWrappedMap()");
    }
}