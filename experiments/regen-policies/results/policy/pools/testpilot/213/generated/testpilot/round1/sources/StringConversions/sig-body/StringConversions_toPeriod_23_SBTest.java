package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.Period;

/**
 * Tests for {@link StringConversions#toPeriod(Object, Converter)}.
 */
public class StringConversions_toPeriod_23_SBTest {

    @Test
    public void testToPeriod() {
        // ----- happy path ----------------------------------------------------
        // ISO‑8601 period string
        String validPeriod = "P2Y3M5D";
        Period result = StringConversions.toPeriod(validPeriod, null);
        assertEquals("Parsed period does not match expected value", Period.of(2, 3, 5), result);

        // ----- error handling ------------------------------------------------
        // malformed period string should cause IllegalArgumentException
        String invalidPeriod = "not-a-period";
        try {
            StringConversions.toPeriod(invalidPeriod, null);
            fail("Expected IllegalArgumentException for malformed period string");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the original input
            assertThat(e.getMessage(), Matchers.containsString("Unable to parse '" + invalidPeriod + "'"));
        }
    }
}
