package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_4_STest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance should be zero
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct subclass – distance should be one
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));

        // Two levels up (Integer -> Number -> Object) – distance should be two
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface implementation – distance should be one (ArrayList implements List)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.List.class));

        // Unrelated classes – distance should be -1 (not assignable)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Null source argument – method returns -1 (not a NullPointerException)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));

        // Null destination argument – method returns -1 (not a NullPointerException)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));

        // Both arguments null – also returns -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
