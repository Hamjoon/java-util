package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SDTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Integer and Double share Number (class) and Comparable (interface)
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        assertEquals("Integer & Double should have exactly two lowest common supertypes", 2, result.size());
        assertTrue("Result should contain Number.class", result.contains(Number.class));
        assertTrue("Result should contain Comparable.class", result.contains(Comparable.class));

        // 2. String and StringBuilder share CharSequence (interface); Serializable is excluded
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypes(String.class, StringBuilder.class);
        assertEquals("String & StringBuilder should have exactly one lowest common supertype", 1, result2.size());
        assertTrue("Result should contain CharSequence.class", result2.contains(CharSequence.class));

        // 3. Object and Integer share only Object, which is excluded → empty set
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypes(Object.class, Integer.class);
        assertTrue("Object & Integer should yield an empty set", result3.isEmpty());

        // 4. Null input should also yield an empty set
        Set<Class<?>> result4 = ClassUtilities.findLowestCommonSupertypes(null, Integer.class);
        assertTrue("Null input should yield an empty set", result4.isEmpty());
    }
}
