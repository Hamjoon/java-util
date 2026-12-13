package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class StringConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Empty string should return ZERO
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", null));

        // Null input should also return ZERO (StringUtilities.isEmpty treats null as empty)
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger(null, null));

        // Valid integer string
        BigInteger bigInt = new BigInteger("12345678901234567890");
        assertEquals(bigInt, StringConversions.toBigInteger("12345678901234567890", null));

        // Decimal string – fractional part is discarded (truncates toward zero)
        assertEquals(new BigInteger("123"), StringConversions.toBigInteger("123.999", null));
        assertEquals(new BigInteger("-123"), StringConversions.toBigInteger("-123.999", null));

        // Invalid numeric string should throw IllegalArgumentException with a cause
        try {
            StringConversions.toBigInteger("not a number", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not parseable"));
            assertNotNull("Cause should be present", e.getCause());
        }
    }
}
