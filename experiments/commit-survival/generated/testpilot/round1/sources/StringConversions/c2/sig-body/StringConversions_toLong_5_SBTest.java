package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_toLong_5_SBTest {

    @Test
    public void testToLong() {
        // 1. Empty or null strings should return 0L
        assertEquals(Long.valueOf(0L), StringConversions.toLong("", null));
        assertEquals(Long.valueOf(0L), StringConversions.toLong(null, null));

        // 2. Valid long string should be parsed correctly
        assertEquals(Long.valueOf(123456789L), StringConversions.toLong("123456789", null));
        assertEquals(Long.valueOf(-987654321L), StringConversions.toLong("-987654321", null));

        // 3. A numeric string that is not a plain long but can be parsed via BigDecimal
        //    (e.g., a decimal value). The implementation falls back to a BigDecimal based
        //    conversion; we expect it to truncate toward zero.
        assertEquals(Long.valueOf(42L), StringConversions.toLong("42.99", null));
        assertEquals(Long.valueOf(-42L), StringConversions.toLong("-42.99", null));

        // 4. Values outside the long range should cause IllegalArgumentException
        String tooBig = "9223372036854775808"; // Long.MAX_VALUE + 1
        try {
            StringConversions.toLong(tooBig, null);
            fail("Expected IllegalArgumentException for value beyond Long.MAX_VALUE");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("not parseable as a long value"));
            assertThat(e.getMessage(), containsString(String.valueOf(Long.MIN_VALUE)));
            assertThat(e.getMessage(), containsString(String.valueOf(Long.MAX_VALUE)));
        }

        // 5. Completely non‑numeric strings should also cause IllegalArgumentException
        String notANumber = "abc123";
        try {
            StringConversions.toLong(notANumber, null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("not parseable as a long value"));
        }
    }
}
