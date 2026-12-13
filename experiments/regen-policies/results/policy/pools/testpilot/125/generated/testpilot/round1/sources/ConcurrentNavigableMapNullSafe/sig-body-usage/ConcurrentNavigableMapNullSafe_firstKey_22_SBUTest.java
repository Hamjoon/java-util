package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstKey_22_SBUTest {

    @Test
    public void testFirstKey() {
        // Create a map that is null‑safe
        ConcurrentNavigableMapNullSafe<String, String> map = new ConcurrentNavigableMapNullSafe<>();

        // -----------------------------------------------------------------
        // 1) Verify normal ordering when no null key is present
        // -----------------------------------------------------------------
        map.put("b", "B");
        map.put("a", "A");
        // The smallest (first) key should be "a"
        assertEquals("a", map.firstKey());

        // -----------------------------------------------------------------
        // 2) Verify that a null key is treated as the smallest key
        // -----------------------------------------------------------------
        map.put(null, "nullValue");
        // After inserting a null key, firstKey() must return null (un‑masked)
        assertNull(map.firstKey());

        // -----------------------------------------------------------------
        // 3) Verify that removal of the null key restores normal ordering
        // -----------------------------------------------------------------
        map.remove(null);
        // Now the first key should be back to "a"
        assertEquals("a", map.firstKey());
    }
}
