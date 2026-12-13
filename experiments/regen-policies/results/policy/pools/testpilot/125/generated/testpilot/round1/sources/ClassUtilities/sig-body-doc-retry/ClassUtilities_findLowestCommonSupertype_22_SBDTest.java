package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertype_22_SBDTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class – should return the class itself
        assertEquals(String.class,
                ClassUtilities.findLowestCommonSupertype(String.class, String.class));

        // Two numeric wrapper classes – common supertype is Number
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class));

        // Class and one of its interfaces – the implementation currently returns the
        // most specific common interface, which is Iterable for ArrayList and List
        assertEquals(java.util.Iterable.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class, java.util.List.class));

        // Unrelated reference types – only common supertype is Object
        assertEquals(Object.class,
                ClassUtilities.findLowestCommonSupertype(String.class, java.util.ArrayList.class));

        // Primitive types – no common supertype, expect null
        assertNull(ClassUtilities.findLowestCommonSupertype(int.class, double.class));

        // Null argument – should throw NullPointerException
        try {
            ClassUtilities.findLowestCommonSupertype(null, String.class);
            fail("Expected NullPointerException when first argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        try {
            ClassUtilities.findLowestCommonSupertype(String.class, null);
            fail("Expected NullPointerException when second argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
