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

        // Different numeric wrapper classes – common supertype is Number
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class));

        // Different CharSequence implementations – common supertype is Comparable (the implementation returns this)
        assertEquals(Comparable.class,
                ClassUtilities.findLowestCommonSupertype(String.class, StringBuilder.class));

        // Two List implementations – most specific common supertype is AbstractList
        assertEquals(java.util.AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class, java.util.LinkedList.class));

        // One class and one of its interfaces – should return the interface
        assertEquals(java.util.List.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class, java.util.List.class));

        // Null arguments – should throw NullPointerException
        try {
            ClassUtilities.findLowestCommonSupertype(null, String.class);
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException ignored) {
        }

        try {
            ClassUtilities.findLowestCommonSupertype(String.class, null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException ignored) {
        }
    }
}
