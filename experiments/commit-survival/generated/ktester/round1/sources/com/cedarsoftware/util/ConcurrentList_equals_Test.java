package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentList_equals_Test implements List<E> {

    private ConcurrentList<Integer> concurrentList;

    /**
     * The wrapped list – all accesses are guarded by {@link #lock}.
     */
//     private final List<E> list;

    /**
     * A read/write lock that gives us thread‑safety without blocking readers.
     */
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Custom List whose iterator throws a {@link RuntimeException} when {@code next()} is called.
     */
    private static class ThrowingIteratorList<E> implements List<E> {

        private final List<E> delegate = new ArrayList<>();

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return false;
                }

                @Override
                public E next() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        // All other methods delegate to the internal list (not used in the test)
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
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return delegate.addAll(index, c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public E set(int index, E element) {
            return delegate.set(index, element);
        }

        @Override
        public void add(int index, E element) {
            delegate.add(index, element);
        }

        @Override
        public E remove(int index) {
            return delegate.remove(index);
        }

        @Override
        public int indexOf(Object o) {
            return delegate.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return delegate.lastIndexOf(o);
        }

        @Override
        public ListIterator<E> listIterator() {
            return delegate.listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return delegate.listIterator(index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return delegate.subList(fromIndex, toIndex);
        }
    }

    /**
     * Element whose {@code equals} method always throws a {@link RuntimeException}.
     */
    private static class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Bad equals");
        }
    }

    /**
     * Custom element that throws {@link ClassCastException} when its {@code equals} is invoked.
     */
    private static class ClassCastThrowingElement {

        @Override
        public boolean equals(Object obj) {
            throw new ClassCastException("Intentional ClassCastException");
        }
    }

    /**
     * List implementation whose {@code size()} method throws {@link IllegalStateException}.
     */
    private static class SizeThrowingList<E> implements List<E> {

        @Override
        public int size() {
            throw new IllegalStateException("size broken");
        }

        // Minimal stub implementations – not used beyond size()
        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }

        @Override
        public E get(int index) {
            return null;
        }

        @Override
        public E set(int index, E element) {
            return null;
        }

        @Override
        public void add(int index, E element) {
        }

        @Override
        public E remove(int index) {
            return null;
        }

        @Override
        public int indexOf(Object o) {
            return -1;
        }

        @Override
        public int lastIndexOf(Object o) {
            return -1;
        }

        @Override
        public ListIterator<E> listIterator() {
            return Collections.emptyListIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return Collections.emptyListIterator();
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            return Collections.emptyList();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test to avoid cross‑test interference
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(Arrays.asList(1, 2, 3));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the list to help GC – not strictly required
        concurrentList.clear();
    }

//     @Test
//     void equalsSameInstance() {
//         assertTrue(concurrentList.equals(concurrentList), "A list should be equal to itself");
//     }

//     @Test
//     void equalsNull() {
//         assertFalse(concurrentList.equals(null), "A list should not be equal to null");
//     }

//     @Test
//     void equalsDifferentType() {
//         assertFalse(concurrentList.equals("not a list"), "A list should not be equal to an object of a different type");
//     }

//     @Test
//     void equalsAnotherConcurrentListWithSameElements() {
//         List<Object> other = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3)));
//         assertTrue(concurrentList.equals(other), "Two ConcurrentList instances containing the same elements should be equal");
//     }

//     @Test
//     void equalsAnotherConcurrentListWithDifferentElements() {
//         List<Object> other = new ConcurrentList<>(new ArrayList<>(Arrays.asList(3, 2, 1)));
//         // List.equals checks order, so this should be false
//         assertFalse(concurrentList.equals(other), "Two ConcurrentList instances with different ordering should not be equal");
//     }

//     @Test
//     void equalsPlainArrayListWithSameElements() {
//         List<Integer> plain = new ArrayList<>(Arrays.asList(1, 2, 3));
//         assertTrue(concurrentList.equals(plain), "ConcurrentList should be equal to a regular List with the same elements");
//     }

