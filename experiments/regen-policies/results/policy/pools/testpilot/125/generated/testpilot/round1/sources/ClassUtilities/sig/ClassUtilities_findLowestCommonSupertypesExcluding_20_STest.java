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
        // Common supertypes of ArrayList and LinkedList are:
        // List, Collection, Iterable, Serializable, Cloneable, and Object.
        // The *lowest* common supertypes are List, Serializable and Cloneable.
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class,
                LinkedList.class,
                Collections.emptySet());

        // Verify the expected lowest common supertypes are present
        assertTrue("Result should contain java.util.List", result.contains(java.util.List.class));
        assertTrue("Result should contain java.io.Serializable", result.contains(java.io.Serializable.class));
        assertTrue("Result should contain java.lang.Cloneable", result.contains(java.lang.Cloneable.class));

        // Verify that higher‑level supertypes are NOT present
        assertFalse("Result should NOT contain java.util.Collection", result.contains(java.util.Collection.class));
        assertFalse("Result should NOT contain java.lang.Iterable", result.contains(java.lang.Iterable.class));
        assertFalse("Result should NOT contain java.lang.Object", result.contains(Object.class));

        // Now test the skip list functionality: exclude Serializable
        Set<Class<?>> skip = new HashSet<>(Arrays.asList(java.io.Serializable.class));
        Set<Class<?>> resultWithSkip = ClassUtilities.findLowestCommonSupertypesExcluding(
                ArrayList.class,
                LinkedList.class,
                skip);

        // Serializable must be excluded, others remain
        assertFalse("Serializable should be excluded by skip list", resultWithSkip.contains(java.io.Serializable.class));
        assertTrue("List should still be present", resultWithSkip.contains(java.util.List.class));
        assertTrue("Cloneable should still be present", resultWithSkip.contains(java.lang.Cloneable.class));
    }
}
