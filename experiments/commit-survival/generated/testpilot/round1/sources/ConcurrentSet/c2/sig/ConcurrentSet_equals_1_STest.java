package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class ConcurrentSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Two ConcurrentSet instances with the same elements (different insertion order) must be equal
        ConcurrentSet<String> setA = new ConcurrentSet<>();
        setA.add("alpha");
        setA.add("beta");

        ConcurrentSet<String> setB = new ConcurrentSet<>();
        setB.add("beta");
        setB.add("alpha");

        assertTrue("ConcurrentSets with identical contents should be equal", setA.equals(setB));
        assertTrue("Equality should be symmetric", setB.equals(setA));

        // A ConcurrentSet should be equal to any other Set implementation with the same elements
        Set<String> hashSet = new HashSet<>();
        hashSet.add("alpha");
        hashSet.add("beta");
        assertTrue("ConcurrentSet should equal a HashSet with the same elements", setA.equals(hashSet));
        assertTrue("HashSet should equal a ConcurrentSet with the same elements", hashSet.equals(setA));

        // Different contents -> not equal
        ConcurrentSet<String> setC = new ConcurrentSet<>();
        setC.add("alpha");
        assertFalse("ConcurrentSets with different contents should not be equal", setA.equals(setC));

        // Comparison with null -> not equal
        assertFalse("ConcurrentSet should not be equal to null", setA.equals(null));

        // Comparison with an object of unrelated type -> not equal
        assertFalse("ConcurrentSet should not be equal to an object of a different class", setA.equals("some string"));
    }
}
