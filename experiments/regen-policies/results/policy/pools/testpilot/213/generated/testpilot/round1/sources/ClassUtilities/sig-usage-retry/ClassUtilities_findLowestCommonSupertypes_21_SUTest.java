package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SUTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Two concrete List implementations – the only lowest common supertype should be java.util.AbstractList
        Set<Class<?>> listResult = ClassUtilities.findLowestCommonSupertypes(java.util.ArrayList.class,
                                                                            java.util.LinkedList.class);
        assertEquals("Expected exactly one lowest common supertype for ArrayList & LinkedList", 1, listResult.size());
        assertTrue("AbstractList should be the lowest common supertype",
                listResult.contains(java.util.AbstractList.class));

        // 2. Two numeric wrapper classes – Number, Comparable and Serializable are all lowest common supertypes
        Set<Class<?>> numberResult = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        assertEquals("Expected three lowest common supertypes for Integer & Double", 3, numberResult.size());
        assertTrue("Number should be a lowest common supertype", numberResult.contains(Number.class));
        assertTrue("Comparable should be a lowest common supertype", numberResult.contains(Comparable.class));
        assertTrue("Serializable should be a lowest common supertype", numberResult.contains(java.io.Serializable.class));

        // 3. Identical classes – the class itself should be the only lowest common supertype
        Set<Class<?>> sameResult = ClassUtilities.findLowestCommonSupertypes(String.class, String.class);
        assertEquals("Expected exactly one lowest common supertype for identical classes", 1, sameResult.size());
        assertTrue("String should be the lowest common supertype of itself", sameResult.contains(String.class));
    }
}
