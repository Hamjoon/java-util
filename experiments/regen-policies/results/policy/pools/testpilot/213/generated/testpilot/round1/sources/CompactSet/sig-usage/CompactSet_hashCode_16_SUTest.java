package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CompactSet_hashCode_16_SUTest {

    @Test
    public void testHashCode() {
        // Create two sets with the same elements added in different order
        CompactSet<String> set1 = new CompactSet<>();
        CompactSet<String> set2 = new CompactSet<>();

        set1.add("apple");
        set1.add("banana");
        set1.add("cherry");

        set2.add("cherry");
        set2.add("apple");
        set2.add("banana");

        // hashCode must be order‑independent and equal for both sets
        assertEquals(set1.hashCode(), set2.hashCode());

        // According to Set contract, hashCode is the sum of the hash codes of the elements
        int expected = 0;
        for (String s : Arrays.asList("apple", "banana", "cherry")) {
            expected += (s == null ? 0 : s.hashCode());
        }
        assertEquals(expected, set1.hashCode());

        // Empty CompactSet should have hashCode 0
        CompactSet<Integer> empty = new CompactSet<>();
        assertEquals(0, empty.hashCode());

        // Removing an element must change the hashCode accordingly
        int beforeRemoval = set1.hashCode();
        set1.remove("banana");
        int afterRemoval = set1.hashCode();
        assertNotEquals(beforeRemoval, afterRemoval);

        int expectedAfterRemoval = "apple".hashCode() + "cherry".hashCode();
        assertEquals(expectedAfterRemoval, afterRemoval);
    }
}
