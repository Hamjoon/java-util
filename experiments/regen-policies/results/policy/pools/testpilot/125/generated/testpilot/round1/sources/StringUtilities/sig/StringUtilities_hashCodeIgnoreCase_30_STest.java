package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#hashCodeIgnoreCase(String)}.
 */
public class StringUtilities_hashCodeIgnoreCase_30_STest {

    @Test
    public void testHashCodeIgnoreCase() {
        // Same characters, different cases → identical hash codes
        String mixedCase = "TeStInG";
        String upperCase = mixedCase.toUpperCase();
        String lowerCase = mixedCase.toLowerCase();

        int hashMixed = StringUtilities.hashCodeIgnoreCase(mixedCase);
        int hashUpper = StringUtilities.hashCodeIgnoreCase(upperCase);
        int hashLower = StringUtilities.hashCodeIgnoreCase(lowerCase);

        assertThat(hashMixed, Matchers.equalTo(hashUpper));
        assertThat(hashMixed, Matchers.equalTo(hashLower));

        // Verify that the implementation is equivalent to the standard
        // String.toUpperCase().hashCode() contract for non‑null strings
        int expected = mixedCase.toUpperCase().hashCode();
        assertThat(hashMixed, Matchers.equalTo(expected));

        // Empty string should yield the same hash as "" .toUpperCase().hashCode()
        assertThat(StringUtilities.hashCodeIgnoreCase(""),
                   Matchers.equalTo("".toUpperCase().hashCode()));

        // Null input – the documented behaviour of StringUtilities is to return 0
        assertThat(StringUtilities.hashCodeIgnoreCase(null), Matchers.equalTo(0));
    }
}
