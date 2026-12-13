package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_containsKey_4_SBDUTest {

    @Test
    public void testContainsKey() {
        // 1. Empty map – should always return false
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertFalse("Empty map must not contain any key", empty.containsKey("anyKey"));

        // 2. Single‑entry map – internal representation is a single key/value pair
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertTrue("Map should contain the inserted key 'one'", single.containsKey("one"));
        assertFalse("Map should not contain a non‑existent key 'two'", single.containsKey("two"));

        // 3. Small multi‑entry map – stored as an Object[] (array) internally
        CompactMap<String, Integer> small = new CompactMap<>();
        small.put("a", 10);
        small.put("b", 20);
        small.put("c", 30);
        assertTrue("Array‑backed map must contain key 'b'", small.containsKey("b"));
        assertFalse("Array‑backed map must not contain key 'z'", small.containsKey("z"));

        // 4. Large map – exceeds the compact size and falls back to a regular HashMap
        CompactMap<String, Integer> large = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            large.put("k" + i, i);
        }
        assertTrue("HashMap‑backed map must contain key 'k15'", large.containsKey("k15"));
        assertFalse("HashMap‑backed map must not contain key 'notpresent'", large.containsKey("notpresent"));
    }
}
