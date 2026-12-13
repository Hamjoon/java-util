package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_containsValue_8_STest {

    @Test
    public void testContainsValue() {
        // Use a concrete implementation of the abstract class.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // Populate the map with a few entries.
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Positive cases – the values that were put in the map should be found.
        assertTrue("Map should contain value 1", map.containsValue(1));
        assertTrue("Map should contain value 2", map.containsValue(2));
        assertTrue("Map should contain value 3", map.containsValue(3));

        // Negative case – a value that was never added must not be reported as present.
        assertFalse("Map should not contain value 99", map.containsValue(99));

        // Null‑safety – the map does not allow null values, and containsValue(null) must return false
        // rather than throwing an exception.
        assertFalse("Map should not contain null value", map.containsValue(null));

        // Remove an entry and verify that its value is no longer reported.
        map.remove("two");
        assertFalse("Map should no longer contain value 2 after removal", map.containsValue(2));
    }
}
