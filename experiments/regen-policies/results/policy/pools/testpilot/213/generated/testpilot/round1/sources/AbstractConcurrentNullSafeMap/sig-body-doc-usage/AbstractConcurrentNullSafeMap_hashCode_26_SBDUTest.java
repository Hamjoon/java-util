package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_SBDUTest {

    @Test
    public void testHashCode() {
        // Create a map and populate it with a mix of normal, null‑key and null‑value entries
        ConcurrentNullSafeHashMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();
        map.put("a", 1);
        map.put(null, 2);
        map.put("b", null);

        // Manually compute the expected hash code according to the contract in AbstractConcurrentNullSafeMap
        int expected = 0;
        expected += ("a".hashCode() ^ Integer.valueOf(1).hashCode()); // regular entry
        expected += (0 ^ Integer.valueOf(2).hashCode());            // null key
        expected += ("b".hashCode() ^ 0);                           // null value

        // Verify that the map's hashCode matches the expected value
        assertEquals("Hash code should be the sum of keyHash ^ valueHash for each entry",
                     expected, map.hashCode());

        // Verify that insertion order does not affect the hash code
        ConcurrentNullSafeHashMap<String, Integer> map2 = new ConcurrentNullSafeHashMap<>();
        map2.put("b", null);
        map2.put(null, 2);
        map2.put("a", 1);

        assertEquals("Hash code must be independent of entry order",
                     map.hashCode(), map2.hashCode());
    }
}
