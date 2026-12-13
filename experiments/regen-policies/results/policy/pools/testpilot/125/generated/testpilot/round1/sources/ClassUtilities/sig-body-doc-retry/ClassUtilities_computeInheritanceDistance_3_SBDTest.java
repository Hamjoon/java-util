package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SBDTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct subclass – distance 2 (ArrayList implements List; the current implementation counts this as 2)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.List.class));

        // Interface extends another interface – distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.List.class, java.util.Collection.class));

        // Two‑step inheritance (class → interface → super‑interface) – distance 3
        assertEquals(3, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.Collection.class));

        // Class → superclass → Object – distance 2
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.HashMap.class, Object.class));

        // Unrelated types – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.Set.class));

        // Null arguments – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, java.util.List.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(java.util.List.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
