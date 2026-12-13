package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubList() {
        // Create and populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Obtain a sub‑list view
        List<Integer> sub = list.subList(3, 7); // expected: [3,4,5,6]

        // Verify the sub‑list contents and size
        assertEquals("Sub‑list size should be 4", 4, sub.size());
        assertEquals(Integer.valueOf(3), sub.get(0));
        assertEquals(Integer.valueOf(4), sub.get(1));
        assertEquals(Integer.valueOf(5), sub.get(2));
        assertEquals(Integer.valueOf(6), sub.get(3));

        // Mutate the sub‑list and ensure the original list reflects the change
        sub.set(0, 30); // replace 3 with 30
        assertEquals(Integer.valueOf(30), sub.get(0));
        assertEquals(Integer.valueOf(30), list.get(3));

        // Remove an element via the sub‑list and verify both lists shrink accordingly
        sub.remove(1); // removes the element that was 4
        assertEquals(3, sub.size());
        assertEquals(9, list.size()); // original list lost one element
        assertEquals(Integer.valueOf(5), sub.get(1)); // now at index 1
        assertEquals(Integer.valueOf(5), list.get(4)); // original list shifted

        // Verify that illegal indices throw IndexOutOfBoundsException
        try {
            list.subList(-1, 5);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            list.subList(2, 11);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            list.subList(5, 3);
            fail("Expected IndexOutOfBoundsException for fromIndex > toIndex");
        } catch (IndexOutOfBoundsException ignored) { }
    }
}
