package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_SDTest {

    @Test
    public void testEquals() {
        // Create two maps with identical contents
        AbstractConcurrentNullSafeMap<String, Integer> map1 = new ConcurrentNullSafeHashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);

        AbstractConcurrentNullSafeMap<String, Integer> map2 = new ConcurrentNullSafeHashMap<>();
        map2.put("a", 1);
        map2.put("b", 2);

        // Equality with same content
        assertTrue("Maps with identical entries should be equal", map1.equals(map2));
        assertTrue("Symmetric equality should hold", map2.equals(map1));

        // Equality with itself
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Equality with different content
        AbstractConcurrentNullSafeMap<String, Integer> map3 = new ConcurrentNullSafeHashMap<>();
        map3.put("a", 1);
        assertFalse("Maps with different entries should not be equal", map1.equals(map3));

        // Equality with null
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Equality with an object of a different type
        assertFalse("Map should not be equal to an object of another class", map1.equals("some string"));
    }
}
