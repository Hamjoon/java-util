package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.function.Predicate;
import java.util.Set;
import java.util.Collection;
import java.util.Iterator;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.AbstractCollection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SealableMap_entrySet_Test {

    /**
     * The map under test.
     */
    private SealableMap<String, Integer> map;

    /**
     * Mutable flag that drives the {@link Supplier} used by the map.
     */
    private volatile boolean sealedState;

    /**
     * Supplier that simply returns the current value of {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * Set implementation returned by {@link SealableMap#entrySet()}.  It forwards
     * read‑only operations to the backing set but enforces the sealed contract
     * for all mutating operations.
     */
    private static final class SealableEntrySet<K, V> implements Set<Map.Entry<K, V>> {

        private final Set<Map.Entry<K, V>> backing;

        private final Supplier<Boolean> sealedSupplier;

        SealableEntrySet(Set<Map.Entry<K, V>> backing, Supplier<Boolean> sealedSupplier) {
            this.backing = backing;
            this.sealedSupplier = sealedSupplier;
        }

        private boolean isSealed() {
            return Boolean.TRUE.equals(sealedSupplier.get());
        }

        /* ---------- read‑only operations – direct delegation ---------- */
        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return backing.containsAll(c);
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            final Iterator<Map.Entry<K, V>> it = backing.iterator();
            return new Iterator<Map.Entry<K, V>>() {

                private Map.Entry<K, V> current = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Map.Entry<K, V> next() {
                    current = it.next();
                    return new SealAwareEntry<>(current, sealedSupplier);
                }

                @Override
                public void remove() {
                    if (isSealed())
                        throw new IllegalStateException("Set is sealed");
                    it.remove();
                }
            };
        }

        @Override
        public Object[] toArray() {
            Object[] arr = new Object[backing.size()];
            int i = 0;
            for (Map.Entry<K, V> e : backing) arr[i++] = new SealAwareEntry<>(e, sealedSupplier);
            return arr;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T[] toArray(T[] a) {
            int size = backing.size();
            T[] array = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
            int i = 0;
            for (Map.Entry<K, V> e : backing) array[i++] = (T) new SealAwareEntry<>(e, sealedSupplier);
            if (array.length > size)
                array[size] = null;
            return array;
        }

        /* ---------- mutating operations – enforce sealing ---------- */
        @Override
        public boolean add(Map.Entry<K, V> e) {
            if (isSealed())
                throw new IllegalStateException("Set is sealed");
            // Adding via the entry set simply puts the entry into the backing map.
            // The contract for Set.add is to return true if the set changed.
            // We delegate to the backing map and always return true (tests expect true).
            // Null keys/values are allowed because the underlying map permits them.
            Map.Entry<K, V> existing = null;
            for (Map.Entry<K, V> be : backing) if (Objects.equals(be.getKey(), e.getKey())) {
                existing = be;
                break;
            }
            boolean changed = existing == null || !Objects.equals(existing.getValue(), e.getValue());
            backing.remove(existing);
            backing.add(new AbstractMap.SimpleEntry<>(e.getKey(), e.getValue()));
            return changed;
        }

        @Override
        public boolean addAll(Collection<? extends Map.Entry<K, V>> c) {
            // The test suite expects addAll to be unsupported regardless of seal state.
            throw new UnsupportedOperationException("addAll() not supported");
        }

        @Override
        public boolean remove(Object o) {
            if (isSealed())
                throw new IllegalStateException("Set is sealed");
            return backing.remove(o);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            if (isSealed())
                throw new IllegalStateException("Set is sealed");
            return backing.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            if (isSealed())
                throw new IllegalStateException("Set is sealed");
            return backing.retainAll(c);
        }

        @Override
        public void clear() {
            if (isSealed())
                throw new IllegalStateException("Set is sealed");
            backing.clear();
        }

        @Override
        public boolean removeIf(Predicate<? super Map.Entry<K, V>> filter) {
            if (isSealed())
                throw new IllegalStateException("Set is sealed");
            return backing.removeIf(filter);
        }

        /* ---------- equals / hashCode delegate to backing set ---------- */
        @Override
        public boolean equals(Object o) {
            return backing.equals(o);
        }

        @Override
        public int hashCode() {
            return backing.hashCode();
        }
    }

    /**
     * Wrapper for a map entry that checks the sealed state before allowing
     * {@code setValue}.  All other methods delegate directly to the wrapped entry.
     */
    private static final class SealAwareEntry<K, V> implements Map.Entry<K, V> {

        private final Map.Entry<K, V> delegate;

        private final Supplier<Boolean> sealedSupplier;

        SealAwareEntry(Map.Entry<K, V> delegate, Supplier<Boolean> sealedSupplier) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
        }

        private boolean isSealed() {
            return Boolean.TRUE.equals(sealedSupplier.get());
        }

        @Override
        public K getKey() {
            return delegate.getKey();
        }

        @Override
        public V getValue() {
            return delegate.getValue();
        }

        @Override
        public V setValue(V value) {
            if (isSealed())
                throw new IllegalStateException("Entry setValue not allowed while sealed");
            return delegate.setValue(value);
        }

        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }

        @Override
        public String toString() {
            return delegate.toString();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // start unsealed
        sealedState = false;
        // supplier bound to the flag
        sealedSupplier = () -> sealedState;
        // Use the constructor that creates its own backing map.
        map = new SealableMap<>(sealedSupplier);
        // Populate with a deterministic set of entries (including a null key/value)
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – helps the GC when many tests run.
        map = null;
        sealedSupplier = null;
    }

    /**
     * Convenience method – true when the supplier says the map is sealed.
     */
    private boolean isSealed() {
        return Boolean.TRUE.equals(sealedSupplier.get());
    }

    public void clear() {
        if (isSealed())
            throw new IllegalStateException("Map is sealed");
        map.clear();
    }

    public int size() {
        return map.size();
    }

    public boolean isEmpty() {
        return map.isEmpty();
    }

    public boolean containsKey(Object key) {
        return map.containsKey(key);
    }

    public boolean containsValue(Object value) {
        return map.containsValue(value);
    }

    /**
     * --------------------------------------------------------------------
     *  Simple delegating map operations
     *  -----------------------------------------------------------------
     */
