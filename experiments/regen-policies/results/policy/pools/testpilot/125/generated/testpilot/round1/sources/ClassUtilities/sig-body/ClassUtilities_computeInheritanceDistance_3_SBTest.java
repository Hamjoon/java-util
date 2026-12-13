package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SBTest {

    // Simple class hierarchy for testing
    private static class A {}
    private static class B extends A {}
    private static class C extends B {}

    // Interface hierarchy
    private interface I {}
    private interface J {}
    private static class D implements I {}
    private static class E implements I, J {}

    @Test
    public void testComputeInheritanceDistance() {
        // Same class => distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(A.class, A.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(I.class, I.class));

        // Direct subclass / interface implementation => distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(B.class, A.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(D.class, I.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(E.class, J.class));

        // Deeper inheritance => distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(C.class, A.class));

        // Unrelated classes => -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(A.class, I.class));

        // Null arguments => -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, A.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(A.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
