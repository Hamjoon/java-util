package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Period;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toPeriod_23_SBTest {

    @Test
    public void testToPeriod() {
        // Happy path – valid ISO‑8601 period string
        Period expected = Period.of(2, 3, 5); // P2Y3M5D
        Period actual = StringConversions.toPeriod("P2Y3M5D", null);
        assertEquals("Parsed period does not match expected value", expected, actual);

        // Sad path – malformed period string should result in IllegalArgumentException
        try {
            StringConversions.toPeriod("not-a-period", null);
            fail("Expected IllegalArgumentException for malformed period string");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message contains the original input for easier debugging
            assertThat(e.getMessage(), Matchers.containsString("Unable to parse 'not-a-period' as a Period."));
        }
    }
}
