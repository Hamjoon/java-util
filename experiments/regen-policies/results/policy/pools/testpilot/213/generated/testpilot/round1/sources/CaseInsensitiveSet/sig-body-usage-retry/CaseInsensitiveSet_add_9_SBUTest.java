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
        // Order of elements in toString() is not guaranteed for a Set, so we check both possible orders.
        String mixedString = mixedSet.toString();
        assertTrue("Original case of the string should be preserved",
                mixedString.equals("[Apple, 123]") || mixedString.equals("[123, Apple]"));

        // 3. Null handling – null is a valid element; the set should store it once.
        CaseInsensitiveSet<String> nullSet = new CaseInsensitiveSet<>();
        assertTrue("First insertion of null should return true", nullSet.add(null));
        assertFalse("Second insertion of null should return false", nullSet.add(null));
        assertEquals("Set should contain exactly one element (null)", 1, nullSet.size());
        assertTrue("Set should report containing null", nullSet.contains(null));
        assertEquals("toString() should represent the null element", "[null]", nullSet.toString());
    }
}
