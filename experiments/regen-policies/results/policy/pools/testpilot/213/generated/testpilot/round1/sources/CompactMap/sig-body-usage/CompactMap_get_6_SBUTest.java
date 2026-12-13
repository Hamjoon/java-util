package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_get_6_SBUTest {

    @Test
    public void testGet() {
        // ----- empty map ----------------------------------------------------
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Empty map should return null for any key", empty.get("anyKey"));

        // ----- single entry (size == 1) ------------------------------------
        CompactMap<String, String> single = new CompactMap<>();
        single.put("Key", "Value");
        assertEquals("Value", single.get("Key"));
        assertNull("Missing key should return null", single.get("Missing"));

        // ----- array representation (size > 1 but <= compactSize) ---------
        CompactMap<String, Integer> small = new CompactMap<>();
        small.put("a", 1);
        small.put("b", 2);
        small.put("c", 3);
        assertEquals(Integer.valueOf(2), small.get("b"));
        assertNull("Non‑existent key should return null", small.get("z"));

        // ----- map representation (size > compactSize) --------------------
        CompactMap<Integer, String> large = new CompactMap<>();
        for (int i = 0; i < 50; i++) {
            large.put(i, "val" + i);
        }
        assertEquals("val25", large.get(25));
        assertNull("Key beyond range should return null", large.get(100));

        // ----- verify that the internal map view behaves like a normal map --
        // (the CompactMap implements Map, so we can use Map methods)
        Map<Integer, String> asMap = large;
        assertTrue("Map view should contain key 10", asMap.containsKey(10));
        assertEquals("val10", asMap.get(10));
    }
}
