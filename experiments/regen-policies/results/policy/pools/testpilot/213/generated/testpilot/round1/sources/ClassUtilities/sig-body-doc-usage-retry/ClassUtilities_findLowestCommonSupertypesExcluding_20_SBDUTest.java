package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ClassUtilities#findLowestCommonSupertypesExcluding(Class, Class, Set)}.
 */
public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SBDUTest {

    // -------------------------------------------------------------------------
    // Test types
    // -------------------------------------------------------------------------

    /** Simple marker interface. */
    interface IOne {}

    /** Another simple marker interface. */
    interface ITwo {}

    /** Third marker interface – not used in the “multiple lowest” case. */
    interface IThree {}

    /** Class that implements both IOne and ITwo. */
    static class A implements IOne, ITwo {}

    /** Another class that implements both IOne and ITwo. */
    static class B implements IOne, ITwo {}

    /** Class that implements only IOne. */
    static class C implements IOne {}

    /** Class that implements only ITwo. */
    static class D implements ITwo {}

    /** Class that implements IOne, ITwo and extends A (to give a concrete class as a common type). */
    static class E extends A {}

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Null arguments → empty set
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(null, B.class, Collections.emptySet()).isEmpty());
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(A.class, null, Collections.emptySet()).isEmpty());

        // 2. Same class, not excluded → singleton containing the class itself
        Set<Class<?>> sameNotExcluded = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, A.class, Collections.emptySet());
        assertEquals(1, sameNotExcluded.size());
        assertTrue(sameNotExcluded.contains(A.class));

        // 3. Same class, excluded → empty set
        Set<Class<?>> sameExcluded = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, A.class,
                Collections.singleton(A.class));
        assertTrue(sameExcluded.isEmpty());

        // 4. Two classes with a single lowest common supertype (interface)
        Set<Class<?>> low1 = ClassUtilities.findLowestCommonSupertypesExcluding(C.class, D.class, Collections.emptySet());
        // Common supertypes are Object and the two marker interfaces (none shared), so only Object remains
        assertEquals(1, low1.size());
        assertTrue(low1.contains(Object.class));

        // 5. Two classes that share two interfaces at the same depth → both should be returned (plus Object)
        Set<Class<?>> low2 = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, B.class, Collections.emptySet());
        assertEquals(3, low2.size());
        assertThat(low2, Matchers.containsInAnyOrder(IOne.class, ITwo.class, Object.class));

        // 6. Excluding one of the lowest common interfaces leaves the other (and Object)
        Set<Class<?>> low2ExcludingOne = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, B.class,
                Collections.singleton(IOne.class));
        assertEquals(2, low2ExcludingOne.size());
        assertThat(low2ExcludingOne, Matchers.containsInAnyOrder(ITwo.class, Object.class));

        // 7. Excluding both interfaces leaves only Object (the ultimate ancestor)
        Set<Class<?>> low2ExcludingBoth = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, B.class,
                new HashSet<Class<?>>() {{ add(IOne.class); add(ITwo.class); }});
        assertEquals(1, low2ExcludingBoth.size());
        assertTrue(low2ExcludingBoth.contains(Object.class));

        // 8. Classes that share a concrete superclass (E extends A) – the concrete class should be the lowest
        Set<Class<?>> low3 = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, E.class, Collections.emptySet());
        assertEquals(1, low3.size());
        assertTrue(low3.contains(A.class));

        // 9. Excluding that concrete superclass yields the next‑lowest common types (the shared interfaces) plus Object
        Set<Class<?>> low3ExcludingA = ClassUtilities.findLowestCommonSupertypesExcluding(A.class, E.class,
                Collections.singleton(A.class));
        assertEquals(3, low3ExcludingA.size());
        assertThat(low3ExcludingA, Matchers.containsInAnyOrder(IOne.class, ITwo.class, Object.class));
    }
}
