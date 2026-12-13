package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_addAll_16_SBUTest {

    @Test
    public void testAddAll() {
        // Prepare a list with initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 5)); // [1, 2, 5]

        // Add a collection in the middle of the list
        Collection<Integer> toAdd = Arrays.asList(3, 4);
        boolean changed = list.addAll(2, toAdd); // insert at index 2

        // Verify the operation reported a change
        assertTrue("addAll should return true when collection is non‑empty", changed);
        // Verify the new size and order
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals("List size after addAll", expected.size(), list.size());
        assertEquals("List contents after addAll", expected, list);

        // Adding an empty collection should return false and not modify the list
        boolean unchanged = list.addAll(0, Collections.emptyList());
        assertFalse("addAll should return false when collection is empty", unchanged);
        assertEquals("List should remain unchanged after adding empty collection", expected, list);

        // Adding at the end (index == size) should behave like append
        Collection<Integer> tailAdd = Arrays.asList(6, 7);
        boolean tailChanged = list.addAll(list.size(), tailAdd);
        assertTrue(tailChanged);
        List<Integer> expectedWithTail = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
        assertEquals("List after appending collection", expectedWithTail, list);

        // Adding at index 0 (prepend) should work as well
        Collection<Integer> headAdd = Arrays.asList(-2, -1, 0);
        boolean headChanged = list.addAll(0, headAdd);
        assertTrue(headChanged);
        List<Integer> expectedFull = Arrays.asList(-2, -1, 0, 1, 2, 3, 4, 5, 6, 7);
        assertEquals("List after prepending collection", expectedFull, list);

        // Verify that an illegal index throws IndexOutOfBoundsException
        try {
            list.addAll(-1, Arrays.asList(99));
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.addAll(list.size() + 1, Arrays.asList(99));
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
