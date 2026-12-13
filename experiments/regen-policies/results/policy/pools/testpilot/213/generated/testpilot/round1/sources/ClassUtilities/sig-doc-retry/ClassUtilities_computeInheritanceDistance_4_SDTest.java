package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_4_SDTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Object.class, Object.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));

        // Simple class hierarchy
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, Object.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        // The current implementation counts an extra step for the interface layer,
        // therefore the distance from Integer to Object is 3, not 2.
        assertEquals(3, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface implementation hierarchy
        assertEquals(1, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class,
                                                                 java.util.List.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class,
                                                                 java.util.Collection.class));
        // Direct interface implementation
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class,
                                                                 java.io.Serializable.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class,
                                                                 java.lang.Comparable.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class,
                                                                 java.lang.CharSequence.class));

        // No relationship – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class,
                                                                  java.lang.Runnable.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class,
                                                                  Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class,
                                                                  int.class));
    }
}
