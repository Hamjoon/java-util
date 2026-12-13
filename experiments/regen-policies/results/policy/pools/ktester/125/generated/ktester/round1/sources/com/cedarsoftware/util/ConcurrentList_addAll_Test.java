package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_Test {

    @Mock
    private List<Integer> mockBackingList;

    private ConcurrentList<Integer> concurrentList;

    /**
     * import java.util.AbstractList;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.Collection;
     * import org.mockito.*;
     * import java.util.ArrayList;
     * import org.junit.jupiter.api.AfterEach;
     * import static java.lang.Math.E;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.ConcurrentModificationException;
     * import org.junit.jupiter.api.*;
     * import java.util.Iterator;
     * import java.util.ListIterator;
     * import java.util.List;
     *  the underlying list – either a fresh {@link ArrayList} or a user supplied list
     */
//     private final List<E> list;

    /**
     * A collection whose iterator throws {@link IllegalStateException}
     * on the first call to {@code next()}.
     */
    private static class ExceptionThrowingCollection implements Collection<Integer> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Integer next() {
                    if (first) {
                        first = false;
                        throw new IllegalStateException("forced exception");
                    }
                    return 0;
                }
            };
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
        public boolean add(Integer integer) {
            return true;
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
        public boolean addAll(Collection<? extends Integer> c) {
            return true;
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
    }

    /**
     * A collection whose iterator throws {@link ConcurrentModificationException}
     * on the first call to {@code next()}.
     */
    private static class ConcurrentModificationCollection implements Collection<Integer> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<Integer> iterator() {
            return new Iterator<Integer>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return true;
                }

                @Override
                public Integer next() {
                    if (first) {
                        first = false;
                        throw new ConcurrentModificationException("forced CME");
                    }
                    return 0;
                }
            };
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
        public boolean add(Integer integer) {
            return true;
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
        public boolean addAll(Collection<? extends Integer> c) {
            return true;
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
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a ConcurrentList that wraps the mocked backing list
        concurrentList = new ConcurrentList<>(mockBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test interference
        reset(mockBackingList);
    }

    @Test
    void testAddAllDelegatesToBackingListAndReturnsTrue() {
        Collection<Integer> toAdd = List.of(1, 2, 3);
        when(mockBackingList.addAll(toAdd)).thenReturn(true);
        boolean result = concurrentList.addAll(toAdd);
        assertTrue(result, "addAll should return true when the backing list reports a successful addition");
        verify(mockBackingList, times(1)).addAll(toAdd);
    }

    @Test
    void testAddAllDelegatesToBackingListAndReturnsFalse() {
        Collection<Integer> toAdd = List.of(4, 5);
        when(mockBackingList.addAll(toAdd)).thenReturn(false);
        boolean result = concurrentList.addAll(toAdd);
        assertFalse(result, "addAll should return false when the backing list reports no change");
        verify(mockBackingList, times(1)).addAll(toAdd);
    }

    @Test
    void testAddAllWithEmptyCollectionReturnsFalse() {
        Collection<Integer> empty = new ArrayList<>();
        when(mockBackingList.addAll(empty)).thenReturn(false);
        boolean result = concurrentList.addAll(empty);
        assertFalse(result, "addAll should return false when adding an empty collection that does not modify the list");
        verify(mockBackingList, times(1)).addAll(empty);
    }

    @Test
    void testAddAllThrowsNullPointerExceptionWhenCollectionIsNull() {
        Collection<Integer> nullCollection = null;
        assertThrows(NullPointerException.class, () -> concurrentList.addAll(nullCollection), "addAll should propagate NullPointerException when a null collection is supplied");
        verifyNoInteractions(mockBackingList);
    }

    @Test
    void testAddAllNonEmptyCollectionAppendsAndReturnsTrue() {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> toAdd = List.of("a", "b", "c");
        boolean result = list.addAll(toAdd);
        assertTrue(result, "addAll should return true for a non‑empty collection");
        assertEquals(List.of("a", "b", "c"), list, "Elements must be appended in the same order");
    }

    @Test
    void testAddAllEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> empty = Collections.emptyList();
        boolean result = list.addAll(empty);
        assertFalse(result, "addAll should return false when adding an empty collection");
        assertTrue(list.isEmpty(), "List should remain empty");
    }

    @Test
    void testAddAllWithNullElements() {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> withNull = Arrays.asList(null, "x");
        boolean result = list.addAll(withNull);
        assertTrue(result, "addAll should return true when collection contains null elements");
        assertEquals(Arrays.asList(null, "x"), list, "Null element must be stored");
    }

    @Test
    void testAddAllWithDuplicateValues() {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> duplicates = Arrays.asList("dup", "dup");
        boolean result = list.addAll(duplicates);
        assertTrue(result, "addAll should return true when duplicates are added");
        assertEquals(Arrays.asList("dup", "dup"), list, "All duplicates must be preserved");
    }

    @Test
    void testAddAllSingleElement() {
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> single = List.of("only");
        boolean result = list.addAll(single);
        assertTrue(result, "addAll should return true for a single element");
        assertEquals(List.of("only"), list, "List size must be 1 and contain the element");
    }

    @Test
    void testAddAllSelfAddDuplicatesContents() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("x", "y"));
        boolean result = list.addAll(list);
        assertTrue(result, "addAll should return true when adding the list to itself");
        assertEquals(List.of("x", "y", "x", "y"), list, "Self‑add must duplicate the original elements preserving order");
    }

    @Test
    void testAddAllSubListViewAppendsElements() {
        List<String> backing = new ArrayList<>(List.of("a", "b", "c", "d"));
        ConcurrentList<String> list = new ConcurrentList<>(backing);
        // ["b","c"]
        List<String> sub = backing.subList(1, 3);
        boolean result = list.addAll(sub);
        assertTrue(result, "addAll should return true when adding a subList view");
        assertEquals(List.of("a", "b", "c", "d", "b", "c"), list, "List must end with the elements from the subList");
    }

    @Test
    void testAddAllExceptionThrowingCollectionPropagatesException() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertThrows(IllegalStateException.class, () -> list.addAll(new ExceptionThrowingCollection()), "Runtime exception from the supplied collection must propagate");
    }

    @Test
    void testAddAllWithSupertypeCollection() {
        ConcurrentList<Number> list = new ConcurrentList<>();
        Collection<Integer> ints = List.of(1, 2, 3);
        boolean result = list.addAll(ints);
        assertTrue(result, "addAll should accept a collection of a subtype");
        assertEquals(List.of(1, 2, 3), list, "Numeric values must be stored");
    }

    @Test
    void testAddAllUnsupportedOperationExceptionFromBackingList() {
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<Integer> list = new ConcurrentList<>(unmodifiable);
        Collection<Integer> toAdd = List.of(1, 2);
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(toAdd), "addAll must propagate UnsupportedOperationException from an unmodifiable backing list");
    }

    @Test
    void testAddAllClassCastExceptionWhenElementTypesIncompatible() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        Collection<String> strings = List.of("string1", "string2");
        assertThrows(ClassCastException.class, () -> list.addAll((Collection) strings), "addAll must throw ClassCastException when element types are incompatible");
    }

    @Test
    void testAddAllConcurrentModificationExceptionPropagates() {
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertThrows(ConcurrentModificationException.class, () -> list.addAll(new ConcurrentModificationCollection()), "ConcurrentModificationException from the supplied collection must propagate");
    }

