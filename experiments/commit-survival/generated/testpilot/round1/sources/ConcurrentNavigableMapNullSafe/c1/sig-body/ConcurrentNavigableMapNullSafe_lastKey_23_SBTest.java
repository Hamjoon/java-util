package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_SBTest {

    @Test
    public void testLastKey() {
        // 1. Simple map with several non‑null keys – lastKey should be the greatest key.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        assertEquals("c", map.lastKey());

        // 2. Map containing only a null key – lastKey should return null.
        ConcurrentNavigableMapNullSafe<String, Integer> nullOnly = new ConcurrentNavigableMapNullSafe<>();
        nullOnly.put(null, 10);
        assertNull(nullOnly.lastKey());

        // 3. Map containing a null key together with other keys – null must not be considered the last key.
        ConcurrentNavigableMapNullSafe<String, Integer> mixed = new ConcurrentNavigableMapNullSafe<>();
        mixed.put(null, 0);
        mixed.put("x", 5);
        mixed.put("y", 6);
        assertEquals("y", mixed.lastKey());
    }
}
