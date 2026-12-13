package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link CompactMap#containsKey(Object)} covering the different internal
 * storage strategies (empty, single entry, Object[] array, and backing Map).
 */
public class CompactMap_containsKey_3_SBTest {

    @Test
    public void testContainsKey() {
        // ---- empty map (val == EMPTY_MAP) ----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertFalse("Empty map should not contain any key", empty.containsKey("any"));

        // ---- single entry (size == 1) ----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertTrue("Map should contain the inserted key 'one'", single.containsKey("one"));
        assertFalse("Map should not contain a non‑existent key", single.containsKey("two"));

        // ---- two entries (val instanceof Object[]) ----
        CompactMap<String, Integer> two = new CompactMap<>();
        two.put("a", 10);
        two.put("b", 20);
        assertTrue("Map should contain key 'a'", two.containsKey("a"));
        assertTrue("Map should contain key 'b'", two.containsKey("b"));
        assertFalse("Map should not contain key 'c'", two.containsKey("c"));

        // ---- many entries (val instanceof Map) ----
        CompactMap<String, Integer> many = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            many.put("k" + i, i);
        }
        assertTrue("Map should contain key 'k5' after many inserts", many.containsKey("k5"));
        assertFalse("Map should not contain a key that was never added", many.containsKey("missing"));
    }
}
