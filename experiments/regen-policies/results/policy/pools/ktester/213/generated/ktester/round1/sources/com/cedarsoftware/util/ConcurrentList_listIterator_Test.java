package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_listIterator_Test {

    /**
     * The list under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> concurrentList;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (stand‑alone mode) and fill it with sample data.
        concurrentList = new ConcurrentList<>();
        concurrentList.addAll(sampleData());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        concurrentList = null;
    }

    /**
     * Helper method to populate the list with a known sequence.
     */
    private static List<Integer> sampleData() {
        List<Integer> data = new ArrayList<>();
        data.add(10);
        data.add(20);
        data.add(30);
        return data;
    }

    /**
     * Verify that the {@code listIterator()} returns a snapshot of the list at the moment of the call.
     * Subsequent modifications of the {@link ConcurrentList} must not be reflected in the iterator.
     */
    @Test
    void testListIteratorIsSnapshot() {
        // Obtain iterator – this should capture the current state (10,20,30)
        ListIterator<Integer> iterator = concurrentList.listIterator();
        // Mutate the original list after the iterator has been created.
        concurrentList.add(40);
        concurrentList.remove(Integer.valueOf(10));
        // The iterator should still see the original three elements only.
        assertTrue(iterator.hasNext());
        assertEquals(10, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(20, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(30, iterator.next());
        assertFalse(iterator.hasNext());
        // Verify that the underlying list now contains the mutation.
        assertEquals(List.of(20, 30, 40), concurrentList);
    }

    /**
     * Verify forward and backward navigation of the iterator returned by {@code listIterator()}.
     */
    @Test
    void testListIteratorNavigation() {
        ListIterator<Integer> it = concurrentList.listIterator();
        // Forward traversal
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(10, it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(20, it.next());
        assertEquals(2, it.nextIndex());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        assertEquals(3, it.nextIndex());
        // Backward traversal
        assertTrue(it.hasPrevious());
        assertEquals(2, it.previousIndex());
        assertEquals(30, it.previous());
        assertEquals(1, it.previousIndex());
        assertEquals(20, it.previous());
        assertEquals(0, it.previousIndex());
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious());
        assertEquals(-1, it.previousIndex());
    }

    /**
     * The iterator returned for an empty {@link ConcurrentList} must behave correctly.
     */
    @Test
    void testListIteratorOnEmptyList() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        ListIterator<String> it = empty.listIterator();
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        // According to the ListIterator contract this should be NoSuchElementException.
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    /**
     * Removing elements via the snapshot iterator must not affect the original list.
     * The iterator is backed by a copy, so its {@code remove()} operation is allowed
     * but should have no impact on the {@link ConcurrentList}.
     */
    @Test
    void testIteratorRemoveDoesNotAffectOriginal() {
        ListIterator<Integer> it = concurrentList.listIterator();
        // Remove the first element through the iterator.
        assertTrue(it.hasNext());
        // points to 10
        it.next();
        // removes 10 from the snapshot copy
        it.remove();
        // The original list must still contain the element.
        assertEquals(List.of(10, 20, 30), concurrentList);
        // The iterator now reflects the snapshot without the removed element.
        assertEquals(20, it.next());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * JSON case: empty list – iterator.hasNext() is false and next() throws NoSuchElementException.
     */
    @Test
    void testEmptyListIteratorHasNextFalseAndNextThrows() {
        ConcurrentList<String> empty = new ConcurrentList<>();
        ListIterator<String> it = empty.listIterator();
        assertFalse(it.hasNext(), "hasNext() should be false for an empty list");
        assertThrows(NoSuchElementException.class, it::next, "next() must throw NoSuchElementException when no elements are present");
    }

    /**
     * JSON case: single element list – iterator returns the element and then reports no further elements.
     */
    @Test
    void testSingleElementIterator() {
        ConcurrentList<String> single = new ConcurrentList<>();
        single.add("A");
        ListIterator<String> it = single.listIterator();
        assertTrue(it.hasNext());
        assertEquals("A", it.next(), "Iterator should return the sole element");
        assertFalse(it.hasNext(), "Iterator should report no more elements after the single one");
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * JSON case: multiple elements – iterator traverses in insertion order.
     */
    @Test
    void testMultipleElementsIterator() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("A", "B", "C"));
        ListIterator<String> it = list.listIterator();
        assertEquals("A", it.next());
        assertEquals("B", it.next());
        assertEquals("C", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    /**
     * JSON case: snapshot semantics – iterator does not see elements added after its creation.
     */
    @Test
    void testIteratorSnapshotIgnoresLaterAdds() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("A", "B"));
        ListIterator<String> it = list.listIterator();
        // Mutate the underlying list after iterator creation.
        list.add("C");
        // Iterator should still see only the original two elements.
        assertEquals("A", it.next());
        assertEquals("B", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * JSON case: iterator.remove() only affects the snapshot copy, not the original list.
     */
    @Test
    void testIteratorRemoveIsIsolatedFromOriginal() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("A", "B"));
        ListIterator<String> it = list.listIterator();
        // Remove first element via iterator.
        assertEquals("A", it.next());
        it.remove();
        // Original list remains unchanged.
        assertEquals(List.of("A", "B"), list);
        // Iterator now sees only the remaining element.
        assertEquals("B", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * JSON case: iterator continues to return original elements even after the underlying list is cleared.
     */
    @Test
    void testIteratorUnaffectedByClear() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("A", "B"));
        ListIterator<String> it = list.listIterator();
        // Clear the underlying list after iterator creation.
        list.clear();
        // Iterator should still iterate over the snapshot.
        assertEquals("A", it.next());
        assertEquals("B", it.next());
        assertFalse(it.hasNext());
        // Verify that the underlying list is indeed empty.
        assertTrue(list.isEmpty(), "Underlying list should be empty after clear()");
    }
}