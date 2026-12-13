package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lowerKey_11_SBUTest {

    @Test
    public void testLowerKey() {
        // Create a map that supports null keys safely
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Populate the map with a null key and two regular keys
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);

        // 1. Normal case – greatest key less than "b" is "a"
        assertEquals("a", map.lowerKey("b"));

        // 2. The key just above the null key – lowerKey("a") should return null because there is no key less than "a"
        assertNull(map.lowerKey("a"));

        // 3. Asking for a key lower than the null key – since null is treated as the highest key,
        //    the greatest key less than null is the highest regular key ("b")
        assertEquals("b", map.lowerKey(null));

        // 4. Key greater than any existing key – should return the highest key ("b")
        assertEquals("b", map.lowerKey("c"));

        // 5. Key that does not exist but falls between existing keys – should return the immediate predecessor
        assertEquals("a", map.lowerKey("aa"));
    }
}
