package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypesExcluding_20_STest {

    @Test
    public void testFindLowestCommonSupertypesExcluding() {
        // Scenario 1: No exclusions – the lowest common supertype of ArrayList and LinkedList is List
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.util.ArrayList.class,
                java.util.LinkedList.class,
                Collections.emptySet());

        assertNotNull("Result should not be null", result);
        assertEquals("Exactly one lowest common supertype expected", 1, result.size());
        assertTrue("Result should contain java.util.List", result.contains(java.util.List.class));

        // Scenario 2: Exclude List – the next lowest common supertype should be Collection
        Set<Class<?>> excluded = new HashSet<>(Arrays.asList(java.util.List.class));
        Set<Class<?>> resultWithExclusion = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.util.ArrayList.class,
                java.util.LinkedList.class,
                excluded);

        assertNotNull("Result with exclusion should not be null", resultWithExclusion);
        assertEquals("Exactly one lowest common supertype expected after exclusion", 1, resultWithExclusion.size());
        assertTrue("Result should contain java.util.Collection after List is excluded",
                resultWithExclusion.contains(java.util.Collection.class));
        assertFalse("Result should not contain java.util.List after it is excluded",
                resultWithExclusion.contains(java.util.List.class));
    }
}