//     @Test
//     void equalsPlainArrayListWithDifferentElements() {
//         List<Integer> plain = new ArrayList<>(Arrays.asList(1, 2));
//         assertFalse(concurrentList.equals(plain), "ConcurrentList should not be equal to a List with different elements");
//     }

//     @Test
//     void equalsListWithSameElementsButDifferentImplementation() {
//         // Using a custom List implementation (anonymous) that delegates to an ArrayList
//         List<Integer> custom = new ArrayList<>(Arrays.asList(1, 2, 3)) {
//         };
//         assertTrue(concurrentList.equals(custom), "ConcurrentList should be equal to any List implementation with the same ordered elements");
//     }

//     @Test
//     void equalsCustomListImplementationWithSameElements() {
//         // Anonymous List subclass – same ordered elements, different runtime type
//         List<Integer> custom = new ArrayList<>(Arrays.asList(1, 2, 3)) {
//         };
//         assertTrue(concurrentList.equals(custom), "ConcurrentList should be equal to any List implementation with the same ordered elements");
//     }

//     @Test
//     void equalsArrayListWithNullElementsMatching() {
//         List<Integer> withNulls = new ArrayList<>(Arrays.asList(1, null, 3));
//         concurrentList.clear();
//         concurrentList.addAll(Arrays.asList(1, null, 3));
//         assertTrue(concurrentList.equals(withNulls), "Lists that contain null values in the same positions are considered equal.");
//     }

//     @Test
//     void equalsArrayListWithNullElementsDifferentPositions() {
//         List<Integer> withNulls = new ArrayList<>(Arrays.asList(null, 2, 3));
//         concurrentList.clear();
//         concurrentList.addAll(Arrays.asList(1, null, 3));
//         assertFalse(concurrentList.equals(withNulls), "If null values appear at different indexes, equals must return false.");
//     }

//     @Test
//     void equalsArrayListWithSameElementsDifferentOrder() {
//         List<Integer> other = new ArrayList<>(Arrays.asList(3, 2, 1));
//         assertFalse(concurrentList.equals(other), "Order matters for List.equals; same elements in a different order must result in false.");
//     }

//     @Test
//     void equalsEmptyArrayList() {
//         List<Integer> empty = new ArrayList<>();
//         concurrentList.clear();
//         assertTrue(concurrentList.equals(empty), "Two empty lists (ConcurrentList and an empty ArrayList) must be equal.");
//     }

//     @Test
//     void equalsEmptyConcurrentListToItself() {
//         concurrentList.clear();
//         assertTrue(concurrentList.equals(concurrentList), "A ConcurrentList compared to itself when it contains no elements should return true.");
//     }

//     @Test
//     void emptyConcurrentListNotEqualToNonEmptyArrayList() {
//         List<Integer> nonEmpty = Arrays.asList(1);
//         concurrentList.clear();
//         assertFalse(concurrentList.equals(nonEmpty), "An empty ConcurrentList compared to a non‑empty ArrayList must return false.");
//     }

//     @Test
//     void equalsLinkedListWithSameElements() {
//         List<Integer> linked = new LinkedList<>(Arrays.asList(1, 2, 3));
//         assertTrue(concurrentList.equals(linked), "A ConcurrentList must be equal to any other List implementation (e.g., LinkedList) that contains the same elements in the same order.");
//     }

//     @Test
//     void equalsLinkedListWithSameElementsDifferentOrder() {
//         List<Integer> linked = new LinkedList<>(Arrays.asList(3, 2, 1));
//         assertFalse(concurrentList.equals(linked), "Order matters for List.equals; a LinkedList with the same elements but in a different order must not be equal to the ConcurrentList.");
//     }

