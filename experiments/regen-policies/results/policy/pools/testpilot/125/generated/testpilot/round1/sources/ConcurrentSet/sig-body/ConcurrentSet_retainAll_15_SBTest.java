package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // Create a ConcurrentSet and populate it with three elements, including a null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add(null);

        // Collection that contains one element that should stay, one new element, and a null.
        List<String> toRetain = Arrays.asList("b", "c", null);

        // First retainAll – the set should be reduced and the method must report a change.
        boolean changed = set.retainAll(toRetain);
        assertTrue("retainAll should report that the set changed", changed);
        assertEquals("Set should contain exactly two elements after retainAll", 2, set.size());
        assertTrue("Set should still contain 'b'", set.contains("b"));
        assertTrue("Set should still contain null", set.contains(null));
        assertFalse("Set should no longer contain 'a'", set.contains("a"));
        assertFalse("Set should not contain the element 'c' that was never added", set.contains("c"));

        // Second retainAll with the same collection – no further changes, so it must return false.
        boolean changedAgain = set.retainAll(toRetain);
        assertFalse("retainAll should report no change when called with an identical collection", changedAgain);
        // Verify the set is still unchanged.
        assertEquals("Set size must remain the same after a no‑op retainAll", 2, set.size());
        assertTrue(set.contains("b"));
        assertTrue(set.contains(null));
    }
}
