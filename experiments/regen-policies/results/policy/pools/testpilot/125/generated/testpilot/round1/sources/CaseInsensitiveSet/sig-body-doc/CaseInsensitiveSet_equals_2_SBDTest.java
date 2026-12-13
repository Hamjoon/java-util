package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveSet#equals(Object)}.
 */
public class CaseInsensitiveSet_equals_2_SBDTest {

    @Test
    public void testEquals() {
        // 1. Reflexivity – a set must equal itself
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("Hello");
        set1.add("World");
        assertTrue("A set should be equal to itself", set1.equals(set1));

        // 2. Equality with another CaseInsensitiveSet having same elements in different case
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("hello");   // lower‑case
        set2.add("WORLD");   // upper‑case
        assertTrue("Sets with case‑insensitive matching elements should be equal", set1.equals(set2));
        assertTrue("Equality should be symmetric", set2.equals(set1));

        // 3. Equality with a regular Set (HashSet) that contains the same strings (case‑insensitive)
        Set<String> hashSet = new HashSet<>();
        hashSet.add("HELLO"); // upper‑case
        hashSet.add("world"); // lower‑case
        assertTrue("CaseInsensitiveSet should equal a regular Set with matching elements ignoring case", set1.equals(hashSet));

        // 4. Comparison with null must return false
        assertFalse("A set must not be equal to null", set1.equals(null));

        // 5. Comparison with a non‑Set object must return false
        assertFalse("A set must not be equal to an object of a different type", set1.equals("not a set"));

        // 6. Different sizes – should not be equal
        CaseInsensitiveSet<String> set3 = new CaseInsensitiveSet<>();
        set3.add("Hello"); // only one element
        assertFalse("Sets of different sizes must not be equal", set1.equals(set3));

        // 7. Same size but different elements – should not be equal
        CaseInsensitiveSet<String> set4 = new CaseInsensitiveSet<>();
        set4.add("Hello");
        set4.add("Different");
        assertFalse("Sets with different elements must not be equal", set1.equals(set4));
    }
}
