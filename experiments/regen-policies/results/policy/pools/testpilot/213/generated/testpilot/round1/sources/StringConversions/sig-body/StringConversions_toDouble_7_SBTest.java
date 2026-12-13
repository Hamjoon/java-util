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
        // null input should be treated as empty and return 0.0
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble(null, null));

        // empty string should return 0.0
        assertEquals(Double.valueOf(0.0), StringConversions.toDouble("", null));

        // a valid numeric string should be parsed correctly
        assertEquals(Double.valueOf(123.456), StringConversions.toDouble("123.456", null));

        // a string that cannot be parsed should cause IllegalArgumentException
        try {
            StringConversions.toDouble("not-a-number", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Value 'not-a-number' not parseable"));
        }

        // whitespace is not considered empty; it should also trigger an exception
        try {
            StringConversions.toDouble("   ", null);
            fail("Expected IllegalArgumentException for whitespace input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Value '   ' not parseable"));
        }
    }
}
