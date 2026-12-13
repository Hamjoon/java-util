package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_retainAll_Test {

    private ConcurrentList<Integer> list;

    /**
     * A collection whose {@link Iterator} throws a {@link RuntimeException}
     * when {@link Iterator#hasNext()} is called.
     */
    private static class ExceptionThrowingCollection implements Collection<String> {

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
        public Iterator<String> iterator() {
            return new Iterator<String>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public String next() {
                    return null;
                }

                @Override
                public void remove() {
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
        public boolean add(String s) {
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
        public boolean addAll(Collection<? extends String> c) {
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
    }

    /**
     * A collection whose {@link #contains(Object)} method throws an {@link IllegalStateException}.
     */
    private static class ExceptionOnContainsCollection implements Collection<String> {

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
            throw new IllegalStateException("contains failure");
        }

        @Override
        public Iterator<String> iterator() {
            return Collections.singleton("dummy").iterator();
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
        public boolean add(String s) {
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
        public boolean addAll(Collection<? extends String> c) {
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
    }

    @BeforeEach
    void setupBeforeEach() {
        list = new ConcurrentList<>();
    }

    /**
     * Provides arguments for {@link #retainAllFunctionalScenarios}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>initial list contents</li>
     *   <li>collection passed to retainAll</li>
     *   <li>expected list after operation</li>
     *   <li>expected return value (true if list changed)</li>
     *   <li>description for readability</li>
     * </ul>
     */
//     private static Stream<Arguments> retainAllFunctionalScenarios() {
//         // arrange
//         list.addAll(initial);
//         // act
//         boolean changed = list.retainAll(retainCollection);
//         // assert
//         assertEquals(expectedChanged, changed, "retainAll should return " + expectedChanged + " for scenario: " + description);
//         assertEquals(expected, list, "List contents after retainAll do not match expected for scenario: " + description);
//     }

//     @Test
//     void retainAllShouldRemoveElementsNotInCollection_andReturnTrue() {
//         // arrange
//         list.addAll(Arrays.asList("1", "2", "3", "4", "5"));
//         // act
//         boolean changed = list.retainAll(Arrays.asList("2", "4", "6"));
//         // assert
//         assertTrue(changed, "retainAll should return true when the list is modified");
//         assertEquals(Arrays.asList("2", "4"), list, "List should contain only the retained elements");
//     }

//     @Test
//     void retainAllWhenNoElementsAreRemovedShouldReturnFalse() {
//         // arrange
//         list.addAll(Arrays.asList("1", "2", "3"));
//         // act
//         boolean changed = list.retainAll(Arrays.asList("1", "2", "3", "4"));
//         // assert
//         assertFalse(changed, "retainAll should return false when the list is not modified");
//         assertEquals(Arrays.asList("1", "2", "3"), list, "List content should remain unchanged");
//     }

    @Test
    void retainAllWithWrapperModeDelegatesToUnderlyingList() {
        // arrange – create a mock backing list
        @SuppressWarnings("unchecked")
        List<String> backingMock = mock(List.class);
        // define behaviour of the mock for retainAll
        when(backingMock.retainAll(Mockito.anyCollection())).thenReturn(true);
        // create ConcurrentList that wraps the mock
        ConcurrentList<String> wrapped = new ConcurrentList<>(backingMock);
        Collection<String> toRetain = Arrays.asList("a", "b", "c");
        // act
        boolean result = wrapped.retainAll(toRetain);
        // assert – verify delegation and result
        assertTrue(result, "Result should be whatever the backing list returns");
        verify(backingMock, times(1)).retainAll(eq(toRetain));
    }

//     @Test
//     void retainAllWithNullCollectionThrowsNullPointerException() {
//         // arrange
//         list.addAll(Arrays.asList("1", "2", "3"));
//         // act & assert
//         assertThrows(NullPointerException.class, () -> list.retainAll(null), "retainAll should throw NullPointerException when the argument collection is null");
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("retainAllFunctionalScenarios")
//     void retainAllFunctionalScenarios(List<String> initial, Collection<String> retainCollection, List<String> expected, boolean expectedChanged, String description) {
//         // arrange
//         list.addAll(initial);
//         // act
//         boolean changed = list.retainAll(retainCollection);
//         // assert
//         assertEquals(expectedChanged, changed, "retainAll should return " + expectedChanged + " for scenario: " + description);
//         assertEquals(expected, list, "List contents after retainAll do not match expected for scenario: " + description);
//     }

    @Test
    void retainAllWithSameInstanceCollectionReturnsFalseAndNoChange() {
        // arrange – the collection passed is the exact same instance as the backing list
        List<String> backing = new ArrayList<>(Arrays.asList("same", "list"));
        ConcurrentList<String> sameInstanceList = new ConcurrentList<>(backing);
        // act
        boolean changed = sameInstanceList.retainAll(backing);
        // assert
        assertFalse(changed, "retainAll should return false when called with the same collection instance");
        assertEquals(Arrays.asList("same", "list"), sameInstanceList, "List content must remain unchanged when same instance is used");
    }

//     @Test
//     void retainAllWhenUnderlyingCollectionThrowsRuntimeExceptionPropagatesIt() {
//         // arrange – a collection whose iterator throws RuntimeException
//         Collection<String> badCollection = new ExceptionThrowingCollection();
//         list.addAll(Arrays.asList("a", "b"));
//         // act & assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> list.retainAll(badCollection), "retainAll should propagate RuntimeException from the collection");
//         assertEquals("Iterator failure", ex.getMessage());
//     }

//     @Test
//     void retainAllWhenCollectionContainsThrowsIllegalStateExceptionPropagatesIt() {
//         // arrange – a collection whose contains(Object) throws IllegalStateException
//         Collection<String> badCollection = new ExceptionOnContainsCollection();
//         list.addAll(Arrays.asList("a", "b"));
//         // act & assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> list.retainAll(badCollection), "retainAll should propagate IllegalStateException from collection.contains()");
//         assertEquals("contains failure", ex.getMessage());
//     }
}