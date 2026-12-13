package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_retainAll_Test {

    private CaseInsensitiveSet<Object> set;

    // used for mixed‑type tests
    private CaseInsensitiveSet<Object> objectSet;

    // used for pure‑String tests
    private CaseInsensitiveSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test.
        set = new CaseInsensitiveSet<>();
        objectSet = new CaseInsensitiveSet<>();
        stringSet = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not mandatory)
        set = null;
        objectSet = null;
        stringSet = null;
    }

    private static Stream<Arguments> provideCollectionContainingAllElements() {
        return Stream.of(// exact same case
        Arguments.of(Arrays.asList("A", "B", "C")), // lower‑case (case‑insensitive)
        Arguments.of(Arrays.asList("a", "b", "c")), // extra element ignored
        Arguments.of(Arrays.asList("a", "B", "c", "extra")));
    }

    /**
     * retainAll should remove elements that are not present in the supplied collection,
     * respecting case‑insensitive matching for {@link String}s.
     */
    @Test
    void testRetainAllRemovesNonMatchingElements() {
        // given
        set.add("One");
        set.add("Two");
        set.add("Three");
        set.add(5);
        // case‑insensitive strings
        Collection<Object> toRetain = Arrays.asList("one", "THREE");
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(2, set.size(), "Set should contain only the retained elements");
        assertTrue(set.contains("One"));
        assertTrue(set.contains("Three"));
        assertFalse(set.contains("Two"));
        assertFalse(set.contains(5));
    }

    /**
     * When the set already contains exactly the elements of the supplied collection,
     * retainAll must return {@code false} and leave the set unchanged.
     */
    @Test
    void testRetainAllNoChangeReturnsFalse() {
        // given
        set.add("Apple");
        set.add("Banana");
        // extra element is ignored
        Collection<Object> toRetain = Arrays.asList("apple", "BANANA", "Cherry");
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertFalse(changed, "retainAll should report no change when nothing is removed");
        assertEquals(2, set.size());
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Banana"));
    }

    /**
     * Retaining against an empty collection must clear the set and return {@code true}
     * if the set was not already empty.
     */
    @Test
    void testRetainAllWithEmptyCollectionClearsSet() {
        // given
        set.add("X");
        set.add(42);
        Collection<Object> empty = Collections.emptyList();
        // when
        boolean changed = set.retainAll(empty);
        // then
        assertTrue(changed, "retainAll should report a change when the set becomes empty");
        assertTrue(set.isEmpty(), "Set should be empty after retaining an empty collection");
    }

    /**
     * Passing {@code null} as the collection argument should throw a {@link NullPointerException}.
     */
    @Test
    void testRetainAllWithNullCollectionThrowsNPE() {
        // given
        objectSet.add("test");
        // when / then
        assertThrows(NullPointerException.class, () -> objectSet.retainAll(null));
    }

    /**
     * Verify that retainAll works correctly with a mixture of {@link String} and non‑String
     * elements, applying case‑insensitive logic only to strings.
     */
    @Test
    void testRetainAllMixedTypesAndCaseInsensitivity() {
        // given
        set.add("Hello");
        set.add("World");
        set.add(10);
        // "World" should be removed
        Collection<Object> toRetain = Arrays.asList("hello", 10);
        // when
        boolean changed = set.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should report a change when non‑matching elements are removed");
        assertEquals(2, set.size());
        assertTrue(set.contains("Hello"));
        assertTrue(set.contains(10));
        assertFalse(set.contains("World"));
    }

    /* --------------------------------------------------------------------- *
     *  1. Empty set and empty collection
     * --------------------------------------------------------------------- */
    @Test
    void testEmptySetAndEmptyCollectionReturnsFalse() {
        // given: both set and collection are empty
        Collection<Object> empty = Collections.emptyList();
        // when
        boolean changed = objectSet.retainAll(empty);
        // then
        assertFalse(changed, "retainAll should return false when nothing changes");
        assertTrue(objectSet.isEmpty(), "Set should remain empty");
    }

    /* --------------------------------------------------------------------- *
     *  2. Set unchanged because collection contains all elements
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] collection={0}")
    @MethodSource("provideCollectionContainingAllElements")
    void testRetainAllNoChangeWhenAllElementsPresent(Collection<String> retainCollection) {
        // given
        stringSet.addAll(Arrays.asList("A", "B", "C"));
        // when
        boolean changed = stringSet.retainAll(retainCollection);
        // then
        assertFalse(changed, "retainAll should report no change when all elements are retained");
        assertEquals(3, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("A", "B", "C")));
    }

    /* --------------------------------------------------------------------- *
     *  3. Partial retain – some elements removed
     * --------------------------------------------------------------------- */
    @Test
    void testPartialRetainRemovesMissingElements() {
        // given
        stringSet.addAll(Arrays.asList("A", "B", "C"));
        // "B" missing
        Collection<String> toRetain = Arrays.asList("A", "C");
        // when
        boolean changed = stringSet.retainAll(toRetain);
        // then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("A", "C")));
        assertFalse(stringSet.contains("B"));
    }

    /* --------------------------------------------------------------------- *
     *  5. Collection has extra elements not present in set
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllWithUnrelatedElementsClearsSet() {
        // given
        stringSet.addAll(Arrays.asList("A", "B", "C"));
        Collection<String> retain = Arrays.asList("X", "Y", "Z");
        // when
        boolean changed = stringSet.retainAll(retain);
        // then
        assertTrue(changed, "All original elements should be removed");
        assertTrue(stringSet.isEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  6. Collection with duplicate elements
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllIgnoresDuplicateElementsInCollection() {
        // given
        stringSet.addAll(Arrays.asList("A", "B", "C"));
        // duplicate "A"
        Collection<String> retain = Arrays.asList("A", "A", "C");
        // when
        boolean changed = stringSet.retainAll(retain);
        // then
        assertTrue(changed, "Should report change because B is removed");
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("A", "C")));
    }

    /* --------------------------------------------------------------------- *
     *  8. Case‑insensitive match – no change
     * --------------------------------------------------------------------- */
    @Test
    void testCaseInsensitiveMatchNoChange() {
        // given a lower‑case set
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        // upper‑case collection
        Collection<String> retain = Arrays.asList("A", "B", "C");
        // when
        boolean changed = stringSet.retainAll(retain);
        // then
        assertFalse(changed, "Case‑insensitive match should not cause a change");
        assertEquals(3, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("a", "b", "c")));
    }

    /* --------------------------------------------------------------------- *
     *  9. Case‑insensitive partial retain
     * --------------------------------------------------------------------- */
    @Test
    void testCaseInsensitivePartialRetain() {
        // given
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        // "b" missing
        Collection<String> retain = Arrays.asList("A", "C");
        // when
        boolean changed = stringSet.retainAll(retain);
        // then
        assertTrue(changed, "Should return true because size changed");
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("a", "c")));
        assertFalse(stringSet.contains("b"));
    }

    /* --------------------------------------------------------------------- *
     * 10. Collection contains null element
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllWithNullElementInCollectionThrowsNPE() {
        // given
        stringSet.addAll(Arrays.asList("a", "b"));
        // explicit null
        Collection<String> retain = Arrays.asList((String) null);
        // when / then
        assertThrows(NullPointerException.class, () -> stringSet.retainAll(retain));
    }

    /* --------------------------------------------------------------------- *
     * 12. Collection is a Set implementation (HashSet)
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllWithHashSetArgument() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        // different order & case
        Set<String> retain = new HashSet<>(Arrays.asList("Y", "X"));
        // when
        boolean changed = stringSet.retainAll(retain);
        // then
        assertFalse(changed, "HashSet with same elements should cause no change");
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("x", "y")));
    }

    /* --------------------------------------------------------------------- *
     * 13. Large collection with many extra elements
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllLargeCollectionNoChange() {
        // given
        stringSet.addAll(Arrays.asList("a", "b"));
        Collection<String> retain = Arrays.asList("a", "b", "extra1", "extra2", "extra3", "extra4", "extra5");
        // when
        boolean changed = stringSet.retainAll(retain);
        // then
        assertFalse(changed, "Extra elements in collection should not affect the set");
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("a", "b")));
    }

    /* --------------------------------------------------------------------- *
     * 14. Collection contains non‑String element causing ClassCastException
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllWithIncompatibleElementThrowsClassCastException() {
        // given a set parametrized with String
        CaseInsensitiveSet<String> stringOnlySet = new CaseInsensitiveSet<>();
        stringOnlySet.addAll(Arrays.asList("a", "b"));
        // collection contains an Object that cannot be cast to String
        Collection<Object> retain = Arrays.asList(new Object());
        // when / then
        assertThrows(ClassCastException.class, () -> stringOnlySet.retainAll(retain));
    }

    /* --------------------------------------------------------------------- *
     * 15. Collection iterator throws RuntimeException during iteration
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllIteratorThrowsRuntimeException() {
        // given a set with some elements
        objectSet.addAll(Arrays.asList("alpha", "beta"));
        // custom Collection whose iterator throws on next()
        Collection<Object> badCollection = new AbstractCollection<Object>() {

            @Override
            public Iterator<Object> iterator() {
                return new Iterator<Object>() {

                    @Override
                    public boolean hasNext() {
                        return true;
                    }

                    @Override
                    public Object next() {
                        throw new RuntimeException("iteration failure");
                    }

                    @Override
                    public void remove() {
                        // no‑op
                    }
                };
            }

            @Override
            public int size() {
                // size is irrelevant for the test; return 1 to satisfy contract
                return 1;
            }
        };
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> objectSet.retainAll(badCollection));
        assertEquals("iteration failure", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  16. Additional sanity checks (already covered in template)
     * --------------------------------------------------------------------- */
    @Test
    void testRetainAllRemovesNonMatchingElements_MixedScenario() {
        // given
        objectSet.addAll(Arrays.asList("One", "Two", "Three", 5));
        // case‑insensitive strings
        Collection<Object> toRetain = Arrays.asList("one", "THREE");
        // when
        boolean changed = objectSet.retainAll(toRetain);
        // then
        assertTrue(changed);
        assertEquals(2, objectSet.size());
        assertTrue(objectSet.contains("One"));
        assertTrue(objectSet.contains("Three"));
        assertFalse(objectSet.contains("Two"));
        assertFalse(objectSet.contains(5));
    }
}
