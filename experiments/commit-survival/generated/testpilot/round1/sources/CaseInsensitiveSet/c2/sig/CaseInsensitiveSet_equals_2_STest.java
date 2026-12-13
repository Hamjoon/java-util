package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveSet#equals(Object)}.
 */
public class CaseInsensitiveSet_equals_2_STest {

    @Test
    public void testEquals() {
        // Two CaseInsensitiveSet instances with same elements differing only by case
        CaseInsensitiveSet setA = new CaseInsensitiveSet();
        setA.add("Hello");
        setA.add("World");

        CaseInsensitiveSet setB = new CaseInsensitiveSet();
        setB.add("hello");   // lower‑case
        setB.add("WORLD");   // upper‑case

        // They should be equal (case‑insensitive)
        assertTrue("CaseInsensitiveSet should be equal regardless of element case", setA.equals(setB));
        assertTrue("Symmetric equality failed", setB.equals(setA));

        // A different set (extra element) must not be equal
        CaseInsensitiveSet setC = new CaseInsensitiveSet();
        setC.addAll(setA);
        setC.add("Extra");
        assertFalse("Sets with different contents must not be equal", setA.equals(setC));

        // Equality with null must be false
        assertFalse("Equals should return false for null", setA.equals(null));

        // Equality with an object of a different type must be false
        assertFalse("Equals should return false for non‑Set objects", setA.equals("not a set"));

        // Equality with a regular HashSet that contains the same strings (same case) should be true
        Set<String> hashSet = new HashSet<>();
        hashSet.add("Hello");
        hashSet.add("World");
        assertTrue("CaseInsensitiveSet should be equal to a regular Set with the same elements (case‑exact)", setA.equals(hashSet));
        // And the reverse direction (HashSet's equals) should also be true because Set's contract is symmetric
        assertTrue("Regular Set should be equal to CaseInsensitiveSet with same elements", hashSet.equals(setA));
    }
}
