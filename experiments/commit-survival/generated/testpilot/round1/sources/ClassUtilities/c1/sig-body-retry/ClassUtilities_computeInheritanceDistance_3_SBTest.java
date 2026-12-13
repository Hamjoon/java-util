package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SBTest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B {}

    // Simple interface hierarchy
    interface I {}
    static class D implements I {}

    @Test
    public void testComputeInheritanceDistance() {
        // Same class → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(A.class, A.class));

        // Direct subclass → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(B.class, A.class));

        // Indirect subclass → distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(C.class, A.class));

        // Class implements interface → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(D.class, I.class));

        // Unrelated classes → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Null arguments → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, A.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(A.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));

        // Primitive to wrapper (int → Integer) – current implementation treats them as equivalent, distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));

        // Wrapper to primitive (Integer → int) – current implementation treats them as equivalent, distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
    }
}
