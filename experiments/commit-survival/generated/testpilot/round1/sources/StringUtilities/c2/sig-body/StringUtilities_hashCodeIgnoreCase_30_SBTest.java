package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hashCodeIgnoreCase_30_SBTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // 1. null input should return 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // 2. Different case strings must yield the same hash code
        String mixedCase = "AbCdeFGhI";
        String lowerCase = "abcdefghi";
        String upperCase = "ABCDEFGHI";

        int hashMixed = StringUtilities.hashCodeIgnoreCase(mixedCase);
        int hashLower = StringUtilities.hashCodeIgnoreCase(lowerCase);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upperCase);

        assertEquals(hashMixed, hashLower);
        assertEquals(hashMixed, hashUpper);

        // 3. Verify the algorithm against a manual implementation
        int expected = manualHashIgnoreCase(mixedCase);
        assertEquals(expected, hashMixed);
    }

    /**
     * Replicates the algorithm used in {@link StringUtilities#hashCodeIgnoreCase(String)}.
     */
    private static int manualHashIgnoreCase(String s) {
        if (s == null) {
            return 0;
        }
        int hash = 0;
        for (int i = 0; i < s.length(); i++) {
            hash = 31 * hash + Character.toLowerCase(s.charAt(i));
        }
        return hash;
    }
}
