package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SUTest {

    @Test
    public void testAdd() {
        // 1. Basic case‑insensitive behavior for strings
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        assertTrue("First insertion should return true", stringSet.add("Hello"));
        assertFalse("Duplicate (different case) should return false", stringSet.add("HELLO"));
        assertEquals("Set should contain only one element", 1, stringSet.size());
        assertTrue("Set should still contain the original element", stringSet.contains("Hello"));
        // The stored element keeps the original case
        assertEquals("Original case should be preserved", "Hello", stringSet.iterator().next());

        // 2. Null handling – null is a legitimate element
        CaseInsensitiveSet<Object> nullSet = new CaseInsensitiveSet<>();
        assertTrue("First null insertion should return true", nullSet.add(null));
        assertFalse("Duplicate null insertion should return false", nullSet.add(null));
        assertEquals("Set should contain only one null", 1, nullSet.size());
        assertTrue("Set should report containing null", nullSet.contains(null));

        // 3. Mixed‑type usage and case‑insensitivity across strings only
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        assertTrue("Adding a string should succeed", mixedSet.add("Apple"));
        assertTrue("Adding a non‑string (Integer) should succeed", mixedSet.add(123));
        assertFalse("Adding a duplicate string with different case should fail", mixedSet.add("apple"));
        assertEquals("Set should contain exactly two distinct elements", 2, mixedSet.size());
        assertTrue("Set should contain the original string", mixedSet.contains("Apple"));
        assertTrue("Set should contain the integer", mixedSet.contains(123));
    }
}
