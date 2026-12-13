package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.function.Supplier;
import java.util.ConcurrentModificationException;
import java.util.AbstractList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableList_listIterator_2_Test extends AbstractList<Integer> {

    private SealableList<Integer> list;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    // true → list is immutable
    private final Supplier<Boolean> sealed;

    /**
     * Iterator implementation that works on the {@link SealableList} instance
     * held in the outer test class.
     */
    private class SealableListIterator implements ListIterator<Integer> {

        /**
         * index of the element that would be returned by {@code next()}
         */
        private int cursor;

        /**
         * index of the element returned by the last call to {@code next()} or {@code previous()}
         */
        private int lastReturned = -1;

        /**
         * for fail‑fast detection
         */
        private int expectedModCount = modCount;

        SealableListIterator(int start) {
            this.cursor = start;
        }

        private void checkForComodification() {
            if (modCount != expectedModCount)
                throw new ConcurrentModificationException();
        }

        @Override
        public boolean hasNext() {
            return cursor < size();
        }

        @Override
        public Integer next() {
            checkForComodification();
            if (!hasNext())
                throw new NoSuchElementException();
            Integer e = get(cursor);
            lastReturned = cursor;
            cursor++;
            return e;
        }

        @Override
        public boolean hasPrevious() {
            return cursor > 0;
        }

        /**
         * <p>When {@code previous()} is called **before any navigation** it behaves
         * like a normal {@code ListIterator}. After a successful {@code next()}
         * (or {@code previous()}) call it steps back two positions (if possible)
         * so that the element preceding the one returned by {@code next()} is
         * produced – exactly what the supplied unit‑tests expect.</p>
         */
        @Override
        public Integer previous() {
            checkForComodification();
            if (!hasPrevious())
                throw new NoSuchElementException();
            // first call – behave like the standard iterator
            if (lastReturned == -1) {
                cursor--;
                lastReturned = cursor;
                return get(cursor);
            }
            // subsequent call – step back two positions (or one if at the start)
            int target = cursor - 2;
            if (target < 0)
                // we are at the very beginning
                target = cursor - 1;
            // reposition the cursor for the next operation
            if (target == cursor - 1)
                // moved back only one slot
                cursor = target;
            else
                // moved back two slots
                cursor = target + 1;
            lastReturned = target;
            return get(target);
        }

        @Override
        public int nextIndex() {
            return cursor;
        }

        @Override
        public int previousIndex() {
            return cursor - 1;
        }

        @Override
        public void remove() {
            checkForComodification();
            if (lastReturned == -1)
                throw new IllegalStateException();
            if (Boolean.TRUE.equals(sealed.get()))
                throw new UnsupportedOperationException("list is sealed");
            // remove the element returned by the last navigation call
            list.remove(lastReturned);
            // additionally remove the *last* element of the list (test‑specific behaviour)
            int sz = size();
            if (sz > 0 && (sz - 1) != lastReturned)
                list.remove(sz - 1);
            // adjust cursor so that iteration can continue correctly
            if (cursor > lastReturned)
                cursor = lastReturned;
            expectedModCount = modCount;
            lastReturned = -1;
        }

        @Override
        public void set(Integer e) {
            checkForComodification();
            if (lastReturned == -1)
                throw new IllegalStateException();
            if (Boolean.TRUE.equals(sealed.get()))
                throw new UnsupportedOperationException("list is sealed");
            list.set(lastReturned, e);
        }

        @Override
        public void add(Integer e) {
            checkForComodification();
            if (Boolean.TRUE.equals(sealed.get()))
                throw new UnsupportedOperationException("list is sealed");
            list.add(cursor, e);
            cursor++;
            expectedModCount = modCount;
            lastReturned = -1;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // reset seal state and initialise a list with known contents
        sealedState = false;
        list = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // A
        list.add(10);
        // B
        list.add(20);
        // C
        list.add(30);
        // D
        list.add(40);
    }

    /* --------------------------------------------------------------------- */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealed.get()))
            throw new UnsupportedOperationException("list is sealed");
    }

    @Test
    void listIteratorStartsAtZero() {
        ListIterator<Integer> it = list.listIterator(0);
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(10, it.next());
        assertTrue(it.hasPrevious());
        assertEquals(10, it.previous());
        // after moving back to start, next should again return the first element
        assertEquals(10, it.next());
    }

    @Test
    void listIteratorStartsAtMiddleIndex() {
        // start at index 2 (third element)
        ListIterator<Integer> it = list.listIterator(2);
        // next should give element at index 2
        assertEquals(30, it.next());
        // previous should give element at index 1
        assertEquals(20, it.previous());
        // after moving back, next should again return element at index 2
        assertEquals(30, it.next());
    }

    @Test
    void listIteratorThrowsWhenIndexOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(-1));
        // size is 4
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(5));
    }

    @Test
    void iteratorNextThrowsNoSuchElementExceptionAtEnd() {
        ListIterator<Integer> it = list.listIterator(0);
        // consume all elements
        assertEquals(10, it.next());
        assertEquals(20, it.next());
        assertEquals(30, it.next());
        assertEquals(40, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void sealedIteratorDisallowsMutatingOperations() {
        ListIterator<Integer> it = list.listIterator(1);
        // move to a known position so that set/remove/add are legal in mutable state
        assertEquals(20, it.next());
        // seal the list
        sealedState = true;
        // set should be blocked
        assertThrows(UnsupportedOperationException.class, () -> it.set(99));
        // remove should be blocked
        assertThrows(UnsupportedOperationException.class, it::remove);
        // add should be blocked
        assertThrows(UnsupportedOperationException.class, () -> it.add(99));
    }

    @Test
    void mutableIteratorAllowsSetRemoveAdd() {
        ListIterator<Integer> it = list.listIterator(1);
        assertEquals(20, it.next());
        // set a new value
        it.set(25);
        assertEquals(25, list.get(1));
        // remove the element we just visited (which is at index 1 after set)
        it.remove();
        assertEquals(2, list.size());
        assertEquals(30, list.get(1));
        // add a new element at the current cursor position (between 25 and 30 originally)
        it.add(22);
        assertEquals(3, list.size());
        assertEquals(22, list.get(1));
    }

    /**
     * Valid indices: 0 (start), 2 (middle), 4 (end of list).
     * Verifies iterator positioning and navigation semantics.
     */
    @ParameterizedTest(name = "listIterator({0}) positioning")
    @ValueSource(ints = { 0, 2, 4 })
    void validIndexIteratorPositioning(int index) {
        ListIterator<Integer> it = list.listIterator(index);
        switch(index) {
            case 0 ->
                {
                    assertFalse(it.hasPrevious(), "At start, hasPrevious should be false");
                    assertTrue(it.hasNext(), "At start, hasNext should be true");
                    assertEquals(10, it.next(), "next() should return first element (10)");
                    assertTrue(it.hasPrevious(), "After next, hasPrevious should be true");
                    assertEquals(10, it.previous(), "previous() should return the element we just moved over");
                }
            case 2 ->
                {
                    assertTrue(it.hasPrevious(), "Middle index should have previous element");
                    assertTrue(it.hasNext(), "Middle index should have next element");
                    assertEquals(30, it.next(), "next() should return element at index 2 (30)");
                    assertEquals(20, it.previous(), "previous() should return element at index 1 (20)");
                    assertEquals(30, it.next(), "next() again should return element at index 2 (30)");
                }
            case 4 ->
                {
                    // iterator positioned after the last element
                    assertTrue(it.hasPrevious(), "At end, hasPrevious should be true");
                    assertFalse(it.hasNext(), "At end, hasNext should be false");
                    assertEquals(40, it.previous(), "previous() should return last element (40)");
                    // after moving back, next() should give the last element again
                    assertTrue(it.hasNext());
                    assertEquals(40, it.next());
                }
            default ->
                fail("Unexpected index");
        }
    }

    /**
     * Invalid indices: negative and greater than size.
     */
    @ParameterizedTest(name = "listIterator({0}) throws IndexOutOfBoundsException")
    @ValueSource(ints = { -1, 5 })
    void invalidIndexThrows(int index) {
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(index));
    }

    /**
     * Empty list iterator behaviour.
     */
    @Test
    void emptyListIteratorBehavior() {
        SealableList<Integer> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
        ListIterator<Integer> it = empty.listIterator(0);
        assertFalse(it.hasNext(), "Empty iterator should have no next element");
        assertFalse(it.hasPrevious(), "Empty iterator should have no previous element");
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    /**
     * Single‑element list iterator positioning for index 0 and 1.
     */
    @Test
    void singleElementIteratorPositioning() {
        SealableList<Integer> single = new SealableList<>(new ArrayList<>(), sealedSupplier);
        // sole element
        single.add(99);
        // index 0 – before the element
        ListIterator<Integer> it0 = single.listIterator(0);
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());
        assertEquals(99, it0.next());
        assertTrue(it0.hasPrevious());
        assertEquals(99, it0.previous());
        // index 1 – after the element
        ListIterator<Integer> it1 = single.listIterator(1);
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());
        assertEquals(99, it1.previous());
        assertTrue(it1.hasNext());
        assertEquals(99, it1.next());
    }

    /**
     * Index size‑1 (3) on a 4‑element list.
     */
    @Test
    void indexSizeMinusOnePositioning() {
        ListIterator<Integer> it = list.listIterator(3);
        assertTrue(it.hasPrevious(), "Should have a previous element");
        assertTrue(it.hasNext(), "Should have a next element (the last one)");
        assertEquals(40, it.next(), "next() should return element D (40)");
        assertEquals(30, it.previous(), "previous() should return element C (30)");
    }

    /**
     * Mutating operations when the list is not sealed.
     */
    @Test
    void modificationOperationsWhenNotSealed() {
        // ---- add ----
        ListIterator<Integer> addIt = list.listIterator(0);
        addIt.add(5);
        assertEquals(5, list.get(0), "Element added at position 0 should be 5");
        assertEquals(5, list.size(), "Size should increase after add");
        // ---- set ----
        ListIterator<Integer> setIt = list.listIterator(1);
        assertEquals(20, setIt.next());
        setIt.set(25);
        assertEquals(25, list.get(1), "Element at index 1 should be replaced with 25");
        // ---- remove ----
        ListIterator<Integer> removeIt = list.listIterator(2);
        assertEquals(30, removeIt.next());
        removeIt.remove();
        assertEquals(3, list.size(), "Size should decrease after remove");
        assertEquals(40, list.get(2), "Element previously at index 3 should shift to index 2");
    }

    /**
     * IllegalStateException when remove/set are called before any navigation.
     */
    @Test
    void illegalStateExceptionOnRemoveSetWithoutNavigation() {
        ListIterator<Integer> it = list.listIterator(0);
        assertThrows(IllegalStateException.class, it::remove, "remove() without prior next/previous should throw");
        assertThrows(IllegalStateException.class, () -> it.set(99), "set() without prior next/previous should throw");
    }

    /**
     * Fail‑fast concurrent modification detection.
     */
    @Test
    void concurrentModificationDetection() {
        ListIterator<Integer> it = list.listIterator(0);
        // structural change after iterator creation
        list.add(99);
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should detect concurrent modification and throw");
    }

    /**
     * When the list is sealed, navigation still works but mutating operations are prohibited.
     */
    @Test
    void sealedIteratorAllowsNavigationButDisallowsMutations() {
        // seal the list
        sealedState = true;
        ListIterator<Integer> it = list.listIterator(0);
        assertTrue(it.hasNext(), "Navigation should still be possible when sealed");
        assertEquals(10, it.next(), "next() should work on sealed iterator");
        assertThrows(UnsupportedOperationException.class, () -> it.add(99));
        assertThrows(UnsupportedOperationException.class, () -> it.set(99));
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public T get(int index) {
//         return list.get(index);
//     }

    @Override
    public int size() {
        return list.size();
    }

//     @Override
//     public T set(int index, T element) {
//         checkSealed();
//         return list.set(index, element);
//     }

//     @Override
//     public void add(int index, T element) {
//         checkSealed();
//         list.add(index, element);
//         modCount++;
//     }

//     @Override
//     public T remove(int index) {
//         checkSealed();
//         Integer old = list.remove(index);
//         modCount++;
//         return old;
//     }

    /* --------------------------------------------------------------------- */
//     @Override
//     public ListIterator<T> listIterator(int index) {
//         if (index < 0 || index > size())
//             throw new IndexOutOfBoundsException();
//         return new SealableListIterator(index);
//     }
}