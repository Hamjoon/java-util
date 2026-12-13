package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SBTest {

    // Simple class hierarchy used for the tests
    static class Base {}
    static class Sub extends Base {}
    static class SubSub extends Sub {}
    static class Unrelated {}

    @Test
    public void testFindClosest() {
        // Prepare a map of candidate classes to identifiable values
        Map<Class<?>, String> candidates = new HashMap<>();
        candidates.put(Base.class, "base");
        candidates.put(Sub.class, "sub");
        candidates.put(Unrelated.class, "unrelated");

        // 1. Exact match – should return the value associated with Sub.class
        String exact = ClassUtilities.findClosest(Sub.class, candidates, "default");
        assertEquals("sub", exact);

        // 2. Inheritance match – SubSub extends Sub, so the closest candidate is Sub
        String inherited = ClassUtilities.findClosest(SubSub.class, candidates, "default");
        assertEquals("sub", inherited);

        // 3. No match at all – should fall back to the supplied default value
        String fallback = ClassUtilities.findClosest(Object.class, candidates, "default");
        assertEquals("default", fallback);
    }
}
