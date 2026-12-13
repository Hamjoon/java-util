package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_STest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class → distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct subclass / direct interface implementation → distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.List.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.HashMap.class, java.util.Map.class));

        // Two levels up in the class hierarchy → distance 2
        // (Integer → Number → Object)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Three levels up in the class hierarchy → distance 3
        // (ArrayList → AbstractList → AbstractCollection → Object)
        assertEquals(3, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, Object.class));

        // Interface implemented indirectly (ArrayList implements List which extends Collection)
        // Minimal distance is 2: ArrayList → List → Collection
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.Collection.class));

        // Unrelated classes → distance -1 (method returns -1 when destination is not assignable from source)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Number.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Number.class, java.util.List.class));

        // Null arguments → distance -1 (method treats null as non‑assignable)
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
