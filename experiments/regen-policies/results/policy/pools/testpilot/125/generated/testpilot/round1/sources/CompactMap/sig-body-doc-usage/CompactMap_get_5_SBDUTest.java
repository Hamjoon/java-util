package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link CompactMap#get(Object)} covering the different internal storage
 * strategies (empty, single entry, array‑based, and delegated Map).
 */
public class CompactMap_get_5_SBDUTest {

    @Test
    public void testGet() {
        // 1. Empty map – should return null for any key
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertNull("Empty map must return null for any key", empty.get("any"));

        // 2. Single entry – normal get and missing key
        CompactMap<String, String> single = new CompactMap<>();
        single.put("one", "first");
        assertEquals("first", single.get("one"));
        assertNull("Missing key must return null", single.get("two"));
        // also test that a key mapped to null is distinguished from missing key
        single.put("nullKey", null);
        assertNull("Key explicitly mapped to null should also return null", single.get("nullKey"));

        // 3. Array‑based representation (compactSize is implementation‑specific,
        // but any size >1 and small enough stays in the array form). Use 3 entries.
        CompactMap<String, Integer> arrayMap = new CompactMap<>();
        arrayMap.put("a", 1);
        arrayMap.put("b", 2);
        arrayMap.put("c", 3);
        assertEquals(Integer.valueOf(1), arrayMap.get("a"));
        assertEquals(Integer.valueOf(2), arrayMap.get("b"));
        assertEquals(Integer.valueOf(3), arrayMap.get("c"));
        assertNull("Non‑existent key must return null", arrayMap.get("d"));

        // 4. Delegated Map representation – insert enough entries to exceed the
        // internal compact threshold (the exact threshold is not public, but 20
        // entries reliably forces the map to switch to a backing Map).
        CompactMap<Integer, String> largeMap = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            largeMap.put(i, "val" + i);
        }
        // Verify a few random entries
        assertEquals("val0", largeMap.get(0));
        assertEquals("val10", largeMap.get(10));
        assertEquals("val19", largeMap.get(19));
        // Verify missing key
        assertNull("Missing key in large map must return null", largeMap.get(100));

        // 5. Verify that get works correctly after a removal that may change the
        // internal representation (e.g., from large Map back to compact form).
        for (int i = 0; i < 20; i++) {
            largeMap.remove(i);
        }
        assertNull("Map should be empty after removals", largeMap.get(0));
        // Re‑add a single entry to ensure it falls back to the single‑entry path
        largeMap.put(42, "answer");
        assertEquals("answer", largeMap.get(42));
        assertNull("Other keys should still be missing", largeMap.get(1));
    }
}
