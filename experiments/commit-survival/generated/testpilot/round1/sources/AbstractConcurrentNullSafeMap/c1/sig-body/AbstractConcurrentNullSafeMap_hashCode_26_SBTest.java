package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSafeConcurrentHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    @Test
    public void testHashCode() {
        // Arrange: create a concrete implementation of AbstractConcurrentNullSafeMap
        NullSafeConcurrentHashMap<String, Integer> map = new NullSafeConcurrentHashMap<>();

        // Populate the map with a mix of normal, null‑key and null‑value entries
        map.put("a", 1);          // regular entry
        map.put(null, 2);         // null key, non‑null value
        map.put("b", null);       // non‑null key, null value

        // Compute the expected hash code using the same algorithm as AbstractConcurrentNullSafeMap#hashCode()
        int expected = 0;
        // entry ("a",1)
        expected += ("a".hashCode()) ^ (Integer.valueOf(1).hashCode());
        // entry (null,2)
        expected += 0 ^ (Integer.valueOf(2).hashCode());
        // entry ("b",null)
        expected += ("b".hashCode()) ^ 0;

        // Act: obtain the actual hash code from the map
        int actual = map.hashCode();

        // Assert: the computed hash matches the map's hashCode implementation
        assertEquals("Hash code should match the sum of keyHash ^ valueHash for each entry",
                     expected, actual);
    }
}
