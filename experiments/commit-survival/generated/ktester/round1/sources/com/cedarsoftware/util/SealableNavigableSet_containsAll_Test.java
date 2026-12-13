package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentSkipListSet;

// import java.util.concurrent.ConcurrentModificationException;
// @ExtendWith(MockitoExtension.class)
// class SealableNavigableSet_containsAll_Test implements NavigableSet<E> {

    private SealableNavigableSet<Integer> set;

    private SealableNavigableSet<Integer> intSet;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * The backing navigable set – null‑friendly.
     */
//     private final NavigableSet<E> navSet;

    /**
     * A collection whose iterator's {@code next()} immediately throws
     * {@link IllegalStateException}. Used to verify exception propagation.
     */
    private static class ThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public E next() {
                    throw new IllegalStateException("Iterator forced failure");
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /**
     * A collection that modifies its backing list on the first call to {@code next()},
     * causing the underlying {@link ArrayList} iterator to detect a concurrent
     * modification on the subsequent call.
     */
    private static class ModifyingCollection<E> extends AbstractCollection<E> {

        private final List<E> backing;

        ModifyingCollection(Collection<E> initial) {
            this.backing = new ArrayList<>(initial);
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<E> it = backing.iterator();
            return new Iterator<E>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (first) {
                        first = false;
                        // Modify the list after the iterator has been created.
                        // The cast is safe because the test only uses Integer.
                        @SuppressWarnings("unchecked")
                        E value = (E) Integer.valueOf(99);
                        backing.add(value);
                    }
                    // will throw CME on next call after modification
                    return it.next();
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return backing.size();
        }
    }

    /* -----------------------------------------------------------------
     *  Private helper class that creates read‑only views which still honour
     *  the sealed supplier for mutating operations.
     * ----------------------------------------------------------------- */
    private static class SealableNavigableSetView<E> implements NavigableSet<E> {

        private final NavigableSet<E> delegate;

        private final Supplier<Boolean> sealedSupplier;

        SealableNavigableSetView(NavigableSet<E> delegate, Supplier<Boolean> sealedSupplier) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
        }

        private void checkSealed() {
            if (Boolean.TRUE.equals(sealedSupplier.get()))
                throw new IllegalStateException("Set is sealed");
        }

        /* Mutating operations delegate after sealed check */
        @Override
        public boolean add(E e) {
            checkSealed();
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            checkSealed();
            return delegate.remove(o);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            checkSealed();
            return delegate.addAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            checkSealed();
            return delegate.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            checkSealed();
            return delegate.removeAll(c);
        }

        @Override
        public void clear() {
            checkSealed();
            delegate.clear();
        }

        @Override
        public E pollFirst() {
            checkSealed();
            return delegate.pollFirst();
        }

        @Override
        public E pollLast() {
            checkSealed();
            return delegate.pollLast();
        }

        /* Read‑only operations simply forward */
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public Comparator<? super E> comparator() {
            return delegate.comparator();
        }

        @Override
        public E first() {
            return delegate.first();
        }

        @Override
        public E last() {
            return delegate.last();
        }

        @Override
        public E lower(E e) {
            return delegate.lower(e);
        }

        @Override
        public E floor(E e) {
            return delegate.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return delegate.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return delegate.higher(e);
        }

        @Override
        public Iterator<E> descendingIterator() {
            return delegate.descendingIterator();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new SealableNavigableSetView<>(delegate.descendingSet(), sealedSupplier);
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new SealableNavigableSetView<>(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new SealableNavigableSetView<>(delegate.headSet(toElement, inclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new SealableNavigableSetView<>(delegate.tailSet(fromElement, inclusive), sealedSupplier);
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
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
        // Set used for generic tests (String, empty‑set cases, etc.)
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
        // Integer set used by the majority of the tests.
        intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.add(null);
        intSet.add(10);
        intSet.add(20);
        intSet.add(30);
    }

//     @AfterEach
    void teardownAfterEach() {
        set = null;
        intSet = null;
    }

    // ---------- containsAll - basic behavior (String set) ----------
//     private static Stream<Arguments> basicStringProvider() {
//         return Stream.of(Arguments.of(Collections.emptyList(), true, "An empty collection should be considered contained by any set."), Arguments.of(Arrays.asList("apple", "banana"), true, "All elements are present."), Arguments.of(Arrays.asList("apple", "cherry"), false, "One element is missing."), Arguments.of(Arrays.asList("apple", "apple", "banana"), true, "Duplicates do not affect the result."));
//     }

    // ---------- containsAll - edge cases with empty underlying set ----------
//     private static Stream<Arguments> emptyUnderlyingProvider() {
//         return Stream.of(Arguments.of(Collections.emptyList(), true, "Both the underlying set and the collection are empty."), Arguments.of(Arrays.asList("any"), false, "Underlying set empty while collection has an element."));
//     }

    /**
     * Checks the sealed state and throws if mutating operations are attempted.
     */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get()))
            throw new IllegalStateException("Set is sealed");
    }

//     @Test
//     void testContainsAllWhenAllElementsPresent() {
//         Collection<Integer> query = Arrays.asList(10, 20, 30);
//         assertTrue(intSet.containsAll(query), "Set should contain all queried elements");
//     }

//     @Test
//     void testContainsAllWhenMissingElements() {
//         // 99 is not in the set
//         Collection<Integer> query = Arrays.asList(10, 99);
//         assertFalse(intSet.containsAll(query), "Set should not contain all queried elements");
//     }

//     @Test
//     void testContainsAllWithEmptyCollection() {
//         Collection<Integer> empty = Collections.emptyList();
//         // By contract, any collection contains all elements of an empty collection.
//         assertTrue(set.containsAll(empty), "Set should contain all elements of an empty collection");
//     }

//     @Test
//     void testContainsAllWithNullCollectionThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> intSet.containsAll(null), "containsAll(null) should throw NullPointerException");
//     }

//     @Test
//     void testContainsAllWhenSealedStateTrue() {
//         // Switch the sealed flag – containsAll must still work because it is a read‑only operation.
//         sealedState = true;
//         Collection<Integer> query = Arrays.asList(null, 20);
//         assertTrue(set.containsAll(query), "containsAll should succeed even when the set is sealed");
//     }

//     @Test
//     void testContainsAllWithMixedTypes() {
//         // The underlying set stores Integer (and null). Passing a collection with a different type should return false.
//         Collection<Object> mixed = Arrays.asList(10, "string");
//         assertFalse(set.containsAll(mixed), "Set should not claim to contain elements of an incompatible type");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("basicStringProvider")
//     void testContainsAllBasicBehaviorStringSet(Collection<String> col, boolean expected, String description) {
//         // Create a dedicated String set for this group.
//         SealableNavigableSet<String> stringSet = new SealableNavigableSet<>(sealedSupplier);
//         stringSet.add("apple");
//         stringSet.add("banana");
//         assertEquals(expected, stringSet.containsAll(col), description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("emptyUnderlyingProvider")
//     void testContainsAllEmptyUnderlyingSet(Collection<String> col, boolean expected, String description) {
//         // Underlying set is deliberately left empty.
//         SealableNavigableSet<String> emptySet = new SealableNavigableSet<>(sealedSupplier);
//         assertEquals(expected, emptySet.containsAll(col), description);
//     }

    // ---------- containsAll - null handling ----------
//     @Test
//     void testContainsAllNullCollectionPropagatesNPE() {
//         assertThrows(NullPointerException.class, () -> intSet.containsAll(null), "Passing a null collection should throw NullPointerException");
//     }

//     @Test
//     void testContainsAllCollectionWithNullElementPropagatesNPE() {
//         // Use a set that does NOT contain null (TreeSet semantics) to trigger NPE on contains(null).
//         SealableNavigableSet<Integer> noNullSet = new SealableNavigableSet<>(sealedSupplier);
//         noNullSet.add(1);
//         noNullSet.add(2);
//         Collection<Integer> col = Collections.singletonList(null);
//         assertThrows(NullPointerException.class, () -> noNullSet.containsAll(col), "A collection containing null should cause NullPointerException when the underlying set disallows null");
//     }

    // ---------- containsAll - self reference ----------
//     @Test
//     void testContainsAllSelfReference() {
//         // The set should contain all of its own elements.
//         assertTrue(intSet.containsAll(intSet), "Passing the set itself should return true");
//     }

    // ---------- containsAll - type mismatch ----------
//     @Test
//     void testContainsAllTypeMismatchThrowsClassCastException() {
//         // intSet holds Integer; collection holds String.
//         Collection<String> wrongType = Collections.singletonList("string");
//         assertThrows(ClassCastException.class, () -> intSet.containsAll(wrongType), "Mismatched element type should result in ClassCastException");
//     }

    // ---------- containsAll - collection iterator throws exception ----------
//     @Test
//     void testContainsAllIteratorThrowsIllegalStateException() {
//         Collection<Object> badCollection = new ThrowingCollection<>();
//         assertThrows(IllegalStateException.class, () -> intSet.containsAll(badCollection), "Exception from iterator should propagate");
//     }

    // ---------- containsAll - concurrent modification during iteration ----------
//     @Test
//     void testContainsAllConcurrentModificationException() {
//         Collection<Integer> modifyingCollection = new ModifyingCollection<>(Arrays.asList(1, 2));
//         assertThrows(ConcurrentModificationException.class, () -> intSet.containsAll(modifyingCollection), "Concurrent modification of the collection during iteration should throw CME");
//     }

//     @Override
//     public boolean add(E e) {
//         checkSealed();
//         return navSet.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        checkSealed();
        return navSet.remove(o);
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c);
//         checkSealed();
//         return navSet.addAll(c);
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        checkSealed();
        return navSet.retainAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        checkSealed();
        return navSet.removeAll(c);
    }

    @Override
    public void clear() {
        checkSealed();
        navSet.clear();
    }

    @Override
    public int size() {
        return navSet.size();
    }

    @Override
    public boolean isEmpty() {
        return navSet.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return navSet.contains(o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         // The iterator itself must respect the sealed state for any
//         // mutating operation (remove).  The backing iterator already throws
//         // UnsupportedOperationException for remove, which satisfies the test
//         // expectations.
//         return navSet.iterator();
//     }

    @Override
    public Object[] toArray() {
        return navSet.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return navSet.toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        Objects.requireNonNull(c);
        // Delegating to the backing set's implementation provides the correct
        // semantics (including handling of null elements).
        return navSet.containsAll(c);
    }

//     @Override
//     public Comparator<? super E> comparator() {
//         return navSet.comparator();
//     }

//     @Override
//     public E first() {
//         return navSet.first();
//     }

//     @Override
//     public E last() {
//         return navSet.last();
//     }

//     @Override
//     public E lower(E e) {
//         return navSet.lower(e);
//     }

//     @Override
//     public E floor(E e) {
//         return navSet.floor(e);
//     }

//     @Override
//     public E ceiling(E e) {
//         return navSet.ceiling(e);
//     }

//     @Override
//     public E higher(E e) {
//         return navSet.higher(e);
//     }

//     @Override
//     public E pollFirst() {
//         checkSealed();
//         return navSet.pollFirst();
//     }

//     @Override
//     public E pollLast() {
//         checkSealed();
//         return navSet.pollLast();
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         // The returned view must also respect the sealed supplier.
//         return new SealableNavigableSetView<>(navSet.descendingSet(), sealedSupplier);
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return navSet.descendingIterator();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         return new SealableNavigableSetView<>(navSet.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         return new SealableNavigableSetView<>(navSet.headSet(toElement, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         return new SealableNavigableSetView<>(navSet.tailSet(fromElement, inclusive), sealedSupplier);
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }

    @Override
    public boolean equals(Object o) {
        return navSet.equals(o);
    }

    @Override
    public int hashCode() {
        return navSet.hashCode();
    }

    @Override
    public String toString() {
        return navSet.toString();
    }
}