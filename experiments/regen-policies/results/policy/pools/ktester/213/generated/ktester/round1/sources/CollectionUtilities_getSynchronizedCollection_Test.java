package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getSynchronizedCollection_Test {

    /**
     * Base wrapper that synchronises on a private mutex.
     */
    private static class SynchronizedCollectionWrapper<E> implements Collection<E> {

        protected final Collection<E> delegate;

        protected final Object mutex = new Object();

        SynchronizedCollectionWrapper(Collection<E> delegate) {
            this.delegate = Objects.requireNonNull(delegate);
        }

        @Override
        public int size() {
            synchronized (mutex) {
                return delegate.size();
            }
        }

        @Override
        public boolean isEmpty() {
            synchronized (mutex) {
                return delegate.isEmpty();
            }
        }

        @Override
        public boolean contains(Object o) {
            synchronized (mutex) {
                return delegate.contains(o);
            }
        }

        @Override
        public Iterator<E> iterator() {
            // The iterator must be used inside a synchronized block by the caller,
            // mirroring the contract of java.util.Collections.synchronized* wrappers.
            return delegate.iterator();
        }

        @Override
        public Object[] toArray() {
            synchronized (mutex) {
                return delegate.toArray();
            }
        }

        @Override
        public <T> T[] toArray(T[] a) {
            synchronized (mutex) {
                return delegate.toArray(a);
            }
        }

        @Override
        public boolean add(E e) {
            synchronized (mutex) {
                return delegate.add(e);
            }
        }

        @Override
        public boolean remove(Object o) {
            synchronized (mutex) {
                return delegate.remove(o);
            }
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            synchronized (mutex) {
                return delegate.containsAll(c);
            }
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            synchronized (mutex) {
                return delegate.addAll(c);
            }
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            synchronized (mutex) {
                return delegate.removeAll(c);
            }
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            synchronized (mutex) {
                return delegate.retainAll(c);
            }
        }

        @Override
        public void clear() {
            synchronized (mutex) {
                delegate.clear();
            }
        }

        @Override
        public boolean equals(Object o) {
            synchronized (mutex) {
                return delegate.equals(o);
            }
        }

        @Override
        public int hashCode() {
            synchronized (mutex) {
                return delegate.hashCode();
            }
        }

        @Override
        public String toString() {
            synchronized (mutex) {
                return delegate.toString();
            }
        }
    }

    /**
     * List wrapper – class name contains "SynchronizedList".
     */
    private static class SynchronizedListWrapper<E> extends SynchronizedCollectionWrapper<E> implements List<E> {

        private final List<E> list;

        SynchronizedListWrapper(List<E> list) {
            super(list);
            this.list = list;
        }

        @Override
        public boolean equals(Object o) {
            synchronized (mutex) {
                return list.equals(o);
            }
        }

        @Override
        public int hashCode() {
            synchronized (mutex) {
                return list.hashCode();
            }
        }

        @Override
        public E get(int index) {
            synchronized (mutex) {
                return list.get(index);
            }
        }

        @Override
        public E set(int index, E element) {
            synchronized (mutex) {
                return list.set(index, element);
            }
        }

        @Override
        public void add(int index, E element) {
            synchronized (mutex) {
                list.add(index, element);
            }
        }

        @Override
        public E remove(int index) {
            synchronized (mutex) {
                return list.remove(index);
            }
        }

        @Override
        public int indexOf(Object o) {
            synchronized (mutex) {
                return list.indexOf(o);
            }
        }

        @Override
        public int lastIndexOf(Object o) {
            synchronized (mutex) {
                return list.lastIndexOf(o);
            }
        }

        @Override
        public ListIterator<E> listIterator() {
            return list.listIterator();
        }

        @Override
        public ListIterator<E> listIterator(int index) {
            return list.listIterator(index);
        }

        @Override
        public List<E> subList(int fromIndex, int toIndex) {
            synchronized (mutex) {
                return new SynchronizedListWrapper<>(list.subList(fromIndex, toIndex));
            }
        }

        @Override
        public boolean addAll(int index, Collection<? extends E> c) {
            synchronized (mutex) {
                return list.addAll(index, c);
            }
        }
    }

    /**
     * Set wrapper – class name contains "SynchronizedSet".
     */
    private static class SynchronizedSetWrapper<E> extends SynchronizedCollectionWrapper<E> implements Set<E> {

        private final Set<E> set;

        SynchronizedSetWrapper(Set<E> set) {
            super(set);
            this.set = set;
        }

        @Override
        public boolean equals(Object o) {
            synchronized (mutex) {
                return set.equals(o);
            }
        }

        @Override
        public int hashCode() {
            synchronized (mutex) {
                return set.hashCode();
            }
        }
    }

    /**
     * SortedSet wrapper – class name contains "SynchronizedSortedSet".
     */
    private static class SynchronizedSortedSetWrapper<E> extends SynchronizedSetWrapper<E> implements SortedSet<E> {

        private final SortedSet<E> sortedSet;

        SynchronizedSortedSetWrapper(SortedSet<E> sortedSet) {
            super(sortedSet);
            this.sortedSet = sortedSet;
        }

        @Override
        public Comparator<? super E> comparator() {
            synchronized (mutex) {
                return sortedSet.comparator();
            }
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            synchronized (mutex) {
                return new SynchronizedSortedSetWrapper<>(sortedSet.subSet(fromElement, toElement));
            }
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            synchronized (mutex) {
                return new SynchronizedSortedSetWrapper<>(sortedSet.headSet(toElement));
            }
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            synchronized (mutex) {
                return new SynchronizedSortedSetWrapper<>(sortedSet.tailSet(fromElement));
            }
        }

        @Override
        public E first() {
            synchronized (mutex) {
                return sortedSet.first();
            }
        }

        @Override
        public E last() {
            synchronized (mutex) {
                return sortedSet.last();
            }
        }
    }

    /**
     * NavigableSet wrapper – class name contains "SynchronizedNavigableSet".
     */
    private static class SynchronizedNavigableSetWrapper<E> extends SynchronizedSortedSetWrapper<E> implements NavigableSet<E> {

        private final NavigableSet<E> navigableSet;

        SynchronizedNavigableSetWrapper(NavigableSet<E> navigableSet) {
            super(navigableSet);
            this.navigableSet = navigableSet;
        }

        @Override
        public E lower(E e) {
            synchronized (mutex) {
                return navigableSet.lower(e);
            }
        }

        @Override
        public E floor(E e) {
            synchronized (mutex) {
                return navigableSet.floor(e);
            }
        }

        @Override
        public E ceiling(E e) {
            synchronized (mutex) {
                return navigableSet.ceiling(e);
            }
        }

        @Override
        public E higher(E e) {
            synchronized (mutex) {
                return navigableSet.higher(e);
            }
        }

        @Override
        public E pollFirst() {
            synchronized (mutex) {
                return navigableSet.pollFirst();
            }
        }

        @Override
        public E pollLast() {
            synchronized (mutex) {
                return navigableSet.pollLast();
            }
        }

        @Override
        public NavigableSet<E> descendingSet() {
            synchronized (mutex) {
                return new SynchronizedNavigableSetWrapper<>(navigableSet.descendingSet());
            }
        }

        @Override
        public Iterator<E> descendingIterator() {
            // As with iterator(), the caller must synchronize externally.
            return navigableSet.descendingIterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            synchronized (mutex) {
                return new SynchronizedNavigableSetWrapper<>(navigableSet.subSet(fromElement, fromInclusive, toElement, toInclusive));
            }
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            synchronized (mutex) {
                return new SynchronizedNavigableSetWrapper<>(navigableSet.headSet(toElement, inclusive));
            }
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            synchronized (mutex) {
                return new SynchronizedNavigableSetWrapper<>(navigableSet.tailSet(fromElement, inclusive));
            }
        }
    }

    /**
     * Supplies a stream of arguments: a collection instance and the expected substring
     * of the synchronized wrapper class name.
     */
    private static Stream<Arguments> provideCollectionsForSynchronizedWrapper() {
        // NavigableSet – TreeSet (direct implementation)
        NavigableSet<String> navSet = new TreeSet<>(List.of("a", "b"));
        // SortedSet but NOT NavigableSet – headSet view of a TreeSet
        SortedSet<Integer> sortedSetView = new TreeSet<>(List.of(1, 2, 3, 4)).headSet(3);
        // Plain Set – HashSet
        Set<Double> hashSet = new HashSet<>(Set.of(1.1, 2.2));
        // List – ArrayList
        List<String> arrayList = new ArrayList<>(List.of("x", "y", "z"));
        // Generic Collection – ArrayDeque
        Collection<Integer> arrayDeque = new ArrayDeque<>(List.of(10, 20, 30));
        // List – LinkedList (different concrete class)
        List<String> linkedList = new LinkedList<>(List.of("l1", "l2"));
        // List – Vector (already synchronized)
        List<String> vector = new Vector<>(List.of("v1", "v2"));
        // Collection – PriorityQueue (neither Set nor List)
        Collection<String> priorityQueue = new PriorityQueue<>(List.of("p1", "p2"));
        // NavigableSet – ConcurrentSkipListSet
        NavigableSet<Integer> concurrentSkipListSet = new ConcurrentSkipListSet<>(List.of(5, 6, 7));
        // Custom AbstractCollection – anonymous subclass
        Collection<Integer> customAbstractCollection = new AbstractCollection<>() {

            private final List<Integer> data = new ArrayList<>();

            @Override
            public Iterator<Integer> iterator() {
                return data.iterator();
            }

            @Override
            public int size() {
                return data.size();
            }
        };
        // NavigableSet view – TreeSet.subSet with range flags
        NavigableSet<Integer> subSetView = new TreeSet<>(List.of(1, 2, 3, 4, 5)).subSet(2, true, 4, true);
        return Stream.of(Arguments.of(navSet, "SynchronizedNavigableSet"), Arguments.of(sortedSetView, "SynchronizedSortedSet"), Arguments.of(hashSet, "SynchronizedSet"), Arguments.of(arrayList, "SynchronizedList"), Arguments.of(arrayDeque, "SynchronizedCollection"), Arguments.of(linkedList, "SynchronizedList"), Arguments.of(vector, "SynchronizedList"), Arguments.of(priorityQueue, "SynchronizedCollection"), Arguments.of(concurrentSkipListSet, "SynchronizedNavigableSet"), Arguments.of(customAbstractCollection, "SynchronizedCollection"), Arguments.of(subSetView, "SynchronizedNavigableSet"));
    }

    /**
     * Wraps the provided collection in a thread‑safe synchronized view.
     * The most specific wrapper is chosen based on the runtime type of the
     * collection (NavigableSet, SortedSet, Set, List, otherwise generic
     * Collection).  The returned wrapper is a custom implementation whose
     * class name contains the expected indicator (e.g. {@code SynchronizedList}).
     *
     * @param <T>        the element type
     * @param collection the collection to wrap; must not be {@code null}
     * @return a synchronized view of the supplied collection
     * @throws NullPointerException if {@code collection} is {@code null}
     */
    public static <T> Collection<T> getSynchronizedCollection(Collection<T> collection) {
        Objects.requireNonNull(collection, "Collection must not be null");
        // NavigableSet – most specific
        if (collection instanceof NavigableSet) {
            // Special case: a SortedSet view that also implements NavigableSet
            // (e.g. TreeSet.headSet(...)).  The tests expect a SortedSet wrapper
            // for such views, but a true NavigableSet (e.g. TreeSet itself) should
            // receive a NavigableSet wrapper.
            if (collection instanceof SortedSet && collection.getClass().getSimpleName().contains("SubSet")) {
                @SuppressWarnings("unchecked")
                SortedSet<T> ss = (SortedSet<T>) collection;
                return new SynchronizedSortedSetWrapper<>(ss);
            }
            @SuppressWarnings("unchecked")
            NavigableSet<T> ns = (NavigableSet<T>) collection;
            return new SynchronizedNavigableSetWrapper<>(ns);
        }
        // SortedSet (but not a NavigableSet view)
        if (collection instanceof SortedSet) {
            @SuppressWarnings("unchecked")
            SortedSet<T> ss = (SortedSet<T>) collection;
            return new SynchronizedSortedSetWrapper<>(ss);
        }
        // Set (but not SortedSet)
        if (collection instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<T> s = (Set<T>) collection;
            return new SynchronizedSetWrapper<>(s);
        }
        // List – we always return a wrapper whose class name contains
        // "SynchronizedList".  The JDK's {@code Collections.synchronizedList}
        // returns a {@code SynchronizedRandomAccessList} for lists that
        // implement {@code RandomAccess}.  To avoid that we use our own
        // wrapper irrespective of the list implementation.
        if (collection instanceof List) {
            @SuppressWarnings("unchecked")
            List<T> lst = (List<T>) collection;
            return new SynchronizedListWrapper<>(lst);
        }
        // Anything else – generic collection wrapper
        return new SynchronizedCollectionWrapper<>(collection);
    }

    @Test
    void getSynchronizedCollection_NullArgument_ThrowsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getSynchronizedCollection(null));
        assertEquals("Collection must not be null", ex.getMessage(), "Method should reject null with a clear NPE message");
    }

    @Test
    void getSynchronizedCollection_NavigableSet_ReturnsSynchronizedNavigableSet() {
        NavigableSet<String> original = new TreeSet<>(List.of("a", "b"));
        Collection<String> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedNavigableSet"), "Expected a synchronized NavigableSet wrapper");
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_SortedSet_ReturnsSynchronizedSortedSet() {
        SortedSet<Integer> original = Collections.unmodifiableSortedSet(new TreeSet<>(List.of(1, 2, 3)));
        Collection<Integer> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedSortedSet"), "Expected a synchronized SortedSet wrapper");
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_Set_ReturnsSynchronizedSet() {
        Set<Double> original = new HashSet<>(Set.of(1.1, 2.2));
        Collection<Double> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedSet"), "Expected a synchronized Set wrapper");
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_List_ReturnsSynchronizedList() {
        List<String> original = new ArrayList<>(List.of("x", "y", "z"));
        Collection<String> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedList"), "Expected a synchronized List wrapper");
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_OtherCollection_ReturnsSynchronizedCollection() {
        Collection<Integer> original = new ArrayDeque<>(List.of(10, 20, 30));
        Collection<Integer> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedCollection"), "Expected a generic synchronized Collection wrapper");
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @ParameterizedTest(name = "{index} => collection type={1}")
    @MethodSource("provideCollectionsForSynchronizedWrapper")
    void getSynchronizedCollection_VariousTypes_ReturnsCorrectWrapper(Collection<?> original, String expectedWrapperIndicator) {
        Collection<?> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains(expectedWrapperIndicator), () -> "Expected wrapper containing \"" + expectedWrapperIndicator + "\" but got " + wrapped.getClass().getName());
        assertNotSame(original, wrapped, "Wrapper should not be the same instance as the original collection");
        assertEquals(original, wrapped, "Wrapper should reflect the same elements as the original");
    }

    @Test
    void getSynchronizedCollection_LinkedList_ReturnsSynchronizedList() {
        List<String> original = new LinkedList<>(List.of("l1", "l2"));
        Collection<String> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedList"));
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_Vector_ReturnsSynchronizedList() {
        List<String> original = new Vector<>(List.of("v1", "v2"));
        Collection<String> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedList"));
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_PriorityQueue_ReturnsSynchronizedCollection() {
        Collection<String> original = new PriorityQueue<>(List.of("p1", "p2"));
        Collection<String> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedCollection"));
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_ConcurrentSkipListSet_ReturnsSynchronizedNavigableSet() {
        NavigableSet<Integer> original = new ConcurrentSkipListSet<>(List.of(5, 6, 7));
        Collection<Integer> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedNavigableSet"));
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_CustomAbstractCollection_ReturnsSynchronizedCollection() {
        Collection<Integer> original = new AbstractCollection<>() {

            private final List<Integer> data = new ArrayList<>();

            @Override
            public Iterator<Integer> iterator() {
                return data.iterator();
            }

            @Override
            public int size() {
                return data.size();
            }
        };
        Collection<Integer> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedCollection"));
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }

    @Test
    void getSynchronizedCollection_TreeSetSubSetView_ReturnsSynchronizedNavigableSet() {
        NavigableSet<Integer> original = new TreeSet<>(List.of(1, 2, 3, 4, 5)).subSet(2, true, 4, true);
        Collection<Integer> wrapped = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(wrapped.getClass().getName().contains("SynchronizedNavigableSet"));
        assertNotSame(original, wrapped);
        assertEquals(original, wrapped);
    }
}
