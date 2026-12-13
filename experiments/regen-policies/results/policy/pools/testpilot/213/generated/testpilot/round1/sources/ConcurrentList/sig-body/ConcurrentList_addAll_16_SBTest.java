package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class ConcurrentList_addAll_16_SBTest {

    @Test
    public void testAddAll() {
        // Prepare a ConcurrentList with some initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Collection to be added
        List<String> toAdd = Arrays.asList("x", "y");

        // 1. Normal insertion at a middle index
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should return true when the collection is non‑empty", changed);
        List<String> expectedAfterInsert = Arrays.asList("a", "x", "y", "b", "c");
        assertEquals("List content after insertion is incorrect", expectedAfterInsert, list);

        // 2. Adding an empty collection should return false and leave the list unchanged
        List<String> empty = Collections.emptyList();
        boolean unchanged = list.addAll(list.size(), empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List should remain unchanged after adding an empty collection",
                     expectedAfterInsert, list);

        // 3. Negative index should throw IndexOutOfBoundsException
        try {
            list.addAll(-1, toAdd);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // 4. Index greater than size should throw IndexOutOfBoundsException
        try {
            list.addAll(list.size() + 1, toAdd);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
