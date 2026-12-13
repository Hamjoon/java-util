package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests for {@link ConcurrentList#subList(int, int)}.
 */
public class ConcurrentList_subList_26_STest {

    @Test
    public void testSubList() {
        // Build a list with known contents.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // -----------------------------------------------------------------
        // Normal sub‑list extraction.
        // -----------------------------------------------------------------
        List<Integer> sub = list.subList(3, 7); // expected: [3,4,5,6]
        assertEquals("Sub‑list size should be 4", 4, sub.size());
        assertThat("Sub‑list contents", sub, Matchers.contains(3, 4, 5, 6));

        // -----------------------------------------------------------------
        // Mutating the sub‑list must affect the backing list.
        // -----------------------------------------------------------------
        sub.remove(Integer.valueOf(4)); // remove element '4' from the sub‑list
        assertEquals("Sub‑list size after removal", 3, sub.size());
        assertThat("Sub‑list contents after removal", sub, Matchers.contains(3, 5, 6));

        // The original list should now be missing the element '4'.
        assertEquals("Original list size after sub‑list removal", 9, list.size());
        // Expected original list: [0,1,2,3,5,6,7,8,9]
        assertEquals("Element at index 4 should now be 5", Integer.valueOf(5), list.get(4));

        // -----------------------------------------------------------------
        // Empty sub‑list (fromIndex == toIndex).
        // -----------------------------------------------------------------
        List<Integer> empty = list.subList(2, 2);
        assertTrue("Empty sub‑list should be empty", empty.isEmpty());

        // -----------------------------------------------------------------
        // Out‑of‑bounds arguments must throw IndexOutOfBoundsException.
        // -----------------------------------------------------------------
        try {
            list.subList(-1, 5);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.subList(0, 20);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
