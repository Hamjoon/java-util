package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_SDTest {

    @Test
    public void testHashCode() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // providing a backing ConcurrentMap required by the constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // Populate the map with a few entries
        map.put("one", 1);
        map.put("two", 2);

        // Compute the expected hash code as the sum of the hash codes of each entry
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expected += e.hashCode();
        }
        assertEquals("Hash code should equal sum of entry hash codes", expected, map.hashCode());

        // Add another entry and verify the hash code updates accordingly
        map.put("three", 3);
        expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expected += e.hashCode();
        }
        assertEquals("Hash code should reflect added entry", expected, map.hashCode());

        // Create a second map with the same contents and verify hash codes are equal
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        map2.put("one", 1);
        map2.put("two", 2);
        map2.put("three", 3);
        assertEquals("Two maps with identical entries must have identical hash codes",
                map.hashCode(), map2.hashCode());
    }
}
