package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringConversions_toDouble_7_SBTest {

    @Test
    public void testToDouble() {
        // Normal numeric string
        assertEquals(Double.valueOf(123.45), StringConversions.toDouble("123.45", null));

        // Empty string should be treated as zero
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", null));

        // Null input should also be treated as zero (StringUtilities.isEmpty handles null)
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble(null, null));

        // Invalid numeric string must throw IllegalArgumentException with proper message and cause
        try {
            StringConversions.toDouble("not-a-number", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Value 'not-a-number' not parseable"));
            assertNotNull("Cause should be the original parsing exception", e.getCause());
        }
    }
}
