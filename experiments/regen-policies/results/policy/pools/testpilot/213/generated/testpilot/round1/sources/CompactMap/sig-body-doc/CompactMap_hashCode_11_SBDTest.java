package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_hashCode_11_SBDTest {

    @Test
    public void testHashCode() {
        // empty map – hash code must be 0
        CompactMap<Object, Object> empty = new CompactMap<>();
        assertEquals("Empty map should have hashCode 0", 0, empty.hashCode());

        // single entry with null key
        CompactMap<Object, Object> singleNullKey = new CompactMap<>();
        singleNullKey.put(null, "value");
        int expected = (0 ^ "value".hashCode()); // computeKeyHashCode(null) == 0
        assertEquals("Single entry with null key", expected, singleNullKey.hashCode());

        // add a second entry with null value
        singleNullKey.put("key", null);
        expected += ("key".hashCode() ^ 0); // computeValueHashCode(null) == 0
        assertEquals("Two entries (null key, null value)", expected, singleNullKey.hashCode());

        // add a third regular entry
        singleNullKey.put("a", "b");
        expected += ("a".hashCode() ^ "b".hashCode());
        assertEquals("Three entries (mixed)", expected, singleNullKey.hashCode());

        // Verify that order does not affect the hash code (sum is commutative)
        CompactMap<Object, Object> differentOrder = new CompactMap<>();
        differentOrder.put("a", "b");
        differentOrder.put(null, "value");
        differentOrder.put("key", null);
        assertEquals("Hash code must be independent of insertion order", expected, differentOrder.hashCode());

        // Verify that a map backed by a regular java.util.Map yields the same hash code
        // (CompactMap delegates to the underlying map when size grows beyond its array form)
        CompactMap<Object, Object> largeMap = new CompactMap<>();
        for (int i = 0; i < 20; i++) {
            largeMap.put("k" + i, i);
        }
        // Compute expected hash code using the same algorithm
        int largeExpected = 0;
        for (int i = 0; i < 20; i++) {
            Object k = "k" + i;
            Object v = i;
            largeExpected += (k.hashCode() ^ v.hashCode());
        }
        assertEquals("Large map (delegated to Map) hash code", largeExpected, largeMap.hashCode());
    }
}