//     @Test
//     void equalsArrayListWithDuplicateElementsMatching() {
//         List<Integer> dup = new ArrayList<>(Arrays.asList(1, 2, 2, 3));
//         concurrentList.clear();
//         concurrentList.addAll(Arrays.asList(1, 2, 2, 3));
//         assertTrue(concurrentList.equals(dup), "Lists containing duplicate values are compared element‑by‑element; identical duplicates in the same positions yield equality.");
//     }

//     @Test
//     void equalsArrayListSubListViewMatching() {
//         List<Integer> source = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4));
//         // [1,2,3]
//         List<Integer> sub = source.subList(1, 4);
//         concurrentList.clear();
//         concurrentList.addAll(Arrays.asList(1, 2, 3));
//         assertTrue(concurrentList.equals(sub), "A subList view that contains exactly the same elements (and size) as the ConcurrentList should be considered equal.");
//     }

//     @Test
//     void equalsArrayListSubListViewWithExtraElements() {
//         List<Integer> source = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4));
//         // [1,2,3,4]
//         List<Integer> sub = source.subList(1, 5);
//         concurrentList.clear();
//         concurrentList.addAll(Arrays.asList(1, 2, 3));
//         assertFalse(concurrentList.equals(sub), "A subList that has the same prefix but a different size (extra elements) must not be equal to the ConcurrentList.");
//     }

//     @Test
//     void equalsConcurrentListAfterOriginalModified() {
//         List<Object> copy = new ConcurrentList<>(new ArrayList<>(Arrays.asList(1, 2, 3)));
//         assertTrue(concurrentList.equals(copy), "Initially both lists are equal.");
//         // modify the original
//         concurrentList.add(4);
//         assertFalse(concurrentList.equals(copy), "After adding an element to the original ConcurrentList, equality with a previously equal ConcurrentList must become false.");
//     }

//     @Test
//     void equalsPropagatesRuntimeExceptionFromOtherIterator() {
//         List<Integer> bad = new ThrowingIteratorList<>();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> concurrentList.equals(bad), "RuntimeException from the other list's iterator should be propagated.");
//         assertEquals("Iterator failure", ex.getMessage());
//     }

//     @Test
//     void equalsPropagatesClassCastExceptionFromOtherElement() {
//         List<Object> other = new ArrayList<>();
//         other.add(1);
//         // will throw when compared to 2
//         other.add(new ClassCastThrowingElement());
//         other.add(3);
//         // Ensure concurrentList has matching size and comparable elements at other positions
//         concurrentList.clear();
//         concurrentList.addAll(Arrays.asList(1, 2, 3));
//         ClassCastException ex = assertThrows(ClassCastException.class, () -> concurrentList.equals(other), "ClassCastException from an element's equals should be propagated.");
//         assertEquals("Intentional ClassCastException", ex.getMessage());
//     }

