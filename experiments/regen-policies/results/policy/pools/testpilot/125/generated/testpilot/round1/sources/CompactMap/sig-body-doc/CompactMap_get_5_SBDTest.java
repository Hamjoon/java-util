package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactMap_get_5_SBDTest {

    @Test
    public void testGet() {
        // ----- empty map -----
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Empty map should return null for any key", empty.get("any"));

        // ----- single entry (size == 1) -----
        CompactMap<String, Integer> single = new CompactMap<>();
        single.put("one", 1);
        assertEquals("Should retrieve the only value", Integer.valueOf(1), single.get("one"));
        assertNull("Missing key should return null", single.get("missing"));
        // also test a null‑mapped value in the single‑entry case
        single.put("nullVal", null);
        assertNull("Explicit null mapping should return null", single.get("nullVal"));
        assertTrue("Map must contain the key even if value is null", single.containsKey("nullVal"));

        // ----- array based storage (compactSize, typically <= 8) -----
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        // add a few entries, but stay below the internal threshold that switches to a real Map
        arrayMap.put("a", 10);
        arrayMap.put("b", 20);
        arrayMap.put("c", 30);
        arrayMap.put("d", 40);
        arrayMap.put("e", 50);
        // verify each entry is retrievable
        assertEquals(Integer.valueOf(10), arrayMap.get("a"));
        assertEquals(Integer.valueOf(20), arrayMap.get("b"));
        assertEquals(Integer.valueOf(30), arrayMap.get("c"));
        assertEquals(Integer.valueOf(40), arrayMap.get("d"));
        assertEquals(Integer.valueOf(50), arrayMap.get("e"));
        // a key that does not exist must return null
        assertNull(arrayMap.get("z"));

        // ----- map based storage (size > compactSize) -----
        CompactMap<String, Integer> bigMap = new CompactMap<>();
        // insert enough entries to force the internal representation to a java.util.Map
        // The exact threshold is implementation‑specific; 20 entries safely exceeds typical defaults.
        for (int i = 0; i < 20; i++) {
            bigMap.put("k" + i, i);
        }
        // verify a few random entries
        assertEquals(Integer.valueOf(0), bigMap.get("k0"));
        assertEquals(Integer.valueOf(7), bigMap.get("k7"));
        assertEquals(Integer.valueOf(19), bigMap.get("k19"));
        // missing key should still be null
        assertNull(bigMap.get("nonexistent"));
        // also verify that a key explicitly mapped to null behaves correctly
        bigMap.put("nullKey", null);
        assertNull(bigMap.get("nullKey"));
        assertTrue("Map must contain the key even if value is null", bigMap.containsKey("nullKey"));
    }
}
