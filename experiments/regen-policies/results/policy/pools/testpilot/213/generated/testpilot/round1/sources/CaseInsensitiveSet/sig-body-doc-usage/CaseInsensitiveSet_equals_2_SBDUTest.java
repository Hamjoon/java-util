package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class CaseInsensitiveSet_equals_2_SBDUTest {

    @Test
    public void testEquals() {
        // Reflexive equality
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.add("Hello");
        ciSet.add("World");
        assertTrue("A set must be equal to itself", ciSet.equals(ciSet));

        // Equality with another CaseInsensitiveSet containing same elements (different case)
        CaseInsensitiveSet<String> ciSetCopy = new CaseInsensitiveSet<>();
        ciSetCopy.add("hello");
        ciSetCopy.add("world");
        assertTrue("CaseInsensitiveSet should be equal regardless of element case", ciSet.equals(ciSetCopy));

        // Equality with a regular Set (HashSet) containing same elements (different case)
        Set<String> hashSet = new HashSet<>();
        hashSet.add("HELLO");
        hashSet.add("WORLD");
        assertTrue("CaseInsensitiveSet should consider a regular Set equal when elements match case‑insensitively", ciSet.equals(hashSet));

        // Inequality when the other object is not a Set
        assertFalse("A Set should not be equal to a non‑Set object", ciSet.equals("not a set"));

        // Inequality when sizes differ
        CaseInsensitiveSet<String> smallerSet = new CaseInsensitiveSet<>();
        smallerSet.add("Hello");
        assertFalse("Sets of different sizes must not be equal", ciSet.equals(smallerSet));

        // Inequality when elements differ (same size but different content)
        Set<String> differentSet = new HashSet<>();
        differentSet.add("hello");
        differentSet.add("planet");
        assertFalse("Sets with different elements must not be equal", ciSet.equals(differentSet));
    }
}
