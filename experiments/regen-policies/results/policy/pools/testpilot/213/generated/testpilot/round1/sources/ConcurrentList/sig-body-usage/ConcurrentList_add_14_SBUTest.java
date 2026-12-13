package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_14_SBUTest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Verify the list starts empty
        assertEquals("List should be empty initially", 0, list.size());

        // Add a non‑null element and verify the operation
        boolean addedFirst = list.add("alpha");
        assertTrue("add should return true for a new element", addedFirst);
        assertEquals("Size should be 1 after first add", 1, list.size());
        assertEquals("First element should be 'alpha'", "alpha", list.get(0));

        // Add a null element (ConcurrentList permits nulls)
        boolean addedNull = list.add(null);
        assertTrue("add should return true for null element", addedNull);
        assertEquals("Size should be 2 after adding null", 2, list.size());
        assertNull("Second element should be null", list.get(1));

        // Add a duplicate element and verify that it is stored (list allows duplicates)
        boolean addedDuplicate = list.add("alpha");
        assertTrue("add should return true for duplicate element", addedDuplicate);
        assertEquals("Size should be 3 after adding duplicate", 3, list.size());
        assertEquals("First element should still be 'alpha'", "alpha", list.get(0));
        assertEquals("Third element should be the duplicate 'alpha'", "alpha", list.get(2));
    }
}
