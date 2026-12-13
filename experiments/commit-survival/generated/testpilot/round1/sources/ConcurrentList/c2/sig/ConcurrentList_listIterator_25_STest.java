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
        ListIterator<Integer> it = list.listIterator(2);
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

        // verify that an illegal index throws the correct exception
        try {
            list.listIterator(6); // list size is 5, valid indices are 0‑5
            fail("Expected IndexOutOfBoundsException for index 6");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
