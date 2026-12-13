package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link CompactSet#hashCode()} implementation.
 */
public class CompactSet_hashCode_15_SBTest {

    @Test
    public void testHashCode() {
        // ---- empty set -------------------------------------------------------
        CompactSet<String> emptyCompact = new CompactSet<>();
        Set<String> emptyReference = new HashSet<>();

        assertEquals("Hash code of an empty CompactSet should match an empty HashSet",
                emptyReference.hashCode(),
                emptyCompact.hashCode());

        // ---- non‑empty set ----------------------------------------------------
        CompactSet<String> compact = new CompactSet<>();
        compact.add("alpha");
        compact.add("beta");
        compact.add("gamma");

        Set<String> reference = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));

        assertEquals("Hash code of a populated CompactSet should match a HashSet with the same elements",
                reference.hashCode(),
                compact.hashCode());

        // ---- mutability check -------------------------------------------------
        // Remove an element and verify that the hash code changes accordingly.
        compact.remove("beta");
        reference.remove("beta");

        assertEquals("After removal, hash codes should still be equal",
                reference.hashCode(),
                compact.hashCode());

        // Add a new element and verify again.
        compact.add("delta");
        reference.add("delta");

        assertEquals("After addition, hash codes should still be equal",
                reference.hashCode(),
                compact.hashCode());
    }
}
