package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

public class CaseInsensitiveSet_equals_2_SBDTest {

    @Test
    public void testEquals() {
        // Same instance should be equal
        CaseInsensitiveSet<String> setA = new CaseInsensitiveSet<>();
        setA.add("Hello");
        setA.add("World");
        assertTrue(setA.equals(setA));

        // Different instances with same elements (same case) should be equal
        CaseInsensitiveSet<String> setB = new CaseInsensitiveSet<>();
        setB.add("Hello");
        setB.add("World");
        assertTrue(setA.equals(setB));
        assertTrue(setB.equals(setA));

        // Different instances with same elements (different case) should be equal
        CaseInsensitiveSet<String> setC = new CaseInsensitiveSet<>();
        setC.add("hello");
        setC.add("world");
        assertTrue(setA.equals(setC));
        assertTrue(setC.equals(setA));

        // Sets with different sizes should not be equal
        CaseInsensitiveSet<String> setD = new CaseInsensitiveSet<>();
        setD.add("hello");
        setD.add("world");
        setD.add("extra");
        assertFalse(setA.equals(setD));
        assertFalse(setD.equals(setA));

        // Equality with a non‑Set object should be false
        assertFalse(setA.equals("not a set"));

        // Equality with null should be false
        assertFalse(setA.equals(null));
    }
}
