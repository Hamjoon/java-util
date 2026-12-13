package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 *
 * The test covers:
 * <ul>
 *   <li>Exact class match returns the associated value immediately.</li>
 *   <li>When no exact match exists the method returns the value whose key is the
 *       closest superclass/interface.</li>
 *   <li>An empty candidate map results in the supplied default value.</li>
 *   <li>Null arguments cause a {@link NullPointerException}.</li>
 * </ul>
 */
public class ClassUtilities_findClosest_12_SBDUTest {

    @Test
    public void testFindClosest() {
        // -----------------------------------------------------------------
        // 1. Exact match should win over any other candidate.
        // -----------------------------------------------------------------
        Map<Class<?>, String> map1 = new HashMap<>();
        map1.put(Integer.class, "intExact");
        map1.put(Number.class,  "num");
        map1.put(Object.class,  "obj");
        String resultExact = ClassUtilities.findClosest(Integer.class, map1, "default");
        assertEquals("Exact match must be returned", "intExact", resultExact);

        // -----------------------------------------------------------------
        // 2. No exact match – the closest superclass (Number) should be chosen.
        // -----------------------------------------------------------------
        Map<Class<?>, String> map2 = new HashMap<>();
        map2.put(Number.class, "num");
        map2.put(Object.class, "obj");
        String resultClosest = ClassUtilities.findClosest(Double.class, map2, "default");
        assertEquals("Closest superclass (Number) must be returned", "num", resultClosest);

        // -----------------------------------------------------------------
        // 3. Empty candidate map – default value must be returned.
        // -----------------------------------------------------------------
        Map<Class<?>, String> emptyMap = new HashMap<>();
        String resultDefault = ClassUtilities.findClosest(String.class, emptyMap, "default");
        assertEquals("Default value must be returned when map is empty", "default", resultDefault);

        // -----------------------------------------------------------------
        // 4. Null arguments must throw NullPointerException.
        // -----------------------------------------------------------------
        try {
            ClassUtilities.findClosest(null, map1, "default");
            fail("Expected NullPointerException for null clazz");
        } catch (NullPointerException ignored) { }

        try {
            ClassUtilities.findClosest(String.class, null, "default");
            fail("Expected NullPointerException for null candidate map");
        } catch (NullPointerException ignored) { }
    }
}
