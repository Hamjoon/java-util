package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
// class SealableList_retainAll_Test implements List<T> {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /* --------------------------------------------------------------
     * Parameterized tests for the "normal (not sealed)" behaviour
     * -------------------------------------------------------------- */
//     @Nested
//     @DisplayName("retainAll – normal (not sealed) behaviour")
    class NormalBehaviour {

        private SealableList<String> stringList;

//         @BeforeEach
        void initStringList() {
            // a fresh list for each parameterized execution
            stringList = new SealableList<>(new ArrayList<>(), () -> false);
            stringList.add("a");
            stringList.add("b");
            stringList.add("c");
        }

//         static Stream<Arguments> normalCases() {
//             return Stream.of(// retain a subset – list should shrink and method returns true
//             Arguments.of(Arrays.asList("a", "c"), true, Arrays.asList("a", "c")), // retain exactly the same elements – no change, returns false
//             Arguments.of(Arrays.asList("a", "b", "c"), false, Arrays.asList("a", "b", "c")), // retain empty collection – list becomes empty, returns true
//             Arguments.of(Collections.emptyList(), true, Collections.emptyList()), // retain collection with no common elements – list becomes empty, returns true
//             Arguments.of(Arrays.asList("x", "y"), true, Collections.emptyList()));
//         }

//         @ParameterizedTest(name = "retainAll({0}) => changed={1}, result={2}")
//         @MethodSource("normalCases")
//         void testRetainAllNormalBehaviour(List<String> retainCollection, boolean expectedChanged, List<String> expectedResult) {
//             // when
//             boolean changed = stringList.retainAll(retainCollection);
//             // then
//             assertEquals(expectedChanged, changed, "retainAll should return " + expectedChanged + " for collection " + retainCollection);
//             assertEquals(expectedResult.size(), stringList.size(), "Resulting list size should match expected");
//             assertIterableEquals(expectedResult, stringList, "List contents after retainAll should match expected");
//         }

//         @Test
//         void testRetainAllNullCollectionThrowsNPE() {
//             assertThrows(NullPointerException.class, () -> stringList.retainAll(null), "retainAll should propagate NullPointerException when collection is null");
//         }
    }

    /* --------------------------------------------------------------
     * Tests for sealed behaviour – expecting IllegalStateException
     * -------------------------------------------------------------- */
