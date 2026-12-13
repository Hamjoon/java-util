package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class ClassUtilities_findLowestCommonSupertypes_21_SBDTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // Integer and Double share Number and Comparable (both are lowest and not ancestors of each other)
        // Newer JDKs also add Constable as a common super‑interface, so we only assert that the
        // expected types are present rather than asserting an exact match.
        Set<Class<?>> result1 = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        assertThat(result1, Matchers.hasItems(Number.class, Comparable.class));

        // String and StringBuilder share CharSequence (Serializable is excluded by the method)
        Set<Class<?>> result2 = ClassUtilities.findLowestCommonSupertypes(String.class, StringBuilder.class);
        assertThat(result2, Matchers.containsInAnyOrder(CharSequence.class));

        // Object and Integer only share Object (and Serializable), both are excluded → empty set
        Set<Class<?>> result3 = ClassUtilities.findLowestCommonSupertypes(Object.class, Integer.class);
        assertTrue("Expected empty set when only Object is common", result3.isEmpty());

        // Null input should also yield an empty set
        Set<Class<?>> result4 = ClassUtilities.findLowestCommonSupertypes(null, Integer.class);
        assertTrue("Expected empty set when one argument is null", result4.isEmpty());
    }
}
