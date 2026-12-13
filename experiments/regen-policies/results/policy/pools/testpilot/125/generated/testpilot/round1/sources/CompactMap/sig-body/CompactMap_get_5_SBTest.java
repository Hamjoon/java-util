package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_get_5_SBTest {

    @Test
    public void testGet() {
        // ----- empty map ----------------------------------------------------
        CompactMap<String, Integer> map = new CompactMap<>();
        assertNull("Empty map should return null for any key", map.get("anyKey"));

        // ----- single entry -------------------------------------------------
        map.put("one", 1);
        assertEquals("Single entry should be returned", Integer.valueOf(1), map.get("one"));
        assertNull("Missing key should return null", map.get("missing"));

        // ----- two entries (array representation) -------------------------
        map.put("two", 2);
        assertEquals("First entry still correct after second put", Integer.valueOf(1), map.get("one"));
        assertEquals("Second entry should be returned", Integer.valueOf(2), map.get("two"));
        assertNull("Missing key should still return null", map.get("absent"));

        // ----- many entries (Map representation, > compactSize) ------------
        // CompactMap switches to a regular Map when size exceeds its internal
        // compact threshold (default is 8). Adding enough entries forces that path.
        for (int i = 3; i <= 12; i++) {
            map.put("key" + i, i);
        }

        // Verify all entries are accessible via get()
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        for (int i = 3; i <= 12; i++) {
            assertEquals("Value for key" + i + " should be present", Integer.valueOf(i), map.get("key" + i));
        }

        // Verify a non‑existent key still returns null
        assertNull("Non‑existent key should still return null", map.get("nonexistent"));
    }
}
