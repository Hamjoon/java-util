package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class CompactSet_retainAll_9_SBTest {

    @Test
    public void testRetainAll() {
        // Create a CompactSet with three distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // Retain a subset of the original elements
        boolean changed = set.retainAll(Arrays.asList("a", "c"));
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'a'", set.contains("a"));
        assertTrue("Set should still contain 'c'", set.contains("c"));
        assertFalse("Set should no longer contain 'b'", set.contains("b"));

        // Retain the same collection again – no change expected
        changed = set.retainAll(Arrays.asList("a", "c"));
        assertFalse("retainAll should report no change when the set already matches the collection", changed);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Retain an empty collection – the set should become empty
        changed = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when all elements are removed", changed);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());
    }
}
