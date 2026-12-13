package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

/**
 * Tests for {@link ClassUtilities#findLowestCommonSupertypesExcluding(Class, Class, Set)}.
 */
public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SBDTest {

    // ----- Test hierarchy -------------------------------------------------
    interface I1 {}
    interface I2 {}
    interface I3 extends I1 {}
    interface I4 extends I2 {}

    static class Base implements I1 {}
    static class Sub extends Base implements I2 {}
    static class SubSub extends Sub implements I3 {}

    // ---------------------------------------------------------------------

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Null handling – either argument null yields empty set
        Set<Class<?>> nullResult = ClassUtilities.findLowestCommonSupertypesExcluding(
                null, Sub.class, Collections.emptySet());
        assertTrue("Result should be empty when first class is null", nullResult.isEmpty());

        nullResult = ClassUtilities.findLowestCommonSupertypesExcluding(
                SubSub.class, null, Collections.emptySet());
        assertTrue("Result should be empty when second class is null", nullResult.isEmpty());

        // 2. Same class – without exclusion returns the class itself
        Set<Class<?>> sameResult = ClassUtilities.findLowestCommonSupertypesExcluding(
                Base.class, Base.class, Collections.emptySet());
        assertEquals("Same class without exclusion should return singleton set",
                Collections.singleton(Base.class), sameResult);

        // 2b. Same class – excluded class yields empty set
        Set<Class<?>> excludedSame = new HashSet<>(Arrays.asList(Base.class));
        sameResult = ClassUtilities.findLowestCommonSupertypesExcluding(
                Base.class, Base.class, excludedSame);
        assertTrue("Same class excluded should return empty set", sameResult.isEmpty());

        // 3. Typical case – SubSub vs Sub, lowest common supertype is Sub
        Set<Class<?>> common = ClassUtilities.findLowestCommonSupertypesExcluding(
                SubSub.class, Sub.class, Collections.emptySet());
        assertEquals("Lowest common supertype should be Sub", 
                Collections.singleton(Sub.class), common);

        // 4. Excluding the lowest common supertype – expect next lowest ones (Base and I2)
        Set<Class<?>> excludeSub = Collections.singleton(Sub.class);
        Set<Class<?>> nextLowest = ClassUtilities.findLowestCommonSupertypesExcluding(
                SubSub.class, Sub.class, excludeSub);
        assertThat("After excluding Sub, result should contain Base and I2",
                nextLowest, Matchers.containsInAnyOrder(Base.class, I2.class));

        // 5. Excluding both Base and I2 – should fall back to Object and I1
        Set<Class<?>> excludeBaseAndI2 = new HashSet<>(Arrays.asList(Sub.class, Base.class, I2.class));
        Set<Class<?>> fallback = ClassUtilities.findLowestCommonSupertypesExcluding(
                SubSub.class, Sub.class, excludeBaseAndI2);
        // Object is always a common supertype; I1 is also common via Base and I3
        assertThat("After excluding Sub, Base, and I2, result should contain Object and I1",
                fallback, Matchers.containsInAnyOrder(Object.class, I1.class));
    }
}
