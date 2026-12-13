package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_clear_23_SBUTest {

    @Test
    public void testClear() {
        // Create a new ConcurrentList and verify it starts empty
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Populate the list with several elements
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("Size after adds should be 3", 3, list.size());
        assertFalse("List should not be empty after adds", list.isEmpty());
        assertTrue("List should contain 20", list.contains(20));

        // Invoke clear and verify the list is empty
        list.clear();
        assertTrue("List should be empty after clear", list.isEmpty());
        assertEquals("Size after clear should be 0", 0, list.size());
        assertFalse("List should not contain 10 after clear", list.contains(10));

        // Call clear again on an already empty list (should be a no‑op and not throw)
        list.clear();
        assertTrue("List should remain empty after second clear", list.isEmpty());
        assertEquals("Size should still be 0 after second clear", 0, list.size());

        // Verify the list can be reused after being cleared
        list.add(40);
        assertEquals("Size after re‑adding should be 1", 1, list.size());
        assertEquals("Element at index 0 should be 40", Integer.valueOf(40), list.get(0));
    }
}
