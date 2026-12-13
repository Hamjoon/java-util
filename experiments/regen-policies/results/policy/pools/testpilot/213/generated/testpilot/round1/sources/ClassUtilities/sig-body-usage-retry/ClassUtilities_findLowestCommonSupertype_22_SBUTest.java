package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class ClassUtilities_findLowestCommonSupertype_22_SBUTest {

    @Test
    public void testFindLowestCommonSupertype() {
        // 1. Two concrete collection classes that share several lowest common supertypes
        Class<?> result1 = ClassUtilities.findLowestCommonSupertype(java.util.ArrayList.class,
                                                                   java.util.LinkedList.class);
        Set<Class<?>> expected1 = new HashSet<>(Arrays.asList(
                java.util.AbstractList.class,
                java.io.Serializable.class,
                java.lang.Cloneable.class));
        assertThat("Result should be one of the expected lowest common supertypes",
                result1, isIn(expected1));

        // 2. Two unrelated final classes – they share Serializable and Comparable
        Class<?> result2 = ClassUtilities.findLowestCommonSupertype(String.class, Integer.class);
        Set<Class<?>> expected2 = new HashSet<>(Arrays.asList(
                java.io.Serializable.class,
                java.lang.Comparable.class));
        assertThat("Result should be one of the common supertypes (Serializable or Comparable)",
                result2, isIn(expected2));

        // 3. One class is a subclass of the other – the subclass itself is the lowest common supertype
        Class<?> result3 = ClassUtilities.findLowestCommonSupertype(Number.class, java.math.BigDecimal.class);
        assertEquals("When one class extends the other, the subclass is the lowest common supertype",
                java.math.BigDecimal.class, result3);
    }
}
