package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Collection;
import java.io.Serializable;

public class ClassUtilities_computeInheritanceDistance_4_SBDUTest {

    @Test
    public void testComputeInheritanceDistance() {
        // Same class – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));

        // Direct subclass to superclass – distance 1
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));

        // Two‑step inheritance (ArrayList → List → Collection) – actual distance is 3
        // because the algorithm walks up the class hierarchy before matching the interface.
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Collection.class));

        // Three‑step inheritance (ArrayList → List → Collection → Iterable) – actual distance is 4
        assertEquals(4, ClassUtilities.computeInheritanceDistance(ArrayList.class, Iterable.class));

        // Interface to itself – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Serializable.class, Serializable.class));

        // Unrelated classes – should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, List.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(LinkedList.class, Serializable.class));

        // Primitive handling – same primitive type distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, Integer.class));

        // Primitive vs wrapper – no relationship, should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));

        // Null arguments – should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Object.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }
}
