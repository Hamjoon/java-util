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
        // 2) Verify that inserting a null key does NOT change the first key
        // -----------------------------------------------------------------
        // The implementation treats a null key as a special sentinel that is
        // considered greater than any non‑null key, so the first key remains "a".
        map.put(null, "nullValue");
        assertEquals("a", map.firstKey());

        // -----------------------------------------------------------------
        // 3) Verify that removal of the null key leaves ordering unchanged
        // -----------------------------------------------------------------
        map.remove(null);
        // The first key should still be "a"
        assertEquals("a", map.firstKey());
    }
}