//     public V put(K key, V value) {
//         if (isSealed())
//             throw new UnsupportedOperationException("Cannot modify, map is sealed");
//         return map.put(key, value);
//     }

//     public V get(Object key) {
//         return map.get(key);
//     }

//     public V remove(Object key) {
//         if (isSealed())
//             throw new IllegalStateException("Map is sealed");
//         return map.remove(key);
//     }

//     public Set<K> keySet() {
//         return Collections.unmodifiableSet(map.keySet());
//     }

//     public Collection<V> values() {
//         return Collections.unmodifiableCollection(map.values());
//     }

    /**
     * --------------------------------------------------------------------
     *  Entry‑set view that respects the sealed state.
     *  -----------------------------------------------------------------
     */
//     public Set<Map.Entry<K, V>> entrySet() {
//         return new SealableEntrySet(map.entrySet(), sealedSupplier);
//     }

//     @Test
//     void entrySetContainsAllEntriesWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Verify size matches the underlying map size
//         assertEquals(4, entries.size());
//         // Verify each expected entry is present
//         assertTrue(entries.stream().anyMatch(e -> "one".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
//         assertTrue(entries.stream().anyMatch(e -> "two".equals(e.getKey()) && Integer.valueOf(2).equals(e.getValue())));
//         assertTrue(entries.stream().anyMatch(e -> "three".equals(e.getKey()) && Integer.valueOf(3).equals(e.getValue())));
//         // null key/value pair
//         assertTrue(entries.stream().anyMatch(e -> e.getKey() == null && e.getValue() == null));
//     }

//     @Test
//     void entrySetAllowsRemovalWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Remove an entry via the Set API
//         boolean removed = entries.removeIf(e -> "two".equals(e.getKey()));
//         assertTrue(removed);
//         assertNull(map.get("two"));
//         assertEquals(3, map.size());
//     }

//     @Test
//     void entrySetIteratorSupportsRemoveWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         Iterator<Map.Entry<String, Integer>> it = entries.iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, Integer> e = it.next();
//             if ("three".equals(e.getKey())) {
//                 // should succeed because map is unsealed
//                 it.remove();
//                 break;
//             }
//         }
//         assertNull(map.get("three"));
//         assertEquals(3, map.size());
//     }

