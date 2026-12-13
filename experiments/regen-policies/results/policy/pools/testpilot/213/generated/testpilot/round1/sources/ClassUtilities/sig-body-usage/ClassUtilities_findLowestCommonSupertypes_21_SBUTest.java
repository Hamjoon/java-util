package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.io.Serializable;
import java.util.*;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SBUTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Two List implementations – the lowest common supertype should be List
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(ArrayList.class, LinkedList.class);
        Set<Class<?>> expected = Collections.singleton(List.class);
        assertEquals("ArrayList vs LinkedList should have List as the only lowest common supertype", expected, result);

        // 2. Two Number subclasses – the lowest common supertype should be Number
        result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        expected = Collections.singleton(Number.class);
        assertEquals("Integer vs Double should have Number as the only lowest common supertype", expected, result);

        // 3. Unrelated classes that share a generic interface – String and Integer both implement Comparable
        result = ClassUtilities.findLowestCommonSupertypes(String.class, Integer.class);
        expected = Collections.singleton(Comparable.class);
        assertEquals("String vs Integer should have Comparable as the only lowest common supertype", expected, result);

        // 4. Two Set implementations – the lowest common supertype should be Set
        result = ClassUtilities.findLowestCommonSupertypes(HashSet.class, TreeSet.class);
        expected = Collections.singleton(Set.class);
        assertEquals("HashSet vs TreeSet should have Set as the only lowest common supertype", expected, result);

        // 5. Same class – the lowest common supertype should be the class itself (excluding Object‑related exclusions)
        result = ClassUtilities.findLowestCommonSupertypes(HashSet.class, HashSet.class);
        expected = Collections.singleton(Set.class); // HashSet directly implements Set
        assertEquals("Same class (HashSet) should return Set as the lowest common supertype", expected, result);
    }
}
