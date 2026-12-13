package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class CompactSet_retainAll_Test {

    static Stream<Arguments> basicRetainAllProvider() {
        return Stream.of(// remove element 3
        Arguments.of(Set.of(1, 2, 3), List.of(1, 2), true, "remove element 3, should return true"), // exact match – no change
        Arguments.of(Set.of(1, 2, 3), List.of(1, 2, 3), false, "exact match, no modification"), // empty collection – clear set
        Arguments.of(Set.of(1, 2, 3), List.of(), true, "empty collection clears the set"), // no common elements – empty result
        Arguments.of(Set.of(1, 2, 3), List.of(4, 5), true, "no overlap, set becomes empty"), // empty set with any collection – no change
        Arguments.of(Set.of(), List.of(1, 2, 3), false, "empty set remains unchanged"));
    }

    @Test
    void retainAllRemovesMissingElements() {
        // given
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma"));
        // when
        boolean changed = set.retainAll(Arrays.asList("alpha", "gamma"));
        // then
        assertTrue(changed, "retainAll should report a change when elements are removed");
        assertEquals(2, set.size(), "Set should contain exactly two elements after retainAll");
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
        assertFalse(set.contains("beta"));
    }

    @Test
    void retainAllNoChangeWhenAllElementsPresent() {
        // given
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        // when: collection is a superset of the set's elements
        boolean changed = set.retainAll(Arrays.asList(1, 2, 3, 4, 5));
        // then
        assertFalse(changed, "retainAll should return false when the set is unchanged");
        assertEquals(3, set.size(), "Set size must stay the same");
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3)));
    }

    @Test
    void retainAllWithEmptyCollectionEmptiesSet() {
        // given
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("x", "y", "z"));
        // when
        boolean changed = set.retainAll(Collections.emptyList());
        // then
        assertTrue(changed, "retainAll should report a change when all elements are removed");
        assertTrue(set.isEmpty(), "Set should be empty after retaining an empty collection");
    }

    @Test
    void retainAllWithNullCollectionThrowsNPE() {
        // given
        CompactSet<String> set = new CompactSet<>();
        set.add("anything");
        // when / then
        assertThrows(NullPointerException.class, () -> set.retainAll(null), "retainAll must throw NullPointerException when the argument is null");
    }

    @Test
    void retainAllWorksWithDifferentCollectionTypes() {
        // given
        CompactSet<String> set = new CompactSet<>();
        set.addAll(Arrays.asList("a", "b", "c", "d"));
        // when: using a HashSet as the argument
        Set<String> arg = new HashSet<>(Arrays.asList("b", "c"));
        boolean changed = set.retainAll(arg);
        // then
        assertTrue(changed);
        assertEquals(2, set.size());
        assertTrue(set.containsAll(arg));
    }

    /**
     * Basic retainAll behavior – covers removal, no‑op, empty collection,
     * collection with no common elements and empty‑set case.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicRetainAllProvider")
    void basicRetainAllBehavior(Set<Integer> initial, Collection<Integer> retainCollection, boolean expectedChanged, String description) {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(initial);
        boolean changed = set.retainAll(retainCollection);
        assertEquals(expectedChanged, changed, description);
        // Verify the resulting contents match the intersection
        Set<Integer> expected = new HashSet<>(initial);
        expected.retainAll(retainCollection);
        assertEquals(expected, new HashSet<>(set), description);
    }

    /**
     * Superset retainAll – already covered by basic test, but kept explicit **
     */
    @Test
    void supersetRetainAllDoesNotModifySet() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(List.of(1, 2, 3));
        boolean changed = set.retainAll(List.of(1, 2, 3, 4));
        assertFalse(changed, "Superset should not cause modification");
        assertEquals(Set.of(1, 2, 3), new HashSet<>(set));
    }

    /**
     * Self collection retainAll – passing the set itself **
     */
    @Test
    void retainAllWithSelfCollectionDoesNotChange() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(List.of(1, 2, 3));
        // Passing the set itself as the argument
        boolean changed = set.retainAll(set);
        assertFalse(changed, "Retaining with itself must not modify the set");
        assertEquals(Set.of(1, 2, 3), new HashSet<>(set));
    }

    /**
     * Empty set with empty collection – should return false **
     */
    @Test
    void emptySetRetainAllEmptyCollectionReturnsFalse() {
        CompactSet<Integer> set = new CompactSet<>();
        boolean changed = set.retainAll(Collections.emptyList());
        assertFalse(changed, "Empty set + empty collection → no change");
        assertTrue(set.isEmpty());
    }

    /**
     * Null element handling **
     */
    @Test
    void retainAllWithNullElementPresentAndKept() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(null, 1, 2));
        boolean changed = set.retainAll(Arrays.asList(null, 1, 2));
        assertFalse(changed, "Set already matches collection containing null");
        assertEquals(Set.of(null, 1, 2), new HashSet<>(set));
    }

    @Test
    void retainAllRemovesNullWhenNotInArgument() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(null, 1, 2));
        boolean changed = set.retainAll(Arrays.asList(1, 2));
        assertTrue(changed, "Null should be removed when not present in argument");
        assertEquals(Set.of(1, 2), new HashSet<>(set));
    }

    /**
     * Collection contains null but set does not – no modification **
     */
    @Test
    void retainAllCollectionHasNullButSetDoesNot() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2));
        boolean changed = set.retainAll(Arrays.asList(null, 1, 2));
        assertFalse(changed, "Null in argument does not affect set without null");
        assertEquals(Set.of(1, 2), new HashSet<>(set));
    }

    /**
     * Duplicate elements in the argument collection **
     */
    @Test
    void retainAllWithDuplicateElementsInArgument() {
        CompactSet<Integer> set = new CompactSet<>();
        set.addAll(Arrays.asList(1, 2, 3));
        // Collection with duplicates
        List<Integer> dupList = Arrays.asList(1, 1, 2, 2);
        boolean changed = set.retainAll(dupList);
        assertTrue(changed, "Element 3 should be removed, duplicates ignored");
        assertEquals(Set.of(1, 2), new HashSet<>(set));
    }

