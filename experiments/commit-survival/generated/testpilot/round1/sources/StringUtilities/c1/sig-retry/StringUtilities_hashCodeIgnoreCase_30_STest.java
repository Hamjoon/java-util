package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_STest {

    @Test
    public void testHashCodeIgnoreCase() {
        // The method should be case‑insensitive: the same letters in any case must yield the same hash.
        int hashSimple = StringUtilities.hashCodeIgnoreCase("simple");
        assertEquals(hashSimple, StringUtilities.hashCodeIgnoreCase("SIMPLE"));
        assertEquals(hashSimple, StringUtilities.hashCodeIgnoreCase("Simple"));
        assertEquals(hashSimple, StringUtilities.hashCodeIgnoreCase("sImPlE"));

        // The hash of an empty string is defined as 0.
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(""));

        // Null input is treated like an empty string – also 0.
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Different strings should (very likely) produce different hash codes.
        int hashAbc = StringUtilities.hashCodeIgnoreCase("abc");
        int hashDef = StringUtilities.hashCodeIgnoreCase("def");
        assertNotEquals(hashAbc, hashDef);

        // Verify that the method is deterministic – calling it twice with the same value returns the same result.
        int firstCall = StringUtilities.hashCodeIgnoreCase("Deterministic");
        int secondCall = StringUtilities.hashCodeIgnoreCase("Deterministic");
        assertEquals(firstCall, secondCall);
    }
}
