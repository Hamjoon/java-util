package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_removeAll_Test {

    private ConcurrentSet<Integer> intSet;

    private ConcurrentSet<String> stringSet;

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to guarantee isolation between tests.
        intSet.clear();
        stringSet.clear();
    }

    @Test
    void removeAllShouldDeleteExistingElementsAndReturnTrue() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3, 4));
        // when
        boolean modified = intSet.removeAll(Arrays.asList(1, 3, 5));
        // then
        assertTrue(modified, "removeAll must return true when at least one element is removed");
        assertFalse(intSet.contains(1), "Element 1 should have been removed");
        assertFalse(intSet.contains(3), "Element 3 should have been removed");
        assertTrue(intSet.contains(2), "Element 2 should remain");
        assertTrue(intSet.contains(4), "Element 4 should remain");
        assertEquals(2, intSet.size(), "Only two elements should remain after removal");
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
        assertTrue(intSet.containsAll(Arrays.asList(10, 20, 30)));
    }

    @Test
    void removeAllWithEmptyCollectionDoesNothing() {
        // given
        intSet.addAll(Arrays.asList(5, 6));
        // when
        boolean modified = intSet.removeAll(Collections.emptyList());
        // then
        assertFalse(modified, "removeAll on an empty collection should return false");
        assertEquals(2, intSet.size(), "Set size must stay unchanged");
        assertTrue(intSet.containsAll(Arrays.asList(5, 6)));
    }

    @Test
    void removeAllShouldHandleNullElements() {
        // given
        stringSet.addAll(Arrays.asList("a", null, "b"));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList(null, "c"));
        // then
        assertTrue(modified, "removeAll must return true when null is removed");
        assertFalse(stringSet.contains(null), "Null element should have been removed");
        assertTrue(stringSet.containsAll(Arrays.asList("a", "b")), "Other elements must stay");
        assertEquals(2, stringSet.size(), "Only two elements should remain");
    }

    @Test
    void removeAllShouldBeIdempotentWithDuplicateElementsInArgument() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        List<Integer> dupList = Arrays.asList(2, 2, 2);
        boolean firstCall = intSet.removeAll(dupList);
        boolean secondCall = intSet.removeAll(dupList);
        // then
        assertTrue(firstCall, "First call should report modification");
        assertFalse(secondCall, "Second call should report no modification because 2 is already gone");
        assertFalse(intSet.contains(2), "Element 2 must be removed");
        assertEquals(2, intSet.size(), "Set should contain the remaining two elements");
    }

    @Test
    void removeAllEmptyCollectionShouldReturnFalse() {
        // given
        stringSet.addAll(Arrays.asList("a", "b"));
        // when
        boolean modified = stringSet.removeAll(Collections.emptyList());
        // then
        assertFalse(modified, "Calling removeAll with an empty collection should not modify the set and must return false.");
        assertEquals(2, stringSet.size());
    }

    @Test
    void removeAllNoMatchingElementsShouldReturnFalse() {
        // given
        stringSet.addAll(Arrays.asList("a", "b"));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList("c", "d"));
        // then
        assertFalse(modified, "No elements match; set must stay unchanged and return false.");
        assertEquals(2, stringSet.size());
        assertTrue(stringSet.containsAll(Arrays.asList("a", "b")));
    }

    @Test
    void removeAllSomeMatchingElementsShouldReturnTrue() {
        // given
        stringSet.addAll(Arrays.asList("a", "b", "c"));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList("b", "d"));
        // then
        assertTrue(modified, "At least one element was removed, so true must be returned.");
        assertFalse(stringSet.contains("b"));
        assertTrue(stringSet.containsAll(Arrays.asList("a", "c")));
        assertEquals(2, stringSet.size());
    }

    @Test
    void removeAllAllMatchingElementsShouldClearSetAndReturnTrue() {
        // given
        stringSet.addAll(Arrays.asList("x", "y"));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList("x", "y"));
        // then
        assertTrue(modified, "All elements were removed, so true must be returned.");
        assertTrue(stringSet.isEmpty(), "Set should be empty after removing all elements.");
    }

    @Test
    void removeAllDuplicateEntriesInArgument() {
        // given
        intSet.addAll(Arrays.asList(1, 2));
        // when
        boolean modified = intSet.removeAll(Arrays.asList(2, 2, 3));
        // then
        assertTrue(modified, "Duplicate '2' should be removed once and cause a true result.");
        assertFalse(intSet.contains(2));
        assertTrue(intSet.contains(1));
        assertEquals(1, intSet.size());
    }

    @Test
    void removeAllNullCollectionArgumentShouldThrowNPE() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        assertThrows(NullPointerException.class, () -> intSet.removeAll(null), "Passing a null collection to removeAll should throw NullPointerException.");
    }

    @Test
    void removeAllCollectionContainingNullElementShouldThrowNPE() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        List<Integer> listWithNull = Arrays.asList(null);
        // when / then
        assertThrows(NullPointerException.class, () -> intSet.removeAll(listWithNull), "Removing a null element via removeAll must result in NullPointerException according to the contract.");
    }

    @Test
    void removeAllEmptySetWithNonEmptyCollectionShouldReturnFalse() {
        // given: set is empty
        // when
        boolean modified = intSet.removeAll(Arrays.asList(5));
        // then
        assertFalse(modified, "Empty set with non‑matching collection should stay unchanged and return false.");
        assertTrue(intSet.isEmpty());
    }

    @Test
    void removeAllSelfCollectionShouldEmptySetAndReturnTrue() {
        // given
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when
        boolean modified = intSet.removeAll(intSet);
        // then
        assertTrue(modified, "Self collection removal must report modification.");
        assertTrue(intSet.isEmpty(), "Set should be empty after removing itself.");
    }

    @Test
    void removeAllMixedTypesShouldIgnoreIncompatibleElements() {
        // given
        stringSet.addAll(Arrays.asList("a", "b"));
        // when
        boolean modified = stringSet.removeAll(Arrays.asList(1, "a"));
        // then
        assertTrue(modified, "At least one matching element ('a') should cause true.");
        assertFalse(stringSet.contains("a"));
        assertTrue(stringSet.contains("b"));
        assertEquals(1, stringSet.size());
    }

    @Test
    void removeAllUnmodifiableCollectionShouldRemoveMatchingElements() {
        // given
        stringSet.addAll(Arrays.asList("p", "q", "r"));
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("p", "q"));
        // when
        boolean modified = stringSet.removeAll(unmodifiable);
        // then
        assertTrue(modified, "Matching elements in an unmodifiable collection must be removed.");
        assertEquals(1, stringSet.size());
        assertTrue(stringSet.contains("r"));
    }

    @Test
    void removeAllLargeCollectionPartiallyMatching() {
        // given
        stringSet.addAll(Arrays.asList("a", "c", "e", "g", "i"));
        List<String> large = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h", "i", "j");
        // when
        boolean modified = stringSet.removeAll(large);
        // then
        assertTrue(modified, "At least one element removed should return true.");
        assertTrue(stringSet.isEmpty(), "All matching elements should be removed, leaving the set empty.");
    }

    @Test
    void removeAllCollectionIteratorThrowsRuntimeException() {
        // given
        @SuppressWarnings("unchecked")
        Collection<Object> badCollection = mock(Collection.class);
        Iterator<Object> badIterator = mock(Iterator.class);
        when(badCollection.iterator()).thenReturn(badIterator);
        when(badIterator.hasNext()).thenReturn(true);
        when(badIterator.next()).thenThrow(new RuntimeException("iterator failure"));
        intSet.addAll(Arrays.asList(1, 2, 3));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> intSet.removeAll(badCollection), "Exception from iterator.next() must propagate.");
        assertEquals("iterator failure", ex.getMessage());
    }

    @Test
    void removeAllCollectionWithWrongElementTypeShouldThrowClassCastException() {
        // given
        ConcurrentSet<Integer> numericSet = new ConcurrentSet<>();
        numericSet.addAll(Arrays.asList(1, 2, 3));
        // incompatible type
        List<String> stringList = Arrays.asList("a");
        // when / then
        assertThrows(ClassCastException.class, () -> numericSet.removeAll(stringList), "Providing a collection with an element of the wrong type should cause ClassCastException.");
    }
}
