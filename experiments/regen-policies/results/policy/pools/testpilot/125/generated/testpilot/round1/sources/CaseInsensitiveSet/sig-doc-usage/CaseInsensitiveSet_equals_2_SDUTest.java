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
        // --------------------------------------------------------------------
        // 1. Equality with a regular Set that contains the same strings in a
        //    different case – should be true because CaseInsensitiveSet treats
        //    String elements case‑insensitively.
        // --------------------------------------------------------------------
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.add("Hello");
        ciSet.add("World");

        Set<String> lowerCaseSet = new HashSet<>(Arrays.asList("hello", "world"));
        assertTrue("CaseInsensitiveSet should equal a Set with same strings ignoring case",
                ciSet.equals(lowerCaseSet));

        // --------------------------------------------------------------------
        // 2. Equality with another CaseInsensitiveSet that contains the same
        //    elements but with different capitalisation – should be true and
        //    symmetric.
        // --------------------------------------------------------------------
        CaseInsensitiveSet<String> ciSet2 = new CaseInsensitiveSet<>();
        ciSet2.add("HELLO");
        ciSet2.add("world");
        assertTrue("Two CaseInsensitiveSets with equivalent strings must be equal", ciSet.equals(ciSet2));
        assertTrue("Equality must be symmetric", ciSet2.equals(ciSet));

        // --------------------------------------------------------------------
        // 3. Inequality when the element collections differ.
        // --------------------------------------------------------------------
        CaseInsensitiveSet<String> ciSetDiff = new CaseInsensitiveSet<>();
        ciSetDiff.add("hello");
        ciSetDiff.add("planet");
        assertFalse("Sets with different elements must not be equal", ciSet.equals(ciSetDiff));

        // --------------------------------------------------------------------
        // 4. Equality must return false for non‑Set objects and for null.
        // --------------------------------------------------------------------
        assertFalse("Comparing to a non‑Set object must be false", ciSet.equals("not a set"));
        assertFalse("Comparing to null must be false", ciSet.equals(null));

        // --------------------------------------------------------------------
        // 5. Non‑String elements are compared using normal Object.equals().
        //    Verify that a mixture of String and non‑String values works.
        // --------------------------------------------------------------------
        CaseInsensitiveSet<Object> mixedSet1 = new CaseInsensitiveSet<>();
        mixedSet1.add("Test");
        mixedSet1.add(123);

        CaseInsensitiveSet<Object> mixedSet2 = new CaseInsensitiveSet<>();
        mixedSet2.add("test");   // different case – should match
        mixedSet2.add(123);      // same Integer – normal equality

        assertTrue("Mixed sets should be equal when String elements match case‑insensitively",
                mixedSet1.equals(mixedSet2));
    }
}
