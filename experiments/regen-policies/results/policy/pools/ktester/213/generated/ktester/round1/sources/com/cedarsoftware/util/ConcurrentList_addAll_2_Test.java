package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_addAll_2_Test {

    private ConcurrentList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // fresh list for each test – use the no‑arg constructor (stand‑alone mode)
        list = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        list = null;
    }

    private static Stream<Arguments> validAddAllProvider() {
        return Stream.of(
                Arguments.of(0, Arrays.asList("a", "b"), true,
                        Collections.emptyList(), Arrays.asList("a", "b")),
                Arguments.of(2, Arrays.asList("x", "y", "z"), true,
                        Arrays.asList("a", "b", "c"),
                        Arrays.asList("a", "b", "x", "y", "z", "c")),
                Arguments.of(3, Collections.emptyList(), false,
                        Arrays.asList("a", "b", "c"),
                        Arrays.asList("a", "b", "c"))
        );
    }

    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(
                Arguments.of(-1, Arrays.asList(10), IndexOutOfBoundsException.class),
                Arguments.of(10, Arrays.asList(20), IndexOutOfBoundsException.class)
        );
    }

    @Test
    void addAllAtIndex_startMiddleEnd() {
        // initial content
        list.addAll(Arrays.asList(1, 5));
        // add at start
        list.addAll(0, Arrays.asList(-1, 0));
        assertEquals(Arrays.asList(-1, 0, 1, 5), list, "addAll at index 0 failed");
        // add at middle (current size is 4, insert at index 2)
        list.addAll(2, Arrays.asList(2, 3, 4));
        assertEquals(Arrays.asList(-1, 0, 2, 3, 4, 1, 5), list, "addAll at middle index failed");
        // add at end (size is now 7, insert at index 7)
        list.addAll(7, Arrays.asList(6, 7));
        assertEquals(Arrays.asList(-1, 0, 2, 3, 4, 1, 5, 6, 7), list, "addAll at end index failed");
    }

    @Test
    void addAllAtIndex_emptyCollectionDoesNotChangeList() {
        list.addAll(Arrays.asList(10, 20, 30));
        List<Integer> before = new ArrayList<>(list);
        // Adding an empty collection should leave the list unchanged
        boolean changed = list.addAll(1, Collections.emptyList());
        assertFalse(changed, "addAll should return false when collection is empty");
        assertEquals(before, list, "List should remain unchanged after adding empty collection");
    }

    @Test
    void addAllAtIndex_nullCollectionThrowsNPE() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> list.addAll(1, null),
                "addAll should throw NullPointerException when collection is null");
    }

    @Test
    void addAllAtIndex_indexOutOfBoundsThrowsException() {
        list.addAll(Arrays.asList(1, 2, 3));
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(-1, Arrays.asList(9)),
                "Negative index should cause IndexOutOfBoundsException");
        // index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(5, Arrays.asList(9)),
                "Index greater than size should cause IndexOutOfBoundsException");
    }

    @Test
    void addAllAtIndex_usingWrappedList() {
        // Create a backing list and wrap it
        List<Integer> backing = new ArrayList<>(Arrays.asList(100, 200));
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        // Perform addAll on the wrapper
        wrapped.addAll(1, Arrays.asList(150, 175));
        assertEquals(Arrays.asList(100, 150, 175, 200), wrapped, "Wrapped list addAll at index failed");
        // Verify that the original backing list reflects the change (since wrapper shares it)
        assertEquals(Arrays.asList(100, 150, 175, 200), backing,
                "Backing list should be updated when using wrapper mode");
    }

    /**
     * 1. Valid insertions (including empty collection)
     */
    @ParameterizedTest(name = "{index}: addAll(index={0}, collection={1}) → returns {2}")
    @MethodSource("validAddAllProvider")
    void addAll_validScenarios(int index, Collection<String> toAdd, boolean expectedResult,
                               List<String> initial, List<String> expectedAfter) {
        // Use a ConcurrentList<String> for these generic tests
        ConcurrentList<String> stringList = new ConcurrentList<>();
        stringList.addAll(initial);
        boolean result = stringList.addAll(index, toAdd);
        assertEquals(expectedResult, result, "Unexpected return value from addAll");
        assertEquals(expectedAfter, stringList, "List content mismatch after addAll");
    }

    /**
     * 2. Invalid index scenarios
     */
    @ParameterizedTest(name = "{index}: addAll(index={0}, collection={1}) throws {2}")
    @MethodSource("invalidIndexProvider")
    void addAll_invalidIndices(int index, Collection<Integer> toAdd,
                               Class<? extends Exception> expectedException) {
        // initialise with three elements
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(expectedException, () -> list.addAll(index, toAdd));
    }

    /**
     * 3. Null collection
     */
    @Test
    void addAll_nullCollection_throwsNPE() {
        list.addAll(Arrays.asList(1, 2, 3));
        assertThrows(NullPointerException.class, () -> list.addAll(0, null));
    }

    /**
     * 4. Adding to an empty list
     */
    @Test
    void addAll_onEmptyList_nonEmptyCollection() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        boolean changed = empty.addAll(0, Arrays.asList("x", "y"));
        assertTrue(changed, "addAll should return true when inserting into an empty list");
        assertEquals(Arrays.asList("x", "y"), empty);
    }

    /**
     * 5. Collection containing null elements
     */
    @Test
    void addAll_collectionWithNullElements_allowed() {
        ConcurrentList<String> l = new ConcurrentList<>();
        l.addAll(Arrays.asList("a"));
        boolean changed = l.addAll(1, Arrays.asList(null, "b"));
        assertTrue(changed, "addAll should return true when collection contains nulls");
        assertEquals(Arrays.asList("a", null, "b"), l);
    }

    /**
     * 6. Adding the list to itself – should throw IllegalArgumentException
     */
    @Test
    void addAll_selfCollection_throwsIllegalArgumentException() {
        ConcurrentList<Integer> self = new ConcurrentList<>();
        self.addAll(Arrays.asList(1, 2, 3));
        // The underlying ArrayList throws IllegalArgumentException when the same list is passed to addAll
        assertThrows(IllegalArgumentException.class, () -> self.addAll(1, self));
    }

    /**
     * 7. Collection of a different concrete type (LinkedHashSet) preserves insertion order
     */
    @Test
    void addAll_linkedHashSet_preservesInsertionOrder() {
        ConcurrentList<String> l = new ConcurrentList<>();
        l.addAll(Arrays.asList("a"));
        Set<String> linkedSet = new LinkedHashSet<>(Arrays.asList("b", "c"));
        boolean changed = l.addAll(1, linkedSet);
        assertTrue(changed, "addAll should return true for non‑empty LinkedHashSet");
        assertEquals(Arrays.asList("a", "b", "c"), l);
    }

    /**
     * 8. Append at index equal to size
     */
    @Test
    void addAll_appendAtSizeIndex() {
        ConcurrentList<String> l = new ConcurrentList<>();
        l.addAll(Arrays.asList("a", "b"));
        boolean changed = l.addAll(2, Arrays.asList("c"));
        assertTrue(changed);
        assertEquals(Arrays.asList("a", "b", "c"), l);
    }

    /**
     * 9. Incompatible element type – should raise ClassCastException
     */
    @Test
    void addAll_incompatibleElementType_throwsClassCastException() {
        ConcurrentList<Integer> intList = new ConcurrentList<>();
        intList.addAll(Arrays.asList(1, 2));
        Collection<String> strings = Arrays.asList("string");
        // Cast to raw Collection to bypass compile‑time generic checking; the runtime
        // addAll implementation should throw a ClassCastException when it attempts to
        // insert a String into a list of Integer.
        assertThrows(ClassCastException.class, () -> intList.addAll(0, (Collection) strings));
    }
}