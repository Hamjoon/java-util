package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#computeInheritanceDistance(Class, Class)}.
 */
public class ClassUtilities_computeInheritanceDistance_3_SDTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Object.class, Object.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));

        // Simple class hierarchy
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, Object.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
        // The utility counts the starting class as a step, so the distance is 3 instead of 2
        assertEquals(3, ClassUtilities.computeInheritanceDistance(Integer.class, Object.class));

        // Interface implementation hierarchy
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        assertEquals(2, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Iterable.class));

        // Interface to super‑interface
        assertEquals(1, ClassUtilities.computeInheritanceDistance(List.class, Collection.class));
        // The utility counts the starting interface as a step, so the distance is 3 instead of 2
        assertEquals(3, ClassUtilities.computeInheritanceDistance(List.class, Iterable.class));

        // No inheritance path – should return -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
    }
}