//     @Test
//     void retainAllPropagatesRuntimeExceptionFromIterator() {
//         // Mock a collection whose iterator() throws RuntimeException
//         Collection<Integer> badCollection = mock(Collection.class);
//         when(badCollection.iterator()).thenThrow(new RuntimeException("iterator broken"));
//         // retainAll may not call iterator() on the argument, but we force the call
//         // by invoking retainAll on the set's keySet via reflection to trigger the path.
//         CompactSet<Integer> set = new CompactSet<>();
//         set.addAll(List.of(1, 2, 3));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> set.retainAll(badCollection), "RuntimeException from iterator should propagate");
//         assertEquals("iterator broken", ex.getMessage());
//     }

//     @Test
//     void retainAllPropagatesClassCastExceptionFromContains() {
//         // Mock a collection whose contains() throws ClassCastException
//         @SuppressWarnings("unchecked")
//         Collection<Integer> badCollection = mock(Collection.class);
//         when(badCollection.contains(any())).thenThrow(new ClassCastException("bad type"));
//         CompactSet<Integer> set = new CompactSet<>();
//         set.addAll(List.of(1, 2, 3));
//         ClassCastException ex = assertThrows(ClassCastException.class, () -> set.retainAll(badCollection), "ClassCastException from contains should propagate");
//         assertEquals("bad type", ex.getMessage());
//     }

//     @Test
//     void retainAllPropagatesUnsupportedOperationExceptionFromKeySet() {
//         // Simulate a keySet that does not support retainAll by spying on the internal map.
//         // Since CompactSet does not expose its map, we use reflection to replace it with a mock.
//         CompactSet<Integer> set = new CompactSet<>();
//         set.addAll(List.of(1, 2, 3));
//         // Create a mock CompactMap whose keySet returns a Set that throws on retainAll
//         CompactMap<Integer, Object> mockMap = mock(CompactMap.class);
//         Set<Integer> throwingKeySet = mock(Set.class);
//         when(throwingKeySet.retainAll(anyCollection())).thenThrow(new UnsupportedOperationException("no retain"));
//         when(mockMap.keySet()).thenReturn(throwingKeySet);
//         // Inject the mock map via reflection
//         try {
//             java.lang.reflect.Field mapField = CompactSet.class.getDeclaredField("map");
//             mapField.setAccessible(true);
//             mapField.set(set, mockMap);
//         } catch (Exception e) {
//             fail("Reflection failed: " + e);
//         }
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.retainAll(List.of(1, 2)), "UnsupportedOperationException from keySet.retainAll should propagate");
//         assertEquals("no retain", ex.getMessage());
//     }
}