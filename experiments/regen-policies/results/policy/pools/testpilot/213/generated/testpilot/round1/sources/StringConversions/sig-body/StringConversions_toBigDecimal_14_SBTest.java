package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // 1. null input should be treated as empty and return BigDecimal.ZERO
        assertEquals("null input should return ZERO", BigDecimal.ZERO,
                StringConversions.toBigDecimal(null, (Converter) null));

        // 2. empty string should return BigDecimal.ZERO
        assertEquals("empty string should return ZERO", BigDecimal.ZERO,
                StringConversions.toBigDecimal("", (Converter) null));

        // 3. valid numeric string should be converted correctly
        String numeric = "12345.6789";
        BigDecimal expected = new BigDecimal(numeric);
        BigDecimal actual = StringConversions.toBigDecimal(numeric, (Converter) null);
        assertEquals("valid numeric string conversion", 0, expected.compareTo(actual));

        // 4. invalid numeric string should throw IllegalArgumentException with a NumberFormatException cause
        String invalid = "abc123";
        try {
            StringConversions.toBigDecimal(invalid, (Converter) null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            // Verify the message contains the original value
            assertThat(e.getMessage(), Matchers.containsString("Value '" + invalid + "' not parseable"));
            // Verify the cause is a NumberFormatException
            assertThat(e.getCause(), Matchers.instanceOf(NumberFormatException.class));
        }
    }
}
