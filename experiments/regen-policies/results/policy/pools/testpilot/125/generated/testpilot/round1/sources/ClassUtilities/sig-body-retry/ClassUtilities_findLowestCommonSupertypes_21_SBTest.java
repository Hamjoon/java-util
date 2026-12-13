package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.LinkedList;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SBTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Different concrete collection types – expect AbstractList, Cloneable and Serializable
        Set<Class<?>> result1 = ClassUtilities.findLowestCommonSupertypes(ArrayList.class, LinkedList.class);
        Set<Class<?>> expected1 = new HashSet<>(Arrays.asList(
                java.util.AbstractList.class,
                java.io.Serializable.class,
                java.lang.Cloneable.class));
        assertEquals("Lowest common supertypes of ArrayList and LinkedList are incorrect", expected1, result1);

        // 2. Unrelated wrapper types – expect Comparable and Serializable
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypes(Integer.class, String.class);
        Set<Class<?>> expected2 = new HashSet<>(Arrays.asList(
                java.lang.Comparable.class,
                java.io.Serializable.class));
        assertEquals("Lowest common supertypes of Integer and String are incorrect", expected2, result2);

        // 3. Same class – expect the class itself
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypes(Integer.class, Integer.class);
        Set<Class<?>> expected3 = new HashSet<>(Arrays.asList(Integer.class));
        assertEquals("Lowest common supertypes of Integer and Integer should be the class itself", expected3, result3);
    }
}
