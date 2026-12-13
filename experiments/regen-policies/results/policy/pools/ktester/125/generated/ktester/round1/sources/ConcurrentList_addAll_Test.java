package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.function.Supplier;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_Test {

    @Mock
    private List<Integer> mockBackingList;

    private ConcurrentList<Integer> concurrentList;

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
        // GIVEN
        Collection<Integer> toAdd = List.of(1, 2, 3);
        when(mockBackingList.addAll(toAdd)).thenReturn(true);
        // WHEN
        boolean result = concurrentList.addAll(toAdd);
        // THEN
        assertTrue(result, "addAll should return true when the backing list reports a successful addition");
        verify(mockBackingList, times(1)).addAll(toAdd);
    }

    @Test
    void testAddAllDelegatesToBackingListAndReturnsFalse() {
        // GIVEN
        Collection<Integer> toAdd = List.of(4, 5);
        when(mockBackingList.addAll(toAdd)).thenReturn(false);
        // WHEN
        boolean result = concurrentList.addAll(toAdd);
        // THEN
        assertFalse(result, "addAll should return false when the backing list reports no change");
        verify(mockBackingList, times(1)).addAll(toAdd);
    }

    @Test
    void testAddAllWithEmptyCollectionReturnsFalse() {
        // GIVEN
        Collection<Integer> empty = new ArrayList<>();
        when(mockBackingList.addAll(empty)).thenReturn(false);
        // WHEN
        boolean result = concurrentList.addAll(empty);
        // THEN
        assertFalse(result, "addAll should return false when adding an empty collection that does not modify the list");
        verify(mockBackingList, times(1)).addAll(empty);
    }

    @Test
    void testAddAllThrowsNullPointerExceptionWhenCollectionIsNull() {
        // GIVEN
        Collection<Integer> nullCollection = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> concurrentList.addAll(nullCollection), "addAll should propagate NullPointerException when a null collection is supplied");
        // No interaction with the mock should occur
        verifyNoInteractions(mockBackingList);
    }

    @Test
    void testAddAllNonEmptyCollectionAppendsAndReturnsTrue() {
        // GIVEN
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> toAdd = List.of("a", "b", "c");
        // WHEN
        boolean result = list.addAll(toAdd);
        // THEN
        assertTrue(result, "addAll should return true for a non‑empty collection");
        assertEquals(List.of("a", "b", "c"), list, "Elements must be appended in the same order");
    }

    @Test
    void testAddAllEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
        // GIVEN
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> empty = Collections.emptyList();
        // WHEN
        boolean result = list.addAll(empty);
        // THEN
        assertFalse(result, "addAll should return false when adding an empty collection");
        assertTrue(list.isEmpty(), "List should remain empty");
    }

    @Test
    void testAddAllWithNullElements() {
        // GIVEN
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> withNull = Arrays.asList(null, "x");
        // WHEN
        boolean result = list.addAll(withNull);
        // THEN
        assertTrue(result, "addAll should return true when collection contains null elements");
        assertEquals(Arrays.asList(null, "x"), list, "Null element must be stored");
    }

    @Test
    void testAddAllWithDuplicateValues() {
        // GIVEN
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> duplicates = Arrays.asList("dup", "dup");
        // WHEN
        boolean result = list.addAll(duplicates);
        // THEN
        assertTrue(result, "addAll should return true when duplicates are added");
        assertEquals(Arrays.asList("dup", "dup"), list, "All duplicates must be preserved");
    }

    @Test
    void testAddAllSingleElement() {
        // GIVEN
        ConcurrentList<String> list = new ConcurrentList<>();
        Collection<String> single = List.of("only");
        // WHEN
        boolean result = list.addAll(single);
        // THEN
        assertTrue(result, "addAll should return true for a single element");
        assertEquals(List.of("only"), list, "List size must be 1 and contain the element");
    }

    @Test
    void testAddAllSelfAddDuplicatesContents() {
        // GIVEN
        ConcurrentList<String> list = new ConcurrentList<>();
        // initial state ["x","y"]
        list.addAll(List.of("x", "y"));
        // WHEN
        // self‑add
        boolean result = list.addAll(list);
        // THEN
        assertTrue(result, "addAll should return true when adding the list to itself");
        assertEquals(List.of("x", "y", "x", "y"), list, "Self‑add must duplicate the original elements preserving order");
    }

    @Test
    void testAddAllSubListViewAppendsElements() {
        // GIVEN
        List<String> backing = new ArrayList<>(List.of("a", "b", "c", "d"));
        ConcurrentList<String> list = new ConcurrentList<>(backing);
        // ["b","c"]
        List<String> sub = backing.subList(1, 3);
        // WHEN
        boolean result = list.addAll(sub);
        // THEN
        assertTrue(result, "addAll should return true when adding a subList view");
        assertEquals(List.of("a", "b", "c", "d", "b", "c"), list, "List must end with the elements from the subList");
    }

    @Test
    void testAddAllExceptionThrowingCollectionPropagatesException() {
        // GIVEN
        ConcurrentList<Integer> list = new ConcurrentList<>();
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> list.addAll(new ExceptionThrowingCollection()), "Runtime exception from the supplied collection must propagate");
    }

    @Test
    void testAddAllWithSupertypeCollection() {
        // GIVEN
        ConcurrentList<Number> list = new ConcurrentList<>();
        Collection<Integer> ints = List.of(1, 2, 3);
        // WHEN
        boolean result = list.addAll(ints);
        // THEN
        assertTrue(result, "addAll should accept a collection of a subtype");
        assertEquals(List.of(1, 2, 3), list, "Numeric values must be stored");
    }

    @Test
    void testAddAllUnsupportedOperationExceptionFromBackingList() {
        // GIVEN
        List<Integer> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        ConcurrentList<Integer> list = new ConcurrentList<>(unmodifiable);
        Collection<Integer> toAdd = List.of(1, 2);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(toAdd), "addAll must propagate UnsupportedOperationException from an unmodifiable backing list");
    }

    @Test
    void testAddAllClassCastExceptionWhenElementTypesIncompatible() {
        // GIVEN
        ConcurrentList<Integer> list = new ConcurrentList<>();
        Collection<String> strings = List.of("string1", "string2");
        // WHEN / THEN
        // Cast to raw Collection to bypass compile‑time generic checks; a ClassCastException should be thrown at runtime.
        assertThrows(ClassCastException.class, () -> list.addAll((Collection) strings), "addAll must throw ClassCastException when element types are incompatible");
    }

    @Test
    void testAddAllConcurrentModificationExceptionPropagates() {
        // GIVEN
        ConcurrentList<Integer> list = new ConcurrentList<>();
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> list.addAll(new ConcurrentModificationCollection()), "ConcurrentModificationException from the supplied collection must propagate");
    }
}
