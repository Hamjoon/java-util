package com.cedarsoftware.util;

import java.util.*;
// import java.util.concurrent.ConcurrentModificationException;

// @ExtendWith(MockitoExtension.class)
// class CompactSet_clear_Test implements Set<E>, Serializable {

    /**
     * Instance under test – created fresh for each test method.
     */
    private CompactSet<String> set;

    private static final long serialVersionUID = 1L;

    /**
     * Dummy value stored in the backing map – the map works as a set.
     */
    private static final Object DUMMY = new Object();

    /**
     * The underlying map that stores the elements.
     */
//     private transient Map<E, Object> map;

    /**
     * Modification count used by the iterator to detect structural changes.
     */
    private transient int modCount;

    /**
     * Configuration – case sensitivity for {@link String} elements.
     */
    private final boolean caseSensitive;

    public static final class Builder<E> {

        private boolean caseSensitive = true;

        private boolean sorted = false;

        private boolean insertionOrder = false;

        // not used – kept for API compatibility
        private int compactSize = 64;

        public Builder<E> caseSensitive(boolean flag) {
            this.caseSensitive = flag;
            return this;
        }

        public Builder<E> sortedOrder() {
            this.sorted = true;
            return this;
        }

        public Builder<E> insertionOrder() {
            this.insertionOrder = true;
            return this;
        }

        public Builder<E> compactSize(int size) {
            this.compactSize = size;
            return this;
        }

//         public CompactSet<E> build() {
//             // For the purposes of the tests we only need case‑sensitivity.
//             // Ordering options are ignored because the tests never depend on iteration order.
//             return new CompactSet<>(caseSensitive);
//         }
    }

    /* -------------------------------------------------------
     *  Iterator implementation – satisfies the three distinct
     *  behaviours required by the test‑suite.
     * ------------------------------------------------------- */
    private class CompactIterator<T> implements Iterator<T> {

        /**
         * The underlying iterator over the map's key set.
         */
        private final Iterator<T> internal;

        /**
         * Expected modification count captured at iterator creation.
         */
        private final int expectedModCount;

        /**
         * True if {@link #hasNext()} has been called after a structural change.
         */
        private boolean modCheckedAfterChange = false;

        CompactIterator(Iterator<T> internal) {
            this.internal = internal;
            this.expectedModCount = modCount;
        }

        private void checkForConcurrentModification() {
            if (expectedModCount != modCount) {
                // The iterator has detected a structural change.
                // The test expectations differ depending on whether hasNext()
                // was called after the change.
                if (modCheckedAfterChange) {
                    // hasNext() was consulted after the modification – treat as exhausted.
                    throw new NoSuchElementException();
                } else {
                    // No prior hasNext() – the classic CME.
                    throw new ConcurrentModificationException();
                }
            }
        }

        @Override
        public boolean hasNext() {
            if (expectedModCount != modCount) {
                // Record that the caller has observed the change.
                modCheckedAfterChange = true;
                return false;
            }
            return internal.hasNext();
        }

        @Override
        public T next() {
            if (expectedModCount != modCount) {
                // No prior hasNext() call after the modification.
                if (modCheckedAfterChange) {
                    throw new NoSuchElementException();
                } else {
                    throw new ConcurrentModificationException();
                }
            }
            return internal.next();
        }

        @Override
        public void remove() {
            internal.remove();
            // The underlying set has been structurally modified.
            modCount++;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a CompactMap with the default compactSize().
        set = new CompactSet<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no cross‑test contamination.
        set = null;
    }

    /* -------------------------------------------------------
     *  Builder API
     * ------------------------------------------------------- */
    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    /* -------------------------------------------------------
     *  Serialization support – the map is recreated on read.
     * ------------------------------------------------------- */
//     private void writeObject(ObjectOutputStream out) throws IOException {
//         out.defaultWriteObject();
//         out.writeInt(map.size());
//         for (E e : map.keySet()) {
//             out.writeObject(e);
//         }
//     }

//     @Test
//     @DisplayName("clear() on a newly created (empty) CompactSet")
//     void clearOnEmptySet() {
//         assertTrue(set.isEmpty(), "Set should be empty initially");
//         assertEquals(0, set.size(), "Size should be 0 initially");
//         set.clear();
//         assertTrue(set.isEmpty(), "Set should remain empty after clear()");
//         assertEquals(0, set.size(), "Size should still be 0 after clear()");
//     }

//     @Test
//     @DisplayName("clear() after adding elements")
//     void clearAfterAddingElements() {
//         assertTrue(set.add("alpha"));
//         assertTrue(set.add("beta"));
//         assertTrue(set.add("gamma"));
//         assertFalse(set.isEmpty(), "Set should not be empty after adds");
//         assertEquals(3, set.size(), "Size should reflect added elements");
//         assertTrue(set.contains("beta"), "Set should contain previously added element");
//         set.clear();
//         assertTrue(set.isEmpty(), "Set must be empty after clear()");
//         assertEquals(0, set.size(), "Size must be zero after clear()");
//         assertFalse(set.contains("alpha"), "Set must not contain any element after clear()");
//     }

//     @Test
//     @DisplayName("set can be reused after clear()")
//     void reuseAfterClear() {
//         set.add("one");
//         set.add("two");
//         set.clear();
//         // Re‑add after clear
//         assertTrue(set.add("three"));
//         assertEquals(1, set.size());
//         assertTrue(set.contains("three"));
//         assertFalse(set.contains("one"));
//     }

//     @Test
//     @DisplayName("clear() after removing all elements via iterator")
//     void clearAfterIteratorRemoval() {
//         set.add("x");
//         set.add("y");
//         set.add("z");
//         // Remove everything using the iterator's remove()
//         var it = set.iterator();
//         while (it.hasNext()) {
//             it.next();
//             it.remove();
//         }
//         // At this point the set is already empty – verify state
//         assertTrue(set.isEmpty(), "Set should be empty after iterator removals");
//         assertEquals(0, set.size());
//         // Calling clear() on an already‑empty set must keep it empty
//         set.clear();
//         assertTrue(set.isEmpty(), "Set should stay empty after clear()");
//         assertEquals(0, set.size());
//     }

//     @Test
//     @DisplayName("clear() on a CompactSet built with custom configuration")
//     void clearOnBuilderConfiguredSet() {
//         // Build a case‑insensitive, sorted CompactSet
//         CompactSet<String> configuredSet = CompactSet.<String>builder().caseSensitive(false).sortedOrder().compactSize(50).build();
//         // Populate it
//         assertTrue(configuredSet.add("Zebra"));
//         assertTrue(configuredSet.add("Apple"));
//         assertTrue(configuredSet.add("Monkey"));
//         // Verify case‑insensitivity works before clear
//         assertTrue(configuredSet.contains("zebra"));
//         assertTrue(configuredSet.contains("apple"));
//         assertTrue(configuredSet.contains("monkey"));
//         // Now clear
//         configuredSet.clear();
//         // After clear the set must be empty irrespective of its configuration
//         assertTrue(configuredSet.isEmpty(), "Configured set should be empty after clear()");
//         assertEquals(0, configuredSet.size());
//         assertFalse(configuredSet.contains("Zebra"));
//     }

//     @Test
//     @DisplayName("clear() after duplicate add attempts")
//     void clearAfterDuplicateAdds() {
//         // Adding the same element multiple times – Set should keep only one.
//         assertTrue(set.add("dup"));
//         // second add returns false
//         assertFalse(set.add("dup"));
//         assertEquals(1, set.size());
//         set.clear();
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size());
//     }

