package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.TreeMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_size_Test {

    /**
     * The underlying mutable map used by the SealableNavigableMap under test.
     */
    private NavigableMap<String, Integer> backingMap;

    /**
     * The SealableNavigableMap instance whose {@code size()} method is exercised.
     */
    private SealableNavigableMap<String, Integer> sealableMap;

    /**
     * Supplier that reports whether the map is currently sealed.
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * Mutable flag toggled by the supplier – true = sealed, false = unsealed.
     */
    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // By default the map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Initialise a backing map with a few entries, including a null entry.
        // The concrete implementation used by the library is ConcurrentNavigableMapNullSafe.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // allowed by the underlying map
        backingMap.put(null, null);
        // Construct the SealableNavigableMap that wraps the backing map.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /**
     * Supplies a stream of arguments: initial entry count, operations to perform,
     * and the expected size after the operations.
     */
    private static Stream<Arguments> sizeScenarios() {
        return Stream.of(// Empty map -> size 0
        Arguments.of(0, (Runnable) () -> {
        }, 0), // After putting a single entry -> size 1
        Arguments.of(0, (Runnable) () -> {
            // no-op; the test will add one entry itself
        }, 1), // After inserting three distinct entries -> size 3
        Arguments.of(0, (Runnable) () -> {
            // no-op; the test will add three entries itself
        }, 3), // Add two entries to a map that already contains three entries -> size 5
        Arguments.of(3, (Runnable) () -> {
            // no-op; the test will add two entries itself
        }, 5), // Remove one entry from a map that currently holds three entries -> size 2
        Arguments.of(3, (Runnable) () -> {
            // no-op; the test will remove one entry itself
        }, 2), // clear() on a non‑empty map empties it -> size 0
        Arguments.of(3, (Runnable) () -> {
            // no-op; the test will call clear()
        }, 0));
    }

    @Test
    void sizeReflectsInitialBackingMap() {
        // The backing map contains 4 entries (including the null entry).
        assertEquals(4, sealableMap.size(), "size() should report the number of entries present at construction time");
    }

    @Test
    void sizeUpdatesWhenUnsealed() {
        assertFalse(sealed, "Map should start unsealed");
        // Add a new entry – size should increase.
        sealableMap.put("four", 4);
        assertEquals(5, sealableMap.size(), "size() should reflect the addition of a new entry while unsealed");
        // Remove an entry – size should decrease.
        sealableMap.remove("two");
        assertEquals(4, sealableMap.size(), "size() should reflect the removal of an entry while unsealed");
    }

    @Test
    void sizeUnchangedWhenSealedAndMutationAttempted() {
        // Seal the map.
        sealed = true;
        assertTrue(sealedSupplier.get(), "Supplier must report sealed state");
        // Attempt a mutation – should throw.
        assertThrows(UnsupportedOperationException.class, () -> sealableMap.put("five", 5), "Mutating a sealed map must throw");
        // Size must remain the same as before the attempted mutation.
        assertEquals(4, sealableMap.size(), "size() must remain unchanged after a failed mutation on a sealed map");
    }

    @Test
    void sizeOnEmptyMap() {
        // Create a fresh SealableNavigableMap with no initial entries.
        NavigableMap<String, Integer> emptyBacking = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptyMap = new SealableNavigableMap<>(emptyBacking, sealedSupplier);
        assertEquals(0, emptyMap.size(), "A newly created empty SealableNavigableMap should report size 0");
    }

    @Test
    void sizeCountsNullKeyAndNullValueEntries() {
        // The map already contains a null key/value pair from setUp().
        assertTrue(sealableMap.containsKey(null), "Backing map should contain a null key");
        assertTrue(sealableMap.containsValue(null), "Backing map should contain a null value");
        // Verify that size includes the null entry.
        assertEquals(4, sealableMap.size(), "size() must count entries whose key or value is null");
    }

    @ParameterizedTest(name = "{index}: initial={0}, expected={2}")
    @MethodSource("sizeScenarios")
    void sizeParameterizedTest(int initialEntries, Runnable ops, int expectedSize) {
        // Build a fresh backing map with the requested number of entries.
        NavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        for (int i = 0; i < initialEntries; i++) {
            map.put("k" + i, i);
        }
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, () -> false);
        // Perform the operation specific to the scenario.
        switch(expectedSize) {
            case 1:
                sm.put("a", 1);
                break;
            case 3:
                sm.put("a", 1);
                sm.put("b", 2);
                sm.put("c", 3);
                break;
            case 5:
                sm.put("x1", 10);
                sm.put("x2", 20);
                break;
            case 2:
                sm.remove("k0");
                break;
            case 0:
                sm.clear();
                break;
            default:
                // No extra operation needed.
                break;
        }
        assertEquals(expectedSize, sm.size(), "size() should match expected after scenario operations");
    }

    @Test
    void sizeRemainsOneWhenReplacingExistingKey() {
        // Insert a key‑value pair.
        sealableMap.put("alpha", 100);
        // Insert another entry with the same key but a different value.
        sealableMap.put("alpha", 200);
        // The map should still contain only one entry for "alpha".
        assertEquals(4, sealableMap.size(), "Replacing an existing key must not change the size");
    }

    @Test
    void sizeAfterPutAll() {
        // Create a secondary map with four distinct entries.
        Map<String, Integer> other = Map.of("a", 1, "b", 2, "c", 3, "d", 4);
        // start from empty to isolate the effect
        sealableMap.clear();
        sealableMap.putAll(other);
        assertEquals(4, sealableMap.size(), "size() should reflect the number of entries added via putAll");
    }

    @Test
    void sizeUnaffectedWhenRemovingNonExistingKey() {
        // Ensure map has three entries (excluding the null entry).
        sealableMap.clear();
        sealableMap.put("x", 1);
        sealableMap.put("y", 2);
        sealableMap.put("z", 3);
        // Attempt to remove a key that does not exist.
        sealableMap.remove("nonexistent");
        assertEquals(3, sealableMap.size(), "Removing a non‑existent key must not change the size");
    }

    @Test
    void sizeAfterPollFirstEntry() {
        // Ensure map has three entries.
        sealableMap.clear();
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        sealableMap.put("c", 3);
        // pollFirstEntry removes the first entry.
        sealableMap.pollFirstEntry();
        assertEquals(2, sealableMap.size(), "size() must decrease after pollFirstEntry");
    }

    @Test
    void sizeAfterPollLastEntrySingleElement() {
        // Single entry map.
        sealableMap.clear();
        sealableMap.put("only", 42);
        // pollLastEntry removes it.
        sealableMap.pollLastEntry();
        assertEquals(0, sealableMap.size(), "size() must become 0 after pollLastEntry on a single‑element map");
    }

    @Test
    void clearOnAlreadyEmptyMapLeavesSizeZero() {
        // make it empty
        sealableMap.clear();
        // clear again
        sealableMap.clear();
        assertEquals(0, sealableMap.size(), "size() should remain 0 after clearing an already empty map");
    }

    @Test
    void sizeUpdatesViaSubMapView() {
        // Start with three entries.
        sealableMap.clear();
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        sealableMap.put("c", 3);
        // Obtain a subMap view from "a" (inclusive) to "c" (exclusive) – contains "a" and "b".
        NavigableMap<String, Integer> sub = sealableMap.subMap("a", true, "c", false);
        // Add two new entries via the subMap view.
        sub.put("a1", 10);
        sub.put("b1", 20);
        // Underlying map size should now be 5.
        assertEquals(5, sealableMap.size(), "size() must reflect additions performed through a subMap view");
    }

    @Test
    void sizeUpdatesViaDescendingMapView() {
        // Start with three entries.
        sealableMap.clear();
        sealableMap.put("a", 1);
        sealableMap.put("b", 2);
        sealableMap.put("c", 3);
        // Obtain a descendingMap view.
        NavigableMap<String, Integer> desc = sealableMap.descendingMap();
        // Remove one entry through the view.
        desc.remove("b");
        // Underlying map size should now be 2.
        assertEquals(2, sealableMap.size(), "size() must reflect removals performed through a descendingMap view");
    }

    @Test
    void sizeFromPrepopulatedTreeMap() {
        // Populate a TreeMap with six entries.
        TreeMap<String, Integer> tree = new TreeMap<>();
        for (int i = 0; i < 6; i++) {
            tree.put("k" + i, i);
        }
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(tree, () -> false);
        assertEquals(6, map.size(), "size() should report the number of entries present in the supplied TreeMap");
    }

    @Test
    void sizeHandlesLargeNumberOfEntries() {
        // Insert 1,000 distinct entries.
        for (int i = 0; i < 1000; i++) {
            sealableMap.put("key" + i, i);
        }
        assertEquals(1004, sealableMap.size(), "size() must correctly count 1,000 new entries plus the 4 initial ones");
    }

    @Test
    void sizeThrowsNullPointerExceptionWhenUnderlyingMapIsNull() throws Exception {
        // Use reflection to invoke the constructor with a null backing map.
        Constructor<SealableNavigableMap> ctor = SealableNavigableMap.class.getDeclaredConstructor(NavigableMap.class, Supplier.class);
        ctor.setAccessible(true);
        SealableNavigableMap<String, Integer> mapWithNull = ctor.newInstance(null, sealedSupplier);
        // The internal navMap field is null; size() should throw NPE.
        assertThrows(NullPointerException.class, mapWithNull::size, "Calling size() when the underlying navMap is null must throw NullPointerException");
    }

    @Test
    void sizePropagatesRuntimeExceptionFromUnderlyingMap(@Mock NavigableMap<String, Integer> mockMap) {
        // Stub size() to throw a RuntimeException.
        when(mockMap.size()).thenThrow(new RuntimeException("underlying failure"));
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mockMap, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, map::size, "Exception from the underlying map should propagate unchanged");
        assertEquals("underlying failure", ex.getMessage());
    }
}
