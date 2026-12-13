package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.TreeSet;

public class SealableNavigableSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableNavigableSet instances with identical contents
        SealableNavigableSet<Integer> setA = new SealableNavigableSet<>();
        setA.addAll(Arrays.asList(1, 2, 3));

        SealableNavigableSet<Integer> setB = new SealableNavigableSet<>();
        setB.addAll(Arrays.asList(1, 2, 3));

        // They should be equal to each other
        assertTrue(setA.equals(setB));

        // They should also be equal to a regular TreeSet with the same elements
        assertTrue(setA.equals(new TreeSet<>(Arrays.asList(1, 2, 3))));

        // After sealing both sets, equality should still hold
        setA.seal();
        setB.seal();
        assertTrue(setA.equals(setB));

        // Modify one set – now they must not be equal
        setB.add(4);
        assertFalse(setA.equals(setB));

        // Equality must be false when compared with null
        assertFalse(setA.equals(null));

        // Equality must be false when compared with an object of a different type
        assertFalse(setA.equals("not a set"));
    }
}
