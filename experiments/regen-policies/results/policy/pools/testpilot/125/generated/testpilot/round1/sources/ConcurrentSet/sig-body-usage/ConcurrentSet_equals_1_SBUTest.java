package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

public class ConcurrentSet_equals_1_SBUTest {

    @Test
    public void testEquals() {
        // Two ConcurrentSet instances with the same elements (order does not matter)
        ConcurrentSet<String> set1 = new ConcurrentSet<>();
        set1.add("alpha");
        set1.add("beta");

        ConcurrentSet<String> set2 = new ConcurrentSet<>();
        set2.add("beta");
        set2.add("alpha");

        assertTrue("ConcurrentSet should be equal to another ConcurrentSet with same elements", set1.equals(set2));

        // Equality with a regular Set implementation (HashSet) that contains the same elements
        Set<String> hashSetSame = new HashSet<>();
        hashSetSame.add("alpha");
        hashSetSame.add("beta");
        assertTrue("ConcurrentSet should be equal to a HashSet with the same elements", set1.equals(hashSetSame));

        // Different size – should not be equal
        Set<String> hashSetLarger = new HashSet<>(hashSetSame);
        hashSetLarger.add("gamma");
        assertFalse("ConcurrentSet should not be equal to a Set with a different size", set1.equals(hashSetLarger));

        // Same size but different content – should not be equal
        Set<String> hashSetDifferent = new HashSet<>();
        hashSetDifferent.add("alpha");
        hashSetDifferent.add("gamma");
        assertFalse("ConcurrentSet should not be equal to a Set with different elements", set1.equals(hashSetDifferent));

        // Comparing to a non‑Set object – should return false
        assertFalse("ConcurrentSet should not be equal to an object that is not a Set", set1.equals("not a set"));

        // Comparing to a Set that is a proper subset – should return false
        Set<String> hashSetSubset = new HashSet<>();
        hashSetSubset.add("alpha");
        assertFalse("ConcurrentSet should not be equal to a subset of its elements", set1.equals(hashSetSubset));
    }
}
