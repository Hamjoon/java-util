package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_STest {

    // Simple class hierarchy for testing
    static class A {}
    static class B extends A {}

    interface I1 {}
    interface I2 {}

    static class C implements I1, I2 {}
    static class D extends C {}

    @Test
    public void testFindLowestCommonSupertypes() {
        Set<Class<?>> result;

        // 1. Subclass and its direct superclass – lowest common supertype is the superclass itself
        result = ClassUtilities.findLowestCommonSupertypes(B.class, A.class);
        assertEquals(1, result.size());
        assertTrue(result.contains(A.class));

        // 2. Same class – the class itself is the lowest common supertype
        result = ClassUtilities.findLowestCommonSupertypes(A.class, A.class);
        assertEquals(1, result.size());
        assertTrue(result.contains(A.class));

        // 3. Unrelated concrete classes – only Object is common
        result = ClassUtilities.findLowestCommonSupertypes(B.class, C.class);
        assertEquals(1, result.size());
        assertTrue(result.contains(Object.class));

        // 4. Interface and a class that implements it – the interface is the lowest common supertype
        result = ClassUtilities.findLowestCommonSupertypes(D.class, I1.class);
        assertEquals(1, result.size());
        assertTrue(result.contains(I1.class));

        // 5. Two unrelated interfaces – only Object is common
        result = ClassUtilities.findLowestCommonSupertypes(I1.class, I2.class);
        assertEquals(1, result.size());
        assertTrue(result.contains(Object.class));
    }
}
