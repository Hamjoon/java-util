package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;

class TrackingMap_clear_Test {

    private TrackingMap<String, Integer> trackingMap;

    private Map<String, Integer> backingMap;

    @BeforeEach
    void setupBeforeEach() {
        // Use a real HashMap as the delegate – no mocking needed because we are testing
        // the behavior of TrackingMap itself, not the delegate implementation.
        backingMap = new HashMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        trackingMap = new TrackingMap<>(backingMap);
        // Access a key so that it appears in the read‑keys set.
        trackingMap.get("one");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        trackingMap = null;
        backingMap = null;
    }

    @Test
    void clear_ShouldEmptyUnderlyingMapAndReadKeys() {
        // Preconditions: map contains two entries and one key has been read.
        assertEquals(2, trackingMap.size(), "Pre‑condition: map should contain 2 entries");
        assertTrue(trackingMap.keysUsed().contains("one"), "Pre‑condition: 'one' should be recorded as read");
        assertFalse(trackingMap.keysUsed().contains("two"), "Pre‑condition: 'two' should not be recorded as read");
        // Exercise
        trackingMap.clear();
        // Verify that the underlying map is empty.
        assertEquals(0, trackingMap.size(), "After clear, map size should be 0");
        assertTrue(trackingMap.isEmpty(), "After clear, map should report empty");
        // Verify that the read‑keys set has been cleared.
        assertTrue(trackingMap.keysUsed().isEmpty(), "After clear, keysUsed() should be empty");
    }

