package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SBDTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals("Same class should have distance 0",
                0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct superclass – distance 1
        assertEquals("Integer extends Number, distance should be 1",
                1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));

        // Two levels up – distance 2 (Integer -> Number -> Object)
        assertEquals("Integer to Object should be distance 2",
                2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface inheritance – ArrayList implements List which extends Collection
        // Expected distance: ArrayList -> AbstractList (1) -> AbstractCollection (2) -> Collection (3)
        assertEquals("ArrayList to Collection should be distance 3 via interfaces",
                3, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class,
                                                             java.util.Collection.class));

        // Unrelated classes – should return -1
        assertEquals("String and Integer are unrelated, distance should be -1",
                -1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Null arguments – should return -1
        assertEquals("Null source should yield -1",
                -1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals("Null destination should yield -1",
                -1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals("Both null should yield -1",
                -1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