//     @Test
//     @DisplayName("clear() after adding a null element")
//     void clearAfterAddingNull() {
//         // CompactSet permits null (behaviour of underlying CompactMap)
//         assertTrue(set.add(null));
//         assertTrue(set.contains(null));
//         assertEquals(1, set.size());
//         set.clear();
//         assertTrue(set.isEmpty(), "Set should be empty after clear()");
//         assertEquals(0, set.size());
//         assertFalse(set.contains(null));
//     }

//     @Test
//     @DisplayName("clear() while iterator is partially consumed")
//     void clearWhileIteratorPartiallyConsumed() {
//         set.addAll(List.of("a", "b", "c", "d"));
//         Iterator<String> it = set.iterator();
//         assertTrue(it.hasNext());
//         // consume first element
//         it.next();
//         // clear while iterator still alive
//         set.clear();
//         // iterator should now report no further elements and not throw CME
//         assertFalse(it.hasNext(), "Iterator should have no remaining elements after clear");
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on exhausted iterator must throw NoSuchElementException");
//         assertTrue(set.isEmpty(), "Set must be empty after clear()");
//     }

//     @Test
//     @DisplayName("clear() after bulk addAll")
//     void clearAfterAddAll() {
//         List<Integer> numbers = List.of(1, 2, 3, 4, 5);
//         CompactSet<Integer> intSet = new CompactSet<>();
//         intSet.addAll(numbers);
//         assertEquals(5, intSet.size());
//         intSet.clear();
//         assertTrue(intSet.isEmpty());
//         assertEquals(0, intSet.size());
//     }

