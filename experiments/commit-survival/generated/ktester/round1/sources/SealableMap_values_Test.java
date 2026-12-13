package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_values_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        sealedSupplier = () -> sealedState;
        // The constructor used in the original test suite creates an internal HashMap.
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mutable fields to avoid cross‑test contamination
        sealedState = false;
        map = null;
        sealedSupplier = null;
    }

    @Test
    void valuesContainAllInsertedElements() {
        Collection<Integer> values = map.values();
        assertNotNull(values, "values() should never return null");
        assertTrue(values.contains(1), "Should contain value 1");
        assertTrue(values.contains(2), "Should contain value 2");
        assertTrue(values.contains(3), "Should contain value 3");
        assertTrue(values.contains(null), "Should contain null value");
    }

    @Test
    void valuesReflectMapChangesAfterCreation() {
        Collection<Integer> values = map.values();
        // modify the underlying map
        map.put("four", 4);
        assertTrue(values.contains(4), "Values view should reflect newly added entry");
        // remove an entry via the map
        map.remove("two");
        assertFalse(values.contains(2), "Values view should reflect removal from the map");
    }

    @Test
    void modifyValuesWhenUnsealedIsAllowed() {
        Collection<Integer> values = map.values();
        // remove an element through the values collection
        boolean removed = values.remove(2);
        assertTrue(removed, "Removal should succeed when map is unsealed");
        assertNull(map.get("two"), "Underlying map must no longer contain the removed key");
        assertFalse(values.contains(2), "Values collection must no longer contain the removed value");
        // clear the collection
        values.clear();
        assertTrue(map.isEmpty(), "Clearing values collection should empty the underlying map");
    }

    @Test
    void modifyValuesWhenSealedThrows() {
        Collection<Integer> values = map.values();
        // seal the map
        sealedState = true;
        // attempts to modify must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> values.remove(3), "Removing from values collection must fail when sealed");
        assertThrows(UnsupportedOperationException.class, values::clear, "Clearing values collection must fail when sealed");
    }

    @Test
    void addToValuesWhenSealedThrows() {
        Collection<Integer> values = map.values();
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> values.add(5), "Adding to values collection must fail when sealed");
    }

    @Test
    void addToValuesWhenUnsealedIsUnsupportedByDesign() {
        // Even when unsealed, the values view is expected to be read‑only for add operations.
        Collection<Integer> values = map.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add(5), "Adding to values collection should be unsupported regardless of seal state");
    }

    /* -------------------------------------------------------------
       1. values() – empty underlying map
       ------------------------------------------------------------- */
    @Test
    void valuesEmptyUnderlyingMap() {
        // create a fresh map with no entries
        SealableMap<String, Integer> emptyMap = new SealableMap<>(sealedSupplier);
        Collection<Integer> values = emptyMap.values();
        assertNotNull(values, "values() must never return null");
        assertTrue(values.isEmpty(), "The collection should be empty when the backing map is empty");
        assertEquals(0, values.size(), "Size must be zero");
        // mutating the collection must not affect the original map
        assertThrows(UnsupportedOperationException.class, () -> values.add(10));
        assertTrue(emptyMap.isEmpty(), "Original map must stay empty after attempted mutation");
    }

    /* -------------------------------------------------------------
       2. values() – non‑empty underlying map, unsealed
       ------------------------------------------------------------- */
    @Test
    void valuesNonEmptyUnsealedIsMutableAndIndependent() {
        // The map already contains three non‑null values and one null.
        Collection<Integer> values = map.values();
        assertNotNull(values);
        assertEquals(4, values.size(), "Should contain exactly the entries present at call time");
        // The collection is a copy – mutating it must not affect the map.
        assertTrue(values.remove(2), "Removal from the values collection should succeed when unsealed");
        assertEquals(3, values.size(), "Collection size should reflect the removal");
        assertEquals(4, map.size(), "Underlying map size must stay unchanged");
        // Adding is not supported by the underlying SealableList (it is read‑only for add)
        assertThrows(UnsupportedOperationException.class, () -> values.add(99));
    }

    /* -------------------------------------------------------------
       3. values() – sealed collection immutability
       ------------------------------------------------------------- */
    @Test
    void valuesSealedImmutability_AllMutatingOpsThrow() {
        // Obtain collection before sealing, then seal the map.
        Collection<Integer> values = map.values();
        // now the wrapper should be sealed
        sealedState = true;
        // Define a set of mutating operations to verify they all fail.
        assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> values.add(5), "add should be prohibited when sealed"), () -> assertThrows(UnsupportedOperationException.class, () -> values.remove(1), "remove should be prohibited when sealed"), () -> assertThrows(UnsupportedOperationException.class, values::clear, "clear should be prohibited when sealed"), () -> assertThrows(UnsupportedOperationException.class, () -> values.addAll(List.of(6, 7)), "addAll should be prohibited when sealed"), () -> assertThrows(UnsupportedOperationException.class, () -> values.removeAll(List.of(2, 3)), "removeAll should be prohibited when sealed"), () -> assertThrows(UnsupportedOperationException.class, () -> values.retainAll(List.of(1)), "retainAll should be prohibited when sealed"));
    }

    /* -------------------------------------------------------------
       4. values() – independence from underlying map after retrieval
       ------------------------------------------------------------- */
    @Test
    void valuesDoNotReflectSubsequentMapChanges() {
        // snapshot at this moment
        Collection<Integer> snapshot = map.values();
        // Add a new entry to the underlying map after the snapshot.
        map.put("four", 4);
        // The previously obtained collection must stay unchanged.
        assertEquals(4, snapshot.size(), "Snapshot size must stay as it was at retrieval");
        assertFalse(snapshot.contains(4), "Snapshot must not contain values added later to the map");
    }

    @Test
    void valuesModificationDoesNotAffectUnderlyingMap() {
        // Unsealed map – obtain snapshot.
        Collection<Integer> values = map.values();
        // Remove a value from the collection.
        assertTrue(values.remove(1), "Removal from snapshot should succeed when unsealed");
        // Underlying map must still contain the original entry.
        assertTrue(map.containsKey("one"));
        assertEquals(1, map.get("one"));
        assertEquals(4, map.size(), "Map size must stay unchanged");
    }

    /* -------------------------------------------------------------
       5. values() – multiple calls produce independent collections
       ------------------------------------------------------------- */
    @Test
    void multipleValuesCallsProduceIndependentCollections() {
        Collection<Integer> first = map.values();
        Collection<Integer> second = map.values();
        assertNotSame(first, second, "Each call to values() must return a distinct collection instance");
        // Mutate the first collection.
        assertTrue(first.remove(2));
        // The second collection must remain untouched.
        assertTrue(second.contains(2), "Second collection must still contain the value removed from the first");
        assertEquals(4, second.size(), "Second collection size must remain unchanged");
    }

    /* -------------------------------------------------------------
       6. values() – handling of null values
       ------------------------------------------------------------- */
    @Test
    void valuesIncludeNullElementsAndRemainMutableWhenUnsealed() {
        SealableMap<Integer, String> nullMap = new SealableMap<>(sealedSupplier);
        nullMap.put(1, null);
        nullMap.put(2, "X");
        Collection<String> values = nullMap.values();
        assertEquals(2, values.size(), "Collection size must reflect both entries");
        assertTrue(values.contains(null), "Collection must contain a null element");
        assertTrue(values.contains("X"), "Collection must contain the non‑null value");
        // Remove the null value from the collection – should not affect the map.
        assertTrue(values.remove(null), "Removing null from collection should succeed when unsealed");
        assertEquals(1, values.size());
        assertTrue(nullMap.containsKey(1), "Underlying map must still contain the key with null value");
    }

    /* -------------------------------------------------------------
       7. values() – null underlying map
       ------------------------------------------------------------- */
    @Test
    void valuesWithNullUnderlyingMapThrowsNPE() throws Exception {
        // Construct a normal instance then inject a null backing map via reflection.
        SealableMap<String, Integer> brokenMap = new SealableMap<>(sealedSupplier);
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(brokenMap, null);
        assertThrows(NullPointerException.class, brokenMap::values, "Calling values() when the internal map is null must throw NullPointerException");
    }

    /* -------------------------------------------------------------
       8. values() – null sealedSupplier
       ------------------------------------------------------------- */
    @Test
    void valuesWithNullSealedSupplierThrowsNPE() {
        // Directly pass a null supplier to the constructor.
        SealableMap<String, Integer> mapWithNullSupplier = new SealableMap<>(null);
        // The map is still usable for put/get because the supplier is only consulted on mutation.
        mapWithNullSupplier.put("a", 1);
        // The NPE is expected when the SealableList tries to store the supplier.
        assertThrows(NullPointerException.class, mapWithNullSupplier::values, "Calling values() with a null sealedSupplier must throw NullPointerException");
    }

    /* -------------------------------------------------------------
       9. values() – sealedSupplier throws exception on mutation
       ------------------------------------------------------------- */
    @Test
    void valuesMutationPropagatesExceptionFromFaultySealedSupplier() {
        Supplier<Boolean> explodingSupplier = () -> {
            throw new IllegalStateException("supplier failure");
        };
        SealableMap<String, Integer> mapWithBadSupplier = new SealableMap<>(explodingSupplier);
        mapWithBadSupplier.put("x", 10);
        Collection<Integer> values = mapWithBadSupplier.values();
        // Any mutating operation should cause the supplier to be invoked and the exception to propagate.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> values.add(99), "Mutating the collection must propagate the supplier's exception");
        assertEquals("supplier failure", thrown.getMessage());
    }
}
