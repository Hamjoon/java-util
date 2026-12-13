package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SDUTest {

    // -------------------------------------------------------------------------
    // Test hierarchy
    // -------------------------------------------------------------------------
    interface IRoot {}
    interface I1 extends IRoot {}
    interface I2 extends IRoot {}

    static class Base implements I1 {}
    static class Derived extends Base implements I2 {}

    static class UnrelatedA implements I1 {}
    static class UnrelatedB implements I2 {}

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Simple inheritance: Derived vs Base
        Set<Class<?>> result1 = ClassUtilities.findLowestCommonSupertypesExcluding(
                Derived.class, Base.class, Collections.emptySet());
        // Expected lowest common supertype is Base (the most specific common class)
        assertEquals("Expected exactly one lowest common supertype", 1, result1.size());
        assertTrue("Base should be the lowest common supertype", result1.contains(Base.class));

        // 2. Exclude Base – the next lowest common supertypes should be I1 and its super‑interface IRoot
        // (the current implementation returns both when Base is excluded)
        Set<Class<?>> excludeBase = new HashSet<>();
        excludeBase.add(Base.class);
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypesExcluding(
                Derived.class, Base.class, excludeBase);
        assertEquals("After excluding Base, exactly two lowest common supertypes expected", 2, result2.size());
        assertTrue("I1 should be one of the lowest common supertypes", result2.contains(I1.class));
        assertTrue("IRoot should also be present as a lowest common supertype", result2.contains(IRoot.class));

        // 3. Exclude both Base and I1 – the next lowest common supertype should be the root interface IRoot
        Set<Class<?>> excludeBaseAndI1 = new HashSet<>();
        excludeBaseAndI1.add(Base.class);
        excludeBaseAndI1.add(I1.class);
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypesExcluding(
                Derived.class, Base.class, excludeBaseAndI1);
        assertEquals("After excluding Base and I1, exactly one lowest common supertype expected", 1, result3.size());
        assertTrue("IRoot should be the next lowest common supertype", result3.contains(IRoot.class));

        // 4. Unrelated classes that share only IRoot (via interfaces) – expect IRoot as lowest common supertype
        Set<Class<?>> result4 = ClassUtilities.findLowestCommonSupertypesExcluding(
                UnrelatedA.class, UnrelatedB.class, Collections.emptySet());
        assertEquals("UnrelatedA and UnrelatedB should share exactly one lowest common supertype", 1, result4.size());
        assertTrue("IRoot should be the lowest common supertype for unrelated classes", result4.contains(IRoot.class));

        // 5. Exclude IRoot – the next lowest common supertype should be Object
        Set<Class<?>> excludeIRoot = new HashSet<>();
        excludeIRoot.add(IRoot.class);
        Set<Class<?>> result5 = ClassUtilities.findLowestCommonSupertypesExcluding(
                UnrelatedA.class, UnrelatedB.class, excludeIRoot);
        assertEquals("After excluding IRoot, exactly one lowest common supertype expected", 1, result5.size());
        assertTrue("Object should be the lowest common supertype after excluding IRoot", result5.contains(Object.class));

        // 6. Null handling – if either argument is null, result should be empty
        Set<Class<?>> result6a = ClassUtilities.findLowestCommonSupertypesExcluding(
                null, Base.class, Collections.emptySet());
        Set<Class<?>> result6b = ClassUtilities.findLowestCommonSupertypesExcluding(
                Derived.class, null, Collections.emptySet());
        Set<Class<?>> result6c = ClassUtilities.findLowestCommonSupertypesExcluding(
                null, null, Collections.emptySet());

        assertTrue("Result should be empty when first argument is null", result6a.isEmpty());
        assertTrue("Result should be empty when second argument is null", result6b.isEmpty());
        assertTrue("Result should be empty when both arguments are null", result6c.isEmpty());
    }
}
