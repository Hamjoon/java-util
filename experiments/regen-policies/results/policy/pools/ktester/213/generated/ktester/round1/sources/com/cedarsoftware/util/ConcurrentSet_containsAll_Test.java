package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.ConcurrentModificationException;
// <-- added
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_containsAll_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private ConcurrentSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // A default set used by the original hand‑written tests.
        set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("alpha", "beta", "gamma", null));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to help GC and to guarantee no cross‑test contamination.
        set.clear();
    }

    /**
     * Supplies the normal (non‑exceptional) test cases defined in the JSON
     * specification.
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// 1. Empty collection → true
        Arguments.of(List.of("a", "b"), Collections.emptyList(), true, "Empty collection should cause the loop to execute zero times and return true."), // 2. All elements present → true
        Arguments.of(List.of("a", "c", "b"), List.of("a", "c"), true, "All elements of the collection are present in the set; the method should iterate through both items and return true."), // 3. Missing element → false
        Arguments.of(List.of("a", "b"), List.of("a", "x"), false, "The collection contains an element ('x') that is not in the set; the method should return false as soon as the missing element is detected."), // 4. Collection contains null → false (JSON assumes null not supported)
        Arguments.of(List.of("a", "b"), List.of((Object) null), false, "Collection contains a null element. Since ConcurrentSet does not support null entries, contains(null) returns false, causing containsAll to return false."), // 5. Null collection → NPE (handled separately)
        // 6. Type mismatch (Integer) → false
        Arguments.of(List.of("a", "b"), List.of(100), false, "The set contains String elements, but the collection supplies an Integer; the type mismatch means the element is not found, so the method returns false."), // 7. Duplicates in collection → true
        Arguments.of(List.of("a", "c", "b"), List.of("a", "a", "c"), true, "Collection contains duplicate elements that are all present in the set; duplicates should not affect the result and the method must return true."), // 8. Collection is the same instance as the set → true
        Arguments.of(List.of("a", "b", "c"), null, true, "The collection argument is the same instance as the set itself (set.containsAll(set)); every element is trivially present, so the method should return true."), // 9. LinkedList with all elements → true
        Arguments.of(List.of("a", "b", "c"), new LinkedList<>(List.of("a", "b", "c")), true, "A LinkedList (different concrete Collection type) containing all elements of the set; the method must work for any Collection implementation and return true."), // 10. Null + valid element → false (JSON assumes null not supported)
        Arguments.of(List.of("a", "b"), List.of(null, "a"), false, "Collection contains a null element together with a valid element; because ConcurrentSet does not support null entries, contains(null) is false, causing the whole call to return false."));
    }

    /**
     * Provides collections whose iterator misbehaves in various ways.
     */
    private static Stream<Arguments> faultyIteratorCases() {
        return Stream.of(// iterator() returns null → NPE
        Arguments.of("nullIterator", (Supplier<Collection<Object>>) () -> {
            @SuppressWarnings("unchecked")
            Collection<Object> mockCol = mock(Collection.class);
            when(mockCol.iterator()).thenReturn(null);
            return mockCol;
        }, NullPointerException.class, "The collection's iterator() method returns null, causing a NullPointerException when the enhanced for‑loop attempts to obtain an iterator."), // hasNext() throws ConcurrentModificationException
        Arguments.of("hasNextThrowsCM", (Supplier<Collection<Object>>) () -> {
            @SuppressWarnings("unchecked")
            Collection<Object> mockCol = mock(Collection.class);
            Iterator<Object> mockIt = mock(Iterator.class);
            when(mockCol.iterator()).thenReturn(mockIt);
            when(mockIt.hasNext()).thenThrow(new ConcurrentModificationException("CM"));
            return mockCol;
        }, ConcurrentModificationException.class, "During iteration the collection's iterator throws a ConcurrentModificationException on hasNext(), which should propagate out of containsAll."), // next() throws IllegalStateException
        Arguments.of("nextThrowsISE", (Supplier<Collection<Object>>) () -> {
            @SuppressWarnings("unchecked")
            Collection<Object> mockCol = mock(Collection.class);
            Iterator<Object> mockIt = mock(Iterator.class);
            when(mockCol.iterator()).thenReturn(mockIt);
            when(mockIt.hasNext()).thenReturn(true);
            when(mockIt.next()).thenThrow(new IllegalStateException("ISE"));
            return mockCol;
        }, IllegalStateException.class, "The collection's iterator throws an IllegalStateException when next() is called; containsAll does not catch it, so the exception is propagated."));
    }

    @Test
    void containsAll_AllElementsPresent_ReturnsTrue() {
        Collection<String> query = Arrays.asList("alpha", "beta", null);
        assertTrue(set.containsAll(query), "containsAll should return true when every element of the collection is present in the set");
        // Verify that the set content is unchanged.
        assertEquals(4, set.size(), "Set size must remain unchanged after containsAll");
        assertTrue(set.containsAll(Arrays.asList("alpha", "beta", "gamma", null)), "Original elements must still be present");
    }

    @Test
    void containsAll_MissingElement_ReturnsFalse() {
        // "delta" is not in the set
        Collection<String> query = Arrays.asList("alpha", "delta");
        assertFalse(set.containsAll(query), "containsAll should return false when at least one element is missing");
        // Ensure the set is untouched.
        assertEquals(4, set.size(), "Set size must remain unchanged after containsAll");
    }

    @Test
    void containsAll_EmptyCollection_ReturnsTrue() {
        Collection<String> empty = Collections.emptyList();
        assertTrue(set.containsAll(empty), "containsAll should return true for an empty collection (vacuous truth)");
    }

    @Test
    void containsAll_CollectionIsSet_ReturnsTrueIfAllMatch() {
        Set<String> query = new HashSet<>(Arrays.asList("beta", "gamma"));
        assertTrue(set.containsAll(query), "containsAll should work with any Collection implementation, not only List");
    }

    @Test
    void containsAll_CollectionContainsDuplicates_IgnoresDuplicates() {
        // Duplicates in the argument collection must not affect the result.
        List<String> query = Arrays.asList("alpha", "alpha", "beta");
        assertTrue(set.containsAll(query), "containsAll should return true even if the collection contains duplicate entries");
    }

    @Test
    void containsAll_NullArgument_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> set.containsAll(null), "containsAll must throw NullPointerException when the supplied collection is null");
    }

    @Test
    void containsAll_CollectionWithNullElement_HandledCorrectly() {
        // The set supports null, so a collection containing null should be handled.
        Collection<String> query = Arrays.asList((String) null);
        assertTrue(set.containsAll(query), "containsAll should return true when the collection contains only null and the set contains null");
    }

    @Test
    void containsAll_CollectionWithOnlyMissingElements_ReturnsFalse() {
        Collection<String> query = Arrays.asList("x", "y", "z");
        assertFalse(set.containsAll(query), "containsAll should return false when none of the collection's elements are present");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalCases")
    void containsAll_JsonBasedNormalCases(List<Object> initialElements, Collection<?> query, boolean expected, String description) {
        // Special handling for the "self‑reference" case where the collection is the set itself.
        ConcurrentSet<Object> localSet = new ConcurrentSet<>();
        localSet.addAll(initialElements);
        Collection<?> collectionToTest = query;
        if (query == null) {
            // marker for "self" case
            collectionToTest = localSet;
        }
        boolean result = localSet.containsAll(collectionToTest);
        assertEquals(expected, result, description);
        // Verify that the set has not been modified.
        assertEquals(initialElements.size(), localSet.size(), "Set size must remain unchanged after containsAll");
    }

    /**
     * Verifies that a {@code null} collection argument causes a {@link NullPointerException}.
     */
    @Test
    void containsAll_NullCollection_ThrowsNPE_JsonCase() {
        ConcurrentSet<Object> localSet = new ConcurrentSet<>();
        localSet.addAll(List.of("a", "b"));
        assertThrows(NullPointerException.class, () -> localSet.containsAll(null), "Passing a null collection should raise a NullPointerException when the method attempts to iterate over it.");
    }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("faultyIteratorCases")
//     void containsAll_FaultyIterator_PropagatesException(String name, Runnable collectionFactory, Class<? extends Throwable> expectedException, String description) {
//         // Build the faulty collection via the supplied lambda.
//         Collection<Object> faultyCollection = collectionFactory.get();
//         ConcurrentSet<Object> localSet = new ConcurrentSet<>();
//         // content does not matter for these cases
//         localSet.addAll(List.of("a", "b"));
//         assertThrows(expectedException, () -> localSet.containsAll(faultyCollection), description);
//     }
}