package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactSet_equals_15_SUTest {

    @Test
    public void testEquals() {
        // Reflexive
        CompactSet<String> setA = new CompactSet<>();
        setA.add("alpha");
        setA.add("beta");
        assertTrue("CompactSet should be equal to itself", setA.equals(setA));

        // Symmetric & order‑independent equality with another CompactSet
        CompactSet<String> setB = new CompactSet<>();
        setB.add("beta");
        setB.add("alpha");
        assertTrue("CompactSet should be equal regardless of insertion order", setA.equals(setB));
        assertTrue("Equality should be symmetric", setB.equals(setA));

        // Equality should ignore duplicate additions
        setA.add("alpha"); // duplicate, should have no effect
        assertTrue("Duplicate elements must not affect equality", setA.equals(setB));

        // Inequality when element sets differ
        CompactSet<String> setC = new CompactSet<>();
        setC.add("alpha");
        assertFalse("Different sized sets must not be equal", setA.equals(setC));
        assertFalse("Symmetric inequality", setC.equals(setA));

        // Equality with a standard java.util.Set implementation
        Set<String> hashSet = new HashSet<>();
        hashSet.add("beta");
        hashSet.add("alpha");
        assertTrue("CompactSet must be equal to a regular Set with same elements", setA.equals(hashSet));
        assertTrue("Regular Set must be equal to CompactSet with same elements", hashSet.equals(setA));

        // Comparison with null
        assertFalse("CompactSet must not be equal to null", setA.equals(null));

        // Comparison with an object of a different type
        assertFalse("CompactSet must not be equal to an unrelated object", setA.equals("not a set"));
    }
}
