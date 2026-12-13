package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lowerKey_11_SBUTest {

    @Test
    public void testLowerKey() {
        // Create a null‑safe concurrent navigable map and populate it with ordered keys
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 1. Normal case – greatest key less than an existing key
        assertEquals("a", map.lowerKey("b"));

        // 2. Smallest key – there is no lower key, should return null
        assertNull(map.lowerKey("a"));

        // 3. Key greater than the greatest entry – the wrapper returns null for keys
        //    that are beyond the current highest key
        assertNull(map.lowerKey("d"));

        // 4. Null key – the wrapper treats null as the lowest possible key,
        //    therefore there is no lower key and null should be returned
        assertNull(map.lowerKey(null));

        // 5. Key that is not present but falls between two existing keys
        assertEquals("b", map.lowerKey("c"));
    }
}
