package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_4_SBTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct subclass → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));

        // Two levels up (Integer → Number → Object) → distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Unrelated classes → distance -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Primitive same type → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));

        // Primitive different types → distance -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));

        // Primitive source, wrapper destination (implementation treats primitive and wrapper as equivalent)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));

        // Null arguments → distance -1 (as per current implementation)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