//     @Nested
//     @DisplayName("retainAll – sealed behaviour")
    class SealedBehaviour {

        private SealableList<String> sealedStringList;

//         @BeforeEach
        void initSealedList() {
            sealedStringList = new SealableList<>(new ArrayList<>(), () -> true);
            sealedStringList.add("a");
            sealedStringList.add("b");
            sealedStringList.add("c");
        }

//         @Test
//         void testRetainAllWhenSealedAlwaysThrows() {
//             List<String> retain = Arrays.asList("a", "b");
//             assertThrows(IllegalStateException.class, () -> sealedStringList.retainAll(retain), "When sealed, retainAll must throw IllegalStateException regardless of collection");
//         }
    }

    private static class SealableListIterator<E> implements ListIterator<E> {

        private final ListIterator<E> delegate;

        private final Runnable checkSealed;

        SealableListIterator(ListIterator<E> delegate, Runnable checkSealed) {
            this.delegate = delegate;
            this.checkSealed = checkSealed;
        }

        @Override
        public boolean hasNext() {
            return delegate.hasNext();
        }

        @Override
        public E next() {
            return delegate.next();
        }

        @Override
        public boolean hasPrevious() {
            return delegate.hasPrevious();
        }

        @Override
        public E previous() {
            return delegate.previous();
        }

        @Override
        public int nextIndex() {
            return delegate.nextIndex();
        }

        @Override
        public int previousIndex() {
            return delegate.previousIndex();
        }

        @Override
        public void remove() {
            checkSealed.run();
            delegate.remove();
        }

        @Override
        public void set(E e) {
            checkSealed.run();
            delegate.set(e);
        }

        @Override
        public void add(E e) {
            checkSealed.run();
            delegate.add(e);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // initialise with a mutable list and the sealed‑state supplier
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        list.add(10);
        list.add(20);
        list.add(30);
    }

    /**
     * Throws {@link IllegalStateException} when the list is currently sealed.
     */
    private void throwIfSealed() {
        if (sealedSupplier.get()) {
            throw new IllegalStateException("This list has been sealed and is now immutable");
        }
    }

//     @Test
//     void testRetainAllRemovesUnwantedElements() {
//         // given
//         List<Integer> retain = Arrays.asList(20, 30, 40);
//         // when
//         boolean changed = list.retainAll(retain);
//         // then
//         assertTrue(changed, "retainAll should report a change when elements are removed");
//         assertEquals(2, list.size(), "List should contain only the retained elements");
//         assertTrue(list.contains(20));
//         assertTrue(list.contains(30));
//         assertFalse(list.contains(10));
//     }

//     @Test
//     void testRetainAllNoChangeReturnsFalse() {
//         // given
//         List<Integer> retain = Arrays.asList(10, 20, 30);
//         // when
//         boolean changed = list.retainAll(retain);
//         // then
//         assertFalse(changed, "retainAll should return false when the list is unchanged");
//         assertEquals(3, list.size(), "List size should remain unchanged");
//         assertTrue(list.containsAll(retain));
//     }

//     @Test
//     void testRetainAllWhenSealedThrows() {
//         // given
//         sealedState = true;
//         List<Integer> retain = Collections.singletonList(20);
//         // when / then
//         assertThrows(IllegalStateException.class, () -> list.retainAll(retain), "retainAll should throw IllegalStateException when the list is sealed");
//     }

//     @Test
//     void testRetainAllWithEmptyCollectionClearsList() {
//         // given
//         List<Integer> empty = Collections.emptyList();
//         // when
//         boolean changed = list.retainAll(empty);
//         // then
//         assertTrue(changed, "retainAll should report a change when clearing the list");
//         assertTrue(list.isEmpty(), "List should be empty after retaining an empty collection");
//     }

//     @Test
//     void testRetainAllWithNullCollectionThrowsNPE() {
//         // given
//         List<Integer> nullList = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> list.retainAll(nullList), "retainAll should propagate NullPointerException for a null argument");
//     }

    /* --------------------------------------------------------------
     * Test for underlying list that does not support modification
     * -------------------------------------------------------------- */
//     @Test
//     void testRetainAllPropagatesUnsupportedOperationExceptionFromUnderlyingList() {
//         // given: an unmodifiable list wrapped by SealableList (still unsealed)
//         List<String> base = Collections.unmodifiableList(new ArrayList<>(Arrays.asList("a", "b", "c")));
//         SealableList<String> unmodifiableSealable = new SealableList<>(base, () -> false);
//         // when / then: attempting to retain a different collection should trigger
//         // UnsupportedOperationException from the underlying list implementation
//         assertThrows(UnsupportedOperationException.class, () -> unmodifiableSealable.retainAll(Arrays.asList("a", "b")), "retainAll should propagate UnsupportedOperationException from an unmodifiable underlying list");
//     }

//     @Override
//     public boolean add(T e) {
//         throwIfSealed();
//         return list.add(e);
//     }

//     @Override
//     public void add(int index, T element) {
//         throwIfSealed();
//         list.add(index, element);
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         Objects.requireNonNull(c);
//         throwIfSealed();
//         return list.addAll(c);
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         Objects.requireNonNull(c);
//         throwIfSealed();
//         return list.addAll(index, c);
//     }

    @Override
    public void clear() {
        throwIfSealed();
        list.clear();
    }

//     @Override
//     public T remove(int index) {
//         throwIfSealed();
//         return list.remove(index);
//     }

    @Override
    public boolean remove(Object o) {
        throwIfSealed();
        return list.remove(o);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        throwIfSealed();
        return list.removeAll(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        throwIfSealed();
        return list.retainAll(c);
    }

//     @Override
//     public T set(int index, T element) {
//         throwIfSealed();
//         return list.set(index, element);
//     }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean isEmpty() {
        return list.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return list.contains(o);
    }

//     @Override
//     public Iterator<T> iterator() {
//         final Iterator<T> it = list.iterator();
//         return new Iterator<T>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public T next() {
//                 return it.next();
//             }
// 
//             @Override
//             public void remove() {
//                 throwIfSealed();
//                 it.remove();
//             }
//         };
//     }

    @Override
    public Object[] toArray() {
        return list.toArray();
    }

    @Override
    public <E> E[] toArray(E[] a) {
        return list.toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return list.containsAll(c);
    }

//     @Override
//     public T get(int index) {
//         return list.get(index);
//     }

    @Override
    public int indexOf(Object o) {
        return list.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return list.lastIndexOf(o);
    }

//     @Override
//     public ListIterator<T> listIterator() {
//         return new SealableListIterator<>(list.listIterator(), this::throwIfSealed);
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         return new SealableListIterator<>(list.listIterator(index), this::throwIfSealed);
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         // The sub‑list should honour the same sealed‑state supplier.
//         return new SealableList<>(list.subList(fromIndex, toIndex), sealedSupplier);
//     }

    @Override
    public boolean equals(Object o) {
        return list.equals(o);
    }

    @Override
    public int hashCode() {
        return list.hashCode();
    }

    @Override
    public String toString() {
        return list.toString();
    }
}