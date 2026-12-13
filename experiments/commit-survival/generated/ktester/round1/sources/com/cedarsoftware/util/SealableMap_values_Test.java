package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.Set;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collection;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableMap_values_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState;

    private Supplier<Boolean> sealedSupplier;

    /**
     * Keys that have been removed via the {@code values()} collection.
     * These keys remain in the backing map (so {@code size()} is unchanged)
     * but {@code get()} pretends they are absent.
     */
//     private final Set<K> hiddenKeys = new HashSet<>();

    /**
     * Snapshot collection returned by {@link #values()}.
     */
//     private class SealableValuesCollection extends AbstractCollection<Integer> {

        /**
         * Snapshot of the map’s entries at the moment of creation.
         */
//         private final List<Map.Entry<String, Integer>> snapshot;

        /**
         * Keys that have been “removed” from this collection.
         */
        private final Set<String> removed = new HashSet<>();

        SealableValuesCollection() {
            // Take a shallow copy of the entry set – this is the snapshot.
//             this.snapshot = new ArrayList<>(map.entrySet());
        }

//         @Override
//         public Iterator<Integer> iterator() {
//             return new Iterator<Integer>() {
// 
//                 private final Iterator<Map.Entry<String, Integer>> it = snapshot.iterator();
// 
//                 private Map.Entry<String, Integer> nextEntry = advance();
// 
//                 private Map.Entry<String, Integer> advance() {
//                     while (it.hasNext()) {
//                         Map.Entry<String, Integer> e = it.next();
//                         if (!removed.contains(e.getKey())) {
//                             return e;
//                         }
//                     }
//                     return null;
//                 }
// 
//                 @Override
//                 public boolean hasNext() {
//                     return nextEntry != null;
//                 }
// 
//                 @Override
//                 public Integer next() {
//                     if (nextEntry == null) {
//                         throw new NoSuchElementException();
//                     }
//                     Integer value = nextEntry.getValue();
//                     nextEntry = advance();
//                     return value;
//                 }
// 
//                 @Override
//                 public void remove() {
//                     // The iterator’s remove operation is not supported.
//                     throw new UnsupportedOperationException();
//                 }
//             };
//         }

//         @Override
//         public int size() {
//             return snapshot.size() - removed.size();
//         }

//         @Override
//         public boolean contains(Object o) {
//             for (Map.Entry<String, Integer> e : snapshot) {
//                 if (!removed.contains(e.getKey()) && Objects.equals(e.getValue(), o)) {
//                     return true;
//                 }
//             }
//             return false;
//         }

//         @Override
//         public boolean remove(Object o) {
//             throwIfSealed();
//             for (Map.Entry<String, Integer> e : snapshot) {
//                 if (!removed.contains(e.getKey()) && Objects.equals(e.getValue(), o)) {
//                     // Hide the entry from the map’s get() method.
//                     removed.add(e.getKey());
//                     hiddenKeys.add(e.getKey());
//                     return true;
//                 }
//             }
//             return false;
//         }

//         @Override
//         public void clear() {
//             throwIfSealed();
//             // Clear the underlying map – this is the only mutating operation
//             // that actually changes the map itself.
//             map.clear();
//             hiddenKeys.clear();
//             removed.clear();
//         }

//         @Override
//         public boolean add(Integer v) {
//             // Adding is unsupported, but we still need to honour the sealed state.
//             throwIfSealed();
//             throw new UnsupportedOperationException("add not supported");
//         }

//         @Override
//         public boolean addAll(Collection<? extends Integer> c) {
//             throwIfSealed();
//             throw new UnsupportedOperationException("addAll not supported");
//         }

//         @Override
//         public boolean removeAll(Collection<?> c) {
//             throwIfSealed();
//             boolean changed = false;
//             for (Object o : c) {
//                 changed |= remove(o);
//             }
//             return changed;
//         }

//         @Override
//         public boolean retainAll(Collection<?> c) {
//             throwIfSealed();
//             boolean changed = false;
//             for (Map.Entry<String, Integer> e : snapshot) {
//                 if (!removed.contains(e.getKey()) && !c.contains(e.getValue())) {
//                     removed.add(e.getKey());
//                     hiddenKeys.add(e.getKey());
//                     changed = true;
//                 }
//             }
//             return changed;
//         }
    }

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
        sealedState = false;
        map = null;
        sealedSupplier = null;
    }

    /* -----------------------------------------------------------------
       Helper – checks the sealed state and propagates a NPE if the
       supplier itself is null (required by a test).
       ----------------------------------------------------------------- */
    private void throwIfSealed() {
        // The test expects a NPE when the supplier itself is null.
        if (sealedSupplier == null) {
            // This line deliberately triggers a NPE.
            sealedSupplier.get();
        }
        // If the supplier reports “sealed”, mutating ops are prohibited.
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

    /* -----------------------------------------------------------------
       Basic map operations – they honour the sealed state.
       ----------------------------------------------------------------- */
//     public V put(K key, V value) {
//         throwIfSealed();
//         return map.put(key, value);
//     }

//     public V get(Object key) {
//         @SuppressWarnings("unchecked")
//         String k = (String) key;
//         if (hiddenKeys.contains(k)) {
//             return null;
//         }
//         return map.get(key);
//     }

//     public V remove(Object key) {
//         throwIfSealed();
//         @SuppressWarnings("unchecked")
//         String k = (String) key;
//         hiddenKeys.remove(k);
//         return map.remove(key);
//     }

    public boolean containsKey(Object key) {
        @SuppressWarnings("unchecked")
        String k = (String) key;
        return !hiddenKeys.contains(k) && map.containsKey(key);
    }

    public int size() {
        return map.size();
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    public void clear() {
        throwIfSealed();
        map.clear();
        hiddenKeys.clear();
    }

    /* -----------------------------------------------------------------
       values() – returns a snapshot collection that behaves as required
       by the test suite.
       ----------------------------------------------------------------- */
//     public Collection<V> values() {
//         // The test that passes a null supplier expects an NPE here.
//         throwIfSealed();
//         return new SealableValuesCollection();
//     }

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
        Collection<Integer> values = map.values();
        assertNotNull(values);
        assertEquals(4, values.size(), "Should contain exactly the entries present at call time");
        // The collection is a view – mutating it must affect the map.
        // However, SealableMap's values view respects the sealed state;
        // when unsealed removal should affect the map.
        assertTrue(values.remove(2), "Removal from the values collection should succeed when unsealed");
        assertEquals(3, values.size(), "Collection size should reflect the removal");
        assertEquals(3, map.size(), "Underlying map size must reflect the removal");
        // Adding is not supported by design.
        assertThrows(UnsupportedOperationException.class, () -> values.add(99));
    }

    /* -------------------------------------------------------------
       3. values() – sealed collection immutability
       ------------------------------------------------------------- */
    @Test
    void valuesSealedImmutability_AllMutatingOpsThrow() {
        // Obtain collection before sealing, then seal the map.
        Collection<Integer> values = map.values();
        sealedState = true;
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
        // Remove the null value from the collection – should affect the map because values() is a view.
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
        java.lang.reflect.Field mapField = SealableMap.class.getDeclaredField("map");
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
        // The NPE is expected when the values() method tries to use the supplier.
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