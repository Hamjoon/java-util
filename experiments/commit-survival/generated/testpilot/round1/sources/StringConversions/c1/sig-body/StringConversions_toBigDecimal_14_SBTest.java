package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class StringConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // 1. Null input should be treated as empty and return BigDecimal.ZERO
        BigDecimal resultNull = StringConversions.toBigDecimal(null, null);
        assertEquals("Null input should return ZERO", BigDecimal.ZERO, resultNull);

        // 2. Empty string input should return BigDecimal.ZERO
        BigDecimal resultEmpty = StringConversions.toBigDecimal("", null);
        assertEquals("Empty string should return ZERO", BigDecimal.ZERO, resultEmpty);

        // 3. Valid numeric string should be parsed correctly
        BigDecimal expected = new BigDecimal("12345.6789");
        BigDecimal resultValid = StringConversions.toBigDecimal("12345.6789", null);
        assertEquals("Valid numeric string should be parsed to correct BigDecimal", expected, resultValid);

        // 4. String with leading/trailing whitespace should cause NumberFormatException -> IllegalArgumentException
        try {
            StringConversions.toBigDecimal("  42  ", null);
            fail("String with whitespace should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain original value",
                    e.getMessage().contains("Value '  42  ' not parseable as a BigDecimal value."));
        }

        // 5. Completely non‑numeric string should throw IllegalArgumentException
        try {
            StringConversions.toBigDecimal("not-a-number", null);
            fail("Non‑numeric string should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain original value",
                    e.getMessage().contains("Value 'not-a-number' not parseable as a BigDecimal value."));
        }
    }
}
