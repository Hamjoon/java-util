// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

// com.cedarsoftware.util.ConcurrentList
// public List<E> subList(int fromIndex, int toIndex)
public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubList() {
        // Populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Normal sub‑list
        List<Integer> sub = list.subList(3, 7);
        assertEquals(4, sub.size());
        assertEquals(Integer.valueOf(3), sub.get(0));
        assertEquals(Integer.valueOf(4), sub.get(1));
        assertEquals(Integer.valueOf(5), sub.get(2));
        assertEquals(Integer.valueOf(6), sub.get(3));

        // Modify through the sub‑list and verify the change is reflected in the original list
        sub.set(0, 30);
        assertEquals(Integer.valueOf(30), list.get(3));

        // Remove an element through the sub‑list and verify both lists are updated
        sub.remove(1); // removes the element that was 4
        assertEquals(3, sub.size());
        assertEquals(Integer.valueOf(30), sub.get(0));
        assertEquals(Integer.valueOf(5), sub.get(1));
        assertEquals(Integer.valueOf(6), sub.get(2));

        assertEquals(9, list.size());               // original list size decreased
        assertEquals(Integer.valueOf(5), list.get(4)); // element after removal shifted left

        // Empty sub‑list
        List<Integer> empty = list.subList(5, 5);
        assertTrue(empty.isEmpty());

        // Out‑of‑bounds checks
        try {
            list.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException expected) {
        }

        try {
            list.subList(2, 20);
            fail("Expected IndexOutOfBoundsException for toIndex > size");
        } catch (IndexOutOfBoundsException expected) {
        }

        try {
            list.subList(8, 5);
            fail("Expected IllegalArgumentException or IndexOutOfBoundsException for fromIndex > toIndex");
        } catch (IllegalArgumentException | IndexOutOfBoundsException expected) {
        }
    }
}
