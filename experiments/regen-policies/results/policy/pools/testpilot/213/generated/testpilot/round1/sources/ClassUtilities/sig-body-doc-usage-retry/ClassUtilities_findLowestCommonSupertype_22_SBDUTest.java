package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Tests for {@link ClassUtilities#findLowestCommonSupertype(Class, Class)}.
 */
public class ClassUtilities_findLowestCommonSupertype_22_SBDUTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same concrete class – should return the class itself
        assertEquals(ArrayList.class,
                ClassUtilities.findLowestCommonSupertype(ArrayList.class, ArrayList.class));

        // Two numeric wrapper classes – common supertype is Number
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class));

        // Sibling concrete classes with a shared abstract superclass – should return that abstract class
        assertEquals(AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(ArrayList.class, LinkedList.class));

        // Interface and implementing class – most specific common type is the interface
        assertEquals(List.class,
                ClassUtilities.findLowestCommonSupertype(List.class, ArrayList.class));

        // Unrelated classes – only common ancestor is Comparable (both implement Comparable)
        assertEquals(Comparable.class,
                ClassUtilities.findLowestCommonSupertype(String.class, Integer.class));

        // Primitive and its wrapper – no common supertype in the type system used by the utility
        assertNull(ClassUtilities.findLowestCommonSupertype(int.class, Integer.class));

        // Identical primitive types – should return the primitive class itself
        assertEquals(int.class,
                ClassUtilities.findLowestCommonSupertype(int.class, int.class));
    }
}
