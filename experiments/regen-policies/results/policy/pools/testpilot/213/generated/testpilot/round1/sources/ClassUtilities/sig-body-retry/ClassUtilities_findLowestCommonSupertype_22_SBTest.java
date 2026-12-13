package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertype_22_SBTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class – should return the class itself
        assertEquals(String.class,
                ClassUtilities.findLowestCommonSupertype(String.class, String.class));

        // Direct common superclass (Number) for two numeric wrapper types
        assertEquals(Number.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, Double.class));

        // Only Object is common for unrelated classes, but Integer and String share Comparable
        assertEquals(Comparable.class,
                ClassUtilities.findLowestCommonSupertype(Integer.class, String.class));

        // Two collection implementations – the most specific common superclass is AbstractList
        assertEquals(java.util.AbstractList.class,
                ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class, java.util.LinkedList.class));

        // Another unrelated pair – again only Object is common
        assertEquals(Object.class,
                ClassUtilities.findLowestCommonSupertype(Thread.class, java.io.File.class));
    }
}
