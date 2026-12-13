package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_12_STest {

    // Simple hierarchy used for the test
    interface IA {}
    interface IB extends IA {}
    static class Super implements IA {}
    static class Sub extends Super implements IB {}

    @Test
    public void testFindClosest() {
        // Build a candidate map where the key is a class/interface and the value is a distinct string.
        // LinkedHashMap preserves insertion order, ensuring deterministic lookup.
        Map<Class<?>, String> candidates = new LinkedHashMap<>();
        candidates.put(IA.class, "value-IA");
        candidates.put(Super.class, "value-Super");
        candidates.put(Object.class, "value-Object");

        // 1. The closest match for Sub.class should be Super (more specific than IA or Object).
        String resultForSub = ClassUtilities.findClosest(Sub.class, candidates, "default");
        assertEquals("value-Super", resultForSub);

        // 2. For a class that implements only IA (but not Super), the closest should be IA.
        class OnlyIA implements IA {}
        String resultForOnlyIA = ClassUtilities.findClosest(OnlyIA.class, candidates, "default");
        assertEquals("value-IA", resultForOnlyIA);

        // 3. When no candidate is assignable, the default value must be returned.
        String resultForString = ClassUtilities.findClosest(String.class, candidates, "default");
        assertEquals("default", resultForString);
    }
}
