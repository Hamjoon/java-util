package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#equals(Object)}.
 */
public class ConcurrentSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // --- basic reflexive equality ---
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.add(1);
        cs.add(2);
        assertTrue("ConcurrentSet should be equal to itself", cs.equals(cs));

        // --- equality with another Set having the same elements (order independent) ---
        Set<Integer> hashSetSame = new HashSet<>();
        hashSetSame.add(2);
        hashSetSame.add(1);
        assertTrue("ConcurrentSet should be equal to another Set with same elements", cs.equals(hashSetSame));

        // --- inequality when the other Set has a different size ---
        Set<Integer> hashSetSmaller = new HashSet<>();
        hashSetSmaller.add(1);
        assertFalse("ConcurrentSet should not be equal to a Set with a different size", cs.equals(hashSetSmaller));

        // --- inequality when the other Set lacks an element present in this set ---
        Set<Integer> hashSetMissing = new HashSet<>();
        hashSetMissing.add(1);
        hashSetMissing.add(3);
        assertFalse("ConcurrentSet should not be equal when the other Set is missing an element", cs.equals(hashSetMissing));

        // --- inequality when the other object is not a Set ---
        String notASet = "I am not a set";
        assertFalse("ConcurrentSet should not be equal to an object that is not a Set", cs.equals(notASet));

        // --- equality when both sets contain null (ConcurrentSet permits null) ---
        ConcurrentSet<String> csWithNull = new ConcurrentSet<>();
        csWithNull.add(null);
        csWithNull.add("a");
        Set<String> hashSetWithNull = new HashSet<>();
        hashSetWithNull.add("a");
        hashSetWithNull.add(null);
        assertTrue("ConcurrentSet should be equal to another Set when both contain null", csWithNull.equals(hashSetWithNull));
    }
}
