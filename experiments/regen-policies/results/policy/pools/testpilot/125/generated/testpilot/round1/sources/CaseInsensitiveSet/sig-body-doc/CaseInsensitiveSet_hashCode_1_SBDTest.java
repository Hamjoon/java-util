package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBDTest {

    @Test
    public void testHashCode() {
        // Two empty sets must have the same hash code
        CaseInsensitiveSet<String> emptySetA = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> emptySetB = new CaseInsensitiveSet<>();
        assertEquals("Empty sets should have identical hash codes", emptySetA.hashCode(), emptySetB.hashCode());

        // Populate the sets with the same logical elements but different capitalisation
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();

        set1.add("Hello");
        set1.add("World");
        set2.add("hello");   // different case
        set2.add("WORLD");   // different case

        // Because the set is case‑insensitive, the hash codes must be equal
        assertEquals("Sets with case‑insensitive equal elements should have identical hash codes",
                     set1.hashCode(), set2.hashCode());

        // Adding a new, distinct element must change the hash code
        int hashBefore = set1.hashCode();
        set1.add("NewElement");
        assertNotEquals("Hash code should change after adding a new distinct element",
                        hashBefore, set1.hashCode());
    }
}
