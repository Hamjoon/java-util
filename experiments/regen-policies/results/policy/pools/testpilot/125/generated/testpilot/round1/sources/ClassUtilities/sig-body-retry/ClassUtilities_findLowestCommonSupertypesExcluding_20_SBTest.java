package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SBTest {

    // ----- test hierarchy -------------------------------------------------
    public interface I1 {}
    public interface I2 extends I1 {}
    public static class A implements I2 {}
    public static class B implements I2 {}
    public static class C implements I1 {}

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Different classes with a single most‑specific common interface (I2)
        //    The method also returns java.lang.Object as a lowest common supertype.
        Set<Class<?>> resultAB = ClassUtilities.findLowestCommonSupertypesExcluding(
                A.class, B.class, Collections.emptySet());
        assertEquals(setOf(I2.class, Object.class), resultAB);

        // 2. Different classes where the only common supertype is I1 (A vs C)
        //    java.lang.Object is also returned as a lowest common supertype.
        Set<Class<?>> resultAC = ClassUtilities.findLowestCommonSupertypesExcluding(
                A.class, C.class, Collections.emptySet());
        assertEquals(setOf(I1.class, Object.class), resultAC);

        // 3. Same as (1) but I2 is in the skip list → I1 and Object become the lowest common supertypes
        Set<Class<?>> skipI2 = Collections.singleton(I2.class);
        Set<Class<?>> resultABSkip = ClassUtilities.findLowestCommonSupertypesExcluding(
                A.class, B.class, skipI2);
        assertEquals(setOf(I1.class, Object.class), resultABSkip);

        // 4. Identical classes without skip list → the class itself is returned
        Set<Class<?>> resultAA = ClassUtilities.findLowestCommonSupertypesExcluding(
                A.class, A.class, Collections.emptySet());
        assertEquals(singletonSet(A.class), resultAA);

        // 5. Identical classes with the class in the skip list → empty set
        Set<Class<?>> skipA = Collections.singleton(A.class);
        Set<Class<?>> resultAASkip = ClassUtilities.findLowestCommonSupertypesExcluding(
                A.class, A.class, skipA);
        assertTrue(resultAASkip.isEmpty());

        // 6. One or both arguments null → empty set
        Set<Class<?>> resultNull1 = ClassUtilities.findLowestCommonSupertypesExcluding(
                null, B.class, Collections.emptySet());
        Set<Class<?>> resultNull2 = ClassUtilities.findLowestCommonSupertypesExcluding(
                A.class, null, Collections.emptySet());
        Set<Class<?>> resultNullBoth = ClassUtilities.findLowestCommonSupertypesExcluding(
                null, null, Collections.emptySet());
        assertTrue(resultNull1.isEmpty());
        assertTrue(resultNull2.isEmpty());
        assertTrue(resultNullBoth.isEmpty());
    }

    // Helper to create a singleton set with proper generic typing
    private static <T> Set<T> singletonSet(T element) {
        Set<T> s = new HashSet<>(1);
        s.add(element);
        return s;
    }

    // Helper to create a set containing the given elements (order‑independent)
    @SafeVarargs
    private static <T> Set<T> setOf(T... elements) {
        Set<T> s = new HashSet<>(elements.length);
        Collections.addAll(s, elements);
        return s;
    }
}
