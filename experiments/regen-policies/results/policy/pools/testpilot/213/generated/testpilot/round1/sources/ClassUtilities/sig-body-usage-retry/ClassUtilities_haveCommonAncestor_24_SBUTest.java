package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_haveCommonAncestor_24_SBUTest {

    @Test
    public void testHaveCommonAncestor() {
        // Positive cases – classes that share a super‑type (including Object)
        assertTrue("Integer and Double should have a common ancestor (Number/Object)",
                ClassUtilities.haveCommonAncestor(Integer.class, Double.class));

        assertTrue("String and Integer should have a common ancestor (Object)",
                ClassUtilities.haveCommonAncestor(String.class, Integer.class));

        // Interface vs class – the current implementation of haveCommonAncestor does not treat
        // Object as a common ancestor for an interface and a class, so we expect false.
        assertFalse("Runnable and String should not have a common ancestor according to the method contract",
                ClassUtilities.haveCommonAncestor(Runnable.class, String.class));

        // Primitive types – primitives have no super‑type hierarchy, so they should NOT have a common ancestor
        assertFalse("int and double primitives should not have a common ancestor",
                ClassUtilities.haveCommonAncestor(int.class, double.class));

        // Primitive vs wrapper – the primitive class is not assignable to the wrapper, so no common ancestor
        assertFalse("int primitive and Integer wrapper should not have a common ancestor",
                ClassUtilities.haveCommonAncestor(int.class, Integer.class));

        // Null arguments – the method is expected to throw a NullPointerException
        try {
            ClassUtilities.haveCommonAncestor(null, String.class);
            fail("Expected NullPointerException when first argument is null");
        } catch (NullPointerException ignored) {
        }

        try {
            ClassUtilities.haveCommonAncestor(String.class, null);
            fail("Expected NullPointerException when second argument is null");
        } catch (NullPointerException ignored) {
        }
    }
}
