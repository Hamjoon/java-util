package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SBDUTest {

    // ----- Test hierarchy -------------------------------------------------
    interface A {}
    interface B extends A {}
    static class Super {}
    static class Sub extends Super implements B {}

    @Test
    public void testFindClosest() {
        // 1️⃣ Exact match takes precedence over everything else
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Sub.class, "exact");
        map.put(Super.class, "super");
        map.put(A.class, "a");
        map.put(B.class, "b");
        assertEquals("exact", ClassUtilities.findClosest(Sub.class, map, "default"));

        // 2️⃣ When there is no exact match, the closest superclass is chosen
        map.remove(Sub.class);
        assertEquals("super", ClassUtilities.findClosest(Sub.class, map, "default"));

        // 3️⃣ When neither exact nor superclass matches, the closest interface wins
        map.clear();
        map.put(A.class, "a");
        map.put(B.class, "b");
        assertEquals("b", ClassUtilities.findClosest(Sub.class, map, "default"));

        // 4️⃣ If nothing matches, the supplied default value is returned
        map.clear();
        assertEquals("default", ClassUtilities.findClosest(Sub.class, map, "default"));

        // 5️⃣ Null arguments must result in IllegalArgumentException (as per current implementation)
        try {
            ClassUtilities.findClosest(null, map, "default");
            fail("Expected IllegalArgumentException for null clazz");
        } catch (IllegalArgumentException ignored) { }

        try {
            ClassUtilities.findClosest(Sub.class, null, "default");
            fail("Expected IllegalArgumentException for null candidate map");
        } catch (IllegalArgumentException ignored) { }
    }
}
