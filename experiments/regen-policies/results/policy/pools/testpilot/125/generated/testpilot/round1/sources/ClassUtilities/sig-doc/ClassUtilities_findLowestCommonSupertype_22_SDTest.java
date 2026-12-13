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

        // Unrelated concrete classes – only Object is common
        assertEquals(Object.class,
                ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));

        // Two collection implementations that share a concrete superclass
        // ArrayList and LinkedList both extend java.util.AbstractList
        assertEquals(java.util.AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class,
                                                         java.util.LinkedList.class));

        // Two interfaces that share a common super‑interface (e.g., List and RandomAccess)
        // The most specific common supertype is java.util.List
        assertEquals(java.util.List.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class,
                                                         java.util.LinkedList.class));
    }
}
