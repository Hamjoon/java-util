package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_equals_2_SUTest {

    @Test
    public void testEquals() {
        // ---- basic case‑insensitive equality ----
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Apple");
        set1.add("Banana");

        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("apple");   // different case
        set2.add("BANANA");  // different case

        assertTrue("Sets with same elements differing only by case must be equal", set1.equals(set2));
        assertTrue("Equality must be symmetric", set2.equals(set1));

        // ---- equality with itself ----
        assertTrue("A set must be equal to itself", set1.equals(set1));

        // ---- null handling ----
        assertFalse("A set must not be equal to null", set1.equals(null));

        // ---- different content ----
        CaseInsensitiveSet set3 = new CaseInsensitiveSet();
        set3.add("Apple");
        set3.add("Cherry"); // different element
        assertFalse("Sets with different elements must not be equal", set1.equals(set3));

        // ---- comparison with a different Set implementation ----
        Set<String> hashSet = new HashSet<>();
        hashSet.add("apple");
        hashSet.add("banana");
        assertTrue(
                "CaseInsensitiveSet should be equal to a plain HashSet when elements match case‑insensitively",
                set1.equals(hashSet));
    }
}
