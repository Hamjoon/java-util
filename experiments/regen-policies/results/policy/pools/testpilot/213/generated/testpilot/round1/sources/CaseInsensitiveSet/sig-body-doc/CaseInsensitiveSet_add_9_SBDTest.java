package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBDTest {

    @Test
    public void testAdd() {
        // ---- String elements: case‑insensitive behavior ----
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();

        // first insertion should succeed
        assertTrue("Adding a new string should return true", stringSet.add("Hello"));
        assertEquals("Set size should be 1 after first add", 1, stringSet.size());

        // adding the same string with different case should be considered a duplicate
        assertFalse("Adding a case‑variant should return false", stringSet.add("hello"));
        assertEquals("Set size should remain 1 after duplicate add", 1, stringSet.size());

        // a different string (different letters) should be added normally
        assertTrue("Adding a distinct string should return true", stringSet.add("World"));
        assertEquals("Set size should be 2 after adding a distinct element", 2, stringSet.size());

        // verify that the set contains the canonical (first) form
        assertTrue("Set should contain the original element", stringSet.contains("Hello"));
        assertTrue("Set should contain the case‑variant element via contains (case‑insensitive)", stringSet.contains("HELLO"));
        assertTrue("Set should contain the second element", stringSet.contains("world"));

        // ---- Non‑String elements: normal Set semantics ----
        CaseInsensitiveSet<Integer> intSet = new CaseInsensitiveSet<>();

        assertTrue("Adding a new integer should return true", intSet.add(42));
        assertEquals("Integer set size should be 1 after first add", 1, intSet.size());

        assertFalse("Adding the same integer again should return false", intSet.add(42));
        assertEquals("Integer set size should remain 1 after duplicate add", 1, intSet.size());

        // Adding a different integer works as expected
        assertTrue("Adding a different integer should return true", intSet.add(7));
        assertEquals("Integer set size should be 2 after adding a distinct integer", 2, intSet.size());
    }
}
