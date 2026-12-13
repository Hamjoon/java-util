package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SDTest {

    // Simple hierarchy for the test
    static class Base {}
    static class Sub extends Base {}
    static class Unrelated {}

    interface MyInterface {}
    static class Impl implements MyInterface {}

    @Test
    public void testFindClosest() {
        // Build a candidate map with several entries
        Map<Class<?>, String> candidates = new HashMap<>();
        candidates.put(Base.class, "base");
        candidates.put(MyInterface.class, "interface");
        candidates.put(Unrelated.class, "unrelated");

        // 1. Exact match – should return the value associated with Sub when we add it
        candidates.put(Sub.class, "sub");
        assertEquals("sub", ClassUtilities.findClosest(Sub.class, candidates, "default"));

        // 2. Closest superclass – remove the exact Sub entry, expect Base's value
        candidates.remove(Sub.class);
        assertEquals("base", ClassUtilities.findClosest(Sub.class, candidates, "default"));

        // 3. Interface match – Impl implements MyInterface, no closer class present
        assertEquals("interface", ClassUtilities.findClosest(Impl.class, candidates, "default"));

        // 4. No match – a class unrelated to any candidate entries should yield the default
        assertEquals("default", ClassUtilities.findClosest(String.class, candidates, "default"));

        // 5. Null checks – verify that an IllegalArgumentException is thrown for null arguments
        try {
            ClassUtilities.findClosest(null, candidates, "default");
            fail("Expected IllegalArgumentException for null clazz");
        } catch (IllegalArgumentException ignored) {}

        try {
            ClassUtilities.findClosest(Base.class, null, "default");
            fail("Expected IllegalArgumentException for null candidate map");
        } catch (IllegalArgumentException ignored) {}
    }
}
