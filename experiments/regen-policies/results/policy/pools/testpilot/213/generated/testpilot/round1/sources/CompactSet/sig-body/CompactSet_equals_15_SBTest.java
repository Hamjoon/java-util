package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code equals(Object)} implementation of {@link CompactSet}.
 */
public class CompactSet_equals_15_SBTest {

    @Test
    public void testEquals() {
        // ---- basic equality with another CompactSet having the same elements (order irrelevant) ----
        CompactSet<String> setA = new CompactSet<>();
        setA.add("alpha");
        setA.add("beta");

        CompactSet<String> setB = new CompactSet<>();
        setB.add("beta");
        setB.add("alpha");

        assertTrue("CompactSet should be equal to another CompactSet with same elements", setA.equals(setB));
        assertTrue("Equality should be symmetric", setB.equals(setA));

        // ---- equality with a standard java.util.Set having the same elements ----
        Set<String> hashSet = new HashSet<>();
        hashSet.add("alpha");
        hashSet.add("beta");

        assertTrue("CompactSet should be equal to a HashSet with the same elements", setA.equals(hashSet));
        assertTrue("HashSet should be equal to a CompactSet with the same elements", hashSet.equals(setA));

        // ---- inequality when element sets differ ----
        CompactSet<String> setC = new CompactSet<>();
        setC.add("alpha"); // missing "beta"

        assertFalse("CompactSet with missing element must not be equal", setA.equals(setC));
        assertFalse("CompactSet must not be equal to a Set with different size", setC.equals(setA));

        // ---- equality of two empty CompactSets ----
        CompactSet<String> empty1 = new CompactSet<>();
        CompactSet<String> empty2 = new CompactSet<>();

        assertTrue("Two empty CompactSets must be equal", empty1.equals(empty2));
        assertTrue("Equality must be symmetric for empty sets", empty2.equals(empty1));

        // ---- handling of null and unrelated types ----
        assertFalse("CompactSet must not be equal to null", setA.equals(null));
        assertFalse("CompactSet must not be equal to an object of a different class", setA.equals("not a set"));
    }
}
