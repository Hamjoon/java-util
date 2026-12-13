package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SBDTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance should be 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Object.class, Object.class));

        // Direct superclass
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));

        // Two steps up the hierarchy
        assertEquals(2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface implemented via a superclass (ArrayList -> AbstractList -> List)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.List.class));

        // Interface two steps away (ArrayList -> AbstractList -> AbstractCollection -> Collection)
        assertEquals(3, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.Collection.class));

        // Superclass chain three steps (ArrayList -> AbstractList -> AbstractCollection -> Object)
        assertEquals(3, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, Object.class));

        // Direct interface implementation via a superclass (HashMap -> AbstractMap -> Map)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.HashMap.class, java.util.Map.class));

        // No relationship – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(java.util.HashMap.class, java.util.Collection.class));
    }
}