    @Test
    void clear_OnAlreadyEmptyMap_ShouldRemainEmptyAndNotThrow() {
        // Arrange: start with an empty map.
        // make sure it's empty
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty(), "Map should be empty before second clear");
        // Act & Assert: second clear should not throw and map stays empty.
        assertDoesNotThrow(() -> trackingMap.clear(), "Calling clear on an already empty map should not throw");
        assertTrue(trackingMap.isEmpty(), "Map should remain empty after clear");
        assertTrue(trackingMap.keysUsed().isEmpty(), "Read‑keys set should remain empty after clear");
    }

    @Test
    void clear_AfterPartialReadAndRemoval_ShouldEmptyBothStructures() {
        // Add extra entries and read a subset.
        trackingMap.put("three", 3);
        trackingMap.put("four", 4);
        // record "two"
        trackingMap.get("two");
        // Remove some keys directly.
        trackingMap.remove("three");
        trackingMap.remove("four");
        // Preconditions
        // "one" and "two"
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.keysUsed().containsAll(Set.of("one", "two")));
        // Exercise
        trackingMap.clear();
        // Verify both map and read‑keys are empty.
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_ThenPutNewEntry_ShouldAcceptNewDataAndLeaveReadKeysEmpty() {
        // Clear first.
        trackingMap.clear();
        // Put a new entry.
        trackingMap.put("newKey", 42);
        // Verify map state.
        assertEquals(1, trackingMap.size());
        assertEquals(42, trackingMap.get("newKey"));
        // No reads have occurred yet, so keysUsed should still be empty.
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_AfterInformAdditionalUsage_WithCollection() {
        // Record a read on "one".
        trackingMap.get("one");
        // Inform additional usage for the other key.
        trackingMap.informAdditionalUsage(Collections.singleton("two"));
        // Preconditions
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.keysUsed().containsAll(Set.of("one", "two")));
        // Exercise
        trackingMap.clear();
        // Verify both structures cleared.
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_AfterInformAdditionalUsage_WithAnotherTrackingMap() {
        // Second map (independent).
        Map<String, Integer> secondBacking = new HashMap<>();
        TrackingMap<String, Integer> secondMap = new TrackingMap<>(secondBacking);
        secondMap.put("alpha", 100);
        // read something in second map
        secondMap.get("alpha");
        // First map: read one key.
        trackingMap.get("one");
        // Inform additional usage from the second map.
        trackingMap.informAdditionalUsage(secondMap);
        // Preconditions
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.keysUsed().contains("one"));
        // The second map's read keys are also considered used.
        assertTrue(trackingMap.keysUsed().contains("alpha"));
        // Exercise
        trackingMap.clear();
        // Verify first map cleared irrespective of second map.
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
        // Ensure second map is untouched.
        assertEquals(1, secondMap.size());
        assertFalse(secondMap.isEmpty());
    }

    @Test
    void clear_AfterPutAll_ShouldEmptyMapAndReadKeys() {
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 10);
        source.put("b", 20);
        source.put("c", 30);
        // start clean
        trackingMap.clear();
        trackingMap.putAll(source);
        // No reads yet, keysUsed should be empty.
        assertTrue(trackingMap.keysUsed().isEmpty());
        // Exercise
        trackingMap.clear();
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_AfterExpungeUnused_ShouldEmptyMapAndReadKeys() {
        // Populate and read a subset.
        trackingMap.put("three", 3);
        trackingMap.put("four", 4);
        // read "one"
        trackingMap.get("one");
        // read "three"
        trackingMap.get("three");
        // expungeUnused should remove entries never read ("two" and "four").
        trackingMap.expungeUnused();
        // Preconditions
        // "one" and "three"
        assertEquals(2, trackingMap.size());
        assertTrue(trackingMap.keysUsed().containsAll(Set.of("one", "three")));
        // Exercise
        trackingMap.clear();
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_Idempotence_MultipleCallsOnEmptyMap() {
        // first clear, map already empty after @BeforeEach clear
        trackingMap.clear();
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
        // Second clear should be a no‑op and not throw.
        assertDoesNotThrow(() -> trackingMap.clear());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_WithNullKeyAndNullValueEntries_ShouldEmptyMapAndReadKeys() {
        // Backing map that permits nulls.
        // start empty
        trackingMap.clear();
        trackingMap.put(null, null);
        trackingMap.put("normal", 5);
        assertEquals(2, trackingMap.size());
        // Exercise
        trackingMap.clear();
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_AfterIteratorRemovalViaEntrySet_ShouldEmptyMapAndReadKeys() {
        // Populate more entries.
        trackingMap.put("three", 3);
        trackingMap.put("four", 4);
        // Remove all via iterator.
        Iterator<Map.Entry<String, Integer>> it = trackingMap.entrySet().iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        // Verify map is empty but readKeys may still contain previously read keys.
        assertEquals(0, trackingMap.size());
        assertTrue(trackingMap.isEmpty());
        // Exercise clear – should also clear readKeys.
        trackingMap.clear();
        assertTrue(trackingMap.keysUsed().isEmpty());
    }

    @Test
    void clear_DoesNotAffectExternalReferenceToWrappedMap() {
        Map<String, Integer> externalRef = trackingMap.getWrappedMap();
        // Populate via the tracking map.
        trackingMap.put("x", 100);
        trackingMap.put("y", 200);
        assertEquals(2, externalRef.size());
        // Clear through tracking map.
        trackingMap.clear();
        // The external reference should see the cleared state.
        assertEquals(0, externalRef.size());
        assertTrue(externalRef.isEmpty());
    }

    @Test
    void clear_WithNullInternalMap_ShouldThrowNullPointerException() throws Exception {
        // Use reflection to set internalMap to null.
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        assertThrows(NullPointerException.class, () -> trackingMap.clear(), "clear() should throw NPE when internalMap is null");
    }

    @Test
    void clear_WithNullReadKeys_ShouldThrowNullPointerException() throws Exception {
        // Use reflection to set readKeys to null.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, null);
        assertThrows(NullPointerException.class, () -> trackingMap.clear(), "clear() should throw NPE when readKeys is null");
    }

    @Test
    void clear_WithUnmodifiableInternalMap_ShouldThrowUnsupportedOperationException() throws Exception {
        // Wrap the backing map as unmodifiable and inject it.
        Map<String, Integer> unmod = Collections.unmodifiableMap(new HashMap<>(backingMap));
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, unmod);
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.clear(), "clear() should propagate UnsupportedOperationException from internalMap");
    }

    @Test
    void clear_WithUnmodifiableReadKeys_ShouldThrowUnsupportedOperationException() throws Exception {
        // Wrap a mutable set as unmodifiable and inject it.
        Set<String> unmodSet = Collections.unmodifiableSet(new HashSet<>(trackingMap.keysUsed()));
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, unmodSet);
        assertThrows(UnsupportedOperationException.class, () -> trackingMap.clear(), "clear() should propagate UnsupportedOperationException from readKeys");
    }

    @Test
    void clear_WithCustomMapThrowingOnClear_ShouldPropagateIllegalStateException() throws Exception {
        // Custom map that throws on clear().
        Map<String, Integer> throwingMap = new HashMap<String, Integer>() {

            @Override
            public void clear() {
                throw new IllegalStateException("custom clear failure");
            }
        };
        // Populate it so the map is not empty.
        throwingMap.put("a", 1);
        throwingMap.put("b", 2);
        // Inject via reflection.
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, throwingMap);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> trackingMap.clear(), "clear() should propagate IllegalStateException from custom map");
        assertEquals("custom clear failure", ex.getMessage());
    }

    @Test
    void clear_WithCustomSetThrowingOnClear_ShouldPropagateIllegalStateException() throws Exception {
        // Custom set that throws on clear().
        Set<String> throwingSet = new HashSet<String>() {

            @Override
            public void clear() {
                throw new IllegalStateException("custom set clear failure");
            }
        };
        // Record a read to ensure the set is used.
        trackingMap.get("one");
        // Inject via reflection.
        Field readKeysField = TrackingMap.class.getDeclaredField("readKeys");
        readKeysField.setAccessible(true);
        readKeysField.set(trackingMap, throwingSet);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> trackingMap.clear(), "clear() should propagate IllegalStateException from custom set");
        assertEquals("custom set clear failure", ex.getMessage());
    }
}
