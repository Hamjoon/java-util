package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertype_22_SUTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class – should return the class itself
        assertEquals(String.class,
                ClassUtilities.findLowestCommonSupertype(String.class, String.class));

        // Subclass / superclass – should return the superclass
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Number.class));

        // Unrelated concrete classes – they share java.lang.Comparable, so that is the lowest common supertype
        assertEquals(Comparable.class,
                ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));

        // Class and an interface it implements – should return the interface
        assertEquals(java.util.List.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class, java.util.List.class));

        // Two interfaces with a common ancestor interface – should return the most specific common interface
        assertEquals(java.util.Collection.class,
                ClassUtilities.findLowestCommonSupertype(java.util.List.class, java.util.Set.class));

        // Two concrete classes that share a non‑Object superclass – should return that superclass
        assertEquals(java.util.AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class, java.util.LinkedList.class));
    }
}
