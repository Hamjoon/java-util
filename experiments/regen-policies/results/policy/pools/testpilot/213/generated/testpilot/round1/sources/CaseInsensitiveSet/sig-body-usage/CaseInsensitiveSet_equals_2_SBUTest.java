package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_equals_2_SBUTest {

    @Test
    public void testEquals() {
        // Reflexive equality
        CaseInsensitiveSet<String> setA = new CaseInsensitiveSet<>();
        setA.add("One");
        setA.add("Two");
        assertTrue("A set should be equal to itself", setA.equals(setA));

        // Equality with another CaseInsensitiveSet having same elements in different case
        CaseInsensitiveSet<String> setB = new CaseInsensitiveSet<>();
        setB.add("one");
        setB.add("TWO");
        assertTrue("Sets with same elements ignoring case must be equal", setA.equals(setB));

        // Equality with a regular HashSet containing the same elements (case‑insensitive)
        Set<String> hashSet = new HashSet<>();
        hashSet.add("ONE");
        hashSet.add("two");
        assertTrue("CaseInsensitiveSet should equal a regular Set with matching elements", setA.equals(hashSet));

        // Inequality when the other Set has a different size
        CaseInsensitiveSet<String> setC = new CaseInsensitiveSet<>();
        setC.add("One"); // only one element
        assertFalse("Sets of different sizes must not be equal", setA.equals(setC));

        // Inequality when the other object is not a Set
        assertFalse("A Set should not be equal to a non‑Set object", setA.equals("not a set"));
    }
}
