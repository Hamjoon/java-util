package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_SDTest {

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // 1. Simple case: TreeSet vs HashSet, skip Object -> only AbstractSet should remain
        Set<Class<?>> skipObject = Collections.singleton(Object.class);
        Set<Class<?>> result1 = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.util.TreeSet.class,
                java.util.HashSet.class,
                skipObject);
        assertThat("TreeSet/HashSet lowest common supertypes (skip Object)",
                result1, containsInAnyOrder(java.util.AbstractSet.class));

        // 2. Two unrelated wrapper classes: String vs Integer.
        //    Common supertypes are Serializable and Comparable (both are interfaces, neither extends the other)
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.lang.String.class,
                java.lang.Integer.class,
                Collections.emptySet());
        assertThat("String/Integer common lowest supertypes",
                result2, containsInAnyOrder(java.io.Serializable.class, java.lang.Comparable.class));

        // 3. Skip one of the common interfaces -> only the other should remain
        Set<Class<?>> skipSerializable = Collections.singleton(java.io.Serializable.class);
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.lang.String.class,
                java.lang.Integer.class,
                skipSerializable);
        assertThat("String/Integer after skipping Serializable",
                result3, contains(java.lang.Comparable.class));

        // 4. Skip both common interfaces -> result should be empty
        Set<Class<?>> skipBoth = new HashSet<>(Arrays.asList(java.io.Serializable.class, java.lang.Comparable.class));
        Set<Class<?>> result4 = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.lang.String.class,
                java.lang.Integer.class,
                skipBoth);
        assertTrue("Result should be empty when all common supertypes are skipped", result4.isEmpty());

        // 5. Null arguments should yield an empty set (method is expected to be null‑safe)
        Set<Class<?>> result5 = ClassUtilities.findLowestCommonSupertypesExcluding(
                null,
                java.util.ArrayList.class,
                Collections.emptySet());
        assertTrue("Null first argument should produce empty result", result5.isEmpty());

        Set<Class<?>> result6 = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.util.LinkedList.class,
                null,
                Collections.emptySet());
        assertTrue("Null second argument should produce empty result", result6.isEmpty());

        Set<Class<?>> result7 = ClassUtilities.findLowestCommonSupertypesExcluding(
                null,
                null,
                Collections.emptySet());
        assertTrue("Both arguments null should produce empty result", result7.isEmpty());
    }
}
