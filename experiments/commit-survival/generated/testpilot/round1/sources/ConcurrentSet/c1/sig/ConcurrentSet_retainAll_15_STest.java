package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Create a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // 1. Retain a subset (including an element not present in the set)
        List<String> subset = Arrays.asList("b", "c", "d");
        boolean changed = set.retainAll(subset);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the retained elements", 2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
        assertFalse(set.contains("a"));

        // 2. Retain the same collection again – no change expected
        boolean changedAgain = set.retainAll(subset);
        assertFalse("retainAll should report no change when the set already matches the collection", changedAgain);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // 3. Retain an empty collection – set becomes empty
        boolean changedToEmpty = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when the set is cleared", changedToEmpty);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());

        // 4. Passing null should throw NullPointerException (as per Collection contract)
        try {
            set.retainAll(null);
            fail("Expected NullPointerException when retainAll is called with null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
