package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.AbstractList;
import java.util.List;
import java.util.Collection;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SDTest {

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Two concrete list implementations – lowest common supertypes should be
        //    AbstractList, List and Collection (the method returns all lowest
        //    supertypes that are not sub‑types of each other).
        Set<Class<?>> result1 = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class,
                LinkedList.class,
                Collections.emptySet());

        assertEquals("Expected three lowest common supertypes (AbstractList, List, Collection)",
                3, result1.size());
        assertTrue("AbstractList should be among the lowest common supertypes",
                result1.contains(AbstractList.class));
        assertTrue("List should be among the lowest common supertypes",
                result1.contains(List.class));
        assertTrue("Collection should be among the lowest common supertypes",
                result1.contains(Collection.class));

        // 2. Exclude the previously found lowest supertype – next lowest should be List
        Set<Class<?>> excludeAbstract = new HashSet<>();
        excludeAbstract.add(AbstractList.class);
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class,
                LinkedList.class,
                excludeAbstract);

        assertEquals("After excluding AbstractList, only List should remain as the lowest common supertype",
                1, result2.size());
        assertTrue("List should be the remaining lowest common supertype",
                result2.contains(List.class));

        // 3. Two unrelated interfaces – only Object is common
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypesExcluding(
                Runnable.class,
                Callable.class,
                Collections.emptySet());

        assertEquals("Only Object should be common between Runnable and Callable",
                1, result3.size());
        assertTrue("Object should be the common supertype",
                result3.contains(Object.class));

        // 4. Exclude Object – result should be empty
        Set<Class<?>> excludeObject = new HashSet<>();
        excludeObject.add(Object.class);
        Set<Class<?>> result4 = ClassUtilities.findLowestCommonSupertypesExcluding(
                Runnable.class,
                Callable.class,
                excludeObject);

        assertTrue("Excluding Object should yield an empty set", result4.isEmpty());

        // 5. Null handling – any null argument should produce an empty set
        Set<Class<?>> result5 = ClassUtilities.findLowestCommonSupertypesExcluding(
                null,
                ArrayList.class,
                Collections.emptySet());
        assertTrue("Null as one of the classes should result in an empty set", result5.isEmpty());

        Set<Class<?>> result6 = ClassUtilities.findLowestCommonSupertypesExcluding(
                null,
                null,
                Collections.emptySet());
        assertTrue("Both classes null should also result in an empty set", result6.isEmpty());
    }
}
