package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_equals_2_SBDUTest {

    @Test
    public void testEquals() {
        // 1. Equality with another CaseInsensitiveSet having same elements in different case
        CaseInsensitiveSet<String> ciSet1 = new CaseInsensitiveSet<>();
        ciSet1.add("Hello");
        ciSet1.add("World");

        CaseInsensitiveSet<String> ciSet2 = new CaseInsensitiveSet<>();
        ciSet2.add("hello");
        ciSet2.add("world");

        assertTrue("CaseInsensitiveSet should be equal regardless of string case", ciSet1.equals(ciSet2));
        assertTrue("Symmetric equality should hold", ciSet2.equals(ciSet1));

        // 2. Equality with a regular Set (HashSet) containing the same strings in lower case
        Set<String> hashSet = new HashSet<>();
        hashSet.add("hello");
        hashSet.add("world");

        assertTrue("CaseInsensitiveSet should equal a regular Set with same elements (case‑insensitive)", ciSet1.equals(hashSet));
        // The reverse direction uses HashSet's equals, which is case‑sensitive, so we don't assert that.

        // 3. Equality with itself
        assertTrue("A set must be equal to itself", ciSet1.equals(ciSet1));

        // 4. Inequality with a non‑Set object
        assertFalse("A set should not be equal to an object of a different type", ciSet1.equals("not a set"));

        // 5. Inequality when the other set has a different size
        CaseInsensitiveSet<String> ciSet3 = new CaseInsensitiveSet<>();
        ciSet3.add("hello"); // only one element
        assertFalse("Sets of different sizes must not be equal", ciSet1.equals(ciSet3));

        // 6. Inequality when elements differ (case‑insensitive)
        CaseInsensitiveSet<String> ciSet4 = new CaseInsensitiveSet<>();
        ciSet4.add("hello");
        ciSet4.add("planet"); // different element
        assertFalse("Sets with different elements must not be equal", ciSet1.equals(ciSet4));
    }
}
