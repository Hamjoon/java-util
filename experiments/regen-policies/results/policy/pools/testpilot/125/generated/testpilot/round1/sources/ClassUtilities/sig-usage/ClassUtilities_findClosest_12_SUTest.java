package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_12_SUTest {

    @Test
    public void testFindClosest() {
        // -----------------------------------------------------------------
        // Scenario 1 – exact match
        // -----------------------------------------------------------------
        Map<Class<?>, String> map1 = new HashMap<>();
        map1.put(String.class, "StringHandler");
        map1.put(Object.class, "ObjectHandler");

        String result1 = ClassUtilities.findClosest(String.class, map1, "DefaultHandler");
        assertEquals("StringHandler", result1); // exact class should win

        // -----------------------------------------------------------------
        // Scenario 2 – closest superclass
        // -----------------------------------------------------------------
        Map<Class<?>, String> map2 = new HashMap<>();
        map2.put(Number.class, "NumberHandler");
        map2.put(Object.class, "ObjectHandler");

        String result2 = ClassUtilities.findClosest(Integer.class, map2, "DefaultHandler");
        assertEquals("NumberHandler", result2); // Integer → Number is closer than Object

        // -----------------------------------------------------------------
        // Scenario 3 – interface vs superclass (interface should be preferred
        //               if it is more specific)
        // -----------------------------------------------------------------
        interface IAlpha {}
        interface IBeta extends IAlpha {}
        class AlphaImpl implements IAlpha {}
        class BetaImpl extends AlphaImpl implements IBeta {}

        Map<Class<?>, String> map3 = new HashMap<>();
        map3.put(IAlpha.class, "AlphaHandler");
        map3.put(IBeta.class, "BetaHandler");
        map3.put(Object.class, "ObjectHandler");

        String result3 = ClassUtilities.findClosest(BetaImpl.class, map3, "DefaultHandler");
        // BetaImpl implements IBeta directly, which is more specific than IAlpha
        assertEquals("BetaHandler", result3);

        // -----------------------------------------------------------------
        // Scenario 4 – no assignable candidate → default is returned
        // -----------------------------------------------------------------
        Map<Class<?>, String> map4 = new HashMap<>();
        map4.put(java.util.List.class, "ListHandler");
        map4.put(java.util.Set.class, "SetHandler");

        String result4 = ClassUtilities.findClosest(java.util.Map.class, map4, "DefaultHandler");
        assertEquals("DefaultHandler", result4);
    }
}
