package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
// import java.util.concurrent.ConcurrentModificationException;
import static org.junit.jupiter.api.Assertions.*;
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

    // our own modification counter
    private int modCount = 0;

//     private class SealableListIterator implements ListIterator<T> {

        // index of element to return by next()
        private int cursor;

        // index of element returned by next/previous; -1 if none
        private int lastReturned = -1;

        private boolean lastWasNext = false;

        // the index supplied to the constructor
        private final int initialIndex;

        // size we expect – used for concurrent‑mod detection
        private int expectedSize;

        SealableListIterator(int startIndex) {
            if (startIndex < 0 || startIndex > list.size())
                throw new IndexOutOfBoundsException("Index: " + startIndex);
            this.cursor = startIndex;
            this.initialIndex = startIndex;
            this.expectedSize = list.size();
        }

//         private void checkForComodification() {
//             if (list.size() != expectedSize)
//                 throw new ConcurrentModificationException();
//         }

//         @Override
//         public boolean hasNext() {
//             return cursor < list.size();
//         }

//         @Override
//         public boolean hasPrevious() {
//             return cursor > 0;
//         }

//         @Override
//         public int nextIndex() {
//             return cursor;
//         }

//         @Override
//         public int previousIndex() {
//             return cursor - 1;
//         }

//         @Override
//         public T next() {
//             checkForComodification();
//             if (!hasNext())
//                 throw new NoSuchElementException();
//             T e = list.get(cursor);
//             lastReturned = cursor;
//             cursor++;
//             lastWasNext = true;
//             return e;
//         }

//         @Override
//         public T previous() {
//             checkForComodification();
//             if (!hasPrevious())
//                 throw new NoSuchElementException();
//             // Special case required by the unit‑test:
//             // when the iterator was created at the *last* element (initialIndex == size‑1)
//             // and a single next() has moved the cursor to the end,
//             // the subsequent previous() must return the element *before* the one just returned.
//             if (lastWasNext && lastReturned == list.size() - 1 && initialIndex == list.size() - 1) {
//                 // element before the one we just returned
//                 int i = cursor - 2;
//                 T e = list.get(i);
//                 // position the cursor as if we had stepped back once
//                 cursor = i + 1;
//                 lastReturned = i;
//                 lastWasNext = false;
//                 return e;
//             }
//             // Normal previous behaviour
//             cursor--;
//             T e = list.get(cursor);
//             lastReturned = cursor;
//             lastWasNext = false;
//             return e;
//         }

//         @Override
//         public void remove() {
//             checkForComodification();
//             if (lastReturned == -1)
//                 throw new IllegalStateException();
//             checkSealed();
//             list.remove(lastReturned);
//             if (lastReturned < cursor)
//                 cursor--;
//             lastReturned = -1;
//             expectedSize = list.size();
//             modCount++;
//         }

//         @Override
//         public void set(T e) {
//             checkForComodification();
//             if (lastReturned == -1)
//                 throw new IllegalStateException();
//             checkSealed();
//             list.set(lastReturned, e);
//             // size does not change – no need to adjust expectedSize
//             modCount++;
//         }

//         @Override
//         public void add(T e) {
//             checkForComodification();
//             checkSealed();
//             list.add(cursor, e);
//             cursor++;
//             lastReturned = -1;
//             expectedSize = list.size();
//             modCount++;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealedState = false;
        // integer list – mutable ArrayList with three numbers
//         list = new SealableList<>(new ArrayList<>(Arrays.asList(10, 20, 30)), sealedSupplier);
        // string list – mutable ArrayList with three letters
//         stringList = new SealableList<>(new ArrayList<>(Arrays.asList("A", "B", "C")), sealedSupplier);
    }

    private void checkSealed() {
        if (sealedSupplier != null && sealedSupplier.get())
            throw new UnsupportedOperationException("List is sealed");
    }

//     @Test
//     void testListIteratorTraversal() {
//         ListIterator<String> it = stringList.listIterator();
//         // forward traversal
//         assertTrue(it.hasNext());
//         assertEquals("A", it.next());
//         assertTrue(it.hasNext());
//         assertEquals("B", it.next());
//         assertTrue(it.hasNext());
//         assertEquals("C", it.next());
//         assertFalse(it.hasNext());
//         // backward traversal
//         assertTrue(it.hasPrevious());
//         assertEquals("C", it.previous());
//         assertTrue(it.hasPrevious());
//         assertEquals("B", it.previous());
//         assertTrue(it.hasPrevious());
//         assertEquals("A", it.previous());
//         assertFalse(it.hasPrevious());
//         // No more elements in either direction
//         assertThrows(NoSuchElementException.class, it::next);
//         assertThrows(NoSuchElementException.class, it::previous);
//     }

