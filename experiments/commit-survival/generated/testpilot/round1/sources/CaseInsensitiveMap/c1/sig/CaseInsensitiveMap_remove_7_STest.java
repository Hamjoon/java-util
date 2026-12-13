package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_7_STest {

    @Test
    public void testRemove() {
        // Create a case‑insensitive map and populate it with a few entries.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("Two", 2);
        map.put("THREE", 3);

        // Verify the map contains the keys (case‑insensitively).
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsKey("TWO"));
        assertTrue(map.containsKey("three"));

        // Remove a key using a different case than the one used for insertion.
        Integer removed = map.remove("oNe");
        // The returned value should be the original value.
        assertEquals(Integer.valueOf(1), removed);
        // The key should no longer be present, regardless of case.
        assertFalse(map.containsKey("ONE"));
        assertFalse(map.containsKey("one"));

        // Removing a key that is not present should return null.
        assertNull(map.remove("four"));

        // Remove another key with a different case.
        Integer removedTwo = map.remove("tWo");
        assertEquals(Integer.valueOf(2), removedTwo);
        assertFalse(map.containsKey("TWO"));

        // The map should still contain the remaining entry.
        assertTrue(map.containsKey("three"));
        assertEquals(Integer.valueOf(3), map.get("THREE"));
    }
}
