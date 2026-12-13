package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_haveCommonAncestor_24_SUTest {

    @Test
    public void testHaveCommonAncestor() {
        // Two concrete classes that share a non‑Object ancestor (Number)
        assertTrue("Integer and Double should have a common ancestor (Number)",
                ClassUtilities.haveCommonAncestor(Integer.class, Double.class));

        // Two concrete classes that only share Object – Object is considered a common ancestor
        assertTrue("Integer and String share only Object, which is a common ancestor",
                ClassUtilities.haveCommonAncestor(Integer.class, String.class));

        // Interface and implementing class – the interface is a common ancestor
        assertTrue("ArrayList and List share the List interface",
                ClassUtilities.haveCommonAncestor(java.util.ArrayList.class, java.util.List.class));

        // Primitive types – primitives are not considered to have a common ancestor
        assertFalse("int and double should not have a common ancestor",
                ClassUtilities.haveCommonAncestor(int.class, double.class));

        // Null arguments – any null argument should result in false
        assertFalse("null and String should return false",
                ClassUtilities.haveCommonAncestor(null, String.class));
        assertFalse("String and null should return false",
                ClassUtilities.haveCommonAncestor(String.class, null));
        assertFalse("null and null should return false",
                ClassUtilities.haveCommonAncestor(null, null));
    }
}
