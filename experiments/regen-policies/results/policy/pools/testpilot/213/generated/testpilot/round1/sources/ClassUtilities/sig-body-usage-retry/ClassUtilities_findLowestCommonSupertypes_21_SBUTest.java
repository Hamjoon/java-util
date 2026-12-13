package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SBUTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Two List implementations – the lowest common supertype should be AbstractList
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(ArrayList.class, LinkedList.class);
        Set<Class<?>> expected = Collections.singleton(AbstractList.class);
        assertEquals("ArrayList vs LinkedList should have AbstractList as the only lowest common supertype",
                expected, result);

        // 2. Two Number subclasses – the lowest common supertypes should be Number and Comparable
        result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        expected = new HashSet<>(Arrays.asList(Number.class, Comparable.class));
        assertEquals("Integer vs Double should have Number and Comparable as the lowest common supertypes",
                expected, result);

        // 3. Unrelated classes that share generic interfaces – String and Integer both implement Comparable and Serializable
        result = ClassUtilities.findLowestCommonSupertypes(String.class, Integer.class);
        expected = new HashSet<>(Arrays.asList(Comparable.class, Serializable.class));
        assertEquals("String vs Integer should have Comparable and Serializable as the lowest common supertypes",
                expected, result);

        // 4. Two Set implementations – the lowest common supertypes should be AbstractSet, Cloneable and Serializable
        result = ClassUtilities.findLowestCommonSupertypes(HashSet.class, TreeSet.class);
        expected = new HashSet<>(Arrays.asList(AbstractSet.class, Cloneable.class, Serializable.class));
        assertEquals("HashSet vs TreeSet should have AbstractSet, Cloneable and Serializable as the lowest common supertypes",
                expected, result);

        // 5. Same class – the lowest common supertype should be the class itself
        result = ClassUtilities.findLowestCommonSupertypes(HashSet.class, HashSet.class);
        expected = Collections.singleton(HashSet.class);
        assertEquals("Same class (HashSet) should return HashSet as the lowest common supertype",
                expected, result);
    }
}
