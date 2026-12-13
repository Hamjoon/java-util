package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SDTest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B implements I1 {}

    // Interface hierarchy
    interface I1 {}
    interface I2 extends I1 {}

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance should be 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(A.class, A.class));

        // Direct superclass – distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(B.class, A.class));

        // Two‑step inheritance – distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(C.class, A.class));

        // Direct interface implementation – distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(C.class, I1.class));

        // No relationship – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(C.class, I2.class));

        // Interface extending another – distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(I2.class, I1.class));

        // Reverse direction (superclass to subclass) – no path, -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(A.class, B.class));
    }
}
