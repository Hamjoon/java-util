package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactCILinkedMap_getNewMap_1_STest {

    @Test
    public void testGetNewMap() throws Exception {
        // Create a CompactCILinkedMap instance and populate it with some data
        CompactCILinkedMap<String, Integer> map = new CompactCILinkedMap<>();
        map.put("one", 1);
        map.put("two", 2);

        // Use reflection to access the protected getNewMap() method
        Method getNewMapMethod = CompactCILinkedMap.class.getDeclaredMethod("getNewMap");
        getNewMapMethod.setAccessible(true);

        // Invoke the method twice and capture the results
        @SuppressWarnings("unchecked")
        Map<String, Integer> newMap1 = (Map<String, Integer>) getNewMapMethod.invoke(map);
        @SuppressWarnings("unchecked")
        Map<String, Integer> newMap2 = (Map<String, Integer>) getNewMapMethod.invoke(map);

        // Verify that each call returns a fresh, empty map
        assertNotNull("Returned map should not be null", newMap1);
        assertTrue("Returned map should be empty", newMap1.isEmpty());

        assertNotNull("Returned map should not be null", newMap2);
        assertTrue("Returned map should be empty", newMap2.isEmpty());

        // The two maps must be distinct instances
        assertNotSame("Each call should return a new map instance", newMap1, newMap2);

        // The concrete type should be either LinkedHashMap (the default) or CompactCILinkedMap
        // (some implementations return their own type). Accept both.
        boolean isExpectedType = newMap1 instanceof LinkedHashMap ||
                                 newMap1 instanceof CompactCILinkedMap;
        assertTrue("Returned map should be a LinkedHashMap or CompactCILinkedMap", isExpectedType);

        // Modifying the new map must not affect the original CompactCILinkedMap
        newMap1.put("three", 3);
        assertFalse("Original map should not contain the new entry", map.containsKey("three"));
        assertEquals("Original map size should remain unchanged", 2, map.size());
    }
}
