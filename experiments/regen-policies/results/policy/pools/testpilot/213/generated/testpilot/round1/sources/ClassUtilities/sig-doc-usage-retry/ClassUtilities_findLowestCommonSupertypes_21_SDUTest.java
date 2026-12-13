package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SDUTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // Case 1: Two numeric wrapper classes share Number and Comparable (raw type)
        Set<Class<?>> numericResult = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        assertNotNull("Result should not be null", numericResult);

        // They must contain at least Number and raw Comparable
        assertThat("Numeric common supertypes must contain Number",
                numericResult, hasItem(Number.class));
        assertThat("Numeric common supertypes must contain raw Comparable",
                numericResult, hasItem(Comparable.class));

        // Object (and its sub‑interfaces) must be excluded
        assertThat("Result must not contain Object", numericResult, not(hasItem(Object.class)));

        // There may be additional common interfaces (e.g., Constable, Serializable) depending on JDK version,
        // so we only assert that the size is at least 2.
        assertTrue("Result should contain at least two lowest common supertypes", numericResult.size() >= 2);

        // Case 2: Classes that only share Object (which is excluded) should yield an empty set
        Set<Class<?>> unrelatedResult = ClassUtilities.findLowestCommonSupertypes(String.class, Thread.class);
        assertNotNull("Result should not be null", unrelatedResult);
        assertTrue("Only Object is common, so set must be empty", unrelatedResult.isEmpty());

        // Case 3: Null arguments should also produce an empty set
        Set<Class<?>> nullResult = ClassUtilities.findLowestCommonSupertypes(null, Integer.class);
        assertNotNull("Result should not be null when one argument is null", nullResult);
        assertTrue("Result must be empty when either argument is null", nullResult.isEmpty());

        Set<Class<?>> bothNullResult = ClassUtilities.findLowestCommonSupertypes(null, null);
        assertNotNull("Result should not be null when both arguments are null", bothNullResult);
        assertTrue("Result must be empty when both arguments are null", bothNullResult.isEmpty());
    }
}
