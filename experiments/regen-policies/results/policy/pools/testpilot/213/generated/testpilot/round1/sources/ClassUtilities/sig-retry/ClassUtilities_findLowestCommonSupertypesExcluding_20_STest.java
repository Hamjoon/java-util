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
        // Scenario 1: No exclusions – the lowest common supertypes of ArrayList and LinkedList
        // should include java.util.List (the most specific common interface) but may also include
        // other unrelated interfaces such as java.io.Serializable and java.lang.Cloneable.
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.util.ArrayList.class,
                java.util.LinkedList.class,
                Collections.emptySet());

        assertNotNull("Result should not be null", result);
        assertTrue("Result should contain java.util.List as one of the lowest common supertypes",
                result.contains(java.util.List.class));

        // Scenario 2: Exclude List – the next lowest common supertypes should include
        // java.util.Collection (the next most specific common interface) and still may include
        // other unrelated interfaces such as Serializable and Cloneable.
        Set<Class<?>> excluded = new HashSet<>(Arrays.asList(java.util.List.class));
        Set<Class<?>> resultWithExclusion = ClassUtilities.findLowestCommonSupertypesExcluding(
                java.util.ArrayList.class,
                java.util.LinkedList.class,
                excluded);

        assertNotNull("Result with exclusion should not be null", resultWithExclusion);
        assertTrue("Result should contain java.util.Collection after List is excluded",
                resultWithExclusion.contains(java.util.Collection.class));
        assertFalse("Result should not contain java.util.List after it is excluded",
                resultWithExclusion.contains(java.util.List.class));
    }
}
