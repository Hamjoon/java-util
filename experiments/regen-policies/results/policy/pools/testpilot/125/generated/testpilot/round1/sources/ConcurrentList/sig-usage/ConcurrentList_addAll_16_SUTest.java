package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_16_SUTest {

    @Test
    public void testAddAll() {
        // Create a list with initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Insert a collection at index 1
        List<String> toAdd = Arrays.asList("x", "y");
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should report a change when elements are inserted", changed);
        assertEquals("List size should reflect added elements", 5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));

        // Adding an empty collection should return false and leave the list unchanged
        boolean unchanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("List size should remain unchanged after adding empty collection", 5, list.size());

        // Adding at an out‑of‑range index must throw IndexOutOfBoundsException
        try {
            list.addAll(10, Arrays.asList("z"));
            fail("Expected IndexOutOfBoundsException for index beyond list size");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
