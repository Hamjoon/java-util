package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_STest {

    // Simple hierarchy for testing
    static class A {}
    static class B extends A {}
    static class C extends B {}
    interface I {}
    static class D implements I {}
    static class E extends D {}
    static class Unrelated {}

    @Test
    public void testComputeInheritanceDistance() {
        // Same class => distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(A.class, A.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(I.class, I.class));

        // Direct subclass => distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(B.class, A.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(D.class, I.class));

        // Two‑level inheritance => distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(C.class, A.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(E.class, I.class));

        // Unrelated types => distance -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(A.class, I.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Unrelated.class, A.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(I.class, Unrelated.class));
    }
}
