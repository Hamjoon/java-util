package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_isEmpty_Test {

    /**
     * The map that backs the {@link SealableNavigableMap}.
     */
    private NavigableMap<String, Integer> backingMap;

    /**
     * The instance under test.
     */
    private SealableNavigableMap<String, Integer> sealableMap;

    /**
     * Supplier that reports the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * Mutable flag used by {@code sealedSupplier}.
     */
    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with the map un‑sealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use a concrete concurrent map that is null‑safe (the production code uses this).
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        // Create the SealableNavigableMap that delegates to the backing map.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state.
        backingMap.clear();
        sealingCleanup();
    }

    /**
     * Reset the fields to a clean state – used by {@link #teardownAfterEach()}.
     */
    private void sealingCleanup() {
        sealed = false;
        sealedSupplier = null;
        backingMap = null;
        sealableMap = null;
    }

    /**
     * Populate the map with the given entries (var‑args of key/value pairs).
     */
    private void putEntries(String... kv) {
        for (int i = 0; i < kv.length; i += 2) {
            sealableMap.put(kv[i], Integer.valueOf(kv[i + 1]));
        }
    }

    private static Stream<Arguments> bulkOperationProvider() {
        return Stream.of(Arguments.of("putAll with non‑empty map", (Runnable) () -> {
            Map<String, Integer> m = Map.of("k1", 1, "k2", 2);
            // using a fresh instance for each invocation
            SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new ConcurrentSkipListMap<>(), () -> false);
            map.putAll(m);
        }, false), Arguments.of("putAll with empty map", (Runnable) () -> {
            SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new ConcurrentSkipListMap<>(), () -> false);
            map.putAll(Collections.emptyMap());
        }, true), Arguments.of("entrySet().clear on populated map", (Runnable) () -> {
            SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new ConcurrentSkipListMap<>(), () -> false);
            map.put("x", 10);
            map.entrySet().clear();
        }, true));
    }

    @Test
    void isEmpty_returnsTrueWhenMapHasNoEntries() {
        assertTrue(sealableMap.isEmpty(), "An empty SealableNavigableMap should report isEmpty() == true");
    }

    @Test
    void isEmpty_returnsFalseWhenMapContainsEntries() {
        sealableMap.put("one", 1);
        sealableMap.put("two", 2);
        assertFalse(sealableMap.isEmpty(), "A non‑empty SealableNavigableMap should report isEmpty() == false");
    }

    @Test
    void isEmpty_reflectsChangesAfterMutations() {
        // initially empty
        assertTrue(sealableMap.isEmpty());
        // add an entry – should become non‑empty
        sealableMap.put("alpha", 10);
        assertFalse(sealableMap.isEmpty());
        // remove the entry – should become empty again
        sealableMap.remove("alpha");
        assertTrue(sealableMap.isEmpty());
    }

    @Test
    void isEmpty_isUnaffectedBySealedState() {
        // Populate the map so that it is non‑empty.
        sealableMap.put("key", 42);
        assertFalse(sealableMap.isEmpty());
        // Seal the map – isEmpty should still report false.
        sealed = true;
        assertFalse(sealableMap.isEmpty(), "Sealing the map must not change the result of isEmpty()");
        // Clear the map while sealed – operation should throw, but we verify that
        // the state remains unchanged.
        assertThrows(UnsupportedOperationException.class, sealableMap::clear);
        assertFalse(sealableMap.isEmpty(), "Map should still be non‑empty after failed clear");
        // Unseal and clear – now the map becomes empty.
        sealed = false;
        sealableMap.clear();
        assertTrue(sealableMap.isEmpty(), "After unsealing and clearing, the map must be empty");
    }

    @Test
    void isEmpty_afterClearBecomesTrue() {
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        sealableMap.clear();
        assertTrue(sealableMap.isEmpty(), "After clear() the map must be empty");
    }

    @Test
    void isEmpty_afterPutSingleEntryIsFalse() {
        sealableMap.put("single", 100);
        assertFalse(sealableMap.isEmpty(), "After putting a single entry, isEmpty() must be false");
    }

    @Test
    void isEmpty_afterPutAndRemoveReturnsTrue() {
        sealableMap.put("temp", 5);
        sealableMap.remove("temp");
        assertTrue(sealableMap.isEmpty(), "After putting and then removing the entry, the map should be empty");
    }

    @Test
    void isEmpty_afterPutAllNonEmptyIsFalse() {
        Map<String, Integer> toAdd = Map.of("x", 1, "y", 2);
        sealableMap.putAll(toAdd);
        assertFalse(sealableMap.isEmpty(), "After putAll with a non‑empty collection, isEmpty() must be false");
    }

    @Test
    void isEmpty_afterPutAllEmptyRemainsTrue() {
        sealableMap.putAll(Collections.emptyMap());
        assertTrue(sealableMap.isEmpty(), "putAll with an empty collection must not change emptiness");
    }

    @Test
    void isEmpty_afterPollFirstEntryRemovesOnlyElement() {
        sealableMap.put("only", 99);
        // removes the sole entry
        sealableMap.pollFirstEntry();
        assertTrue(sealableMap.isEmpty(), "pollFirstEntry on a single‑element map must leave it empty");
    }

    @Test
    void isEmpty_afterPollLastEntryRemovesOnlyElement() {
        sealableMap.put("only", 77);
        // removes the sole entry
        sealableMap.pollLastEntry();
        assertTrue(sealableMap.isEmpty(), "pollLastEntry on a single‑element map must leave it empty");
    }

    @Test
    void isEmpty_afterEntrySetClearEmptiesMap() {
        sealableMap.put("k1", 1);
        sealableMap.put("k2", 2);
        sealableMap.entrySet().clear();
        assertTrue(sealableMap.isEmpty(), "Clearing the entrySet must empty the map");
    }

    @Test
    void isEmpty_afterKeySetRemoveLeavesOneEntry() {
        sealableMap.put("k1", 10);
        sealableMap.put("k2", 20);
        sealableMap.keySet().remove("k1");
        assertFalse(sealableMap.isEmpty(), "Removing one key from a two‑entry map must leave it non‑empty");
    }

    @Test
    void isEmpty_afterValuesClearEmptiesMap() {
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        sealableMap.values().clear();
        assertTrue(sealableMap.isEmpty(), "Clearing the values collection must empty the map");
    }

    @Test
    void isEmpty_removeNonExistingKeyDoesNotAffectEmptiness() {
        sealableMap.put("present", 1);
        // no effect
        sealableMap.remove("absent");
        assertFalse(sealableMap.isEmpty(), "Removing a non‑existent key from a non‑empty map must keep it non‑empty");
    }

    @Test
    void isEmpty_removeFromEmptyMapStaysTrue() {
        assertTrue(sealableMap.isEmpty(), "Pre‑condition: map is empty");
        sealableMap.remove("nothing");
        assertTrue(sealableMap.isEmpty(), "Removing from an already empty map must keep it empty");
    }

    @Test
    void isEmpty_afterTwoEntriesPollFirstLeavesOne() {
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        // removes "a"
        sealableMap.pollFirstEntry();
        assertFalse(sealableMap.isEmpty(), "After pollFirstEntry on a two‑entry map, one entry remains");
    }

    @Test
    void isEmpty_afterTwoEntriesPollLastLeavesOne() {
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        // removes "b"
        sealableMap.pollLastEntry();
        assertFalse(sealableMap.isEmpty(), "After pollLastEntry on a two‑entry map, one entry remains");
    }

    @Test
    void isEmpty_withNullUnderlyingMap_throwsNullPointerException() {
        // Construct a SealableNavigableMap with a null delegate.
        SealableNavigableMap<String, Integer> mapWithNullDelegate = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, mapWithNullDelegate::isEmpty, "Calling isEmpty() on a wrapper with a null underlying map must throw NPE");
    }

    @Test
    void isEmpty_underlyingMapThrowsUnsupportedOperationException_propagates() {
        // Mock a NavigableMap that throws on isEmpty().
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("Unsupported"));
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(mockMap, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, wrapper::isEmpty, "The wrapper must propagate UnsupportedOperationException from the delegate");
    }

    @ParameterizedTest(name = "{index} => ops={0}")
    @MethodSource("bulkOperationProvider")
    void isEmpty_bulkOperations(String description, Runnable operation, boolean expectedEmpty) {
        // Arrange: start with a known state (empty)
        assertTrue(sealableMap.isEmpty(), "Pre‑condition: map should be empty");
        // Act: perform the bulk operation
        operation.run();
        // Assert
        assertEquals(expectedEmpty, sealableMap.isEmpty(), "After operation: " + description);
    }
}
