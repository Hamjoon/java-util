package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class SealableSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Create two SealableSet instances with the same elements
        SealableSet<String> setA = new SealableSet<>();
        setA.add("alpha");
        setA.add("beta");

        SealableSet<String> setB = new SealableSet<>();
        setB.add("alpha");
        setB.add("beta");

        // Equality with another SealableSet having identical contents
        assertTrue("SealableSet should be equal to another SealableSet with same elements", setA.equals(setB));

        // Equality with a plain java.util.Set having identical contents
        Set<String> plainSet = new HashSet<>();
        plainSet.add("alpha");
        plainSet.add("beta");
        assertTrue("SealableSet should be equal to a regular Set with same elements", setA.equals(plainSet));

        // Inequality when contents differ
        setB.remove("beta");
        setB.add("gamma");
        assertFalse("SealableSet should not be equal when element sets differ", setA.equals(setB));

        // Inequality with an object of a different type
        assertFalse("SealableSet should not be equal to an object of a different class", setA.equals("not a set"));

        // Reflexivity: a set must be equal to itself
        assertTrue("SealableSet must be equal to itself", setA.equals(setA));
    }
}
