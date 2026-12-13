package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertype_22_SBTest {

    // Test hierarchy
    interface A {}
    interface B {}
    interface C extends A {}

    static class Super {}
    static class Sub extends Super implements A {}
    static class Sub2 extends Super implements B {}
    static class SubSub extends Sub implements C {}

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class
        assertEquals(Sub.class,
                ClassUtilities.findLowestCommonSupertype(Sub.class, Sub.class));

        // Subclass – Superclass
        assertEquals(Super.class,
                ClassUtilities.findLowestCommonSupertype(Sub.class, Super.class));

        // Sibling subclasses (common superclass is Super)
        assertEquals(Super.class,
                ClassUtilities.findLowestCommonSupertype(Sub.class, Sub2.class));

        // Subclass and deeper subclass (lowest common is the direct superclass)
        assertEquals(Sub.class,
                ClassUtilities.findLowestCommonSupertype(Sub.class, SubSub.class));

        // Interface inheritance (C extends A)
        assertEquals(A.class,
                ClassUtilities.findLowestCommonSupertype(C.class, A.class));

        // Unrelated interfaces (no common supertype other than Object – method returns null)
        assertNull(
                ClassUtilities.findLowestCommonSupertype(A.class, B.class));
    }
}
