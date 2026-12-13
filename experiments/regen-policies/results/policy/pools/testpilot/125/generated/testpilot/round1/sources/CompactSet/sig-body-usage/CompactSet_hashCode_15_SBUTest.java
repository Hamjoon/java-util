package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Arrays;
import java.util.Set;

public class CompactSet_hashCode_15_SBUTest {

    @Test
    public void testHashCode() {
        // Empty sets should have the same hash code as an empty HashSet
        CompactSet<Integer> emptyCompact = new CompactSet<>();
        Set<Integer> emptyReference = new HashSet<>();
        assertEquals("Empty CompactSet hashCode should match empty HashSet", emptyReference.hashCode(), emptyCompact.hashCode());

        // Populate CompactSet and a reference HashSet with the same elements
        CompactSet<Integer> compact = new CompactSet<>();
        compact.add(1);
        compact.add(2);
        compact.add(3);

        Set<Integer> reference = new HashSet<>(Arrays.asList(1, 2, 3));

        // The hash codes should be equal because CompactSet delegates to the underlying map's keySet
        assertEquals("CompactSet hashCode should match HashSet with same elements", reference.hashCode(), compact.hashCode());

        // Two CompactSet instances with identical contents must produce identical hash codes
        CompactSet<Integer> compactCopy = new CompactSet<>();
        compactCopy.addAll(compact);
        assertEquals("Two CompactSets with same elements must have identical hashCodes", compact.hashCode(), compactCopy.hashCode());

        // Changing the content must change the hash code
        compact.add(4);
        assertNotEquals("HashCode should change after modifying the set", reference.hashCode(), compact.hashCode());
    }
}
