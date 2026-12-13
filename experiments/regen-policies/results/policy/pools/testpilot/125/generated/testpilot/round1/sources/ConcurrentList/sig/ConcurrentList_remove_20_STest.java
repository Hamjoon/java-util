package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentList_remove_20_STest {

    @Test
    public void testRemove() {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Removing an existing element should return true and actually remove it
        assertTrue("Existing element should be removed", list.remove("b"));
        assertFalse("Removed element should no longer be present", list.contains("b"));
        assertEquals("Size should decrease after removal", 2, list.size());

        // Removing a non‑existent element should return false and leave the list unchanged
        assertFalse("Non‑existent element removal should return false", list.remove("x"));
        assertEquals("Size should stay the same after failed removal", 2, list.size());

        // Removing null when it is not present should return false
        assertFalse("Removing null when not present should return false", list.remove(null));
        assertEquals("Size should stay the same after failed null removal", 2, list.size());

        // Add a null element and then remove it
        list.add(null);
        assertEquals("Size should increase after adding null", 3, list.size());
        assertTrue("Removing existing null should return true", list.remove(null));
        assertEquals("Size should decrease after removing null", 2, list.size());

        // Verify the remaining elements are exactly "a" and "c"
        assertThat("List should contain only the remaining elements", list,
                Matchers.containsInAnyOrder("a", "c"));
    }
}
