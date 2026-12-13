package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class CaseInsensitiveSet_equals_2_SBTest {

    @Test
    public void testEquals() {
        // Self‑equality
        CaseInsensitiveSet<String> setA = new CaseInsensitiveSet<>();
        setA.add("Alpha");
        setA.add("Beta");
        assertTrue("A set must be equal to itself", setA.equals(setA));

        // Equality with another CaseInsensitiveSet having same elements in different case
        CaseInsensitiveSet<String> setB = new CaseInsensitiveSet<>();
        setB.add("alpha");   // lower‑case
        setB.add("BETA");    // upper‑case
        assertTrue("Sets with same strings differing only by case must be equal", setA.equals(setB));
        assertTrue("Equality must be symmetric", setB.equals(setA));

        // Equality with a regular HashSet containing the same strings (same case)
        Set<String> hashSetSameCase = new HashSet<>();
        hashSetSameCase.add("Alpha");
        hashSetSameCase.add("Beta");
        assertTrue("CaseInsensitiveSet should equal a regular Set with identical elements", setA.equals(hashSetSameCase));

        // Equality with a regular HashSet containing the same strings (different case)
        Set<String> hashSetDiffCase = new HashSet<>();
        hashSetDiffCase.add("ALPHA");
        hashSetDiffCase.add("beta");
        assertTrue("CaseInsensitiveSet should equal a regular Set with case‑insensitive matching elements", setA.equals(hashSetDiffCase));

        // Inequality when the other Set has a different size
        CaseInsensitiveSet<String> setC = new CaseInsensitiveSet<>();
        setC.add("Alpha");
        assertFalse("Sets of different sizes must not be equal", setA.equals(setC));

        // Inequality when the other object is not a Set
        String notASet = "I am not a set";
        assertFalse("A Set must not be equal to a non‑Set object", setA.equals(notASet));
    }
}
