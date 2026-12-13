package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class ConcurrentSet_equals_1_SUTest {

    @Test
    public void testEquals() {
        // ---- Reflexive ----
        ConcurrentSet<Integer> setA = new ConcurrentSet<>();
        setA.add(1);
        setA.add(2);
        setA.add(3);
        assertTrue("A set must be equal to itself", setA.equals(setA));

        // ---- Symmetric with another ConcurrentSet (different insertion order) ----
        ConcurrentSet<Integer> setB = new ConcurrentSet<>();
        setB.add(3);
        setB.add(1);
        setB.add(2);
        assertTrue("Two ConcurrentSets with same elements must be equal", setA.equals(setB));
        assertTrue("Equality must be symmetric", setB.equals(setA));

        // ---- Equality with a standard HashSet ----
        Set<Integer> hashSet = new HashSet<>();
        hashSet.add(2);
        hashSet.add(3);
        hashSet.add(1);
        assertTrue("ConcurrentSet must be equal to a regular Set with same elements", setA.equals(hashSet));
        assertTrue("Equality must be symmetric with regular Set", hashSet.equals(setA));

        // ---- Not equal when elements differ ----
        ConcurrentSet<Integer> setC = new ConcurrentSet<>();
        setC.add(1);
        setC.add(2);
        // missing element 3
        assertFalse("Sets with different elements must not be equal", setA.equals(setC));
        assertFalse("Symmetric check for different elements", setC.equals(setA));

        // ---- Not equal when compared to a different type ----
        List<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        assertFalse("ConcurrentSet must not be equal to a List even if it contains same elements", setA.equals(list));

        // ---- Not equal when compared to null ----
        assertFalse("ConcurrentSet must not be equal to null", setA.equals(null));
    }
}
