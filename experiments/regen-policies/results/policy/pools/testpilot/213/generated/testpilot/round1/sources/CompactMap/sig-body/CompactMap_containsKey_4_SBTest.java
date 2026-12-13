package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CompactMap#containsKey(Object)} covering the different internal
 * storage strategies (empty, single entry, compact array, and delegated Map).
 */
public class CompactMap_containsKey_4_SBTest {

    @Test
    public void testContainsKey() {
        // 1. Empty CompactMap – should always return false
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any key", empty.containsKey("any"));
        assertFalse("Empty map should not contain null key", empty.containsKey(null));

        // 2. Single entry – internal representation is a single key/value pair
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertTrue("Map should contain its sole key", single.containsKey("one"));
        assertFalse("Map should not contain a different key", single.containsKey("two"));
        // null key not present
        assertFalse("Map should not contain null when not added", single.containsKey(null));

        // 3. Compact array representation (size > 1 but <= compactSize)
        CompactMap<String, Integer> compact = new CompactMap<>();
        compact.put("a", 10);
        compact.put("b", 20);
        compact.put("c", 30);
        // Verify existing keys
        assertTrue(compact.containsKey("a"));
        assertTrue(compact.containsKey("b"));
        assertTrue(compact.containsKey("c"));
        // Verify non‑existing key
        assertFalse(compact.containsKey("d"));
        // Verify null handling (not added)
        assertFalse(compact.containsKey(null));

        // 4. Delegated Map representation (size > compactSize)
        // The default compactSize in CompactMap is 8; we add more than that.
        CompactMap<Integer, String> large = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            large.put(i, "val" + i);
        }
        // Existing keys
        assertTrue(large.containsKey(0));
        assertTrue(large.containsKey(19));
        // Non‑existing key
        assertFalse(large.containsKey(100));
        // Null key handling – add a null key explicitly and test
        large.put(null, "nullValue");
        assertTrue(large.containsKey(null));
        // Ensure a different key still returns false
        assertFalse(large.containsKey(-1));
    }
}
