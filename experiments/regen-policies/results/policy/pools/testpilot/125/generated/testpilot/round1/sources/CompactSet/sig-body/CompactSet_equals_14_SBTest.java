package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

public class CompactSet_equals_14_SBTest {

    @Test
    public void testEquals() {
        // --- equal CompactSet instances ---
        CompactSet<Integer> cs1 = new CompactSet<>();
        CompactSet<Integer> cs2 = new CompactSet<>();
        cs1.addAll(Arrays.asList(1, 2, 3));
        cs2.addAll(Arrays.asList(1, 2, 3));
        assertTrue("Two CompactSets with same elements should be equal", cs1.equals(cs2));
        assertTrue("Symmetric equality", cs2.equals(cs1));

        // --- equal to a regular Set (HashSet) ---
        Set<Integer> hashSet = new HashSet<>(Arrays.asList(1, 2, 3));
        assertTrue("CompactSet should be equal to a Set with the same elements", cs1.equals(hashSet));
        // The reverse direction uses Set.equals, which also returns true for matching elements
        assertTrue("Set should be equal to CompactSet with same elements", hashSet.equals(cs1));

        // --- not equal when elements differ ---
        CompactSet<Integer> csDiff = new CompactSet<>();
        csDiff.addAll(Arrays.asList(1, 2, 4));
        assertFalse("CompactSet with different elements must not be equal", cs1.equals(csDiff));

        // --- not equal to null ---
        assertFalse("CompactSet should not be equal to null", cs1.equals(null));

        // --- not equal to an object of unrelated type ---
        String notASet = "I am not a set";
        assertFalse("CompactSet should not be equal to an object of a different class", cs1.equals(notASet));
    }
}