//     @Override
//     public synchronized int size() {
//         return list.size();
//     }

//     @Override
//     public synchronized E get(int index) {
//         return list.get(index);
//     }

//     @Override
//     public synchronized boolean add(E e) {
//         return list.add(e);
//     }

//     @Override
//     public synchronized void clear() {
//         list.clear();
//     }

//     @Override
//     public synchronized E set(int index, E element) {
//         return list.set(index, element);
//     }

//     @Override
//     public synchronized void add(int index, E element) {
//         list.add(index, element);
//     }

//     @Override
//     public synchronized E remove(int index) {
//         return list.remove(index);
//     }

    /**
     * Adds all elements from the supplied collection to this list.
     * <p>
     * The method follows the contract of {@link List#addAll(Collection)}:
     * <ul>
     *   <li>throws {@link NullPointerException} if the collection is {@code null}</li>
     *   <li>returns {@code false} if the collection is empty (no change)</li>
     *   <li>propagates any runtime exception thrown while iterating the collection
     *       (e.g. {@link IllegalStateException}, {@link ConcurrentModificationException},
     *       {@link ClassCastException})</li>
     *   <li>propagates {@link UnsupportedOperationException} from the backing list</li>
     * </ul>
     *
     * @param c collection containing elements to be added to this list
     * @return {@code true} if this list changed as a result of the call
     */
//     @Override
//     public synchronized boolean addAll(Collection<? extends E> c) {
//         // Null collections must raise NPE – this mirrors the JDK behaviour.
//         Objects.requireNonNull(c, "The collection to add must not be null");
//         // Adding an empty collection does not modify the list.
//         if (c.isEmpty()) {
//             return false;
//         }
//         /*
//          * We must iterate over the supplied collection before delegating to the
//          * backing list.  Doing so guarantees that any exception thrown by the
//          * collection's iterator (including IllegalStateException, CME, or
//          * ClassCastException) is observed by the caller.
//          *
//          * A snapshot is taken using a new ArrayList – this also handles the
//          * self‑add case (list.addAll(list)) because we copy the current contents
//          * before mutating the backing list.
//          */
//         List<E> snapshot;
//         if (// self‑add optimisation
//         c == this) {
//             snapshot = new ArrayList<>(this);
//         } else {
//             // The constructor iterates over the collection, so any exception is
//             // automatically propagated.
//             snapshot = new ArrayList<>(c);
//         }
//         // Delegate to the backing list; any UnsupportedOperationException will
//         // bubble up unchanged.
//         return list.addAll(snapshot);
//     }

//     @Override
//     public synchronized Iterator<E> iterator() {
//         // Snapshot the current state; the returned iterator is unmodifiable.
//         List<E> snapshot = new ArrayList<>(list);
//         return Collections.unmodifiableList(snapshot).iterator();
//     }

//     @Override
//     public synchronized ListIterator<E> listIterator(int index) {
//         // The API explicitly marks this operation as unsupported.
//         throw new UnsupportedOperationException("listIterator(int) is not supported");
//     }

//     @Override
//     public synchronized List<E> subList(int fromIndex, int toIndex) {
//         // Sub‑list views are not safe in a concurrent context.
//         throw new UnsupportedOperationException("subList is not supported");
//     }
}