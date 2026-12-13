package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SDUTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Same characters, different cases – hash codes must be identical
        String mixed = "TeStInG";
        String lower = "testing";
        String upper = "TESTING";

        int expected = upper.hashCode(); // any case works; using upper for clarity
        assertEquals("Hash should be case‑insensitive (mixed vs upper)", expected,
                StringUtilities.hashCodeIgnoreCase(mixed));
        assertEquals("Hash should be case‑insensitive (lower vs upper)", expected,
                StringUtilities.hashCodeIgnoreCase(lower));
        assertEquals("Hash should be case‑insensitive (upper vs upper)", expected,
                StringUtilities.hashCodeIgnoreCase(upper));

        // Empty string – should match String's hashCode for empty string (0)
        assertEquals("Empty string hash must be 0", "".hashCode(),
                StringUtilities.hashCodeIgnoreCase(""));

        // Different strings should (almost always) produce different hashes
        int hashHello = StringUtilities.hashCodeIgnoreCase("Hello");
        int hashWorld = StringUtilities.hashCodeIgnoreCase("World");
        assertNotEquals("Different strings should yield different hashes", hashHello, hashWorld);

        // Verify against Java's built‑in case‑insensitive hash calculation
        String sample = "CedarSoftware";
        int javaCalc = sample.toUpperCase().hashCode(); // standard case‑insensitive hash
        assertEquals("Utility method must match Java's case‑insensitive hash", javaCalc,
                StringUtilities.hashCodeIgnoreCase(sample));
    }
}
