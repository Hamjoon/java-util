package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_equals_2_SDUTest {

    @Test
    public void testEquals() {
        // ---- basic case‑insensitive equality between two CaseInsensitiveSet instances ----
        CaseInsensitiveSet<String> setA = new CaseInsensitiveSet<>();
        setA.add("Hello");
        setA.add("World");

        CaseInsensitiveSet<String> setB = new CaseInsensitiveSet<>();
        setB.add("hello");   // different case
        setB.add("WORLD");   // different case

        assertTrue("Sets with same strings differing only by case must be equal", setA.equals(setB));
        assertTrue("Equality must be symmetric", setB.equals(setA));

        // ---- equality with a regular Set containing the same strings (different case) ----
        Set<String> hashSet = new HashSet<>(Arrays.asList("HELLO", "world"));
        assertTrue("CaseInsensitiveSet must equal a regular Set with case‑insensitive matches", setA.equals(hashSet));
        assertTrue("Regular Set must equal CaseInsensitiveSet with case‑insensitive matches", hashSet.equals(setA));

        // ---- inequality when sizes differ ----
        CaseInsensitiveSet<String> setC = new CaseInsensitiveSet<>();
        setC.addAll(setA);
        setC.add("extra");
        assertFalse("Sets of different size must not be equal", setA.equals(setC));

        // ---- inequality when an element differs (even case‑insensitively) ----
        CaseInsensitiveSet<String> setD = new CaseInsensitiveSet<>();
        setD.add("Hello");
        setD.add("Universe"); // different element
        assertFalse("Sets with different elements must not be equal", setA.equals(setD));

        // ---- non‑Set objects must return false ----
        assertFalse("Comparing to a non‑Set object must return false", setA.equals("Hello"));
        assertFalse("Comparing to null must return false", setA.equals(null));
    }
}
