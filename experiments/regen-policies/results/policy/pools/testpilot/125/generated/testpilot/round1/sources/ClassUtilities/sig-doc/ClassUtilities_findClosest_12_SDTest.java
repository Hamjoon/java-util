package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_12_SDTest {

    @Test
    public void testFindClosest() {
        // 1. Exact match should be returned immediately.
        Map<Class<?>, String> exactMap = new HashMap<>();
        exactMap.put(String.class, "stringValue");
        String resultExact = ClassUtilities.findClosest(String.class, exactMap, "defaultValue");
        assertEquals("Exact match must be returned", "stringValue", resultExact);

        // 2. When the map contains a superclass of the requested class,
        //    the value associated with the closest superclass should be returned.
        Map<Class<?>, String> superMap = new HashMap<>();
        superMap.put(Number.class, "numberValue");
        String resultSuper = ClassUtilities.findClosest(Integer.class, superMap, "defaultValue");
        assertEquals("Closest superclass value must be returned", "numberValue", resultSuper);

        // 3. When the map contains an interface that the requested class implements,
        //    the value for that interface should be chosen (distance 1, same as a direct superclass).
        Map<Class<?>, String> interfaceMap = new HashMap<>();
        interfaceMap.put(java.util.Collection.class, "collectionValue");
        String resultInterface = ClassUtilities.findClosest(java.util.ArrayList.class, interfaceMap, "defaultValue");
        assertEquals("Implemented interface value must be returned", "collectionValue", resultInterface);

        // 4. If no candidate class is related to the requested class, the default value must be returned.
        Map<Class<?>, String> emptyMap = new HashMap<>();
        String resultDefault = ClassUtilities.findClosest(Double.class, emptyMap, "defaultValue");
        assertEquals("Default value must be returned when no match is found", "defaultValue", resultDefault);
    }
}
