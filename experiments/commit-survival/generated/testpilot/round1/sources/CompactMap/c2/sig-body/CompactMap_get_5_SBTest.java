package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompactMap_get_5_SBTest {

    @Test
    public void testGet() {
        // 1. Empty map – should return null for any key
        CompactMap<String, String> empty = new CompactMap<>();
        assertNull("Empty map should return null for any key", empty.get("noKey"));

        // 2. Single‑entry map – the fast‑path for size == 1
        CompactMap<String, String> single = new CompactMap<>();
        single.put("one", "first");
        assertEquals("first", single.get("one"));
        assertNull("Missing key should return null", single.get("two"));

        // 3. Small map that uses the internal Object[] representation
        // (size <= CompactMap's compactSize, which is 8 in the current implementation)
        CompactMap<String, String> small = new CompactMap<>();
        small.put("a", "alpha");
        small.put("b", "bravo");
        small.put("c", "charlie");
        assertEquals("alpha", small.get("a"));
        assertEquals("bravo", small.get("b"));
        assertEquals("charlie", small.get("c"));
        assertNull("Missing key should return null", small.get("delta"));

        // 4. Large map that switches to a regular java.util.Map internally
        CompactMap<String, Integer> large = new CompactMap<>();
        int entries = 20; // well above the compactSize threshold
        for (int i = 0; i < entries; i++) {
            large.put("key" + i, i);
        }
        // Verify a few random entries
        assertEquals(Integer.valueOf(0), large.get("key0"));
        assertEquals(Integer.valueOf(10), large.get("key10"));
        assertEquals(Integer.valueOf(19), large.get("key19"));
        // Verify a missing key still returns null
        assertNull("Missing key should return null even in large map", large.get("nonexistent"));
    }
}
