package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TTLCache}.
 */
public class TTLCache_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create a TTLCache and populate it with a couple of entries.
        TTLCache<String, Integer> cache = new TTLCache<String, Integer>();
        cache.put("one", 1);
        cache.put("two", 2);

        // 1. Equality with another Map that has the same entries.
        Map<String, Integer> sameMap = new HashMap<>();
        sameMap.put("one", 1);
        sameMap.put("two", 2);
        assertTrue("TTLCache should be equal to a Map with identical entry set", cache.equals(sameMap));

        // 2. Inequality with a Map that has a different entry set.
        Map<String, Integer> differentMap = new HashMap<>();
        differentMap.put("one", 1); // missing "two"
        assertFalse("TTLCache should not be equal to a Map with a different entry set", cache.equals(differentMap));

        // 3. Inequality when compared to null.
        assertFalse("TTLCache should not be equal to null", cache.equals(null));

        // 4. Inequality when compared to an object that is not a Map.
        assertFalse("TTLCache should not be equal to a non‑Map object", cache.equals("not a map"));

        // 5. Reflexivity – a TTLCache must be equal to itself.
        assertTrue("TTLCache must be equal to itself", cache.equals(cache));
    }
}
