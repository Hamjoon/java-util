package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.ListIterator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_listIterator_Test {

    /**
     * The list under test – a fresh instance for every test method.
     */
    private ConcurrentList<Integer> concurrentList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ConcurrentList for each test.
        concurrentList = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – not strictly required but keeps the pattern symmetrical.
        concurrentList = null;
    }

    @Test
    void testListIteratorIteratesInOrder() {
        // GIVEN
        List<Integer> source = Arrays.asList(10, 20, 30, 40);
        source.forEach(concurrentList::add);
        // WHEN
        ListIterator<Integer> it = concurrentList.listIterator();
        // THEN – forward iteration
        for (int i = 0; i < source.size(); i++) {
            assertTrue(it.hasNext(), "Iterator should have next element at position " + i);
            assertEquals(source.get(i), it.next(), "Element at position " + i + " should match");
        }
        assertFalse(it.hasNext(), "Iterator should be exhausted after last element");
        // THEN – backward iteration
        for (int i = source.size() - 1; i >= 0; i--) {
            assertTrue(it.hasPrevious(), "Iterator should have previous element at position " + i);
            assertEquals(source.get(i), it.previous(), "Previous element at position " + i + " should match");
        }
        assertFalse(it.hasPrevious(), "Iterator should be at the beginning after traversing backwards");
    }

    @Test
    void testListIteratorOnEmptyList() {
        // GIVEN – an empty ConcurrentList (already created in @BeforeEach)
        // WHEN
        ListIterator<Integer> it = concurrentList.listIterator();
        // THEN
        assertFalse(it.hasNext(), "Empty list iterator must not have a next element");
        assertFalse(it.hasPrevious(), "Empty list iterator must not have a previous element");
        assertThrows(java.util.NoSuchElementException.class, it::next, "Calling next() on empty iterator should throw");
        assertThrows(java.util.NoSuchElementException.class, it::previous, "Calling previous() on empty iterator should throw");
    }

    @Test
    void testListIteratorIsSnapshotAndDoesNotSeeLaterModifications() {
        // GIVEN
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        // Capture a snapshot iterator
        ListIterator<Integer> snapshotIt = concurrentList.listIterator();
        // Modify the underlying list after the iterator has been created
        concurrentList.add(4);
        concurrentList.remove(Integer.valueOf(2));
        concurrentList.set(0, 99);
        // WHEN – iterate over the snapshot
        List<Integer> snapshotElements = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            snapshotElements.add(snapshotIt.next());
        }
        // THEN – the snapshot must reflect the state at the moment of creation, not the later changes
        List<Integer> expectedSnapshot = Arrays.asList(1, 2, 3);
        assertEquals(expectedSnapshot, snapshotElements, "Iterator should return the elements that existed when it was created");
        // Additionally, verify that the current list reflects the modifications
        List<Integer> currentState = new ArrayList<>();
        concurrentList.forEach(currentState::add);
        List<Integer> expectedCurrent = Arrays.asList(99, 3, 4);
        assertEquals(expectedCurrent, currentState, "Underlying list should reflect the modifications performed after iterator creation");
    }

    @Test
    void testIteratorBoundaryConditions_nextAndPreviousThrowAtEnds() {
        // GIVEN a list with a few elements
        concurrentList.addAll(Arrays.asList(5, 10, 15));
        // WHEN we obtain a fresh iterator
        ListIterator<Integer> it = concurrentList.listIterator();
        // THEN – traversing to the end and calling next() should throw
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext(), "Iterator should report no next element at the end");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when iterator is at the end must throw NoSuchElementException");
        // THEN – traversing back to the start and calling previous() should throw
        while (it.hasPrevious()) {
            it.previous();
        }
        assertFalse(it.hasPrevious(), "Iterator should report no previous element at the start");
        assertThrows(NoSuchElementException.class, it::previous, "Calling previous() when iterator is at the start must throw NoSuchElementException");
    }

    @Test
    void testIteratorSetUpdatesOnlySnapshot() {
        // GIVEN a list with known elements
        concurrentList.addAll(Arrays.asList(1, 2, 3));
        // Obtain a snapshot iterator
        ListIterator<Integer> it = concurrentList.listIterator();
        // Move to the first element and replace it via set()
        assertEquals(Integer.valueOf(1), it.next(), "First element should be 1");
        // modify snapshot only
        it.set(99);
        // Verify that the iterator now sees the updated value when moving backwards
        assertTrue(it.hasPrevious(), "Iterator should have a previous element after set()");
        assertEquals(Integer.valueOf(99), it.previous(), "Previous() should return the value set in the snapshot");
        // Verify that the underlying ConcurrentList remains unchanged
        List<Integer> underlying = new ArrayList<>();
        concurrentList.forEach(underlying::add);
        assertEquals(Arrays.asList(1, 2, 3), underlying, "Underlying list must not be affected by iterator.set()");
    }

    @Test
    void testListIteratorThrowsWhenBackingListIsNull() throws Exception {
        // GIVEN – a ConcurrentList whose internal 'list' field is forcibly set to null via reflection
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(concurrentList, null);
        // WHEN & THEN – calling listIterator() should result in NullPointerException
        assertThrows(NullPointerException.class, concurrentList::listIterator, "listIterator() must throw NullPointerException when the internal list is null");
    }
}
