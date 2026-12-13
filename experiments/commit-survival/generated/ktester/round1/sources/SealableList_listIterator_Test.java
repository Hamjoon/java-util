package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableList_listIterator_Test {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * List used for string‑based tests ("A", "B", "C").
     */
    private SealableList<String> stringList;

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // integer list – mutable ArrayList with three numbers
        list = new SealableList<>(new ArrayList<>(Arrays.asList(10, 20, 30)), sealedSupplier);
        // string list – mutable ArrayList with three letters
        stringList = new SealableList<>(new ArrayList<>(Arrays.asList("A", "B", "C")), sealedSupplier);
    }

    @Test
    void testListIteratorTraversal() {
        ListIterator<String> it = stringList.listIterator();
        // forward traversal
        assertTrue(it.hasNext());
        assertEquals("A", it.next());
        assertTrue(it.hasNext());
        assertEquals("B", it.next());
        assertTrue(it.hasNext());
        assertEquals("C", it.next());
        assertFalse(it.hasNext());
        // backward traversal
        assertTrue(it.hasPrevious());
        assertEquals("C", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("B", it.previous());
        assertTrue(it.hasPrevious());
        assertEquals("A", it.previous());
        assertFalse(it.hasPrevious());
        // No more elements in either direction
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void testListIteratorSetWhenSealed() {
        ListIterator<Integer> it = list.listIterator();
        // point to first element (10)
        it.next();
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> it.set(100));
    }

    @Test
    void testListIteratorAddWhenSealed() {
        ListIterator<Integer> it = list.listIterator();
        // after first element
        it.next();
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> it.add(99));
    }

    @Test
    void testListIteratorRemoveWhenSealed() {
        ListIterator<Integer> it = list.listIterator();
        // point to first element (10)
        it.next();
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void testListIteratorMutationsWhenUnsealed() {
        ListIterator<Integer> it = list.listIterator();
        // set first element
        it.next();
        it.set(100);
        assertEquals(100, list.get(0));
        // add after first element
        it.add(110);
        assertEquals(110, list.get(1));
        assertEquals(4, list.size());
        // remove the element we just added
        // points to 110
        it.previous();
        it.remove();
        assertEquals(3, list.size());
        assertEquals(100, list.get(0));
        assertEquals(20, list.get(1));
    }

    @Test
    void testListIteratorStartingAtIndex() {
        // start iterator at index 2 (value 30)
        ListIterator<Integer> it = list.listIterator(2);
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        // previous should give the element at index 1 (value 20)
        assertTrue(it.hasPrevious());
        assertEquals(20, it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious());
    }

    @Test
    void testListIteratorDoesNotAllowMutationsAfterSealToggle() {
        ListIterator<Integer> it = list.listIterator();
        // 10
        it.next();
        // 20
        it.next();
        // seal now
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, it::remove);
        assertThrows(UnsupportedOperationException.class, () -> it.set(999));
        assertThrows(UnsupportedOperationException.class, () -> it.add(888));
        // unseal and ensure mutations work again
        sealedState = false;
        // removes 20
        it.remove();
        assertEquals(2, list.size());
        assertEquals(10, list.get(0));
        assertEquals(30, list.get(1));
    }

    @Test
    void testListIteratorOnEmptyList() {
        // Arrange: an empty SealableList
        SealableList<String> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        ListIterator<String> it = empty.listIterator();
        // No elements – both directions report false
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        // Accessors must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void testListIteratorIndexTracking() {
        ListIterator<String> it = stringList.listIterator();
        // Initial position
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        // After one forward step
        assertEquals("A", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        // After moving back
        assertEquals("A", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
    }

    @Test
    void testRemoveBeforeNavigationThrowsIllegalStateException() {
        ListIterator<String> it = stringList.listIterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void testSetBeforeNavigationThrowsIllegalStateException() {
        ListIterator<String> it = stringList.listIterator();
        assertThrows(IllegalStateException.class, () -> it.set("Z"));
    }

    @Test
    void testAddNullElementIsAllowed() {
        ListIterator<String> it = stringList.listIterator();
        // insert at the very beginning
        it.add(null);
        assertNull(stringList.get(0));
        assertEquals(4, stringList.size());
        // Verify iteration sees the null element first
        ListIterator<String> it2 = stringList.listIterator();
        assertNull(it2.next());
        assertEquals("A", it2.next());
    }

    @Test
    void testConcurrentModificationDetected() {
        ListIterator<String> it = stringList.listIterator();
        assertEquals("A", it.next());
        // Direct structural change outside the iterator
        stringList.add("D");
        // The iterator should now detect the modification
        assertThrows(ConcurrentModificationException.class, it::next);
    }

    @Test
    void testUnderlyingListDoesNotSupportListIteratorPropagation() {
        // An unmodifiable list still implements listIterator, but we can mock one that throws
        @SuppressWarnings("unchecked")
        List<String> mockList = mock(List.class);
        when(mockList.listIterator()).thenThrow(UnsupportedOperationException.class);
        when(mockList.listIterator(anyInt())).thenThrow(UnsupportedOperationException.class);
        when(mockList.size()).thenReturn(0);
        SealableList<String> wrapper = new SealableList<>(mockList, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, wrapper::listIterator);
    }

    @ParameterizedTest(name = "listIterator({0}) on size={1} throws IndexOutOfBoundsException")
    @CsvSource({ // size + 1 where size = 3
    "-1, 3", "4, 3" })
    void testListIteratorIntIndexOutOfBounds(int index, int size) {
        // The list is already populated with three elements in @BeforeEach
        assertEquals(3, list.size());
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(index));
    }

    @Test
    void testListIteratorIntUnsupportedByUnderlyingList() {
        // Simulate a backing list that throws UnsupportedOperationException for indexed iterator
        @SuppressWarnings("unchecked")
        List<String> mockList = mock(List.class);
        when(mockList.listIterator(anyInt())).thenThrow(UnsupportedOperationException.class);
        when(mockList.size()).thenReturn(1);
        when(mockList.listIterator()).thenReturn(new ArrayList<String>().listIterator());
        SealableList<String> wrapper = new SealableList<>(mockList, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> wrapper.listIterator(0));
    }

    @Test
    void testNullBackingListThrowsNullPointerException() {
        // The constructor allows a null backing list; any iterator request should NPE
        SealableList<String> nullBacked = new SealableList<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, nullBacked::listIterator);
    }
}
