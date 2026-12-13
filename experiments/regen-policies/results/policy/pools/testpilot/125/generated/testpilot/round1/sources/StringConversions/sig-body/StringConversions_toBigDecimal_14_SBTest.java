package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class StringConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // null input should be treated as empty and return ZERO
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal(null, null));

        // empty string input should return ZERO
        assertEquals(BigDecimal.ZERO, StringConversions.toBigDecimal("", null));

        // valid numeric string should be parsed correctly
        BigDecimal expected = new BigDecimal("12345.6789");
        assertEquals(expected, StringConversions.toBigDecimal("12345.6789", null));

        // negative numeric string should be parsed correctly
        expected = new BigDecimal("-42");
        assertEquals(expected, StringConversions.toBigDecimal("-42", null));

        // invalid numeric string should throw IllegalArgumentException
        try {
            StringConversions.toBigDecimal("not-a-number", null);
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Value 'not-a-number' not parseable as a BigDecimal value."));
        }
    }
}