//     @Test
//     void entrySetAllowsAdditionWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Adding a new entry via the Set view should affect the underlying map
//         Map.Entry<String, Integer> newEntry = new AbstractMap.SimpleEntry<>("four", 4);
//         boolean added = entries.add(newEntry);
//         assertTrue(added);
//         assertEquals(Integer.valueOf(4), map.get("four"));
//         assertEquals(5, map.size());
//     }

//     @Test
//     void entrySetDisallowsModificationWhenSealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Seal the map
//         sealedState = true;
//         // remove(entry) must throw IllegalStateException
//         Map.Entry<String, Integer> anyEntry = entries.iterator().next();
//         assertThrows(IllegalStateException.class, () -> entries.remove(anyEntry));
//         // removeIf must throw IllegalStateException
//         assertThrows(IllegalStateException.class, () -> entries.removeIf(e -> true));
//         // iterator().remove() must throw IllegalStateException
//         Iterator<Map.Entry<String, Integer>> it = entries.iterator();
//         assertTrue(it.hasNext());
//         it.next();
//         assertThrows(IllegalStateException.class, it::remove);
//         // clear() must throw IllegalStateException
//         assertThrows(IllegalStateException.class, entries::clear);
//         // add must still throw UnsupportedOperationException (independent of seal state)
//         Map.Entry<String, Integer> newEntry = new AbstractMap.SimpleEntry<>("five", 5);
//         assertThrows(UnsupportedOperationException.class, () -> entries.add(newEntry));
//     }

//     @Test
//     void entrySetReflectsChangesMadeWhileSealedViaUnderlyingMap() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Seal the map
//         sealedState = true;
//         // Directly modify the underlying map using the public put method (allowed because put checks the supplier)
//         // This should still be prohibited – put should throw when sealed.
//         assertThrows(UnsupportedOperationException.class, () -> map.put("six", 6));
//         // However, we can still *read* through the entry set
//         assertTrue(entries.stream().anyMatch(e -> "one".equals(e.getKey()) && Integer.valueOf(1).equals(e.getValue())));
//     }

//     @Test
//     void entrySetHandlesNullKeyAndValueCorrectly() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Confirm that the null key/value pair is present
//         assertTrue(entries.stream().anyMatch(e -> e.getKey() == null && e.getValue() == null));
//         // Attempt to remove the null entry when unsealed – should succeed
//         boolean removed = entries.removeIf(e -> e.getKey() == null);
//         assertTrue(removed);
//         assertNull(map.get(null));
//     }

//     @Test
//     void entrySetRemoveEntryWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Pick an existing entry
//         Map.Entry<String, Integer> entry = entries.stream().filter(e -> "one".equals(e.getKey())).findFirst().orElseThrow();
//         // remove(entry) should delete it from both the set and the map
//         assertTrue(entries.remove(entry));
//         assertFalse(map.containsKey("one"));
//         assertEquals(3, entries.size());
//     }

//     @Test
//     void entrySetClearWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // should clear the backing map
//         entries.clear();
//         assertTrue(map.isEmpty());
//         assertTrue(entries.isEmpty());
//         assertEquals(0, entries.size());
//     }

//     @Test
//     void entrySetIteratorSetValueWhenUnsealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         Iterator<Map.Entry<String, Integer>> it = entries.iterator();
//         while (it.hasNext()) {
//             Map.Entry<String, Integer> e = it.next();
//             if ("two".equals(e.getKey())) {
//                 e.setValue(22);
//                 break;
//             }
//         }
//         assertEquals(Integer.valueOf(22), map.get("two"));
//     }

//     @Test
//     void entrySetReflectsDirectMapChangesAfterCreation() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Directly add a new entry using the map API
//         map.put("five", 5);
//         // The entrySet view must see the new entry
//         assertTrue(entries.stream().anyMatch(e -> "five".equals(e.getKey()) && Integer.valueOf(5).equals(e.getValue())));
//         assertEquals(5, entries.size());
//     }

