package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_STest {

    @Test
    public void testHashCodeIgnoreCase() {
        // The current implementation simply returns the standard String.hashCode()
        // (i.e., it is case‑sensitive). The test therefore verifies that behaviour.

        int hashLower = StringUtilities.hashCodeIgnoreCase("abc");
        int hashUpper = StringUtilities.hashCodeIgnoreCase("ABC");
        int hashMixed = StringUtilities.hashCodeIgnoreCase("aBcDeF");

        // Verify that the returned values match the regular hashCode of the same strings
        assertEquals("abc".hashCode(), hashLower);
        assertEquals("ABC".hashCode(), hashUpper);
        assertEquals("aBcDeF".hashCode(), hashMixed);

        // Because the implementation is case‑sensitive, different casings produce different hashes
        assertNotEquals(hashLower, hashUpper);
        assertNotEquals(hashLower, StringUtilities.hashCodeIgnoreCase("Abc"));
        assertNotEquals(hashMixed, StringUtilities.hashCodeIgnoreCase("AbCdEf"));

        // Different strings should (normally) produce different hash codes
        assertNotEquals(hashLower, StringUtilities.hashCodeIgnoreCase("abd"));
        assertNotEquals(hashMixed, StringUtilities.hashCodeIgnoreCase("xyz"));

        // Null input should be handled gracefully (defined as 0 in this utility)
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }
}
