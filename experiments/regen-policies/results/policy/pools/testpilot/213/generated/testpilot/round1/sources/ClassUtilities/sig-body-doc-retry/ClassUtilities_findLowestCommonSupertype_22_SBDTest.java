package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertype_22_SBDTest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends A {}
    static class D extends B {}

    // Interface hierarchy for testing
    interface I {}
    interface J extends I {}
    static class Impl implements J {}

    @Test
    public void testFindLowestCommonSupertype() {
        // Direct subclass relationship – most specific common supertype is the parent
        assertSame("B should be the lowest common supertype of B and D",
                B.class,
                ClassUtilities.findLowestCommonSupertype(B.class, D.class));

        // Sibling subclasses – common supertype is their immediate parent
        assertSame("A should be the lowest common supertype of B and C",
                A.class,
                ClassUtilities.findLowestCommonSupertype(B.class, C.class));

        // Class implements interface – interface is the common supertype
        assertSame("J should be the lowest common supertype of Impl and J",
                J.class,
                ClassUtilities.findLowestCommonSupertype(Impl.class, J.class));

        // Unrelated concrete classes – the most specific common supertype is Comparable,
        // because both String and Integer implement java.lang.Comparable
        assertSame("Comparable should be the lowest common supertype of String and Integer",
                Comparable.class,
                ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));

        // Interface inheritance – the more specific interface is common when one side is the sub‑interface
        assertSame("I should be the lowest common supertype of Impl and I",
                I.class,
                ClassUtilities.findLowestCommonSupertype(Impl.class, I.class));
    }
}
