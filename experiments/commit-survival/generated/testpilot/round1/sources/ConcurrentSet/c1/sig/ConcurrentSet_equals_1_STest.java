package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two sets with the same elements but added in different order
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);

        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setB.add(3);
        setB.add(2);
        setB.add(1);

        // Reflexive
        assertTrue("Set should be equal to itself", setA.equals(setA));

        // Symmetric and content‑based equality
        assertTrue("Sets with same elements should be equal", setA.equals(setB));
        assertTrue("Equality should be symmetric", setB.equals(setA));

        // Comparison with null must be false
        assertFalse("Set should not be equal to null", setA.equals(null));

        // Comparison with an object of a different type must be false
        assertFalse("Set should not be equal to an object of another class", setA.equals("not a set"));

        // After mutating one set, equality should break
        setB.remove(2);
        assertFalse("Sets should not be equal after one loses an element", setA.equals(setB));

        // Adding the missing element back restores equality
        setB.add(2);
        assertTrue("Sets should be equal again after restoring elements", setA.equals(setB));
    }
}
