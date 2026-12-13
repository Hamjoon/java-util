package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code equals(Object)} implementation of {@link TTLCache}.
 * The test covers:
 * <ul>
 *   <li>Equality with another TTLCache containing the same entries.</li>
 *   <li>Equality with a plain {@link Map} that has identical entry set.</li>
 *   <li>Inequality when the compared map has different entries.</li>
 *   <li>Inequality when the compared object is not a {@link Map}.</li>
 *   <li>Correct handling of {@code null} and self‑reference.</li>
 * </ul>
 */
public class TTLCache_equals_13_SBTest {

    @Test
    public void testEquals() {
        // Create first TTLCache and populate it
        TTLCache<String, Integer> cache1 = new TTLCache<>();
        cache1.put("a", 1);
        cache1.put("b", 2);

        // Create second TTLCache with the same entries
        TTLCache<String, Integer> cache2 = new TTLCache<>();
        cache2.put("a", 1);
        cache2.put("b", 2);

        // Equality with another TTLCache having identical content
        assertTrue("Cache should be equal to another cache with same entries", cache1.equals(cache2));

        // Equality with a plain HashMap having the same entry set
        Map<String, Integer> mapSame = new HashMap<>();
        mapSame.put("a", 1);
        mapSame.put("b", 2);
        assertTrue("Cache should be equal to a Map with identical entries", cache1.equals(mapSame));

        // Inequality with a Map that differs
        Map<String, Integer> mapDiff = new HashMap<>();
        mapDiff.put("a", 1);
        mapDiff.put("c", 3);
        assertFalse("Cache should not be equal to a Map with different entries", cache1.equals(mapDiff));

        // Inequality with a non‑Map object
        assertFalse("Cache should not be equal to an object that is not a Map", cache1.equals("not a map"));

        // Null comparison should be false
        assertFalse("Cache should not be equal to null", cache1.equals(null));

        // Self‑reference should be true
        assertTrue("Cache should be equal to itself", cache1.equals(cache1));
    }
}