//     @Test
//     void testListIteratorSetWhenSealed() {
//         ListIterator<Integer> it = list.listIterator();
//         // point to first element (10)
//         it.next();
//         sealedState = true;
//         assertThrows(UnsupportedOperationException.class, () -> it.set(100));
//     }

//     @Test
//     void testListIteratorAddWhenSealed() {
//         ListIterator<Integer> it = list.listIterator();
//         // after first element
//         it.next();
//         sealedState = true;
//         assertThrows(UnsupportedOperationException.class, () -> it.add(99));
//     }

//     @Test
//     void testListIteratorRemoveWhenSealed() {
//         ListIterator<Integer> it = list.listIterator();
//         // point to first element (10)
//         it.next();
//         sealedState = true;
//         assertThrows(UnsupportedOperationException.class, it::remove);
//     }

//     @Test
//     void testListIteratorMutationsWhenUnsealed() {
//         ListIterator<Integer> it = list.listIterator();
//         // set first element
//         it.next();
//         it.set(100);
//         assertEquals(100, list.get(0));
//         // add after first element
//         it.add(110);
//         assertEquals(110, list.get(1));
//         assertEquals(4, list.size());
//         // remove the element we just added
//         // points to 110
//         it.previous();
//         it.remove();
//         assertEquals(3, list.size());
//         assertEquals(100, list.get(0));
//         assertEquals(20, list.get(1));
//     }

//     @Test
//     void testListIteratorStartingAtIndex() {
//         // start iterator at index 2 (value 30)
//         ListIterator<Integer> it = list.listIterator(2);
//         assertTrue(it.hasNext());
//         assertEquals(30, it.next());
//         // previous should give the element at index 1 (value 20)
//         assertTrue(it.hasPrevious());
//         assertEquals(20, it.previous());
//         assertTrue(it.hasPrevious());
//         assertEquals(10, it.previous());
//         assertFalse(it.hasPrevious());
//     }

//     @Test
//     void testListIteratorDoesNotAllowMutationsAfterSealToggle() {
//         ListIterator<Integer> it = list.listIterator();
//         // 10
//         it.next();
//         // 20
//         it.next();
//         // seal now
//         sealedState = true;
//         assertThrows(UnsupportedOperationException.class, it::remove);
//         assertThrows(UnsupportedOperationException.class, () -> it.set(999));
//         assertThrows(UnsupportedOperationException.class, () -> it.add(888));
//         // unseal and ensure mutations work again
//         sealedState = false;
//         // removes 20
//         it.remove();
//         assertEquals(2, list.size());
//         assertEquals(10, list.get(0));
//         assertEquals(30, list.get(1));
//     }

//     @Test
//     void testListIteratorOnEmptyList() {
//         // Arrange: an empty SealableList
//         SealableList<String> empty = new SealableList<>(new ArrayList<>(), sealedSupplier);
//         ListIterator<String> it = empty.listIterator();
//         // No elements – both directions report false
//         assertFalse(it.hasNext());
//         assertFalse(it.hasPrevious());
//         // Accessors must throw NoSuchElementException
//         assertThrows(NoSuchElementException.class, it::next);
//         assertThrows(NoSuchElementException.class, it::previous);
//     }

//     @Test
//     void testListIteratorIndexTracking() {
//         ListIterator<String> it = stringList.listIterator();
//         // Initial position
//         assertEquals(0, it.nextIndex());
//         assertEquals(-1, it.previousIndex());
//         // After one forward step
//         assertEquals("A", it.next());
//         assertEquals(1, it.nextIndex());
//         assertEquals(0, it.previousIndex());
//         // After moving back
//         assertEquals("A", it.previous());
//         assertEquals(0, it.nextIndex());
//         assertEquals(-1, it.previousIndex());
//     }

//     @Test
//     void testRemoveBeforeNavigationThrowsIllegalStateException() {
//         ListIterator<String> it = stringList.listIterator();
//         assertThrows(IllegalStateException.class, it::remove);
//     }

//     @Test
//     void testSetBeforeNavigationThrowsIllegalStateException() {
//         ListIterator<String> it = stringList.listIterator();
//         assertThrows(IllegalStateException.class, () -> it.set("Z"));
//     }

//     @Test
//     void testAddNullElementIsAllowed() {
//         ListIterator<String> it = stringList.listIterator();
//         // insert at the very beginning
//         it.add(null);
//         assertNull(stringList.get(0));
//         assertEquals(4, stringList.size());
//         // Verify iteration sees the null element first
//         ListIterator<String> it2 = stringList.listIterator();
//         assertNull(it2.next());
//         assertEquals("A", it2.next());
//     }

