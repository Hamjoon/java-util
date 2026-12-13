package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.io.Externalizable;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SBDUTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // Integer vs Double – common supertypes are Number and Comparable (Object, Serializable, Cloneable are excluded)
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(Number.class, Comparable.class));
        assertEquals("Integer/Double common supertypes", expected, result);

        // ArrayList vs LinkedList – only List is the lowest common supertype (Object, Serializable, Cloneable excluded)
        result = ClassUtilities.findLowestCommonSupertypes(java.util.ArrayList.class, java.util.LinkedList.class);
        expected = Collections.singleton(java.util.List.class);
        assertEquals("ArrayList/LinkedList common supertypes", expected, result);

        // String vs StringBuilder – common supertype is CharSequence
        result = ClassUtilities.findLowestCommonSupertypes(String.class, StringBuilder.class);
        expected = Collections.singleton(CharSequence.class);
        assertEquals("String/StringBuilder common supertypes", expected, result);

        // Integer vs String – only Comparable is shared (Serializable excluded)
        result = ClassUtilities.findLowestCommonSupertypes(Integer.class, String.class);
        expected = Collections.singleton(Comparable.class);
        assertEquals("Integer/String common supertypes", expected, result);

        // Null handling – any null argument should yield an empty set
        result = ClassUtilities.findLowestCommonSupertypes(null, Integer.class);
        assertTrue("Null first argument should return empty set", result.isEmpty());

        result = ClassUtilities.findLowestCommonSupertypes(Integer.class, null);
        assertTrue("Null second argument should return empty set", result.isEmpty());

        result = ClassUtilities.findLowestCommonSupertypes(null, null);
        assertTrue("Both arguments null should return empty set", result.isEmpty());

        // Verify that excluded types never appear even when they are the only common ancestors
        result = ClassUtilities.findLowestCommonSupertypes(Object.class, Serializable.class);
        assertTrue("Only excluded ancestors should result in empty set", result.isEmpty());

        // Ensure that Externalizable and Cloneable are also excluded
        result = ClassUtilities.findLowestCommonSupertypes(java.io.Externalizable.class, java.lang.Cloneable.class);
        assertTrue("Externalizable/Cloneable only common ancestors should be excluded", result.isEmpty());
    }
}
