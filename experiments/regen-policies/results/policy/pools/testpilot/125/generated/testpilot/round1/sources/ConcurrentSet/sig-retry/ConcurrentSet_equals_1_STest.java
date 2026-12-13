package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class ConcurrentSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Reflexive
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);
        assertTrue("Set should be equal to itself", setA.equals(setA));

        // Symmetric with same elements, different insertion order
        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setB.add(3);
        setB.add(2);
        setB.add(1);
        assertTrue("Sets with same elements should be equal", setA.equals(setB));
        assertTrue("Symmetry: other set should also be equal", setB.equals(setA));

        // Equality with another ConcurrentSet having same elements
        ConcurrentSet<Integer> setC = new ConcurrentSet<>();
        setC.addAll(setA);
        assertTrue("Another ConcurrentSet with same elements should be equal", setA.equals(setC));

        // Not equal to null
        assertFalse("Set should not be equal to null", setA.equals(null));

        // Equality with a different Set implementation (java.util.HashSet) that has the same elements
        Set<Integer> javaSet = new HashSet<>();
        javaSet.add(1);
        javaSet.add(2);
        javaSet.add(3);
        assertTrue("Set should be equal to another Set implementation with the same elements", setA.equals(javaSet));

        // Not equal when contents differ
        ConcurrentSet<Integer> setD = new ConcurrentSet<>();
        setD.addAll(setA);
        setD.add(4); // extra element
        assertFalse("Sets with different elements should not be equal", setA.equals(setD));
        assertFalse("Symmetry with different elements", setD.equals(setA));
    }
}
