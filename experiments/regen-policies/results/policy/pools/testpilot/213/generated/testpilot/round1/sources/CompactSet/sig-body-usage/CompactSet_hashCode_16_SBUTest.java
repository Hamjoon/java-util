package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class CompactSet_hashCode_16_SBUTest {

    @Test
    public void testHashCode() {
        // Create two CompactSet instances with the same elements in different insertion order
        CompactSet<String> set1 = new CompactSet<>();
        set1.add("a");
        set1.add("b");
        set1.add("c");

        CompactSet<String> set2 = new CompactSet<>();
        set2.add("c");
        set2.add("b");
        set2.add("a");

        // The two sets should be equal and therefore have identical hash codes
        assertEquals("Sets with same elements must be equal", set1, set2);
        assertEquals("Hash codes of equal sets must match", set1.hashCode(), set2.hashCode());

        // Compare the hash code with that of a standard java.util.HashSet containing the same elements
        Set<String> javaSet = new HashSet<>(Arrays.asList("a", "b", "c"));
        assertEquals("CompactSet hashCode should match HashSet hashCode for same contents",
                     javaSet.hashCode(), set1.hashCode());

        // Changing the contents must change the hash code
        int oldHash = set1.hashCode();
        set1.remove("b");
        assertNotEquals("Hash code must change after mutating the set", oldHash, set1.hashCode());
    }
}
