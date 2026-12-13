package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Scenario 1: collection contains both present and absent elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        List<String> toRemove = Arrays.asList("b", "x"); // "b" is present, "x" is not
        boolean changed = set.removeAll(toRemove);

        assertTrue("removeAll should report modification when at least one element is removed", changed);
        assertFalse("Element 'b' should have been removed", set.contains("b"));
        assertTrue("Element 'a' should remain", set.contains("a"));
        assertTrue("Element 'c' should remain", set.contains("c"));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // Scenario 2: collection contains no elements that are present in the set
        ConcurrentSet<String> set2 = new ConcurrentSet<>();
        set2.add("d");
        set2.add("e");

        List<String> nonePresent = Arrays.asList("x", "y");
        boolean changed2 = set2.removeAll(nonePresent);

        assertFalse("removeAll should report no modification when nothing is removed", changed2);
        assertTrue("Set should still contain 'd'", set2.contains("d"));
        assertTrue("Set should still contain 'e'", set2.contains("e"));
        assertEquals("Set size should remain 2", 2, set2.size());

        // Scenario 3: null collection should throw NullPointerException
        try {
            set.removeAll(null);
            fail("Calling removeAll with null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
