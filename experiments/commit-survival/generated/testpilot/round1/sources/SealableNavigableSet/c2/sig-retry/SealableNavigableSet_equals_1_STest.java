package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableNavigableSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two sets with the same elements but added in different order
        SealableNavigableSet<Integer> setA = new SealableNavigableSet<Integer>();
        setA.add(3);
        setA.add(1);
        setA.add(2);

        SealableNavigableSet<Integer> setB = new SealableNavigableSet<Integer>();
        setB.add(2);
        setB.add(3);
        setB.add(1);

        // Equality should be true regardless of insertion order
        assertTrue("Sets with identical elements must be equal", setA.equals(setB));
        assertTrue("Symmetric equality must hold", setB.equals(setA));

        // Seal one of the sets – the sealed state must not affect equality of contents
        setA.seal();
        assertTrue("Sealed set must still be equal to an unsealed set with same elements", setA.equals(setB));

        // Different content – should not be equal
        SealableNavigableSet<Integer> setC = new SealableNavigableSet<Integer>();
        setC.add(1);
        setC.add(2); // missing 3
        assertFalse("Sets with different elements must not be equal", setA.equals(setC));

        // Comparison with null – must be false
        assertFalse("Set must not be equal to null", setA.equals(null));

        // Comparison with an object of a different type – must be false
        assertFalse("Set must not be equal to an object of another class", setA.equals("not a set"));
    }
}
