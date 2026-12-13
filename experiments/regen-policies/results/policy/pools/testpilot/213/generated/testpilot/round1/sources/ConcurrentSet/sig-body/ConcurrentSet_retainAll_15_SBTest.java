package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_SBTest {

    @Test
    public void testRetainAll() {
        // Create a ConcurrentSet with a mix of values, including null
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add(null);
        set.add("b");

        // First retainAll: keep "a", null and a non‑present element "c"
        List<String> retainCollection = Arrays.asList("a", null, "c");
        boolean changed = set.retainAll(retainCollection);

        // The set should have changed, contain only "a" and null, and not contain "b"
        assertTrue("retainAll should report a change", changed);
        assertEquals("Set should contain exactly 2 elements after retainAll", 2, set.size());
        assertTrue("Set should still contain \"a\"", set.contains("a"));
        assertTrue("Set should still contain null", set.contains(null));
        assertFalse("Set should no longer contain \"b\"", set.contains("b"));

        // Second retainAll with the same collection: no further change expected
        boolean changedAgain = set.retainAll(retainCollection);
        assertFalse("retainAll should report no change when the set is already reduced", changedAgain);
        assertEquals("Set size should remain unchanged", 2, set.size());

        // Third retainAll with an empty collection: the set should become empty
        boolean changedToEmpty = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should report a change when clearing the set", changedToEmpty);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());
    }
}