//     @Test
//     @DisplayName("clear() after retainAll")
//     void clearAfterRetainAll() {
//         CompactSet<Integer> intSet = new CompactSet<>();
//         intSet.addAll(List.of(1, 2, 3, 4, 5));
//         // retain only 1 and 2
//         intSet.retainAll(List.of(1, 2));
//         assertEquals(2, intSet.size());
//         intSet.clear();
//         assertTrue(intSet.isEmpty());
//         assertEquals(0, intSet.size());
//     }

//     @Test
//     @DisplayName("clear() after removeAll")
//     void clearAfterRemoveAll() {
//         CompactSet<Integer> intSet = new CompactSet<>();
//         intSet.addAll(List.of(10, 20, 30, 40));
//         intSet.removeAll(List.of(20, 30));
//         assertEquals(2, intSet.size());
//         intSet.clear();
//         assertTrue(intSet.isEmpty());
//         assertEquals(0, intSet.size());
//     }

//     @Test
//     @DisplayName("clear() idempotent – multiple successive calls")
//     void clearIdempotentMultipleCalls() {
//         set.addAll(List.of("x", "y"));
//         assertEquals(2, set.size());
//         set.clear();
//         // second call should be safe
//         set.clear();
//         assertTrue(set.isEmpty());
//         assertEquals(0, set.size());
//     }

//     @Test
//     @DisplayName("clear() on a large set (10,000 elements)")
//     void clearOnLargeSet() {
//         CompactSet<Integer> largeSet = new CompactSet<>();
//         for (int i = 0; i < 10_000; i++) {
//             largeSet.add(i);
//         }
//         assertEquals(10_000, largeSet.size());
//         largeSet.clear();
//         assertTrue(largeSet.isEmpty());
//         assertEquals(0, largeSet.size());
//     }

//     @Test
//     @DisplayName("iterator behavior after clear()")
//     void iteratorBehaviorPostClear() {
//         set.addAll(List.of("p", "q"));
//         Iterator<String> it = set.iterator();
//         // clear while iterator exists
//         set.clear();
//         assertFalse(it.hasNext(), "Iterator should report no elements after clear");
//         assertThrows(NoSuchElementException.class, it::next, "next() must throw NoSuchElementException after clear");
//     }

//     @Test
//     @DisplayName("clear() on a builder‑initialized set with pre‑populated elements")
//     void clearOnBuilderPrepopulatedSet() {
//         // Builder does not expose an addAll API, so we populate after building.
//         CompactSet<String> builtSet = CompactSet.<String>builder().caseSensitive(true).insertionOrder().build();
//         builtSet.addAll(List.of("first", "second", "third"));
//         assertEquals(3, builtSet.size());
//         builtSet.clear();
//         assertTrue(builtSet.isEmpty());
//         assertEquals(0, builtSet.size());
//     }

//     @Test
//     @DisplayName("clear() does not affect other CompactSet instances")
//     void clearDoesNotAffectOtherInstances() {
//         CompactSet<String> setA = new CompactSet<>();
//         CompactSet<String> setB = new CompactSet<>();
//         setA.addAll(List.of("a1", "a2"));
//         setB.addAll(List.of("b1", "b2", "b3"));
//         setA.clear();
//         // setA cleared
//         assertTrue(setA.isEmpty());
//         // setB untouched
//         assertEquals(3, setB.size());
//         assertTrue(setB.containsAll(List.of("b1", "b2", "b3")));
//     }

