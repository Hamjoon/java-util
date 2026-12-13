package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import java.util.ListIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_listIterator_25_STest {

    @Test
    public void testListIterator() {
        // create and populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 5; i++) {
            list.add(i);               // list = [0,1,2,3,4]
        }

        // obtain a list iterator starting at index 2
        // ConcurrentList does not implement listIterator(int), so we start at 0 and advance manually
        ListIterator<Integer> it = list.listIterator();
        // move cursor to index 2 (i.e., before element 2)
        it.next(); // returns 0, cursor now at index 1
        it.next(); // returns 1, cursor now at index 2

        // now the iterator is positioned exactly as listIterator(2) would be
        assertTrue(it.hasNext());
        assertTrue(it.hasPrevious());

        // forward iteration
        assertEquals(Integer.valueOf(2), it.next()); // cursor after 2
        assertEquals(Integer.valueOf(3), it.next()); // cursor after 3

        // backward iteration
        assertEquals(Integer.valueOf(3), it.previous()); // back to 3
        assertEquals(Integer.valueOf(2), it.previous()); // back to 2

        // add a new element at the current cursor position (between 2 and 3)
        it.add(99);                                   // list = [0,1,2,99,3,4]

        // after add, next() should return the element that was originally at index 2 (value 2)
        assertEquals(Integer.valueOf(2), it.next());

        // replace the element just returned
        it.set(22);
        assertEquals(Integer.valueOf(22), list.get(2));

        // remove the element we just set (22)
        it.remove();
        // after removal, the element that was at index 3 shifts left to index 2
        assertEquals(Integer.valueOf(3), list.get(2));

        // verify that an unsupported operation is thrown for listIterator(index)
        try {
            list.listIterator(6); // ConcurrentList does not support this overload
            fail("Expected UnsupportedOperationException for listIterator(index)");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
