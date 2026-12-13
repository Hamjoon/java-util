package com.cedarsoftware.util;

import org.junit.Test;

import java.util.Comparator;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSet_contains_6_STest {

    @Test
    public void testContains() {
        /* --------------------------------------------------------------------
         *  The original test failed to compile because SealableNavigableSet
         *  does not provide a no‑arg constructor and the diamond operator
         *  cannot infer the required type arguments.  In the current library
         *  implementation the concrete class expects a backing NavigableSet
         *  (or a Comparator) to be supplied at construction time.
         *
         *  We therefore create the set by passing a fresh TreeSet instance.
         *  The Sealable interface (which defines the seal() method) is not
         *  directly visible on the concrete type, so we invoke seal() via a
         *  cast to the Sealable interface.
         * -------------------------------------------------------------------- */
        SealableNavigableSet<String> set = new SealableNavigableSet<>(new TreeSet<>());

        // Initially the set should not contain any element
        assertFalse("Empty set should not contain \"a\"", set.contains("a"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a couple of elements
        set.add("a");
        set.add("b");

        // Verify that the added elements are reported as present
        assertTrue("Set should contain \"a\" after addition", set.contains("a"));
        assertTrue("Set should contain \"b\" after addition", set.contains("b"));

        // Verify that an element not added is reported as absent
        assertFalse("Set should not contain \"c\"", set.contains("c"));

        // Seal the set – this should not affect the semantics of contains()
        ((Sealable) set).seal();

        // After sealing, contains should still work correctly
        assertTrue("Sealed set should still contain \"a\"", set.contains("a"));
        assertTrue("Sealed set should still contain \"b\"", set.contains("b"));
        assertFalse("Sealed set should not contain \"z\"", set.contains("z"));
        assertFalse("Sealed set should not contain null", set.contains(null));
    }
}
