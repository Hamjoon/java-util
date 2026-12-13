package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

public class CaseInsensitiveSet_equals_2_SUTest {

    @Test
    public void testEquals() {
        // Reflexive
        CaseInsensitiveSet<String> setA = new CaseInsensitiveSet<>();
        setA.add("Apple");
        setA.add("Banana");
        assertTrue(setA.equals(setA));

        // Symmetric & case‑insensitive equality
        CaseInsensitiveSet<String> setB = new CaseInsensitiveSet<>();
        setB.add("apple");
        setB.add("BANANA");
        assertTrue(setA.equals(setB));
        assertTrue(setB.equals(setA));

        // Different content -> not equal
        CaseInsensitiveSet<String> setC = new CaseInsensitiveSet<>();
        setC.add("Apple");
        setC.add("Cherry");
        assertFalse(setA.equals(setC));

        // Equality with mixed (String + non‑String) elements
        CaseInsensitiveSet<Object> setD = new CaseInsensitiveSet<>();
        setD.add(42);
        setD.add("Foo");
        CaseInsensitiveSet<Object> setE = new CaseInsensitiveSet<>();
        setE.add(42);
        setE.add("foo");
        assertTrue(setD.equals(setE));
        assertTrue(setE.equals(setD));

        // Non‑Set object -> not equal
        assertFalse(setA.equals("not a set"));

        // Null -> not equal
        assertFalse(setA.equals(null));

        // Ensure hashCode contract (optional but useful)
        assertEquals(setA.hashCode(), setB.hashCode());
        assertEquals(setD.hashCode(), setE.hashCode());

        // Verify that the internal case‑insensitive view works with contains()
        assertTrue(setA.contains("APPLE"));
        assertTrue(setB.contains("banana"));
        assertTrue(setD.contains("FOO"));
        assertFalse(setD.contains("bar"));
    }
}
