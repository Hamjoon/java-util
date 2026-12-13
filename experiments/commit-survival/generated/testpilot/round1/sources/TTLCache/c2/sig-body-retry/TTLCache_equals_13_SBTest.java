package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class TTLCache_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create a TTLCache and populate it
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("one", 1);
        cache.put("two", 2);

        // 1. Equality with another Map having the same entries (different implementation)
        Map<String, Integer> sameEntries = new HashMap<>();
        sameEntries.put("one", 1);
        sameEntries.put("two", 2);
        assertTrue("TTLCache should be equal to another Map with identical entry set", cache.equals(sameEntries));

        // 2. Equality with itself
        assertTrue("TTLCache should be equal to itself", cache.equals(cache));

        // 3. Inequality with a Map that has a different entry set
        Map<String, Integer> differentEntries = new HashMap<>();
        differentEntries.put("one", 1); // missing "two"
        assertFalse("TTLCache should not be equal to a Map with a different entry set", cache.equals(differentEntries));

        // 4. Inequality with null
        assertFalse("TTLCache should not be equal to null", cache.equals(null));

        // 5. Inequality with an object that is not a Map
        assertFalse("TTLCache should not be equal to a non‑Map object", cache.equals("not a map"));
    }
}
