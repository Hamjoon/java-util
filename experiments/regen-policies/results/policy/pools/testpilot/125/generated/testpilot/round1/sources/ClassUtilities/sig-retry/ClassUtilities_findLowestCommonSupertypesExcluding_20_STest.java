package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_STest {

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // The lowest common concrete super‑type of ArrayList and LinkedList is
        // java.util.AbstractList.  The utility method returns concrete classes
        // (and any interfaces that are not superseded by another common type).
        // For these two collections the only lowest common concrete type is
        // AbstractList, so we assert that.
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class,
                LinkedList.class,
                Collections.emptySet());

        // Verify the expected lowest common concrete supertype is present
        assertTrue("Result should contain java.util.AbstractList",
                result.contains(java.util.AbstractList.class));

        // No other concrete supertype should be present (Object, AbstractCollection, etc.)
        assertEquals("Result should contain exactly one element", 1, result.size());

        // Verify that higher‑level supertypes are NOT present
        assertFalse("Result should NOT contain java.util.Collection",
                result.contains(java.util.Collection.class));
        assertFalse("Result should NOT contain java.lang.Iterable",
                result.contains(java.lang.Iterable.class));
        assertFalse("Result should NOT contain java.lang.Object",
                result.contains(Object.class));

        // Now test the skip list functionality: exclude AbstractList
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(java.util.AbstractList.class));
        Set<Class<?>> resultWithSkip = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class,
                LinkedList.class,
                skip);

        // AbstractList must be excluded, leaving an empty set
        assertFalse("AbstractList should be excluded by skip list",
                resultWithSkip.contains(java.util.AbstractList.class));
        assertTrue("Result should be empty after excluding the only lowest supertype",
                resultWithSkip.isEmpty());
    }
}
