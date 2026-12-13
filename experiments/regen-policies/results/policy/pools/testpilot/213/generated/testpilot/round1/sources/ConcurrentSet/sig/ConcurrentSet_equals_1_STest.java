package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#equals(Object)}.
 */
public class ConcurrentSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two ConcurrentSet instances with the same elements
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);

        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setB.add(3);
        setB.add(2);
        setB.add(1); // different insertion order

        // Reflexive
        assertTrue("A set should be equal to itself", setA.equals(setA));

        // Symmetric and content‑based equality
        assertTrue("Two sets with identical elements should be equal", setA.equals(setB));
        assertTrue("Equality should be symmetric", setB.equals(setA));

        // Equality with a standard java.util.Set having the same elements
        Set<Integer> javaSet = new HashSet<>();
        javaSet.add(1);
        javaSet.add(2);
        javaSet.add(3);
        assertTrue("ConcurrentSet should be equal to a regular Set with same elements", setA.equals(javaSet));
        assertTrue("Regular Set should be equal to ConcurrentSet with same elements", javaSet.equals(setA));

        // Not equal to null
        assertFalse("A set should not be equal to null", setA.equals(null));

        // Not equal to an object of a different type
        assertFalse("A set should not be equal to an object of a different type", setA.equals("not a set"));

        // Different content
        ConcurrentSet<Integer> setC = new ConcurrentSet<>();
        setC.add(1);
        setC.add(2); // missing element 3
        assertFalse("Sets with different elements should not be equal", setA.equals(setC));

        // After mutation, equality changes
        setC.add(3);
        assertTrue("After adding the missing element, sets become equal", setA.equals(setC));

        // Ensure that modifying one set does not affect the other
        setA.remove(1);
        assertFalse("After removal, sets should no longer be equal", setA.equals(setC));
        assertTrue("The other set should still contain the element", setC.contains(1));
    }
}
