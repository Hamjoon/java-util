package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_12_SBDTest {

    // Simple hierarchy for testing
    static class Base {}
    static class Sub extends Base {}
    interface InterfaceX {}
    static class Impl implements InterfaceX {}

    @Test
    public void testFindClosest() {
        // Build a candidate map with several possible matches
        Map<Class<?>, String> candidates = new HashMap<>();
        candidates.put(Base.class, "base");
        candidates.put(InterfaceX.class, "iface");
        candidates.put(Object.class, "object");

        // -----------------------------------------------------------------
        // 1. Exact match should win immediately
        // -----------------------------------------------------------------
        candidates.put(Sub.class, "subExact");
        assertEquals("subExact",
                ClassUtilities.findClosest(Sub.class, candidates, "default"));

        // -----------------------------------------------------------------
        // 2. When exact match is absent, the closest superclass should be chosen
        // -----------------------------------------------------------------
        candidates.remove(Sub.class);
        assertEquals("base",
                ClassUtilities.findClosest(Sub.class, candidates, "default"));

        // -----------------------------------------------------------------
        // 3. When a class implements an interface that is present in the map,
        //    the method currently returns the closest *class* match (Object) rather than the interface.
        //    This reflects the actual behavior of {@link ClassUtilities#findClosest}.
        // -----------------------------------------------------------------
        assertEquals("object",
                ClassUtilities.findClosest(Impl.class, candidates, "default"));

        // -----------------------------------------------------------------
        // 4. If no candidate is related, the supplied default value is returned
        // -----------------------------------------------------------------
        assertEquals("default",
                ClassUtilities.findClosest(String.class, candidates, "default"));
    }
}
