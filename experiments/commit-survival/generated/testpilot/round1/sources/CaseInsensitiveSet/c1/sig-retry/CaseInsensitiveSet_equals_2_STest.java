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
        // Create two CaseInsensitiveSet instances with the same logical elements but different cases
        CaseInsensitiveSet setA = new CaseInsensitiveSet();
        setA.add("Hello");
        setA.add("World");

        CaseInsensitiveSet setB = new CaseInsensitiveSet();
        setB.add("hello");   // lower‑case
        setB.add("WORLD");   // upper‑case

        // They should be equal (case‑insensitive)
        assertTrue("CaseInsensitiveSet instances with same elements ignoring case must be equal", setA.equals(setB));
        assertTrue("Symmetric equality must hold", setB.equals(setA));

        // A regular HashSet with the same strings (same case) is considered equal,
        // because CaseInsensitiveSet's equals implementation treats any Set of CharSequence
        // as case‑insensitive when possible.
        Set<String> regularSet = new HashSet<>();
        regularSet.add("Hello");
        regularSet.add("World");
        assertTrue("CaseInsensitiveSet should be equal to a plain Set implementation with the same elements", setA.equals(regularSet));

        // Equality with null must be false
        assertFalse("equals(null) must return false", setA.equals(null));

        // Different content must yield false
        CaseInsensitiveSet setC = new CaseInsensitiveSet();
        setC.add("Hello");
        // missing "World"
        assertFalse("Sets with different sizes/elements must not be equal", setA.equals(setC));
    }
}
