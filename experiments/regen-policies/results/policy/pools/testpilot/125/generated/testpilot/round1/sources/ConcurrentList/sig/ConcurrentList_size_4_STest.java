package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentList and verify its initial size
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Initial size should be 0", 0, list.size());

        // Add elements and verify size increments correctly
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("Size after adding three elements", 3, list.size());

        // Remove an element and verify size decrements
        list.remove(Integer.valueOf(20));
        assertEquals("Size after removing one element", 2, list.size());

        // Clear the list and verify size returns to zero
        list.clear();
        assertEquals("Size after clear()", 0, list.size());

        // Verify that size reflects concurrent modifications (simulated)
        // Simulate a concurrent add by directly invoking add (ConcurrentList is thread‑safe)
        list.add(99);
        assertEquals("Size after concurrent‑like add", 1, list.size());

        // Use Hamcrest matcher as an additional style check
        assertThat("Hamcrest matcher for size", list.size(), Matchers.is(1));
    }
}
