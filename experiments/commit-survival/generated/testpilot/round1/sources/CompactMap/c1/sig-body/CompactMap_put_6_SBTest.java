package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_put_6_SBTest {

    @Test
    public void testPut() {
        // Create an empty CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();

        // Initially empty
        assertEquals(0, map.size());

        // 1️⃣ First insertion – should return null and store the value
        assertNull(map.put("a", 1));
        assertEquals(1, map.size());
        assertEquals(Integer.valueOf(1), map.get("a"));

        // 2️⃣ Overwrite the same key – should return the previous value
        Integer old = map.put("a", 10);
        assertEquals(Integer.valueOf(1), old);
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(1, map.size());

        // 3️⃣ Insert a second distinct key – still null return
        assertNull(map.put("b", 2));
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(2), map.get("b"));

        // 4️⃣ Overwrite the second key
        old = map.put("b", 20);
        assertEquals(Integer.valueOf(2), old);
        assertEquals(Integer.valueOf(20), map.get("b"));
        assertEquals(2, map.size());

        // 5️⃣ Add enough entries to force CompactMap to switch from the
        //    internal array representation to a backing Map (the exact
        //    compactSize is internal, but adding many entries guarantees it)
        for (int i = 3; i <= 12; i++) {
            String key = "k" + i;
            Integer val = i;
            assertNull(map.put(key, val));
            assertEquals(Integer.valueOf(val), map.get(key));
        }

        // Verify total size after bulk insertion
        assertEquals(12, map.size());

        // 6️⃣ Verify that earlier entries are still correct after the transition
        assertEquals(Integer.valueOf(10), map.get("a"));
        assertEquals(Integer.valueOf(20), map.get("b"));
        assertEquals(Integer.valueOf(5), map.get("k5"));

        // 7️⃣ Overwrite a later key to ensure the Map‑backed path returns the old value
        old = map.put("k5", 55);
        assertEquals(Integer.valueOf(5), old);
        assertEquals(Integer.valueOf(55), map.get("k5"));
        assertEquals(12, map.size());
    }
}
