package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_add_9_SBUTest {

    @Test
    public void testAdd() {
        // 1. Basic case‑insensitive behavior with Strings
        CaseInsensitiveSet<String> stringSet = new CaseInsensitiveSet<>();
        assertTrue("First insertion should return true", stringSet.add("Hello"));
        assertFalse("Duplicate (different case) insertion should return false", stringSet.add("HELLO"));
        assertEquals("Set should contain only one element", 1, stringSet.size());
        assertTrue("Contains should be case‑insensitive (lower case)", stringSet.contains("hello"));
        assertTrue("Contains should be case‑insensitive (upper case)", stringSet.contains("HELLO"));
        assertEquals("Original case should be preserved in toString()", "[Hello]", stringSet.toString());

        // 2. Mixed‑type usage – non‑String elements are stored as‑is,
        //    while String elements remain case‑insensitive.
        CaseInsensitiveSet<Object> mixedSet = new CaseInsensitiveSet<>();
        assertTrue(mixedSet.add("Apple"));
        assertTrue(mixedSet.add(123));
        assertFalse("Adding duplicate string with different case should be ignored", mixedSet.add("apple"));
        assertEquals("Mixed set should have two distinct elements", 2, mixedSet.size());
        assertTrue("Mixed set should contain the integer", mixedSet.contains(123));
        assertTrue("Mixed set should contain the original string (any case)", mixedSet.contains("APPLE"));
        assertEquals("Original case of the string should be preserved", "[Apple, 123]", mixedSet.toString());

        // 3. Null handling – the underlying map does not accept null keys,
        //    so add(null) should throw a NullPointerException.
        CaseInsensitiveSet<String> nullSet = new CaseInsensitiveSet<>();
        try {
            nullSet.add(null);
            fail("Adding null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