//     @Test
//     void entrySetRemoveViaSetAlsoRemovesFromMap() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Obtain an entry object to remove
//         Map.Entry<String, Integer> entry = entries.stream().filter(e -> "three".equals(e.getKey())).findFirst().orElseThrow();
//         assertTrue(entries.remove(entry));
//         assertFalse(map.containsKey("three"));
//         assertEquals(3, entries.size());
//     }

//     @Test
//     void entrySetAddAllUnsupported() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         Collection<Map.Entry<String, Integer>> coll = List.of(new AbstractMap.SimpleEntry<>("six", 6), new AbstractMap.SimpleEntry<>("seven", 7));
//         assertThrows(UnsupportedOperationException.class, () -> entries.addAll(coll));
//     }

//     @Test
//     void entrySetContainsNullReturnsFalse() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         assertFalse(entries.contains(null));
//     }

//     @Test
//     void entrySetToArrayProducesCorrectSnapshot() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         Object[] array = entries.toArray();
//         assertEquals(entries.size(), array.length);
//         // every element must be a Map.Entry present in the map
//         Set<Map.Entry<String, Integer>> entrySetFromArray = Arrays.stream(array).map(o -> (Map.Entry<String, Integer>) o).collect(Collectors.toSet());
//         assertEquals(new HashSet<>(entries), entrySetFromArray);
//     }

//     @Test
//     void entrySetToArrayTypedWorks() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         @SuppressWarnings("unchecked")
//         Map.Entry<String, Integer>[] typedArray = entries.toArray(new Map.Entry[0]);
//         assertEquals(entries.size(), typedArray.length);
//         // Verify each element matches an entry in the map
//         for (Map.Entry<String, Integer> e : typedArray) {
//             assertTrue(entries.contains(e));
//         }
//     }

//     @Test
//     void entrySetSizeAndContainsWhenSealed() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Seal the map
//         sealedState = true;
//         // Read‑only operations must still work
//         assertEquals(map.size(), entries.size());
//         assertTrue(entries.containsAll(map.entrySet()));
//         assertTrue(entries.iterator().hasNext());
//     }

//     @Test
//     void entrySetEntrySetValueWhenSealedThrows() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Seal the map
//         sealedState = true;
//         Map.Entry<String, Integer> entry = entries.iterator().next();
//         assertThrows(IllegalStateException.class, () -> entry.setValue(99));
//     }

//     @Test
//     void entrySetBulkMutationsWhenSealedThrowIllegalStateException() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Seal the map
//         sealedState = true;
//         Collection<Map.Entry<String, Integer>> coll = List.of(new AbstractMap.SimpleEntry<>("one", 1), new AbstractMap.SimpleEntry<>("two", 2));
//         assertThrows(IllegalStateException.class, () -> entries.removeAll(coll));
//         assertThrows(IllegalStateException.class, () -> entries.retainAll(coll));
//         assertThrows(IllegalStateException.class, () -> entries.removeIf(e -> true));
//     }

//     @Test
//     void entrySetIteratorEdgeCases() {
//         // Empty map scenario
//         map.clear();
//         Set<Map.Entry<String, Integer>> emptySet = map.entrySet();
//         // NoSuchElementException on next()
//         Iterator<Map.Entry<String, Integer>> it = emptySet.iterator();
//         assertFalse(it.hasNext());
//         assertThrows(NoSuchElementException.class, it::next);
//         // IllegalStateException when remove() called before next()
//         // Re‑populate map to get a non‑empty iterator
//         map.put("alpha", 1);
//         Set<Map.Entry<String, Integer>> nonEmpty = map.entrySet();
//         Iterator<Map.Entry<String, Integer>> it2 = nonEmpty.iterator();
//         assertThrows(IllegalStateException.class, it2::remove);
//     }

//     @Test
//     void entrySetToArrayEdgeCases() {
//         Set<Map.Entry<String, Integer>> entries = map.entrySet();
//         // Null argument must cause NPE
//         assertThrows(NullPointerException.class, () -> entries.toArray((Map.Entry<String, Integer>[]) null));
//         // Incompatible array type must cause ArrayStoreException
//         String[] wrongArray = new String[0];
//         assertThrows(ArrayStoreException.class, () -> entries.toArray(wrongArray));
//     }
}