package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_SBUTest {

    @Test
    public void testRetainAll() {
        // Arrange: create a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        assertEquals("Pre‑condition: set should contain three elements", 3, set.size());

        // Act 1: retain only "two"
        boolean changed = set.retainAll(Collections.singleton("two"));

        // Assert 1: retainAll reports a change and the set now contains only "two"
        assertTrue("retainAll should return true when the set is modified", changed);
        assertEquals("Set should contain exactly one element after retainAll", 1, set.size());
        assertTrue("Set should still contain the retained element", set.contains("two"));
        assertFalse("Set should no longer contain 'one'", set.contains("one"));
        assertFalse("Set should no longer contain 'three'", set.contains("three"));

        // Act 2: call retainAll again with a collection that matches the current contents
        boolean unchanged = set.retainAll(Collections.singleton("two"));

        // Assert 2: retainAll reports no change and the set remains unchanged
        assertFalse("retainAll should return false when the set is not modified", unchanged);
        assertEquals("Set size should remain unchanged", 1, set.size());
        assertTrue("Set should still contain the retained element", set.contains("two"));
    }
}
