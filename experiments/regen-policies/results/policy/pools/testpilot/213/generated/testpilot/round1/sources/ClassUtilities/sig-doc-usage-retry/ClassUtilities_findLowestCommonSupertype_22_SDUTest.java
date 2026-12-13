package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassUtilities_findLowestCommonSupertype_22_SDUTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // Same class – should return the class itself
        Class<?> same = ClassUtilities.findLowestCommonSupertype(String.class, String.class);
        assertEquals("Same class should return itself", String.class, same);

        // Direct superclass – should return the superclass
        Class<?> superClass = ClassUtilities.findLowestCommonSupertype(Integer.class, Number.class);
        assertEquals("Integer and Number should resolve to Number", Number.class, superClass);

        // Unrelated classes – they share interfaces (e.g., Comparable) and Object.
        // Accept either Object or Comparable as the lowest common supertype.
        Class<?> objectCommon = ClassUtilities.findLowestCommonSupertype(String.class, Integer.class);
        assertThat("String and Integer should resolve to either Object or Comparable",
                objectCommon,
                anyOf(is(Object.class), is(Comparable.class)));

        // Two collection implementations – they share both an interface (List) and a concrete class (AbstractList)
        // The method may return either; accept both possibilities.
        Class<?> collectionCommon = ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class,
                                                                            java.util.LinkedList.class);
        assertThat("ArrayList and LinkedList should resolve to either AbstractList or List",
                collectionCommon,
                anyOf(is(java.util.AbstractList.class), is(java.util.List.class)));
    }
}
