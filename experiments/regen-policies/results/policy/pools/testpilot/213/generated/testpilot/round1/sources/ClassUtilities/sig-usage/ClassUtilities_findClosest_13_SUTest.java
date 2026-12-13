package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#findClosest(Class, Map, Object)}.
 */
public class ClassUtilities_findClosest_13_SUTest {

    // Simple hierarchy for testing
    interface IParent {}
    interface IChild extends IParent {}
    static class SuperClass implements IParent {}
    static class SubClass extends SuperClass implements IChild {}

    @Test
    public void testFindClosest() {
        // -----------------------------------------------------------------
        // 1. Exact match – the value associated with the exact class should be returned.
        // -----------------------------------------------------------------
        Map<Class<?>, String> map = new HashMap<>();
        map.put(String.class, "ExactString");
        String resultExact = ClassUtilities.findClosest(String.class, map, "default");
        assertEquals("ExactString", resultExact);

        // -----------------------------------------------------------------
        // 2. Superclass match – when the exact class is not present, the nearest
        //    superclass entry should be chosen.
        // -----------------------------------------------------------------
        map.clear();
        map.put(Number.class, "NumberValue");
        String resultSuper = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("NumberValue", resultSuper);

        // -----------------------------------------------------------------
        // 3. Interface match – when neither the class nor a superclass is present,
        //    the nearest interface entry should be chosen.
        // -----------------------------------------------------------------
        map.clear();
        map.put(Comparable.class, "ComparableValue");
        String resultInterface = ClassUtilities.findClosest(String.class, map, "default");
        assertEquals("ComparableValue", resultInterface);

        // -----------------------------------------------------------------
        // 4. Complex hierarchy – ensure the algorithm prefers the closest
        //    class over an interface when both are at the same distance.
        // -----------------------------------------------------------------
        map.clear();
        map.put(IParent.class, "IParentValue");
        map.put(SuperClass.class, "SuperClassValue");
        map.put(IChild.class, "IChildValue");
        // SubClass does not have a direct entry; it implements IChild and extends SuperClass.
        // SuperClass is a concrete class, IChild is an interface. The expected
        // behaviour of ClassUtilities.findClosest is to prefer the concrete class
        // (SuperClass) as the closest match.
        String resultComplex = ClassUtilities.findClosest(SubClass.class, map, "default");
        assertEquals("SuperClassValue", resultComplex);

        // -----------------------------------------------------------------
        // 5. No match – when nothing is assignable, the default value must be returned.
        // -----------------------------------------------------------------
        map.clear();
        map.put(Runnable.class, "RunnableValue");
        String resultDefault = ClassUtilities.findClosest(Integer.class, map, "default");
        assertEquals("default", resultDefault);
    }
}
