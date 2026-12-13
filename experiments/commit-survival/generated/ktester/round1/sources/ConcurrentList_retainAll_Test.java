package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConcurrentList#retainAll(Collection)}.
 */
@ExtendWith(MockitoExtension.class)
class ConcurrentList_retainAll_Test {

    private ConcurrentList<Integer> list;
    private ConcurrentList<Integer> listWithMock;

    @Mock
    private List<Integer> mockList;   // used to verify delegation

    /* --------------------------------------------------------------------- */
    /** Collection whose iterator always throws – used to test exception propagation. */
    private static class ExceptionThrowingCollection<E> extends AbstractCollection<E> {
        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {
                @Override public boolean hasNext() { throw new RuntimeException("Iterator exception"); }
                @Override public E next() { throw new RuntimeException("Iterator exception"); }
            };
        }

        @Override public int size() {
            // Size > 0 forces retainAll to iterate over the collection
            return 1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for functional tests
        list = new ConcurrentList<>();
        // List that wraps a mocked underlying list for delegation verification
        listWithMock = new ConcurrentList<>(mockList);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock after each test to avoid interaction bleed‑through
        reset(mockList);
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(
                // ["a","b","c"] retain ["b","c"] -> true, ["b","c"]
                Arguments.of(Arrays.asList("a", "b", "c"), Arrays.asList("b", "c"), true,
                        Arrays.asList("b", "c")),
                // ["a","b","c"] retain ["a","b","c"] -> false, unchanged
                Arguments.of(Arrays.asList("a", "b", "c"), Arrays.asList("a", "b", "c"), false,
                        Arrays.asList("a", "b", "c")),
                // [1,2,3] retain [] -> true, []
                Arguments.of(Arrays.asList(1, 2, 3), Collections.emptyList(), true,
                        Collections.emptyList()),
                // [1,2,3] retain [4,5] -> true, []
                Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(4, 5), true,
                        Collections.emptyList()),
                // [1,2,3] retain [2,2,2] -> true, [2]
                Arguments.of(Arrays.asList(1, 2, 3), Arrays.asList(2, 2, 2), true,
                        Arrays.asList(2))
        );
    }

    private static Stream<Arguments> emptyListProvider() {
        return Stream.of(
                // empty list retain ["x","y"] -> false
                Arguments.of(Arrays.asList("x", "y"), false),
                // empty list retain [] -> false
                Arguments.of(Collections.emptyList(), false)
        );
    }

    @Test
    void testRetainAllRemovesNonMatchingElements() {
        list.addAll(Arrays.asList(1, 2, 3, 4));
        boolean changed = list.retainAll(Arrays.asList(2, 4, 5));
        assertTrue(changed, "retainAll should report that the list was modified");
        assertEquals(Arrays.asList(2, 4), list, "List should contain only the retained elements");
    }

    @Test
    void testRetainAllReturnsFalseWhenNoChange() {
        list.addAll(Arrays.asList(1, 2));
        boolean changed = list.retainAll(Arrays.asList(1, 2, 3));
        assertFalse(changed, "retainAll should report no modification when all elements are retained");
        assertEquals(Arrays.asList(1, 2), list, "List content must stay unchanged");
    }

    @Test
    void testRetainAllDelegatesToWrappedList() {
        when(mockList.retainAll(anyCollection())).thenReturn(true);
        boolean result = listWithMock.retainAll(Arrays.asList(10, 20));
        verify(mockList, times(1)).retainAll(anyCollection());
        assertTrue(result, "Result should be whatever the underlying list returns");
    }

    @Test
    void testRetainAllWithEmptyCollectionEmptiesList() {
        list.addAll(Arrays.asList(5, 6, 7));
        boolean changed = list.retainAll(Collections.emptyList());
        assertTrue(changed, "List should be cleared and retainAll should report a change");
        assertTrue(list.isEmpty(), "List must be empty after retaining an empty collection");
    }

    @Test
    void testRetainAllNullCollectionThrowsNPE() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class,
                () -> list.retainAll(null),
                "Calling retainAll with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: retainAll({1}) on {0} => changed={2}, result={3}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(List<Object> initial,
                                Collection<?> retain,
                                boolean expectedChanged,
                                List<Object> expectedResult) {
        ConcurrentList<Object> cl = new ConcurrentList<>();
        cl.addAll(initial);
        boolean changed = cl.retainAll(retain);
        assertEquals(expectedChanged, changed, "Unexpected change flag");
        assertEquals(expectedResult, cl, "List content after retainAll is incorrect");
    }

    @Test
    void testBasicFunctionalityNullCollectionThrowsNPE() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> cl.retainAll(null));
    }

    @ParameterizedTest(name = "{index}: empty list retainAll({0}) => changed={1}")
    @MethodSource("emptyListProvider")
    void testEmptyListScenarios(Collection<?> retain, boolean expectedChanged) {
        ConcurrentList<Object> cl = new ConcurrentList<>();
        boolean changed = cl.retainAll(retain);
        assertEquals(expectedChanged, changed, "Empty list retainAll change flag mismatch");
        assertTrue(cl.isEmpty(), "List should remain empty");
    }

    @Test
    void testRetainAllKeepsOnlyNullElements() {
        ConcurrentList<Object> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(null, "a", null));
        boolean changed = cl.retainAll(Collections.singletonList(null));
        assertTrue(changed, "List should be modified when dropping non‑null elements");
        assertEquals(Arrays.asList(null, null), cl, "Only null elements must be retained");
    }

    @Test
    void testRetainAllRemovesNullWhenNotInArgument() {
        ConcurrentList<Object> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(null, "a"));
        boolean changed = cl.retainAll(Collections.singletonList("a"));
        assertTrue(changed, "List should be modified when removing null");
        assertEquals(Collections.singletonList("a"), cl, "Resulting list should contain only \"a\"");
    }

    @Test
    void testRetainAllPreservesAllOccurrencesOfRetainedValue() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 1, 2, 3));
        boolean changed = cl.retainAll(Collections.singletonList(1));
        assertTrue(changed, "List should be reported as changed");
        assertEquals(Arrays.asList(1, 1), cl, "Both occurrences of 1 must be kept");
    }

    @Test
    void testRetainAllWithSelfReferenceDoesNotModify() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        boolean changed = cl.retainAll(cl);
        assertFalse(changed, "Self‑retainAll must not modify the list");
        assertEquals(Arrays.asList(1, 2, 3), cl, "List content must stay unchanged");
    }

    @Test
    void testRetainAllWithSupersetCollectionLeavesListUnchanged() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2));
        boolean changed = cl.retainAll(Arrays.asList(1, 2, 3));
        assertFalse(changed, "Superset retainAll should not modify the list");
        assertEquals(Arrays.asList(1, 2), cl, "List must remain the same");
    }

    @Test
    void testRetainAllWithTypeMismatchCollection() {
        ConcurrentList<String> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList("1", "2"));
        boolean changed = cl.retainAll(Arrays.asList(1, 2));
        assertFalse(changed, "No elements match, so retainAll must return false");
        assertEquals(Arrays.asList("1", "2"), cl, "Original list must stay unchanged");
    }

    @Test
    void testRetainAllWithUnmodifiableArgumentCollection() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> unmod = Collections.unmodifiableList(Arrays.asList(2, 3));
        boolean changed = cl.retainAll(unmod);
        assertTrue(changed, "List should be modified when dropping element 1");
        assertEquals(Arrays.asList(2, 3), cl, "Result must contain only the elements from the unmodifiable collection");
    }

    @Test
    void testRetainAllOnUnmodifiableUnderlyingListThrows() {
        List<Integer> backing = Collections.unmodifiableList(Arrays.asList(1, 2, 3));
        ConcurrentList<Integer> cl = new ConcurrentList<>(backing);
        assertThrows(UnsupportedOperationException.class,
                () -> cl.retainAll(Collections.singletonList(2)),
                "Attempting to modify an unmodifiable backing list must propagate UnsupportedOperationException");
    }

    @Test
    void testRetainAllOnEmptyImmutableUnderlyingListThrows() {
        List<Integer> backing = Collections.emptyList(); // immutable
        ConcurrentList<Integer> cl = new ConcurrentList<>(backing);
        assertThrows(UnsupportedOperationException.class,
                () -> cl.retainAll(Collections.singletonList(99)),
                "Any modification attempt on an immutable backing list must throw UnsupportedOperationException");
    }

    @Test
    void testRetainAllPropagatesIteratorException() {
        ConcurrentList<Integer> cl = new ConcurrentList<>();
        cl.addAll(Arrays.asList(1, 2, 3));
        Collection<Integer> bad = new ExceptionThrowingCollection<>();
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> cl.retainAll(bad),
                "Exception from the argument collection's iterator must be propagated");
        assertEquals("Iterator exception", ex.getMessage());
    }
}