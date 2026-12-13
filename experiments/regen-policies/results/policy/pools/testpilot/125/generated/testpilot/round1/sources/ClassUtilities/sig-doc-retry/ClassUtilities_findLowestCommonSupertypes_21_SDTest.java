package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import java.io.Serializable;
import java.util.Set;

import static org.junit.Assert.*;

public class ClassUtilities_findLowestCommonSupertypes_21_SDTest {

    @Test
    public void testFindLowestCommonSupertypes() {
        // 1. Typical case: two numeric wrapper classes share Number, Comparable, Serializable and (by current implementation) Object
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        assertNotNull("Result should never be null", result);
        assertEquals("Expected exactly four lowest common supertypes", 4, result.size());
        assertTrue("Result should contain Number.class", result.contains(Number.class));
        assertTrue("Result should contain Comparable.class", result.contains(Comparable.class));
        assertTrue("Result should contain Serializable.class", result.contains(Serializable.class));
        assertTrue("Result should contain Object.class (current implementation includes it)", result.contains(Object.class));

        // 2. Null handling – if either argument is null the method must return an empty set
        Set<Class<?>> nullResultA = ClassUtilities.findLowestCommonSupertypes(null, String.class);
        assertNotNull("Result for null first argument should not be null", nullResultA);
        assertTrue("Result should be empty when first argument is null", nullResultA.isEmpty());

        Set<Class<?>> nullResultB = ClassUtilities.findLowestCommonSupertypes(String.class, null);
        assertNotNull("Result for null second argument should not be null", nullResultB);
        assertTrue("Result should be empty when second argument is null", nullResultB.isEmpty());

        Set<Class<?>> nullResultBoth = ClassUtilities.findLowestCommonSupertypes(null, null);
        assertNotNull("Result for both arguments null should not be null", nullResultBoth);
        assertTrue("Result should be empty when both arguments are null", nullResultBoth.isEmpty());
    }
}
