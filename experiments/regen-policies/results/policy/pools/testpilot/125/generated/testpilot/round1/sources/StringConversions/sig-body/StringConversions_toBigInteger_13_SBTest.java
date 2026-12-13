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
        // Empty string should return BigInteger.ZERO
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger("", null));

        // Null input should also be treated as empty and return BigInteger.ZERO
        assertEquals(BigInteger.ZERO, StringConversions.toBigInteger(null, null));

        // Simple integer string
        assertEquals(new BigInteger("42"), StringConversions.toBigInteger("42", null));

        // Decimal string should be truncated toward zero
        assertEquals(new BigInteger("123"), StringConversions.toBigInteger("123.999", null));

        // Negative decimal string should be truncated toward zero
        assertEquals(new BigInteger("-5"), StringConversions.toBigInteger("-5.7", null));

        // Invalid numeric string should throw IllegalArgumentException
        try {
            StringConversions.toBigInteger("not-a-number", null);
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("not-a-number"));
        }
    }
}
