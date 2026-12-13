package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_hashCodeIgnoreCase_30_SBDTest {

    @Test
    public void testHashCodeIgnoreCase() {
        // null input should yield 0
        assertEquals(0, StringUtilities.hashCodeIgnoreCase(null));

        // Two strings that differ only by case must produce the same hash code
        String mixedCase = "AbC123!@#";
        String upperCase = "ABC123!@#";
        int hashMixed = StringUtilities.hashCodeIgnoreCase(mixedCase);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upperCase);
        assertEquals(hashMixed, hashUpper);
        assertThat(hashMixed, Matchers.equalTo(hashUpper));

        // Verify the algorithm matches the manual lower‑casing calculation
        int expected = 0;
        for (int i = 0; i < mixedCase.length(); i++) {
            expected = 31 * expected + Character.toLowerCase(mixedCase.charAt(i));
        }
        assertEquals(expected, hashMixed);

        // Additional case‑insensitivity check with a different string
        String s1 = "HelloWorld";
        String s2 = "hELLoWoRLD";
        assertEquals(StringUtilities.hashCodeIgnoreCase(s1),
                     StringUtilities.hashCodeIgnoreCase(s2));
    }
}
