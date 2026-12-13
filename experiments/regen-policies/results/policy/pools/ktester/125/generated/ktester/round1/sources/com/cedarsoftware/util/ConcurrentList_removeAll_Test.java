package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_removeAll_Test {

    /**
     * Real instance used for functional behaviour tests
     */
    private ConcurrentList<Integer> realList;

    /**
     * Mocked backing list used to verify delegation
     */
    @Mock
    private List<Integer> mockedBackingList;

    /**
     * ConcurrentList that wraps the mocked backing list
     */
    private ConcurrentList<Integer> listWithMock;

    /**
     * A collection whose iterator throws a {@link RuntimeException}
     * as soon as {@code hasNext()} is called.
     */
    private static class ThrowingIteratorCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public E next() {
                    throw new NoSuchElementException();
                }
            };
        }

        // size is irrelevant for the test
        @Override
        public int size() {
            return 1;
        }
    }

    /**
     * A collection whose {@code contains(Object)} method always throws a {@link RuntimeException}.
     */
    private static class ThrowingContainsCollection<E> extends AbstractCollection<E> {

        @Override
        public boolean contains(Object o) {
            throw new RuntimeException("contains() failure");
        }

        @Override
        public Iterator<E> iterator() {
            // Provide a harmless iterator – it will never be used because contains() throws first.
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            return 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the real list for behavioural tests
        realList = new ConcurrentList<>();
        // Initialise the ConcurrentList that wraps the mock
        // Mockito creates the mock instance before this method runs
        listWithMock = new ConcurrentList<>(mockedBackingList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockedBackingList);
    }

    @Test
    void removeAll_RemovesExistingElements_ReturnsTrue() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3, 2, 4));
        Collection<Integer> toRemove = Arrays.asList(2, 3);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when elements are removed");
        assertEquals(Arrays.asList(1, 2, 4), realList, "List should contain only the elements not removed");
    }

    @Test
    void removeAll_NoMatchingElements_ReturnsFalse() {
        // given
        realList.addAll(Arrays.asList(1, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(2, 3);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll should return false when nothing is removed");
        assertEquals(Arrays.asList(1, 4, 5), realList, "List should remain unchanged");
    }

    @Test
    void removeAll_EmptyCollection_ReturnsFalseAndLeavesListUnchanged() {
        // given
        realList.addAll(Arrays.asList(10, 20));
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = realList.removeAll(empty);
        // then
        assertFalse(result, "removeAll should return false for an empty collection");
        assertEquals(Arrays.asList(10, 20), realList, "List should remain unchanged");
    }

    @Test
    void removeAll_NullCollection_ThrowsNullPointerException() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> realList.removeAll(null), "removeAll should throw NPE when the collection argument is null");
    }

    @Test
    void removeAll_DelegatesToUnderlyingList_WhenWrapped() {
        // given
        Collection<Integer> toRemove = new HashSet<>(Arrays.asList(5, 6));
        // Configure mock to return true when its removeAll is invoked
        when(mockedBackingList.removeAll(toRemove)).thenReturn(true);
        // when
        boolean result = listWithMock.removeAll(toRemove);
        // then
        assertTrue(result, "Result should reflect the mocked backing list's return value");
        // Verify that the mock's removeAll was called exactly once with the same collection
        verify(mockedBackingList, times(1)).removeAll(toRemove);
    }

    @Test
    void removeAll_DelegatesToUnderlyingList_ReturnsFalseWhenNoRemoval() {
        // given
        Collection<String> toRemove = Collections.singleton("missing");
        // Mock returns false
        when(mockedBackingList.removeAll(toRemove)).thenReturn(false);
        // when
        boolean result = listWithMock.removeAll(toRemove);
        // then
        assertFalse(result, "Result should be false when backing list reports no removal");
        verify(mockedBackingList, times(1)).removeAll(toRemove);
    }

    @Test
    void removeAll_OnEmptyConcurrentList_ReturnsFalse() {
        // given: an empty list and a non‑empty collection
        Collection<Integer> toRemove = Arrays.asList(1, 2, 3);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll on an empty list should return false");
        assertTrue(realList.isEmpty(), "List should remain empty");
    }

    @Test
    void removeAll_RemovingSomeExistingElements_ReturnsTrue() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when elements are removed");
        assertEquals(Arrays.asList(1, 3, 5), realList, "Resulting list should be [1,3,5]");
    }

    @Test
    void removeAll_RemovingAllElements_ReturnsTrue() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(1, 2, 3, 4, 5);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when all elements are removed");
        assertTrue(realList.isEmpty(), "List should be empty after removal");
    }

    @Test
    void removeAll_WithCollectionContainingNonPresentElements_ReturnsFalse() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> toRemove = Arrays.asList(10, 20);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll should return false when collection has no matching elements");
        assertEquals(Arrays.asList(1, 2, 3), realList, "List should remain unchanged");
    }

    @Test
    void removeAll_WithCollectionContainingNullValues_ListHasNull_ReturnsTrue() {
        // given: list contains a null element
        realList.addAll(Arrays.asList(1, null, 3, null, 5));
        Collection<Integer> toRemove = Arrays.asList(null, 3);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when null is removed");
        assertEquals(Arrays.asList(1, 5), realList, "List should no longer contain null or 3");
    }

    @Test
    void removeAll_WithCollectionContainingNullValues_ListHasNoNull_ReturnsFalse() {
        // given: list without nulls
        realList.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> toRemove = Collections.singletonList(null);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll should return false when null is not present");
        assertEquals(Arrays.asList(1, 2, 3), realList, "List should remain unchanged");
    }

    @Test
    void removeAll_WithDuplicateElementsInCollection_ReturnsTrue() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(2, 2, 3);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true even if collection has duplicates");
        assertEquals(Arrays.asList(1, 4, 5), realList, "Elements 2 and 3 should be removed");
    }

    @Test
    void removeAll_WithCollectionOfDifferentElementType_ReturnsFalse() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3));
        Collection<String> toRemove = Arrays.asList("a", "b");
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll should return false when collection element types do not match");
        assertEquals(Arrays.asList(1, 2, 3), realList, "List should remain unchanged");
    }

    @Test
    void removeAll_WithSelfRemoval_ReturnsTrueAndClearsList() {
        // given: the list contains some elements
        realList.addAll(Arrays.asList(1, 2, 3));
        // Pass the list itself as the collection
        Collection<Integer> self = realList;
        // when
        boolean result = realList.removeAll(self);
        // then
        assertTrue(result, "removeAll should return true when removing itself");
        assertTrue(realList.isEmpty(), "List should be empty after self‑removal");
    }

    @Test
    void removeAll_ListContainingDuplicateElements_RemovesAllOccurrences_ReturnsTrue() {
        // given
        realList.addAll(Arrays.asList(1, 2, 2, 3, 2, 4));
        Collection<Integer> toRemove = Collections.singletonList(2);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when duplicates are removed");
        assertEquals(Arrays.asList(1, 3, 4), realList, "All occurrences of 2 should be removed");
    }

    @Test
    void removeAll_WithSupersetCollection_ReturnsTrueAndEmptiesList() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        Collection<Integer> toRemove = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
        // when
        boolean result = realList.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when collection is a superset");
        assertTrue(realList.isEmpty(), "List should be empty after removal");
    }

    @Test
    void removeAll_WithSubListView_ReturnsTrueAndRemovesElements() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // According to the API contract subList may be unsupported, but the test case expects it to work.
        // should be [2,3,4]
        List<Integer> sub = realList.subList(1, 4);
        // when
        boolean result = realList.removeAll(sub);
        // then
        assertTrue(result, "removeAll should return true when subList elements are removed");
        assertEquals(Arrays.asList(1, 5), realList, "Remaining elements should be [1,5]");
    }

    @Test
    void removeAll_CollectionThatThrowsDuringIteration_PropagatesRuntimeException() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> throwing = new ThrowingIteratorCollection<>();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> realList.removeAll(throwing), "removeAll should propagate RuntimeException from iterator");
        assertEquals("Iterator failure", ex.getMessage());
    }

    @Test
    void removeAll_CollectionWhoseContainsMethodThrows_PropagatesRuntimeException() {
        // given
        realList.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> throwingContains = new ThrowingContainsCollection<>();
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> realList.removeAll(throwingContains), "removeAll should propagate RuntimeException from contains()");
        assertEquals("contains() failure", ex.getMessage());
    }
}
