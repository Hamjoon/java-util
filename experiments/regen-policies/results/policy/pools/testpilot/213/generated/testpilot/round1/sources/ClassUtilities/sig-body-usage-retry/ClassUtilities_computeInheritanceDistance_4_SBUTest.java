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
public class ClassUtilities_computeInheritanceDistance_4_SBUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class => distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct interface implementation => distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Two‑step interface hierarchy (ArrayList -> List -> Collection) => distance 3
        // (ArrayList → AbstractList → AbstractCollection → Collection)
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // Subclass to superclass (Integer -> Number) => distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));

        // Unrelated classes => distance -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));

        // Primitive handling: same primitive => distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));

        // Primitive wrapper vs primitive of same type => distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));

        // Different primitive types => distance -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, Long.class));

        // Null arguments => distance -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
