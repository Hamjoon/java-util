package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CompactSet#hashCode()}.
 */
public class CompactSet_hashCode_16_SBTest {

    @Test
    public void testHashCode() {
        // Empty set – hashCode should match an empty HashSet
        CompactSet<String> compactSet = new CompactSet<>();
        Set<String> referenceSet = new HashSet<>();
        assertEquals("Empty CompactSet hashCode differs from empty HashSet", referenceSet.hashCode(), compactSet.hashCode());

        // Add elements and compare hashCodes
        compactSet.add("alpha");
        compactSet.add("beta");
        referenceSet.add("alpha");
        referenceSet.add("beta");
        assertEquals("HashCode after adding elements does not match reference Set", referenceSet.hashCode(), compactSet.hashCode());

        // Order independence – a second CompactSet with same elements in different order must have same hashCode
        CompactSet<String> compactSetReordered = new CompactSet<>();
        compactSetReordered.add("beta");
        compactSetReordered.add("alpha");
        assertEquals("HashCode should be order‑independent", compactSet.hashCode(), compactSetReordered.hashCode());

        // Consistency – repeated calls must return the same value
        int firstHash = compactSet.hashCode();
        int secondHash = compactSet.hashCode();
        assertEquals("HashCode should be consistent across multiple invocations", firstHash, secondHash);

        // After a mutation the hashCode must change accordingly
        compactSet.remove("alpha");
        referenceSet.remove("alpha");
        assertEquals("HashCode after removal does not match reference Set", referenceSet.hashCode(), compactSet.hashCode());

        // Ensure that a different set with different contents yields a different hashCode (not required to be different,
        // but highly likely; we check that they are not equal to catch obvious errors)
        CompactSet<String> differentSet = new CompactSet<>();
        differentSet.add("gamma");
        assertNotEquals("Different contents should normally produce different hashCodes", compactSet.hashCode(), differentSet.hashCode());
    }
}
