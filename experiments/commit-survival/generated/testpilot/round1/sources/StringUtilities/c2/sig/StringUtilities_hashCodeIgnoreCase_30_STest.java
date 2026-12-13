package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_STest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Same letters, different cases should yield identical hash codes
        int hashLower = StringUtilities.hashCodeIgnoreCase("abc");
        int hashUpper = StringUtilities.hashCodeIgnoreCase("ABC");
        int hashMixed = StringUtilities.hashCodeIgnoreCase("aBcDeF");
        assertEquals(hashLower, hashUpper);
        assertEquals(hashLower, StringUtilities.hashCodeIgnoreCase("Abc"));
        assertEquals(hashMixed, StringUtilities.hashCodeIgnoreCase("AbCdEf"));

        // The implementation should be equivalent to the hash code of the upper‑cased string
        assertEquals("abc".toUpperCase().hashCode(), hashLower);
        assertEquals("aBcDeF".toUpperCase().hashCode(), hashMixed);

        // Different strings should (normally) produce different hash codes
        assertNotEquals(hashLower, StringUtilities.hashCodeIgnoreCase("abd"));
        assertNotEquals(hashMixed, StringUtilities.hashCodeIgnoreCase("xyz"));

        // Null input should be handled gracefully (defined as 0 in this utility)
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));
    }
}
