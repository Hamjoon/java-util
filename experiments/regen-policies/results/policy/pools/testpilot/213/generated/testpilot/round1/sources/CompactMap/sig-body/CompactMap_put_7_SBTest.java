package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

public class CompactMap_put_7_SBTest {

    @Test
    public void testPut() {
        // 1. Empty map – first insertion should return null and store the entry
        CompactMap<String, Integer> map = new CompactMap<>();
        assertNull("First put on empty map should return null", map.put("a", 1));
        assertEquals("Map size should be 1 after first insertion", 1, map.size());
        assertEquals("Value for key 'a' should be 1", Integer.valueOf(1), map.get("a"));

        // 2. Overwrite existing key – should return the previous value
        Integer old = map.put("a", 2);
        assertEquals("Overwriting key 'a' should return previous value 1", Integer.valueOf(1), old);
        assertEquals("Map size should remain 1 after overwrite", 1, map.size());
        assertEquals("Value for key 'a' should now be 2", Integer.valueOf(2), map.get("a"));

        // 3. Insert a second distinct key – still returns null and size becomes 2
        assertNull("Inserting a new key should return null", map.put("b", 3));
        assertEquals("Map size should be 2 after adding second key", 2, map.size());
        assertEquals("Value for key 'b' should be 3", Integer.valueOf(3), map.get("b"));

        // 4. Add many more entries to force transition to backing map storage
        for (int i = 0; i < 20; i++) {
            String key = "k" + i;
            Integer value = i;
            Integer previous = map.put(key, value);
            assertNull("Putting a brand‑new key should return null (key=" + key + ")", previous);
        }

        // Verify total size (2 existing + 20 new)
        assertEquals("Map size should be 22 after bulk insertions", 22, map.size());

        // Spot‑check a few of the newly added entries
        assertEquals("Value for key 'k0' should be 0", Integer.valueOf(0), map.get("k0"));
        assertEquals("Value for key 'k10' should be 10", Integer.valueOf(10), map.get("k10"));
        assertEquals("Value for key 'k19' should be 19", Integer.valueOf(19), map.get("k19"));

        // Ensure original entries are still correct
        assertEquals("Value for key 'a' should still be 2", Integer.valueOf(2), map.get("a"));
        assertEquals("Value for key 'b' should still be 3", Integer.valueOf(3), map.get("b"));
    }
}
