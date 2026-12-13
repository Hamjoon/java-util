package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SDTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Integer and Double share Number (class), Comparable (interface), Serializable (interface) and Object (class)
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        assertEquals("Integer & Double should have exactly four lowest common supertypes", 4, result.size());
        assertTrue("Result should contain Number.class", result.contains(Number.class));
        assertTrue("Result should contain Comparable.class", result.contains(Comparable.class));
        assertTrue("Result should contain Serializable.class", result.contains(java.io.Serializable.class));
        assertTrue("Result should contain Object.class", result.contains(Object.class));

        // 2. String and StringBuilder share CharSequence (interface), Serializable (interface) and Object (class)
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypes(String.class, StringBuilder.class);
        assertEquals("String & StringBuilder should have exactly three lowest common supertypes", 3, result2.size());
        assertTrue("Result should contain CharSequence.class", result2.contains(CharSequence.class));
        assertTrue("Result should contain Serializable.class", result2.contains(java.io.Serializable.class));
        assertTrue("Result should contain Object.class", result2.contains(Object.class));

        // 3. Object and Integer share only Object
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypes(Object.class, Integer.class);
        assertEquals("Object & Integer should have exactly one lowest common supertype", 1, result3.size());
        assertTrue("Result should contain Object.class", result3.contains(Object.class));

        // 4. Null input should also yield an empty set
        Set<Class<?>> result4 = ClassUtilities.findLowestCommonSupertypes(null, Integer.class);
        assertTrue("Null input should yield an empty set", result4.isEmpty());
    }
}
