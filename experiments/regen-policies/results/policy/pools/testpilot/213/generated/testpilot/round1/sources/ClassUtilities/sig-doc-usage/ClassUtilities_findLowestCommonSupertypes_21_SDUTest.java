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
        // Expect exactly Number and Comparable (Object and other ignored)
        assertThat("Numeric common supertypes", numericResult, containsInAnyOrder(Number.class, Comparable.class));
        assertEquals("Exactly two lowest common supertypes expected", 2, numericResult.size());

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
