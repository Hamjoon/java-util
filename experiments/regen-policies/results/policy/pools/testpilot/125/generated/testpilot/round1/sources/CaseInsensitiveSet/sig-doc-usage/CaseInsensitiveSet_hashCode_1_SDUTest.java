package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SDUTest {

    @Test
    public void testHashCode() {
        // Two sets that contain the same strings differing only by case should be equal
        // and therefore must have identical hash codes.
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();

        set1.add("Hello");
        set2.add("hello");

        assertTrue("Sets with case‑insensitive equal elements should be equal", set1.equals(set2));
        assertEquals("Hash codes must match for equal sets", set1.hashCode(), set2.hashCode());

        // Adding a distinct element to one set changes its hash code.
        set1.add("World");
        assertNotEquals("Hash codes should differ after mutating one set", set1.hashCode(), set2.hashCode());

        // Adding the same element (case‑insensitively) to the second set restores equality.
        set2.add("WORLD");
        assertTrue("Sets should be equal after adding matching element", set1.equals(set2));
        assertEquals("Hash codes must match again after sets become equal", set1.hashCode(), set2.hashCode());
    }
}
