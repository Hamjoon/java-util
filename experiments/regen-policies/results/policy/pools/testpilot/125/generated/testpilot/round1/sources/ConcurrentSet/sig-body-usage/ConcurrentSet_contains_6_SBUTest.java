package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentSet_contains_6_SBUTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet and populate it with a mix of values, including null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("first");
        set.add(null);
        set.add("second");

        // Positive checks – the set should report true for elements that were added.
        assertTrue("Set should contain the string \"first\"", set.contains("first"));
        assertTrue("Set should contain the string \"second\"", set.contains("second"));
        assertTrue("Set should contain null", set.contains(null));

        // Negative checks – the set should report false for elements that were never added.
        assertFalse("Set should not contain the string \"third\"", set.contains("third"));
        assertFalse("Set should not contain an unrelated object", set.contains(new Object()));

        // Verify that removal updates the containment correctly.
        set.remove("first");
        assertFalse("After removal, set should no longer contain \"first\"", set.contains("first"));
        // Null should still be present.
        assertTrue("Null should still be present after other removals", set.contains(null));

        // Edge case: calling contains on an empty set after clearing.
        set.clear();
        assertFalse("Empty set should not contain any element, including null", set.contains(null));
        assertFalse("Empty set should not contain any non‑null element", set.contains("second"));
    }
}
