package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_hashCode_1_SDTest {

    @Test
    public void testHashCode() {
        // Create two sets that contain the same strings differing only by case
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("Apple");
        set1.add("Banana");
        set1.add("Cherry");

        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("apple");   // lower‑case
        set2.add("BANANA");  // upper‑case
        set2.add("cHeRrY");  // mixed case

        // The sets should be equal (case‑insensitive) and therefore have the same hash code
        assertTrue("Sets with case‑insensitive equal elements should be equal", set1.equals(set2));
        assertEquals("Hash codes must be equal for equal sets", set1.hashCode(), set2.hashCode());

        // Hash code must be stable across multiple invocations
        int firstHash = set1.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals("Hash code should be stable across calls", firstHash, set1.hashCode());
        }

        // A set with a different element should produce a different hash code (high probability)
        CaseInsensitiveSet<String> set3 = new CaseInsensitiveSet<>(set1);
        set3.add("Durian"); // new element not present in set1
        assertNotEquals("Different sets should (very likely) have different hash codes", set1.hashCode(), set3.hashCode());

        // Verify that hash code for an empty set is consistent and matches the contract of Set
        CaseInsensitiveSet<String> empty1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> empty2 = new CaseInsensitiveSet<>();
        assertEquals("Empty sets must be equal", empty1, empty2);
        assertEquals("Empty sets must have identical hash codes", empty1.hashCode(), empty2.hashCode());
    }
}
