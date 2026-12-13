package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SBTest {

    // ----- Test hierarchy -------------------------------------------------
    interface IA {}
    interface IB extends IA {}
    interface IC extends IA {}

    static class Class1 implements IB {}
    static class Class2 implements IC {}
    static class Class3 implements IB, IC {}
    static class Class4 implements IB, IC {}

    // ----- Single test method ---------------------------------------------
    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Null arguments → empty set
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(null, Class1.class, Collections.emptySet()).isEmpty());
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(Class1.class, null, Collections.emptySet()).isEmpty());

        // 2. Same class, not excluded → singleton of that class
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Class1.class, Class1.class, Collections.emptySet());
        assertEquals(Collections.singleton(Class1.class), result);

        // 3. Same class, excluded → empty set
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class1.class, Class1.class, Collections.singleton(Class1.class));
        assertTrue(result.isEmpty());

        // 4. Different classes with a single lowest common supertype (IA)
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class1.class, Class2.class, Collections.emptySet());
        assertEquals(Collections.singleton(IA.class), result);

        // 5. Class3 vs Class1 → lowest common is IB
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class3.class, Class1.class, Collections.emptySet());
        assertEquals(Collections.singleton(IB.class), result);

        // 6. Class3 vs Class2 → lowest common is IC
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class3.class, Class2.class, Collections.emptySet());
        assertEquals(Collections.singleton(IC.class), result);

        // 7. Class3 vs Class4 → two lowest common supertypes (IB and IC)
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class3.class, Class4.class, Collections.emptySet());
        Set<Class<?>> expected = new LinkedHashSet<>(Arrays.asList(IB.class, IC.class));
        assertEquals(expected, result);

        // 8. Excluding IA does not affect the result of (7)
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class3.class, Class4.class, Collections.singleton(IA.class));
        assertEquals(expected, result);

        // 9. Excluding IB leaves only IC as the lowest common supertype
        result = ClassUtilities.findLowestCommonSupertypesExcluding(Class3.class, Class4.class, Collections.singleton(IB.class));
        assertEquals(Collections.singleton(IC.class), result);
    }
}
