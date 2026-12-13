package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_STest {

    @Test
    public void testFindClosest() {
        // Prepare a candidate map with a few class keys.
        Map<Class<?>, String> candidates = new HashMap<>();
        candidates.put(Number.class, "Number");
        candidates.put(Integer.class, "Integer");
        // Note: we deliberately omit Object.class to test the default fallback.

        // Direct match – the class itself is a key.
        String direct = ClassUtilities.findClosest(Integer.class, candidates, "Default");
        assertEquals("Integer", direct);

        // Closest superclass – Double extends Number, not Integer.
        String superClass = ClassUtilities.findClosest(Double.class, candidates, "Default");
        assertEquals("Number", superClass);

        // No match at all – String does not extend any key in the map.
        String fallback = ClassUtilities.findClosest(String.class, candidates, "Default");
        assertEquals("Default", fallback);
    }
}
