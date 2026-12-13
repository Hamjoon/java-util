package com.cedarsoftware.util;

import java.util.AbstractCollection;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class CollectionUtilities_getUnmodifiableCollection_Test {

    /**
     * Custom unmodifiable wrapper for generic collections. Extending
     * {@link AbstractCollection} gives us a sensible {@code equals} and
     * {@code hashCode} implementation that delegates to the underlying collection.
     *
     * @param <E> element type
     */
    private static final class UnmodifiableCollectionWrapper<E> extends AbstractCollection<E> {

        private final Collection<E> delegate;

        UnmodifiableCollectionWrapper(Collection<E> delegate) {
            this.delegate = Objects.requireNonNull(delegate);
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<E> it = delegate.iterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        // -----------------------------------------------------------------
        // Mutating operations – always prohibited
        // -----------------------------------------------------------------
        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        // -----------------------------------------------------------------
        // Equality and hash code – delegate to the underlying collection
        // -----------------------------------------------------------------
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

    /**
     * Supplies empty collections together with the expected wrapper class.
     */
    private static Stream<Arguments> emptyCollectionProvider() {
        return Stream.of(Arguments.of("NavigableSet (TreeSet)", new TreeSet<Integer>(), Collections.unmodifiableNavigableSet(new TreeSet<Integer>()).getClass()), Arguments.of("Set (HashSet)", new HashSet<String>(), Collections.unmodifiableSet(new HashSet<String>()).getClass()), Arguments.of("List (ArrayList)", new ArrayList<String>(), Collections.unmodifiableList(new ArrayList<String>()).getClass()), Arguments.of("Generic Collection (PriorityQueue)", new PriorityQueue<Integer>(), Collections.unmodifiableCollection(new PriorityQueue<Integer>()).getClass()));
    }

    /**
     * Wraps the provided collection in an unmodifiable view that is the most
     * specific possible for the runtime type of the collection.
     *
     * @param <T>        the element type
     * @param collection the collection to wrap; must not be {@code null}
     * @return an unmodifiable view of {@code collection}
     * @throws NullPointerException if {@code collection} is {@code null}
     */
    public static <T> Collection<T> getUnmodifiableCollection(Collection<T> collection) {
        Objects.requireNonNull(collection, "Collection must not be null");
        // Most specific wrappers first – always create a new wrapper, even if the
        // collection is already an unmodifiable view.
        if (collection instanceof NavigableSet) {
            return Collections.unmodifiableNavigableSet((NavigableSet<T>) collection);
        }
        if (collection instanceof SortedSet) {
            return Collections.unmodifiableSortedSet((SortedSet<T>) collection);
        }
        if (collection instanceof Set) {
            return Collections.unmodifiableSet((Set<T>) collection);
        }
        if (collection instanceof List) {
            return Collections.unmodifiableList((List<T>) collection);
        }
        // Generic collection – use a custom wrapper that preserves equals()/hashCode().
        return new UnmodifiableCollectionWrapper<>(collection);
    }

    @Test
    void getUnmodifiableCollection_nullCollection_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getUnmodifiableCollection(null));
        assertEquals("Collection must not be null", ex.getMessage());
    }

    @Test
    void getUnmodifiableCollection_navigableSet_returnsUnmodifiableNavigableSet() {
        NavigableSet<String> original = new TreeSet<>(List.of("a", "b", "c"));
        Collection<String> result = CollectionUtilities.getUnmodifiableCollection(original);
        // The most specific wrapper must be a NavigableSet
        assertTrue(result instanceof NavigableSet, "Result should be a NavigableSet");
        assertNotSame(original, result, "Result must be a new wrapper instance");
        assertEquals(original, result, "Elements must be preserved");
        // Mutating operations must fail
        NavigableSet<String> unmod = (NavigableSet<String>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.add("d"));
    }

    @Test
    void getUnmodifiableCollection_sortedSet_returnsUnmodifiableSortedSet() {
        // A SortedSet that does NOT implement NavigableSet – the unmodifiable view
        // returned by Collections.unmodifiableSortedSet satisfies this.
        SortedSet<Integer> mutable = new TreeSet<>(List.of(1, 2, 3));
        SortedSet<Integer> original = Collections.unmodifiableSortedSet(mutable);
        Collection<Integer> result = CollectionUtilities.getUnmodifiableCollection(original);
        // Must be a SortedSet but not a NavigableSet
        assertTrue(result instanceof SortedSet, "Result should be a SortedSet");
        assertFalse(result instanceof NavigableSet, "Result must NOT be a NavigableSet");
        assertNotSame(original, result, "Result must be a new wrapper");
        assertEquals(original, result, "Elements must be preserved");
        SortedSet<Integer> unmod = (SortedSet<Integer>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.add(4));
    }

    @Test
    void getUnmodifiableCollection_set_returnsUnmodifiableSet() {
        Set<Long> original = new HashSet<>(List.of(10L, 20L, 30L));
        Collection<Long> result = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(result instanceof Set, "Result should be a Set");
        assertFalse(result instanceof List, "Result must not be a List");
        assertNotSame(original, result);
        assertEquals(original, result);
        Set<Long> unmod = (Set<Long>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.remove(10L));
    }

    @Test
    void getUnmodifiableCollection_list_returnsUnmodifiableList() {
        List<String> original = new ArrayList<>(List.of("x", "y"));
        Collection<String> result = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(result instanceof List, "Result should be a List");
        assertNotSame(original, result);
        assertEquals(original, result);
        List<String> unmod = (List<String>) result;
        assertThrows(UnsupportedOperationException.class, () -> unmod.add("z"));
    }

    @Test
    void getUnmodifiableCollection_genericCollection_returnsUnmodifiableCollection() {
        Collection<Integer> original = new PriorityQueue<>(List.of(5, 1, 3));
        Collection<Integer> result = CollectionUtilities.getUnmodifiableCollection(original);
        // Must be the generic unmodifiable collection wrapper
        assertFalse(result instanceof List, "Result must not be a List");
        assertFalse(result instanceof Set, "Result must not be a Set");
        assertFalse(result instanceof SortedSet, "Result must not be a SortedSet");
        assertFalse(result instanceof NavigableSet, "Result must not be a NavigableSet");
        assertNotSame(original, result);
        assertEquals(original, result);
        assertThrows(UnsupportedOperationException.class, () -> result.add(10));
    }

    /* --------------------------------------------------------------
     *  7️⃣ Empty collections – parameterised for each branch
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Empty {0}")
    @MethodSource("emptyCollectionProvider")
    void getUnmodifiableCollection_emptyCollections_returnCorrectWrapper(String description, Collection<?> original, Class<?> expectedWrapperClass) {
        Collection<?> result = CollectionUtilities.getUnmodifiableCollection(original);
        // Verify the wrapper type
        assertTrue(expectedWrapperClass.isInstance(result), () -> "Expected wrapper of type " + expectedWrapperClass.getSimpleName());
        // The wrapper must be a different instance (Collections.unmodifiableXxx always creates a new view)
        assertNotSame(original, result, "Wrapper should not be the same instance as the original");
        // And it must be empty
        assertTrue(result.isEmpty(), "Resulting collection should be empty");
        // Mutating operation must fail
        assertThrows(UnsupportedOperationException.class, () -> result.add(null));
    }
}