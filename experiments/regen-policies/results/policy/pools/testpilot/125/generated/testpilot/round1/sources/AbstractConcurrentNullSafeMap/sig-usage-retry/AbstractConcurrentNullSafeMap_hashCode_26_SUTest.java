package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#hashCode()}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SUTest {

    @Test
    public void testHashCode() {
        // Create two independent concrete instances of the abstract class.
        AbstractConcurrentNullSafeMap<String, String> mapA =
                new AbstractConcurrentNullSafeMap<String, String>((ConcurrentMap) new ConcurrentHashMap<String, String>()) { };
        AbstractConcurrentNullSafeMap<String, String> mapB =
                new AbstractConcurrentNullSafeMap<String, String>((ConcurrentMap) new ConcurrentHashMap<String, String>()) { };

        // Populate both maps with identical content, including null keys/values.
        mapA.put("key1", "value1");
        mapA.put(null, "nullKey");
        mapA.put("nullValue", null);

        mapB.put("key1", "value1");
        mapB.put(null, "nullKey");
        mapB.put("nullValue", null);

        // Compute the expected hash code using the contract defined by java.util.Map:
        // sum of hash codes of each entry (null entries contribute 0).
        int expected = 0;
        for (Map.Entry<String, String> e : mapA.entrySet()) {
            expected += (e == null ? 0 : e.hashCode());
        }

        // Verify that the map's hashCode follows the contract.
        assertEquals("hashCode should equal the sum of its entry hash codes", expected, mapA.hashCode());

        // Two maps that are equal must have the same hash code.
        assertEquals("Equal maps must have identical hash codes", mapA.hashCode(), mapB.hashCode());
    }
}
