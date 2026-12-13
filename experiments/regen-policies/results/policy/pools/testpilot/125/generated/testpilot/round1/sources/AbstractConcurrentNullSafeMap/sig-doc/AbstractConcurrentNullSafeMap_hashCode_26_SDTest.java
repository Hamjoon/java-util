package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.NullSafeConcurrentHashMap;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_SDTest {

    @Test
    public void testHashCode() {
        // Create a concrete, null‑safe concurrent map.
        NullSafeConcurrentHashMap<String, Integer> map = new NullSafeConcurrentHashMap<>();

        // Populate the map with a few entries, including a null key to verify null‑safety.
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 3);

        // Compute the expected hash code: sum of the hash codes of each entry.
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expected += e.hashCode();
        }

        // Verify that the map's hashCode implementation follows the contract.
        assertEquals("Hash code should be the sum of entry hash codes", expected, map.hashCode());

        // Changing the map must change its hash code.
        int beforeChange = map.hashCode();
        map.put("three", 3);
        int afterChange = map.hashCode();
        assertNotEquals("Hash code must change after the map is modified", beforeChange, afterChange);
    }
}
