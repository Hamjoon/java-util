package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class ConcurrentList_subList_26_SBTest {

    @Test
    public void testSubList() {
        // Create and populate the list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Obtain a sub‑list view
        List<Integer> sub = list.subList(3, 7); // expected: [3,4,5,6]

        // Verify basic properties
        assertEquals("Sub‑list size should be 4", 4, sub.size());
        assertThat(sub, Matchers.contains(3, 4, 5, 6));

        // Mutate the sub‑list and ensure the original list reflects the change
        sub.set(0, 30);               // replace 3 with 30
        assertEquals("Original list should reflect sub‑list set", Integer.valueOf(30), list.get(3));
        assertEquals(Integer.valueOf(30), sub.get(0));

        // Remove an element via the sub‑list
        Integer removed = sub.remove(1); // removes the element that was 4
        assertEquals(Integer.valueOf(4), removed);
        assertEquals("Sub‑list size after removal", 3, sub.size());
        assertEquals("Original list size after removal", 9, list.size());
        assertThat(sub, Matchers.contains(30, 5, 6));
        assertThat(list, Matchers.contains(0, 1, 2, 30, 5, 6, 7, 8, 9));

        // Add an element via the sub‑list
        sub.add(99);
        assertEquals("Sub‑list size after addition", 4, sub.size());
        assertEquals("Original list size after addition", 10, list.size());
        // The new element should appear just after the previous last element of the sub‑list
        assertThat(sub, Matchers.contains(30, 5, 6, 99));
        assertThat(list, Matchers.contains(0, 1, 2, 30, 5, 6, 99, 7, 8, 9));

        // Verify that out‑of‑range indices throw the correct exception
        try {
            list.subList(-1, 5);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.subList(2, 11);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.subList(5, 3);
            fail("Expected IllegalArgumentException for fromIndex > toIndex");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
