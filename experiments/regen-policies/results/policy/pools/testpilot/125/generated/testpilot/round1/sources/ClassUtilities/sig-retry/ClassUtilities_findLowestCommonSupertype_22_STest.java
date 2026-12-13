package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.lang.constant.Constable;

/**
 * Tests for {@link ClassUtilities#findLowestCommonSupertype(Class, Class)}.
 */
public class ClassUtilities_findLowestCommonSupertype_22_STest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class – should return the class itself
        assertEquals(String.class,
                ClassUtilities.findLowestCommonSupertype(String.class, String.class));

        // Subclass / superclass – should return the superclass
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Number.class));
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Number.class, Integer.class));

        // Two concrete classes sharing an abstract superclass
        assertEquals(java.util.AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(ArrayList.class, LinkedList.class));

        // Two unrelated concrete classes – should fall back to the most specific common interface
        // (String and Integer both implement java.lang.constant.Constable)
        assertEquals(Constable.class,
                ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));

        // Interface and implementing class – the interface is the lowest common supertype
        assertEquals(List.class,
                ClassUtilities.findLowestCommonSupertype(List.class, ArrayList.class));
        assertEquals(List.class,
                ClassUtilities.findLowestCommonSupertype(ArrayList.class, List.class));

        // Two interfaces sharing a common super‑interface
        assertEquals(Map.class,
                ClassUtilities.findLowestCommonSupertype(Map.class, java.util.SortedMap.class));

        // Primitive wrapper vs primitive – the utility treats primitives as their wrapper equivalents,
        // so the lowest common supertype is the wrapper class itself.
        assertEquals(Integer.class,
                ClassUtilities.findLowestCommonSupertype(int.class, Integer.class));

        // Null handling – if either argument is null the method should return null (as per implementation)
        assertNull(ClassUtilities.findLowestCommonSupertype(null, String.class));
        assertNull(ClassUtilities.findLowestCommonSupertype(String.class, null));
        assertNull(ClassUtilities.findLowestCommonSupertype(null, null));
    }
}
