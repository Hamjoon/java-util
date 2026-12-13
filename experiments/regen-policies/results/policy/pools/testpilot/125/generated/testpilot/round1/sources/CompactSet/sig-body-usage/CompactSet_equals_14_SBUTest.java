package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the {@link CompactSet#equals(Object)} implementation.
 */
public class CompactSet_equals_14_SBUTest {

    @Test
    public void testEquals() {
        // --- equal to another CompactSet with the same elements (order independent) ---
        CompactSet<String> setA = new CompactSet<>();
        setA.add("alpha");
        setA.add("beta");

        CompactSet<String> setB = new CompactSet<>();
        setB.add("beta");
        setB.add("alpha");

        assertTrue("CompactSet should be equal to another CompactSet with same elements", setA.equals(setB));
        assertTrue("Symmetric equality failed", setB.equals(setA));

        // --- equal to a standard java.util.Set with the same elements ---
        Set<String> hashSet = new HashSet<>();
        hashSet.add("alpha");
        hashSet.add("beta");

        assertTrue("CompactSet should be equal to a regular Set with same elements", setA.equals(hashSet));
        assertTrue("Regular Set should be equal to CompactSet with same elements", hashSet.equals(setA));

        // --- not equal when element collections differ ---
        CompactSet<String> setC = new CompactSet<>();
        setC.add("alpha"); // missing "beta"

        assertFalse("CompactSet with missing element must not be equal", setA.equals(setC));
        assertFalse("CompactSet must not be equal to a Set with different size", setA.equals(hashSet.stream().filter(s -> !s.equals("beta")).collect(HashSet::new, Set::add, Set::addAll)));

        // --- not equal to null ---
        assertFalse("CompactSet must not be equal to null", setA.equals(null));

        // --- not equal to an object of a different type ---
        assertFalse("CompactSet must not be equal to an unrelated object type", setA.equals("some string"));
    }
}