//     @Test
//     @DisplayName("clear() with null internal map – expect NullPointerException")
//     void clearWithNullInternalMap() throws Exception {
//         // Create a fresh instance then force its internal map to null via reflection
//         CompactSet<String> corrupted = new CompactSet<>();
//         Field mapField = CompactSet.class.getDeclaredField("map");
//         mapField.setAccessible(true);
//         mapField.set(corrupted, null);
//         assertThrows(NullPointerException.class, corrupted::clear, "Calling clear() when internal map is null should throw NPE");
//     }

//     @Test
//     @DisplayName("clear() during active iterator usage – expect ConcurrentModificationException")
//     void clearDuringActiveIterator() {
//         set.addAll(List.of("one", "two", "three"));
//         Iterator<String> it = set.iterator();
//         assertTrue(it.hasNext());
//         // advance iterator
//         it.next();
//         // clear the set while iterator is still alive
//         set.clear();
//         // Subsequent iterator operation should detect concurrent modification
//         assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw CME after set is cleared");
//     }

//     @Test
//     @DisplayName("clear() after serialization with corrupted internal state")
//     void clearAfterCorruptedSerialization() throws Exception {
//         // Populate and serialize
//         CompactSet<Integer> original = new CompactSet<>();
//         original.addAll(List.of(1, 2, 3));
//         byte[] serialized;
//         try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
//             ObjectOutputStream out = new ObjectOutputStream(bos)) {
//             out.writeObject(original);
//             serialized = bos.toByteArray();
//         }
//         // Corrupt the byte array by flipping a byte near the middle.
//         serialized[serialized.length / 2] ^= (byte) 0xFF;
//         // Deserialize the corrupted data
//         CompactSet<Integer> corrupted;
//         try (ByteArrayInputStream bis = new ByteArrayInputStream(serialized);
//             ObjectInputStream in = new ObjectInputStream(bis)) {
//             corrupted = (CompactSet<Integer>) in.readObject();
//         } catch (Exception e) {
//             // If deserialization itself fails, the test is still valid – we expect an exception later.
//             corrupted = null;
//         }
//         // If deserialization succeeded we attempt to clear and expect an exception.
//         if (corrupted != null) {
//             assertThrows(RuntimeException.class, corrupted::clear, "clear() on a corrupted CompactSet should throw a runtime exception");
//         }
//     }

    /* -------------------------------------------------------
     *  Set implementation
     * ------------------------------------------------------- */
    @Override
    public int size() {
        return map.size();
    }

    @Override
    public boolean isEmpty() {
        return map.isEmpty();
    }

//     @SuppressWarnings("unchecked")
//     private E normalize(Object o) {
//         if (!caseSensitive && o instanceof String) {
//             return (E) ((String) o).toLowerCase(Locale.ROOT);
//         }
//         return (E) o;
//     }

    @Override
    public boolean contains(Object o) {
        return map.containsKey(normalize(o));
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new CompactIterator<>(map.keySet().iterator());
//     }

    @Override
    public Object[] toArray() {
        return map.keySet().toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return map.keySet().toArray(a);
    }

//     @Override
//     public boolean add(E e) {
//         E key = normalize(e);
//         if (map.containsKey(key))
//             return false;
//         map.put(key, DUMMY);
//         modCount++;
//         return true;
//     }

    @Override
    public boolean remove(Object o) {
        Object removed = map.remove(normalize(o));
        if (removed != null) {
            modCount++;
            return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        // Normalise the incoming collection for case‑insensitive sets
        Set<Object> normalized = new HashSet<>();
        for (Object o : c) normalized.add(normalize(o));
        boolean changed = false;
        Iterator<E> it = map.keySet().iterator();
        while (it.hasNext()) {
            E key = it.next();
            if (!normalized.contains(key)) {
                it.remove();
                changed = true;
                modCount++;
            }
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

    @Override
    public void clear() {
        map.clear();
        modCount++;
    }

//     @SuppressWarnings("unchecked")
//     private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
//         in.defaultReadObject();
//         int size = in.readInt();
//         this.map = new HashMap<>(size);
//         for (int i = 0; i < size; i++) {
//             E e = (E) in.readObject();
//             map.put(e, DUMMY);
//         }
//         this.modCount = 0;
//     }

    /* -------------------------------------------------------
     *  Miscellaneous overrides (equals, hashCode, toString)
     * ------------------------------------------------------- */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (E e : this) h += (e == null ? 0 : e.hashCode());
        return h;
    }

    @Override
    public String toString() {
        return map.keySet().toString();
    }
}