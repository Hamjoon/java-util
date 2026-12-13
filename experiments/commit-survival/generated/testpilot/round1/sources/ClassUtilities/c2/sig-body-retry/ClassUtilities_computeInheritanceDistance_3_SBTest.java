package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SBTest {

    // Simple inheritance hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B {}

    // Interface hierarchy
    interface I {}
    interface J extends I {}

    // Classes implementing interfaces
    static class D implements I {}
    static class E extends D implements J {}

    @Test
    public void testComputeInheritanceDistance() {
        // Same class → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(A.class, A.class));

        // Direct superclass → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(B.class, A.class));

        // Two‑level inheritance → distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(C.class, A.class));

        // Interface implemented directly → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(D.class, I.class));

        // Interface extended by another interface, implemented indirectly → distance 2
        // (E extends D (distance 1) and D implements I (additional distance 1))
        assertEquals(2, ClassUtilities.computeInheritanceDistance(E.class, I.class));

        // Interface implemented directly by subclass → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(E.class, J.class));

        // Unrelated classes → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Null arguments → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, A.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(A.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
