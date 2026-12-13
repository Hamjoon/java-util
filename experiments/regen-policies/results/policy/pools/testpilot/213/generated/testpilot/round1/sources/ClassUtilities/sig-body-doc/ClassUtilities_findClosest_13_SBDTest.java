package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SBDTest {

    // Simple hierarchy used for the tests
    private static class Base {}
    private static class Sub extends Base {}
    private interface InterfaceA {}
    private static class Impl implements InterfaceA {}

    @Test
    public void testFindClosest() {
        // -----------------------------------------------------------------
        // 1. Exact match should win immediately
        // -----------------------------------------------------------------
        Map<Class<?>, String> mapExact = new HashMap<>();
        mapExact.put(Sub.class, "subExact");
        mapExact.put(Base.class, "baseExact");
        String resultExact = ClassUtilities.findClosest(Sub.class, mapExact, "default");
        assertEquals("subExact", resultExact);

        // -----------------------------------------------------------------
        // 2. No exact match – the closest superclass should be chosen
        // -----------------------------------------------------------------
        Map<Class<?>, String> mapSuper = new HashMap<>();
        mapSuper.put(Base.class, "base");
        mapSuper.put(InterfaceA.class, "iface");
        // Sub does not implement InterfaceA, so Base is the only viable candidate
        String resultSuper = ClassUtilities.findClosest(Sub.class, mapSuper, "default");
        assertEquals("base", resultSuper);

        // -----------------------------------------------------------------
        // 3. No match at all – default value must be returned
        // -----------------------------------------------------------------
        Map<Class<?>, String> emptyMap = new HashMap<>();
        String resultDefault = ClassUtilities.findClosest(Object.class, emptyMap, "default");
        assertEquals("default", resultDefault);

        // -----------------------------------------------------------------
        // 4. Interface match when no superclass candidate exists
        // -----------------------------------------------------------------
        Map<Class<?>, String> mapInterface = new HashMap<>();
        mapInterface.put(InterfaceA.class, "iface");
        // Impl implements InterfaceA directly, distance should be 0 (exact) or 1 (interface)
        String resultInterface = ClassUtilities.findClosest(Impl.class, mapInterface, "default");
        assertEquals("iface", resultInterface);
    }
}
