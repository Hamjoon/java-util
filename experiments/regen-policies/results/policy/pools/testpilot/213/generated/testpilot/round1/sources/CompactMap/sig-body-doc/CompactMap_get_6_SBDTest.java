package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompactMap#get(Object)} covering the main internal
 * representation branches (empty, single entry, array‑backed, and map‑backed)
 * as well as handling of {@code null} values.
 */
public class CompactMap_get_6_SBDTest {

    @Test
    public void testGet() {
        // ----- empty map ----------------------------------------------------
        CompactMap<String, String> empty = new CompactMap<>();
        assertNull("Empty map should return null for any key", empty.get("anyKey"));

        // ----- single entry (size == 1) ------------------------------------
        CompactMap<String, String> single = new CompactMap<>();
        single.put("key1", "value1");
        assertEquals("value1", single.get("key1"));
        assertNull("Non‑existent key should return null", single.get("missing"));

        // ----- explicit null value mapping ---------------------------------
        single.put("nullKey", null);
        assertTrue("Map should contain the key that maps to null", single.containsKey("nullKey"));
        assertNull("Value for a key explicitly mapped to null must be null", single.get("nullKey"));

        // ----- array‑backed representation (2 ≤ size ≤ compactSize) ----------
        CompactMap<String, String> arrayBacked = new CompactMap<>();
        arrayBacked.put("a", "A");
        arrayBacked.put("b", "B");
        arrayBacked.put("c", "C");
        assertThat("Should retrieve correct value from array‑backed map", arrayBacked.get("b"), Matchers.is("B"));
        assertNull("Missing key in array‑backed map must return null", arrayBacked.get("z"));

        // ----- map‑backed representation (size > compactSize) ---------------
        CompactMap<Integer, String> mapBacked = new CompactMap<>();
        final int LARGE_SIZE = 30; // well above the default compactSize (usually 8)
        for (int i = 0; i < LARGE_SIZE; i++) {
            mapBacked.put(i, "val" + i);
        }
        assertEquals("val0", mapBacked.get(0));
        assertEquals("val" + (LARGE_SIZE - 1), mapBacked.get(LARGE_SIZE - 1));
        assertNull("Key beyond the inserted range must return null", mapBacked.get(100));
    }
}
