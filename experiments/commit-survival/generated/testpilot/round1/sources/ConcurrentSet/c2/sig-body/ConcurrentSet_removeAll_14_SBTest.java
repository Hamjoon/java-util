package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Create a set with three elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // Remove a mix of present and absent elements
        List<String> toRemove = Arrays.asList("b", "x");
        boolean modified = set.removeAll(toRemove);
        assertTrue("removeAll should report modification when at least one element is removed", modified);
        assertFalse("Element 'b' should have been removed", set.contains("b"));
        assertTrue("Element 'a' should still be present", set.contains("a"));
        assertTrue("Element 'c' should still be present", set.contains("c"));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // Attempt to remove elements that are not present
        List<String> none = Collections.singletonList("y");
        boolean modified2 = set.removeAll(none);
        assertFalse("removeAll should report no modification when nothing is removed", modified2);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Verify that passing a null collection throws NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when passing null to removeAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
