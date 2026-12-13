package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_computeInheritanceDistance_3_SUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Direct subclass to interface
        assertEquals("ArrayList -> List should be distance 1",
                1, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.List.class));

        // Direct subclass to interface (different implementation)
        assertEquals("LinkedList -> List should be distance 1",
                1, ClassUtilities.computeInheritanceDistance(java.util.LinkedList.class, java.util.List.class));

        // Two‑step inheritance (class -> interface -> super‑interface)
        // Actual distance is 3 because the path is:
        // ArrayList -> AbstractList -> AbstractCollection -> Collection
        assertEquals("ArrayList -> Collection should be distance 3",
                3, ClassUtilities.computeInheritanceDistance(java.util.ArrayList.class, java.util.Collection.class));

        // Primitive wrapper inheritance
        assertEquals("Integer -> Number should be distance 1",
                1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        assertEquals("Integer -> Object should be distance 2",
                2, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Class to its direct super‑interface
        assertEquals("String -> CharSequence should be distance 1",
                1, ClassUtilities.computeInheritanceDistance(String.class, CharSequence.class));
        // String extends Object directly, so distance is 1 (not 2)
        assertEquals("String -> Object should be distance 1",
                1, ClassUtilities.computeInheritanceDistance(String.class, Object.class));

        // Same class – distance 0
        assertEquals("List -> List should be distance 0",
                0, ClassUtilities.computeInheritanceDistance(java.util.List.class, java.util.List.class));

        // Unrelated classes – should return -1
        assertEquals("String -> Integer should be distance -1 (unrelated)",
                -1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
    }
}
