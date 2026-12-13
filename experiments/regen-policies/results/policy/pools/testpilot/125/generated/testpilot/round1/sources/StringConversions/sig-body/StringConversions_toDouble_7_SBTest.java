package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // Empty string should be treated as zero
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", null));

        // Null should also be treated as zero (StringUtilities.isEmpty handles null)
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble(null, null));

        // Valid double string
        assertEquals(Double.valueOf(123.45), StringConversions.toDouble("123.45", null));

        // Valid integer string – should be converted to a double value
        assertEquals(Double.valueOf(10.0), StringConversions.toDouble("10", null));

        // Invalid numeric string should throw IllegalArgumentException with a clear message
        try {
            StringConversions.toDouble("notANumber", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Value 'notANumber' not parseable as a double value"));
        }
    }
}