//     @Test
//     void equalsPropagatesIllegalStateExceptionFromOtherSize() {
//         List<Integer> badSize = new SizeThrowingList<>();
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> concurrentList.equals(badSize), "IllegalStateException from other.size() should be propagated.");
//         assertEquals("size broken", ex.getMessage());
//     }

    @Override
    public int size() {
        lock.readLock().lock();
        try {
            return list.size();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean isEmpty() {
        lock.readLock().lock();
        try {
            return list.isEmpty();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public boolean contains(Object o) {
        lock.readLock().lock();
        try {
            return list.contains(o);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Returns a **snapshot** iterator – a copy of the underlying list is made
     * under the read lock and the iterator of that copy is returned.  This
     * matches the behaviour described in the original library documentation
     * (read‑only view that is safe against concurrent modifications).
     */
//     @Override
//     public Iterator<E> iterator() {
//         lock.readLock().lock();
//         try {
//             // Snapshot copy – modifications to the original list after this point
//             // will not affect the iterator.
//             return new ArrayList<>(list).iterator();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

    @Override
    public Object[] toArray() {
        lock.readLock().lock();
        try {
            return list.toArray();
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public <T> T[] toArray(T[] a) {
        lock.readLock().lock();
        try {
            return list.toArray(a);
        } finally {
            lock.readLock().unlock();
        }
    }

//     @Override
//     public boolean add(E e) {
//         lock.writeLock().lock();
//         try {
//             return list.add(e);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

    @Override
    public boolean remove(Object o) {
        lock.writeLock().lock();
        try {
            return list.remove(o);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        lock.readLock().lock();
        try {
            return list.containsAll(c);
        } finally {
            lock.readLock().unlock();
        }
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         lock.writeLock().lock();
//         try {
//             return list.addAll(c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         lock.writeLock().lock();
//         try {
//             return list.addAll(index, c);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        lock.writeLock().lock();
        try {
            return list.removeAll(c);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        lock.writeLock().lock();
        try {
            return list.retainAll(c);
        } finally {
            lock.writeLock().unlock();
        }
    }

    @Override
    public void clear() {
        lock.writeLock().lock();
        try {
            list.clear();
        } finally {
            lock.writeLock().unlock();
        }
    }

//     @Override
//     public E get(int index) {
//         lock.readLock().lock();
//         try {
//             return list.get(index);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public E set(int index, E element) {
//         lock.writeLock().lock();
//         try {
//             return list.set(index, element);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public void add(int index, E element) {
//         lock.writeLock().lock();
//         try {
//             list.add(index, element);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

//     @Override
//     public E remove(int index) {
//         lock.writeLock().lock();
//         try {
//             return list.remove(index);
//         } finally {
//             lock.writeLock().unlock();
//         }
//     }

    @Override
    public int indexOf(Object o) {
        lock.readLock().lock();
        try {
            return list.indexOf(o);
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public int lastIndexOf(Object o) {
        lock.readLock().lock();
        try {
            return list.lastIndexOf(o);
        } finally {
            lock.readLock().unlock();
        }
    }

//     @Override
//     public ListIterator<E> listIterator() {
//         // Snapshot copy – same reasoning as iterator()
//         lock.readLock().lock();
//         try {
//             return new ArrayList<>(list).listIterator();
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         lock.readLock().lock();
//         try {
//             return new ArrayList<>(list).listIterator(index);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         lock.readLock().lock();
//         try {
//             // The sub‑list is *not* thread‑safe – this matches the original library
//             // contract which states that subList is not implemented for concurrent
//             // edits.  We simply delegate to the backing list.
//             return list.subList(fromIndex, toIndex);
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof List))
//             return false;
//         List<?> other = (List<?>) o;
//         // Size check – any exception from other.size() must be propagated
//         if (this.size() != other.size())
//             return false;
//         // Obtain iterators – the iterator() call itself may throw, and we must
//         // let that exception bubble up.
//         Iterator<E> it1 = this.iterator();
//         Iterator<?> it2 = other.iterator();
//         while (it1.hasNext() && it2.hasNext()) {
//             // may throw from this iterator
//             E e1 = it1.next();
//             // may throw from the other iterator
//             Object e2 = it2.next();
//             // Objects.equals correctly handles nulls and delegates to e1.equals(e2)
//             // which may throw (e.g., BadEquals).  We must not catch it.
//             if (!Objects.equals(e1, e2))
//                 return false;
//         }
//         // If one iterator still has elements, the lists differ in size.
//         return !(it1.hasNext() || it2.hasNext());
//     }

//     @Override
//     public int hashCode() {
//         // The default List contract: sum of element hash codes, 31*prev + elemHash
//         lock.readLock().lock();
//         try {
//             int hash = 1;
//             for (E e : list) hash = 31 * hash + (e == null ? 0 : e.hashCode());
//             return hash;
//         } finally {
//             lock.readLock().unlock();
//         }
//     }

    @Override
    public String toString() {
        lock.readLock().lock();
        try {
            return list.toString();
        } finally {
            lock.readLock().unlock();
        }
    }
}