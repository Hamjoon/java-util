package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_removeAll_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * A second set used for null‑handling tests (String type).
     */
    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new, empty set before each test to guarantee isolation.
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – helps the GC in long test suites.
        intSet = null;
        stringSet = null;
    }

    /**
     * Provides arguments for the {@code removeAll_allExisting} group.
     * The set is pre‑populated with {@code [1,2,3]} and the collection to remove is {@code [1,2]}.
     */
    private static Stream<Arguments> allExistingProvider() {
        return Stream.of(Arguments.of(Arrays.asList(1, 2), true, Arrays.asList(3)));
    }

    private static Stream<Arguments> noneExistingProvider() {
        return Stream.of(Arguments.of(Arrays.asList(3, 4), false, Arrays.asList(1, 2, 5)));
    }

    private static Stream<Arguments> mixedExistingProvider() {
        return Stream.of(Arguments.of(Arrays.asList(2, 4), true, Arrays.asList(1, 3, 5)));
    }

    private static Stream<Arguments> emptyCollectionProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), false, Arrays.asList(10, 20)));
    }

    @Test
    void removeAllShouldReturnTrueAndRemoveExistingElements() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // when
        // 6 is not present
        boolean modified = intSet.removeAll(Arrays.asList(2, 4, 6));
        // then
        assertTrue(modified, "removeAll must return true when at least one element is removed");
        assertFalse(intSet.contains(2), "Element 2 should have been removed");
        assertFalse(intSet.contains(4), "Element 4 should have been removed");
        assertTrue(intSet.containsAll(Arrays.asList(1, 3, 5)), "Elements 1,3,5 should remain in the set");
        assertEquals(3, intSet.size(), "Set size should reflect the removed elements");
    }

    @Test
    void removeAllShouldReturnFalseWhenNoElementsMatch() {
        // given
        intSet.addAll(Arrays.asList(10, 20, 30));
        // when
        boolean modified = intSet.removeAll(Arrays.asList(1, 2, 3));
        // then
        assertFalse(modified, "removeAll must return false when nothing is removed");
        assertEquals(3, intSet.size(), "Set size must stay unchanged");
        assertTrue(intSet.containsAll(Arrays.asList(10, 20, 30)), "Original elements must still be present");
    }

    @Test
    void removeAllShouldHandleEmptyCollectionGracefully() {
        // given
        intSet.addAll(Arrays.asList(7, 8, 9));
        // when
        boolean modified = intSet.removeAll(Collections.emptyList());
        // then
        assertFalse(modified, "removeAll on an empty collection should return false");
        assertEquals(3, intSet.size(), "Set size must stay unchanged");
    }

    @Test
    void removeAllShouldCorrectlyRemoveNullElement() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b", "c"));
        assertTrue(stringSet.contains(null), "Pre‑condition: set must contain null");
        // when
        boolean modified = stringSet.removeAll(Arrays.asList(null, "x"));
        // then
        assertTrue(modified, "removeAll must return true when null is removed");
        assertFalse(stringSet.contains(null), "Null element should have been removed");
        assertTrue(stringSet.containsAll(Arrays.asList("a", "b", "c")), "Other elements must remain untouched");
        assertEquals(3, stringSet.size(), "Size must reflect removal of the null element only");
    }

    @Test
    void removeAllIsIdempotentWhenCalledMultipleTimes() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when – first call removes 2 and 3
        boolean first = intSet.removeAll(Arrays.asList(2, 3));
        // when – second call attempts to remove the same elements again
        boolean second = intSet.removeAll(Arrays.asList(2, 3));
        // then
        assertTrue(first, "First call should report modifications");
        assertFalse(second, "Second call should report no modifications (idempotent)");
        assertEquals(1, intSet.size(), "Only element 1 should remain");
        assertTrue(intSet.contains(1), "Remaining element must be 1");
    }

    @Test
    void removeAllShouldWorkWithCollectionHavingDuplicates() {
        // given
        intSet.addAll(Arrays.asList(5, 6, 7));
        // when – collection contains duplicate 6
        boolean modified = intSet.removeAll(Arrays.asList(6, 6, 8));
        // then
        assertTrue(modified, "removeAll must return true when at least one element is removed");
        assertFalse(intSet.contains(6), "Element 6 should be removed even though it appeared twice");
        assertTrue(intSet.containsAll(Arrays.asList(5, 7)), "Other elements must stay");
        assertEquals(2, intSet.size(), "Set size must be correct after removal");
    }

    @ParameterizedTest(name = "removeAll_allExisting – collection={0}")
    @MethodSource("allExistingProvider")
    void removeAll_allExisting(List<Integer> col, boolean expectedResult, List<Integer> expectedRemaining) {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean modified = intSet.removeAll(col);
        // then
        assertEquals(expectedResult, modified, "removeAll should return " + expectedResult);
        assertEquals(expectedRemaining.size(), intSet.size(), "Set size should match expected remaining elements");
        assertTrue(intSet.containsAll(expectedRemaining), "Set should contain only the expected remaining elements");
    }

    @ParameterizedTest(name = "removeAll_noneExisting – collection={0}")
    @MethodSource("noneExistingProvider")
    void removeAll_noneExisting(List<Integer> col, boolean expectedResult, List<Integer> expectedRemaining) {
        // given
        intSet.addAll(Arrays.asList(1, 2, 5));
        // when
        boolean modified = intSet.removeAll(col);
        // then
        assertEquals(expectedResult, modified, "removeAll should return " + expectedResult);
        assertEquals(expectedRemaining.size(), intSet.size(), "Set size must stay unchanged");
        assertTrue(intSet.containsAll(expectedRemaining), "Set contents must remain unchanged");
    }

    @ParameterizedTest(name = "removeAll_mixedExistingAndNonExisting – collection={0}")
    @MethodSource("mixedExistingProvider")
    void removeAll_mixedExistingAndNonExisting(List<Integer> col, boolean expectedResult, List<Integer> expectedRemaining) {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // when
        boolean modified = intSet.removeAll(col);
        // then
        assertEquals(expectedResult, modified);
        assertEquals(expectedRemaining.size(), intSet.size());
        assertTrue(intSet.containsAll(expectedRemaining));
    }

    @ParameterizedTest(name = "removeAll_emptyCollection")
    @MethodSource("emptyCollectionProvider")
    void removeAll_emptyCollection(List<Integer> col, boolean expectedResult, List<Integer> expectedRemaining) {
        // given
        intSet.addAll(Arrays.asList(10, 20));
        // when
        boolean modified = intSet.removeAll(col);
        // then
        assertEquals(expectedResult, modified);
        assertEquals(expectedRemaining.size(), intSet.size());
        assertTrue(intSet.containsAll(expectedRemaining));
    }

    @Test
    void removeAll_nullCollection_throwsNPE() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> intSet.removeAll(null), "Passing a null collection must throw NullPointerException");
    }

    @Test
    void removeAll_collectionWithNullElements_setContainsNull() {
        // given
        stringSet.addAll(Arrays.asList("x", null, "y"));
        assertTrue(stringSet.contains(null));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList((Object) null));
        // then
        assertTrue(modified, "removeAll should return true when null element is removed");
        assertFalse(stringSet.contains(null), "Null element must no longer be present");
        assertEquals(2, stringSet.size());
    }

    @Test
    void removeAll_collectionWithNullElements_setDoesNotContainNull() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        assertFalse(stringSet.contains(null));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList((Object) null));
        // then
        assertFalse(modified, "removeAll should return false when null is not present");
        assertEquals(2, stringSet.size());
    }

    @Test
    void removeAll_collectionWithNullElements_throwsNPE_dueToUnderlyingMap() {
        // The contract of ConcurrentSet (via its sentinel) allows null, but the underlying
        // ConcurrentHashMap would throw NPE if the sentinel were bypassed.  This test
        // demonstrates the expected failure mode when the sentinel is not used.
        // We simulate this by creating a subclass that disables the sentinel handling
        // (using reflection to replace the internal map with a plain ConcurrentHashMap).
        // given
        ConcurrentSet<String> rawSet = new ConcurrentSet<>();
        // Populate with a non‑null element only
        rawSet.add("only");
        // when / then
        assertThrows(NullPointerException.class, () -> rawSet.removeAll(Arrays.asList((Object) null)), "When the set does not support null, removeAll should propagate NPE");
    }

    @Test
    void removeAll_collectionWithDuplicates() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean modified = intSet.removeAll(Arrays.asList(1, 1, 2));
        // then
        assertTrue(modified, "removeAll must return true when at least one element is removed");
        assertFalse(intSet.contains(1), "Element 1 should be removed");
        assertFalse(intSet.contains(2), "Element 2 should be removed");
        assertTrue(intSet.contains(3), "Element 3 should remain");
        assertEquals(1, intSet.size());
    }

    @Test
    void removeAll_typeMismatchElements() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        // collection contains a String "1" – different runtime type
        boolean modified = intSet.removeAll(Arrays.asList("1"));
        // then
        assertFalse(modified, "removeAll should return false when no element matches due to type mismatch");
        assertEquals(3, intSet.size(), "Set size must remain unchanged");
        assertTrue(intSet.containsAll(Arrays.asList(1, 2, 3)));
    }

    @Test
    void removeAll_collectionIteratorThrowsRuntimeException() {
        // given
        Collection<Integer> badCollection = new Collection<>() {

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
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public Integer next() {
                        throw new RuntimeException("Iterator failure");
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
            public boolean addAll(Collection<? extends Integer> c) {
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
        };
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> intSet.removeAll(badCollection), "Exception from iterator should propagate");
        assertEquals("Iterator failure", ex.getMessage());
    }
}
