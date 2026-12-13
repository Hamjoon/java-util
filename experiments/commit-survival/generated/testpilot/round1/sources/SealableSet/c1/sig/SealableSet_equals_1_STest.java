package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two sets with the same elements but added in different order
        SealableSet<Integer> setA = new SealableSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);

        SealableSet<Integer> setB = new SealableSet<>();
        setB.add(3);
        setB.add(2);
        setB.add(1);

        // Basic equality – same contents
        assertTrue("Sets with identical elements should be equal", setA.equals(setB));
        assertTrue("Equality should be symmetric", setB.equals(setA));

        // Equality with null and unrelated type
        assertFalse("Set should not be equal to null", setA.equals(null));
        assertFalse("Set should not be equal to an object of a different class", setA.equals("not a set"));

        // Seal one set and verify equality still holds (seal should not affect logical equality)
        setA.seal();
        assertTrue("Sealed set should still be equal to an unsealed set with same elements", setA.equals(setB));
        assertTrue("Equality should remain symmetric after sealing", setB.equals(setA));

        // Modify the second set so the contents differ
        setB.remove(2);
        setB.add(99);

        // Now the sets are no longer equal
        assertFalse("Sets with different elements should not be equal", setA.equals(setB));
        assertFalse("Equality should be symmetric when contents differ", setB.equals(setA));
    }
}
