package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 * The test covers:
 * <ul>
 *   <li>Direct match returns the associated value.</li>
 *   <li>The closest superclass (or interface) is selected when no direct match exists.</li>
 *   <li>The default value is returned when no candidate is assignable.</li>
 * </ul>
 */
public class ClassUtilities_findClosest_12_SBTest {

    @Test
    public void testFindClosest() {
        // Build a candidate map with a few classes.
        Map<Class<?>, String> candidates = new HashMap<>();
        candidates.put(Number.class, "number");
        candidates.put(Object.class, "object");
        candidates.put(String.class, "string");

        // 1. Direct match – should return the value for String.class.
        String resultDirect = ClassUtilities.findClosest(String.class, candidates, "default");
        assertEquals("string", resultDirect);

        // 2. Closest superclass – Integer extends Number extends Object.
        //    Number is nearer than Object, so its value should be chosen.
        String resultInteger = ClassUtilities.findClosest(Integer.class, candidates, "default");
        assertEquals("number", resultInteger);

        // 3. No candidate in the map is assignable to Boolean, but Object is.
        //    Object is the only assignable candidate, so its value should be returned.
        String resultBoolean = ClassUtilities.findClosest(Boolean.class, candidates, "default");
        assertEquals("object", resultBoolean);

        // 4. Empty candidate map – should fall back to the supplied default.
        String resultEmpty = ClassUtilities.findClosest(Character.class, Collections.emptyMap(), "default");
        assertEquals("default", resultEmpty);
    }
}
