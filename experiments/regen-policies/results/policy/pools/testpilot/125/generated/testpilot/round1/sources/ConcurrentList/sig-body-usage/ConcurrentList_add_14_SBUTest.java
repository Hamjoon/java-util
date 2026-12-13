package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code add(E)} method of {@link ConcurrentList}.
 */
public class ConcurrentList_add_14_SBUTest {

    @Test
    public void testAdd() throws Exception {
        // Basic sequential adds
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue("List should start empty", list.isEmpty());

        // add a non‑null element
        boolean added = list.add("first");
        assertTrue("add should return true for a new element", added);
        assertEquals("Size should be 1 after first add", 1, list.size());
        assertEquals("Element at index 0 should be 'first'", "first", list.get(0));

        // add a null element
        added = list.add(null);
        assertTrue("add should return true for null element", added);
        assertEquals("Size should be 2 after adding null", 2, list.size());
        assertNull("Element at index 1 should be null", list.get(1));

        // add a duplicate (list permits duplicates)
        added = list.add("first");
        assertTrue("add should return true for duplicate element", added);
        assertEquals("Size should be 3 after adding duplicate", 3, list.size());
        assertEquals("Duplicate should be appended at the end", "first", list.get(2));

        // Concurrent adds – verify thread‑safety of add()
        Thread t1 = new Thread(() -> list.add("t1"));
        Thread t2 = new Thread(() -> list.add("t2"));
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // After both threads complete, both elements must be present
        assertThat("List should contain both concurrent elements",
                list, Matchers.hasItems("t1", "t2"));
        assertEquals("Size should reflect all adds (5 total)", 5, list.size());
    }
}
