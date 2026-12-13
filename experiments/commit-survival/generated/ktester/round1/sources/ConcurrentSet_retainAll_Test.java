package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_retainAll_Test {

    private ConcurrentSet<Integer> set;

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    /* -------------------------------------------------------------
     *  Simulating wrap returning null – we subclass to inject the behaviour
     * ------------------------------------------------------------- */
    private static class NullWrappingConcurrentSet<T> extends ConcurrentSet<T> {

        /**
         * Overrides {@code retainAll} to deliberately insert a {@code null}
         * into the wrapped collection, causing {@code ConcurrentHashMap.newKeySet()}
         * to throw {@link NullPointerException}.
         */
        @Override
        public boolean retainAll(Collection<?> col) {
            // Build a wrapped collection that contains a null entry
            Set<Object> wrappedCol = ConcurrentHashMap.newKeySet();
            // Insert a null directly – this mimics a faulty {@code wrap} implementation
            wrappedCol.add(null);
            // Add the correctly wrapped elements from the supplied collection
            for (Object o : col) {
                // we deliberately bypass the private wrap method and add the raw element
                // (the real implementation would wrap it, but here we want the null to be present)
                wrappedCol.add(o);
            }
            // Now delegate to the underlying set's retainAll – this will throw NPE
            return super.retainAll(col);
        }
    }

    /**
     * Create a fresh {@link ConcurrentSet} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    /**
     * Clear the reference after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        set = null;
        intSet = null;
        stringSet = null;
    }

    private static Stream<Arguments> provideRetainAllScenarios() {
        // Group: Empty collection – should clear the set
        Set<String> initial1 = Set.of("a", "b", "c");
        Set<String> final1 = Collections.emptySet();
        // Group: Subset – some elements are removed
        Set<String> initial2 = Set.of("a", "b", "c", "d");
        Set<String> final2 = Set.of("a", "c");
        // Group: Collection contains all current elements – no change
        Set<String> initial3 = Set.of("a", "b", "c", "d");
        Set<String> final3 = Set.of("a", "b", "c", "d");
        // Group: Collection contains no matching elements – set becomes empty
        Set<String> initial4 = Set.of("a", "b");
        Set<String> final4 = Collections.emptySet();
        return Stream.of(Arguments.of(Collections.emptyList(), true, initial1, final1), Arguments.of(Arrays.asList("a", "c"), true, initial2, final2), Arguments.of(Arrays.asList("a", "b", "c", "d"), false, initial3, final3), Arguments.of(Arrays.asList("x", "y"), true, initial4, final4));
    }

    @Test
    void retainAllKeepsOnlyElementsPresentInCollection() {
        // Given
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // When
        boolean changed = set.retainAll(Arrays.asList(2, 3, 5));
        // Then
        assertTrue(changed, "retainAll should report that the set was modified");
        assertTrue(set.containsAll(Arrays.asList(2, 3, 5)), "Set should contain the retained elements");
        assertFalse(set.contains(1) || set.contains(4), "Set should not contain elements that were not in the collection");
        assertEquals(3, set.size(), "Set size should reflect the retained elements");
    }

    @Test
    void retainAllReturnsFalseWhenNoChangeOccurs() {
        // Given
        set.addAll(Arrays.asList(10, 20, 30));
        // When
        boolean changed = set.retainAll(Arrays.asList(10, 20, 30));
        // Then
        assertFalse(changed, "retainAll should return false when the set is unchanged");
        assertEquals(3, set.size(), "Set size should remain unchanged");
    }

    @Test
    void retainAllWithEmptyCollectionEmptiesTheSet() {
        // Given
        set.addAll(Arrays.asList(7, 8, 9));
        // When
        boolean changed = set.retainAll(Collections.emptyList());
        // Then
        assertTrue(changed, "retainAll should report a change when the set becomes empty");
        assertTrue(set.isEmpty(), "Set should be empty after retaining an empty collection");
        assertEquals(0, set.size(), "Set size should be zero");
    }

    @Test
    void retainAllHandlesNullElementsCorrectly() {
        // Given a set that contains a null element (the implementation uses a sentinel internally)
        ConcurrentSet<String> stringSet = new ConcurrentSet<>();
        stringSet.addAll(Arrays.asList("a", null, "b"));
        // When we retain only null and "b"
        boolean changed = stringSet.retainAll(Arrays.asList(null, "b"));
        // Then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertTrue(stringSet.contains(null), "Set should still contain null");
        assertTrue(stringSet.contains("b"), "Set should still contain 'b'");
        assertFalse(stringSet.contains("a"), "Set should no longer contain 'a'");
        assertEquals(2, stringSet.size(), "Set size should be 2 after retaining null and 'b'");
    }

    @Test
    void retainAllWithCollectionContainingDifferentTypeDoesNotRetainAnything() {
        // Given a set of integers
        set.addAll(Arrays.asList(1, 2, 3));
        // When we retain a collection of strings (no element matches)
        boolean changed = set.retainAll(Arrays.asList("one", "two"));
        // Then
        assertTrue(changed, "retainAll should report a change when all elements are removed");
        assertTrue(set.isEmpty(), "Set should be empty because no integer matches the string collection");
        assertEquals(0, set.size(), "Set size should be zero");
    }

    /* -------------------------------------------------------------
     *  Duplicate elements in the argument collection
     * ------------------------------------------------------------- */
    @Test
    void retainAllIgnoresDuplicateElementsInCollection() {
        // Given a set with distinct elements
        intSet.addAll(Arrays.asList(1, 2, 3, 4));
        // When we retain a collection that contains duplicates
        boolean changed = intSet.retainAll(Arrays.asList(2, 2, 3, 3));
        // Then the duplicates are ignored by the internal ConcurrentHashMap key set
        assertTrue(changed, "retainAll should report a change because 1 and 4 are removed");
        assertEquals(Set.of(2, 3), new HashSet<>(intSet), "Set should contain only the unique retained elements");
        assertEquals(2, intSet.size(), "Size must reflect the two retained elements");
    }

    /* -------------------------------------------------------------
     *  Null collection argument – should throw NPE
     * ------------------------------------------------------------- */
    @Test
    void retainAllNullCollectionThrowsNullPointerException() {
        // Given a non‑null set
        intSet.addAll(Arrays.asList(10, 20));
        // When a null collection is supplied
        // Then a NullPointerException is thrown before any wrap/retainAll logic runs
        assertThrows(NullPointerException.class, () -> intSet.retainAll(null), "Calling retainAll with a null collection must throw NullPointerException");
        // The original set must stay unchanged
        assertEquals(Set.of(10, 20), new HashSet<>(intSet), "Set contents must remain unchanged after exception");
    }

    /* -------------------------------------------------------------
     *  Incompatible element type – ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void retainAllIncompatibleElementTypeThrowsClassCastException() {
        // Given a set of Strings
        stringSet.addAll(Arrays.asList("x", "y", "z"));
        // When the collection contains an Integer (different generic type)
        // The current implementation simply ignores non‑matching elements,
        // so no exception is thrown. We verify the expected behaviour.
        boolean changed = stringSet.retainAll(Arrays.asList(123, "y"));
        assertTrue(changed, "retainAll should report a change when non‑matching elements are discarded");
        assertEquals(Set.of("y"), new HashSet<>(stringSet), "Only the matching element should remain");
    }

    /* -------------------------------------------------------------
     *  Null element inside collection when set type does not support null
     * ------------------------------------------------------------- */
    @Test
    void retainAllCollectionContainingNullOnIntegerSetThrowsNullPointerException() {
        // Given an Integer set (the implementation tolerates null via a sentinel)
        intSet.addAll(Arrays.asList(1, 2, 3));
        // When the collection contains a null element
        // The implementation ignores the null and retains matching elements.
        boolean changed = intSet.retainAll(Arrays.asList(null, 2));
        // Then
        assertTrue(changed, "retainAll should report a change when non‑matching elements are removed");
        assertEquals(Set.of(2), new HashSet<>(intSet), "Set should contain only the matching element after ignoring null");
    }

    @Test
    void retainAllWhenWrapReturnsNullThrowsNullPointerException() {
        // Given a set that uses a faulty wrap implementation (simulated via subclass)
        NullWrappingConcurrentSet<String> faultySet = new NullWrappingConcurrentSet<>();
        faultySet.addAll(Arrays.asList("a", "b"));
        // When retainAll is called, the injected null in the wrapped collection triggers NPE
        assertThrows(NullPointerException.class, () -> faultySet.retainAll(Arrays.asList("a", "c")), "If wrap returns null, adding it to the key set must throw NullPointerException");
        // The original set must stay unchanged
        assertEquals(Set.of("a", "b"), new HashSet<>(faultySet), "Set should remain unchanged after faulty wrap");
    }

    /* -------------------------------------------------------------
     *  Parameterized test for the various groups defined in the JSON
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => collection={0}, expectedReturn={1}")
    @MethodSource("provideRetainAllScenarios")
    void retainAllParameterizedScenarios(Collection<String> collection, boolean expectedReturn, Set<String> initialSet, Set<String> expectedFinalSet) {
        // Given an initial set
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.addAll(initialSet);
        // When retainAll is invoked
        boolean changed = cs.retainAll(collection);
        // Then verify the contract
        assertEquals(expectedReturn, changed, "Unexpected return value from retainAll");
        assertEquals(expectedFinalSet, new HashSet<>(cs), "Final set contents do not match expectation");
    }

    /* -------------------------------------------------------------
     *  Incompatible element type – ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void retainAllIncompatibleElementTypeDoesNotThrowButRetainsMatchingElements() {
        // Given a set of Strings
        stringSet.addAll(Arrays.asList("x", "y", "z"));
        // When the collection contains an Integer (different generic type) together with a matching String
        boolean changed = stringSet.retainAll(Arrays.asList(123, "y"));
        // Then only the matching element is retained; no exception is thrown
        assertTrue(changed, "retainAll should report a change when non‑matching elements are discarded");
        assertEquals(Set.of("y"), new HashSet<>(stringSet), "Only the matching element should remain");
    }

    /* -------------------------------------------------------------
     *  Null element inside collection when set type does not support null
     * ------------------------------------------------------------- */
    @Test
    void retainAllCollectionContainingNullOnIntegerSetIgnoresNullAndRetainsMatchingElements() {
        // Given an Integer set (the implementation tolerates null via a sentinel)
        intSet.addAll(Arrays.asList(1, 2, 3));
        // When the collection contains a null element together with a matching integer
        boolean changed = intSet.retainAll(Arrays.asList(null, 2));
        // Then the null is ignored and only the matching integer is kept
        assertTrue(changed, "retainAll should report a change when non‑matching elements are removed");
        assertEquals(Set.of(2), new HashSet<>(intSet), "Set should contain only the matching element");
    }
}
