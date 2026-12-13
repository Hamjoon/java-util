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
public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SBDTest {

    // ----- Test types ---------------------------------------------------------

    /** Simple marker interface. */
    public interface I1 {}

    /** Another simple marker interface. */
    public interface I2 {}

    /** Interface that extends I1 – used to test hierarchical supertypes. */
    public interface I1Child extends I1 {}

    /** Class that implements both I1 and I2. */
    public static class C1 implements I1, I2 {}

    /** Another class that implements both I1 and I2. */
    public static class C2 implements I1, I2 {}

    /** Class that implements only I1Child (and therefore I1). */
    public static class D implements I1Child {}

    /** Class that implements only I1. */
    public static class E implements I1 {}

    // ----- Test method --------------------------------------------------------

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Null arguments – should return empty set
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(null, String.class, Collections.emptySet()).isEmpty());
        assertTrue(ClassUtilities.findLowestCommonSupertypesExcluding(String.class, null, Collections.emptySet()).isEmpty());

        // 2. Same class, not skipped – should return singleton of that class
        Set<Class<?>> sameClass = ClassUtilities.findLowestCommonSupertypesExcluding(String.class, String.class, Collections.emptySet());
        assertEquals(Collections.singleton(String.class), sameClass);

        // 3. Same class, but class is in skip list – should return empty set
        Set<Class<?>> sameClassSkipped = ClassUtilities.findLowestCommonSupertypesExcluding(
                String.class, String.class, Collections.singleton(String.class));
        assertTrue(sameClassSkipped.isEmpty());

        // 4. Two classes sharing two unrelated interfaces (I1 and I2) – after skipping Object,
        //    both interfaces should appear as the lowest common supertypes.
        Set<Class<?>> skipObject = Collections.singleton(Object.class);
        Set<Class<?>> commonInterfaces = ClassUtilities.findLowestCommonSupertypesExcluding(C1.class, C2.class, skipObject);
        assertThat(commonInterfaces, Matchers.containsInAnyOrder(I1.class, I2.class));

        // 5. Hierarchical interface case: D implements I1Child (which extends I1),
        //    E implements I1 directly. The only common supertype (excluding Object) is I1.
        Set<Class<?>> commonParent = ClassUtilities.findLowestCommonSupertypesExcluding(D.class, E.class, skipObject);
        assertEquals(Collections.singleton(I1.class), commonParent);

        // 6. Excluding the only common interface should yield an empty set.
        Set<Class<?>> excludeI1 = new HashSet<>();
        excludeI1.add(Object.class);
        excludeI1.add(I1.class);
        Set<Class<?>> emptyResult = ClassUtilities.findLowestCommonSupertypesExcluding(D.class, E.class, excludeI1);
        assertTrue(emptyResult.isEmpty());
    }
}
