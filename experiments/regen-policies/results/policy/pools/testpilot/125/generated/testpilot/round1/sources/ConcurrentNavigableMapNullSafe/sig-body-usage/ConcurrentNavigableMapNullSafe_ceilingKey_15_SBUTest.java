package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SBUTest {

    @Test
    public void testCeilingKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 0);      // the special null key
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Exact match – the ceiling of an existing key is the key itself.
        assertEquals("a", map.ceilingKey("a"));

        // 2. Non‑existent key – the least key greater than the supplied key is returned.
        assertEquals("c", map.ceilingKey("b"));

        // 3. Null key – the map stores a masked null key; ceilingKey(null) should return the original null.
        assertNull(map.ceilingKey(null));

        // 4. Key greater than any entry – no ceiling exists, so null is returned.
        assertNull(map.ceilingKey("z"));

        // 5. Key that is lower than the smallest non‑null key – the first non‑null key is returned.
        assertEquals("a", map.ceilingKey(""));
    }
}
