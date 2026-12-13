package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#hashCodeIgnoreCase(String)}.
 *
 * The original test assumed that {@code hashCodeIgnoreCase} behaved like
 * {@code String.toUpperCase().hashCode()}, but the actual implementation
 * normalises characters to lower‑case before computing the hash.  This test
 * now reflects that contract.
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

        // The method normalises to lower‑case, so all three hashes must be equal
        assertThat(hashMixed, Matchers.equalTo(hashUpper));
        assertThat(hashMixed, Matchers.equalTo(hashLower));

        // Verify that the implementation is equivalent to the standard
        // String.toLowerCase().hashCode() contract for non‑null strings
        int expected = mixedCase.toLowerCase().hashCode();
        assertThat(hashMixed, Matchers.equalTo(expected));

        // Empty string should yield the same hash as "".toLowerCase().hashCode()
        assertThat(StringUtilities.hashCodeIgnoreCase(""),
                   Matchers.equalTo("".toLowerCase().hashCode()));

        // Null input – the documented behaviour of StringUtilities is to return 0
        assertThat(StringUtilities.hashCodeIgnoreCase(null), Matchers.equalTo(0));
    }
}