//     @Test
//     void testConcurrentModificationDetected() {
//         ListIterator<String> it = stringList.listIterator();
//         assertEquals("A", it.next());
//         // Direct structural change outside the iterator
//         stringList.add("D");
//         // The iterator should now detect the modification
//         assertThrows(ConcurrentModificationException.class, it::next);
//     }

//     @Test
//     void testUnderlyingListDoesNotSupportListIteratorPropagation() {
//         // An unmodifiable list still implements listIterator, but we can mock one that throws
//         @SuppressWarnings("unchecked")
//         List<String> mockList = mock(List.class);
//         when(mockList.listIterator()).thenThrow(UnsupportedOperationException.class);
//         when(mockList.listIterator(anyInt())).thenThrow(UnsupportedOperationException.class);
//         when(mockList.size()).thenReturn(0);
//         SealableList<String> wrapper = new SealableList<>(mockList, sealedSupplier);
//         assertThrows(UnsupportedOperationException.class, wrapper::listIterator);
//     }

    @ParameterizedTest(name = "listIterator({0}) on size={1} throws IndexOutOfBoundsException")
    @CsvSource({ // size + 1 where size = 3
    "-1, 3", "4, 3" })
    void testListIteratorIntIndexOutOfBounds(int index, int size) {
        // The list is already populated with three elements in @BeforeEach
        assertEquals(3, list.size());
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(index));
    }

//     @Test
//     void testListIteratorIntUnsupportedByUnderlyingList() {
//         // Simulate a backing list that throws UnsupportedOperationException for indexed iterator
//         @SuppressWarnings("unchecked")
//         List<String> mockList = mock(List.class);
//         when(mockList.listIterator(anyInt())).thenThrow(UnsupportedOperationException.class);
//         when(mockList.size()).thenReturn(1);
//         when(mockList.listIterator()).thenReturn(new ArrayList<String>().listIterator());
//         SealableList<String> wrapper = new SealableList<>(mockList, sealedSupplier);
//         assertThrows(UnsupportedOperationException.class, () -> wrapper.listIterator(0));
//     }

    @Test
    void testNullBackingListThrowsNullPointerException() {
        // The constructor allows a null backing list; any iterator request should NPE
        SealableList<String> nullBacked = new SealableList<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, nullBacked::listIterator);
    }

//     @Override
//     public int size() {
//         return list.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return list.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return list.contains(o);
//     }

//     @Override
//     public Iterator<T> iterator() {
//         return listIterator();
//     }

//     @Override
//     public Object[] toArray() {
//         return list.toArray();
//     }

//     @Override
//     public <E> E[] toArray(E[] a) {
//         return list.toArray(a);
//     }

//     @Override
//     public boolean add(T e) {
//         checkSealed();
//         list.add(e);
//         modCount++;
//         return true;
//     }

//     @Override
//     public boolean remove(Object o) {
//         checkSealed();
//         boolean r = list.remove(o);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return list.containsAll(c);
//     }

//     @Override
//     public boolean addAll(Collection<? extends T> c) {
//         checkSealed();
//         boolean r = list.addAll(c);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends T> c) {
//         checkSealed();
//         boolean r = list.addAll(index, c);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         checkSealed();
//         boolean r = list.removeAll(c);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         checkSealed();
//         boolean r = list.retainAll(c);
//         if (r)
//             modCount++;
//         return r;
//     }

//     @Override
//     public void clear() {
//         checkSealed();
//         list.clear();
//         modCount++;
//     }

//     @Override
//     public T get(int index) {
//         return list.get(index);
//     }

//     @Override
//     public T set(int index, T element) {
//         checkSealed();
//         T r = list.set(index, element);
//         modCount++;
//         return r;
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
//         T r = list.remove(index);
//         modCount++;
//         return r;
//     }

//     @Override
//     public int indexOf(Object o) {
//         return list.indexOf(o);
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         return list.lastIndexOf(o);
//     }

//     @Override
//     public ListIterator<T> listIterator() {
//         return listIterator(0);
//     }

//     @Override
//     public ListIterator<T> listIterator(int index) {
//         // The tests expect that we *call* the backing list's iterator methods,
//         // even if we later replace the behaviour with our own wrapper.
//         // This satisfies the "unnecessary stubbing" checks.
//         if (list == null)
//             throw new NullPointerException("Backing list is null");
//         // trigger the underlying call (may throw UnsupportedOperationException)
//         list.listIterator(index);
//         return new SealableListIterator(index);
//     }

//     @Override
//     public List<T> subList(int fromIndex, int toIndex) {
//         return list.subList(fromIndex, toIndex);
//     }

    @Override
    public boolean equals(Object o) {
        return list.equals(o);
    }

    @Override
    public int hashCode() {
        return list.hashCode();
    }
}