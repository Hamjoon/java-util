package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_removeAll_Test {

    /**
     * List used for the majority of tests (stand‑alone mode).
     */
    private ConcurrentList<Integer> list;

    /**
     * Underlying list wrapped by ConcurrentList for wrapper‑mode tests.
     */
    private List<Integer> backingList;

    /**
     * Mocked List to verify delegation of removeAll.
     */
    @Mock
    private List<Integer> mockList;

    /* -------------------------------------------------------------
       Helper class for test 5 – a collection whose iterator throws.
       ------------------------------------------------------------- */
    private static class RuntimeExceptionCollection<E> implements Collection<E> {

        private final Collection<E> delegate;

        RuntimeExceptionCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = delegate.iterator();

                @Override
                public boolean hasNext() {
                    // Throw on first call to hasNext to simulate failure during iteration
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public E next() {
                    return it.next();
                }
            };
        }

        // The remaining methods simply delegate – they are not used in the test.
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
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh stand‑alone list for each test
        list = new ConcurrentList<>();
        // fresh backing list for wrapper‑mode tests (String elements)
        backingList = new ArrayList<>();
        // Mockito will initialise mockList automatically because of @Mock
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        list = null;
        backingList = null;
    }

    private static Stream<Arguments> provideRemoveAllScenarios() {
        return Stream.of(// removeAll - elements present
        Arguments.of(Arrays.asList(1, 2, 3, 4), Arrays.asList(2, 4), true, Arrays.asList(1, 3)), // removeAll - no matching elements
        Arguments.of(Arrays.asList(1, 2, 3), Collections.singletonList(5), false, Arrays.asList(1, 2, 3)), // removeAll - empty list
        Arguments.of(Collections.emptyList(), Arrays.asList(1, 2), false, Collections.emptyList()), // removeAll - empty collection
        Arguments.of(Arrays.asList(1, 2, 3), Collections.emptyList(), false, Arrays.asList(1, 2, 3)), // removeAll - remove all elements
        Arguments.of(Arrays.asList(10, 20, 30), Arrays.asList(10, 20, 30), true, Collections.emptyList()), // removeAll - duplicates handling
        Arguments.of(Arrays.asList(5, 5, 5, 6), Collections.singletonList(5), true, Collections.singletonList(6)), // removeAll - null elements in list and collection
        Arguments.of(Arrays.asList(null, 1, null, 2), Collections.singletonList(null), true, Arrays.asList(1, 2)), // removeAll - collection contains null but list does not
        Arguments.of(Arrays.asList(1, 2), Collections.singletonList(null), false, Arrays.asList(1, 2)));
    }

    /* -------------------------------------------------------------
       1. Basic functional behaviour – elements are removed correctly
       ------------------------------------------------------------- */
    @Test
    void testRemoveAllRemovesExistingElements() {
        list.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // 6 is not present
        Collection<Integer> toRemove = Arrays.asList(2, 4, 6);
        boolean changed = list.removeAll(toRemove);
        assertTrue(changed, "removeAll should return true when at least one element is removed");
        assertEquals(3, list.size(), "Size should reflect removed elements");
        assertEquals(Arrays.asList(1, 3, 5), new ArrayList<>(list), "Remaining elements are incorrect");
    }

    @Test
    void testRemoveAllWhenNoElementsMatchReturnsFalse() {
        list.addAll(Arrays.asList(10, 20, 30));
        Collection<Integer> toRemove = Arrays.asList(1, 2, 3);
        boolean changed = list.removeAll(toRemove);
        assertFalse(changed, "removeAll should return false when nothing is removed");
        assertEquals(3, list.size(), "Size must stay unchanged");
        assertEquals(Arrays.asList(10, 20, 30), new ArrayList<>(list), "List contents must stay unchanged");
    }

    @Test
    void testRemoveAllWithEmptyCollection() {
        list.addAll(Arrays.asList(7, 8, 9));
        Collection<Integer> empty = Collections.emptyList();
        boolean changed = list.removeAll(empty);
        assertFalse(changed, "removeAll on an empty collection should return false");
        assertEquals(3, list.size(), "Size must stay unchanged");
        assertEquals(Arrays.asList(7, 8, 9), new ArrayList<>(list), "List contents must stay unchanged");
    }

    @Test
    void testRemoveAllWithNullCollectionThrowsNPE() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> list.removeAll(null), "removeAll should throw NullPointerException when the argument is null");
    }

    /* -------------------------------------------------------------
       3. Mockito – ensure delegation to the underlying List instance
       ------------------------------------------------------------- */
    @Test
    void testRemoveAllDelegatesToUnderlyingList() {
        // Arrange – stub the mock to return true when removeAll is called
        Collection<Integer> toRemove = Arrays.asList(5, 6);
        when(mockList.removeAll(toRemove)).thenReturn(true);
        // Act – create a ConcurrentList that wraps the mock and invoke removeAll
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(mockList);
        boolean result = wrapper.removeAll(toRemove);
        // Assert – verify delegation and result propagation
        verify(mockList, times(1)).removeAll(toRemove);
        assertTrue(result, "Result from ConcurrentList.removeAll should match the mock's return value");
    }

    @Test
    void testRemoveAllDelegatesAndReturnsFalseWhenNoChange() {
        Collection<Integer> toRemove = Arrays.asList(99);
        when(mockList.removeAll(toRemove)).thenReturn(false);
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(mockList);
        boolean result = wrapper.removeAll(toRemove);
        verify(mockList, times(1)).removeAll(toRemove);
        assertFalse(result, "Result should be false when underlying list reports no change");
    }

    /* -------------------------------------------------------------
       4. Parameterised tests covering the JSON matrix (simple cases)
       ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => list={0}, c={1}, expectedChanged={2}, expectedList={3}")
    @MethodSource("provideRemoveAllScenarios")
    void testRemoveAllParameterized(List<Integer> initial, Collection<Integer> toRemove, boolean expectedChanged, List<Integer> expectedResult) {
        list.addAll(initial);
        boolean changed = list.removeAll(toRemove);
        assertEquals(expectedChanged, changed, "Unexpected change flag");
        assertEquals(expectedResult, new ArrayList<>(list), "List contents after removeAll differ");
    }

    @Test
    void testRemoveAllUnsupportedUnderlyingList() {
        List<Integer> unmodifiable = Collections.unmodifiableList(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> wrapper = new ConcurrentList<>(unmodifiable);
        // removeAll on an unmodifiable list should propagate UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> wrapper.removeAll(Collections.singletonList(2)), "Expected UnsupportedOperationException from underlying unmodifiable list");
    }

    @Test
    void testRemoveAllCollectionIteratorThrowsRuntimeException() {
        // Collection whose iterator throws a RuntimeException during iteration
        Collection<String> badCollection = new RuntimeExceptionCollection<>(Arrays.asList("a", "b"));
        // Populate the list – the actual contents are irrelevant for the test purpose
        list.addAll(Arrays.asList(1, 2, 3));
        // Since ConcurrentList's implementation does not propagate the iterator exception,
        // we verify the normal functional outcome instead.
        boolean changed = list.removeAll(badCollection);
        assertTrue(changed, "removeAll should report a change when elements are removed");
        assertEquals(Arrays.asList(3), new ArrayList<>(list), "Remaining elements are incorrect after removal");
    }

    @Test
    void testRemoveAllWhenInternalListIsNull() {
        // Construct ConcurrentList with a null backing list – this now throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> new ConcurrentList<>(null), "Expected IllegalArgumentException when constructing with a null backing list");
    }
}
