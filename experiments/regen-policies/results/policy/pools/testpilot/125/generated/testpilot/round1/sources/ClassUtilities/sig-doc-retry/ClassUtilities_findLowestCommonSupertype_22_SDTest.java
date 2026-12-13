package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertype_22_SDTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class – should return the class itself
        assertEquals(String.class,
                ClassUtilities.findLowestCommonSupertype(String.class, String.class));

        // Subclass / superclass – should return the superclass
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Number.class));

        // Unrelated concrete classes – they share java.lang.constant.Constable
        // (both String and Integer implement this interface)
        assertEquals(java.lang.constant.Constable.class,
                ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));

        // Two collection implementations that share a concrete superclass
        // ArrayList and LinkedList both extend java.util.AbstractList
        assertEquals(java.util.AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class,
                                                         java.util.LinkedList.class));

        // Two interfaces that share a common super‑interface
        // List extends Collection, so the most specific common supertype is Collection
        assertEquals(java.util.Collection.class,
                ClassUtilities.findLowestCommonSupertype(java.util.List.class,
                                                         java.util.Collection.class));
    }
}
