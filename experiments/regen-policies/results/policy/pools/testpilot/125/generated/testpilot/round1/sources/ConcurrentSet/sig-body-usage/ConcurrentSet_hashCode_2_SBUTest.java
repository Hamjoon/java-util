package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SBUTest {

    @Test
    public void testHashCode() {
        // Create a set with a few integers
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);

        // Expected hash code is the sum of the element hash codes (integers hash to themselves)
        int expected = 1 + 2 + 3;
        assertEquals("Hash code should be sum of element hash codes", expected, setA.hashCode());

        // Adding a null element should not change the hash code (null contributes 0)
        setA.add(null);
        assertEquals("Adding null must not affect hash code", expected, setA.hashCode());

        // Create another set with the same elements added in a different order
        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setB.add(3);
        setB.add(1);
        setB.add(2);
        // Null is not added to setB, so hash code should still be the same as setA (null contributes 0)
        assertEquals("Hash code must be order‑independent", expected, setB.hashCode());

        // Removing an element must change the hash code
        setA.remove(2);
        int expectedAfterRemoval = 1 + 3; // 2 removed, null still contributes 0
        assertEquals("Hash code must reflect removal of an element", expectedAfterRemoval, setA.hashCode());

        // Ensure that two different sets have different hash codes when their contents differ
        assertNotEquals("Different contents should yield different hash codes", setA.hashCode(), setB.hashCode());
    }
}
