package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_STest {

    @Test
    public void testParseToMinimalNumericType() {
        // Small integer – the current implementation returns a Long for any whole number
        Number n = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n, Matchers.instanceOf(Long.class));
        assertEquals(123L, n.longValue());

        // Integer just beyond int range – still a Long
        n = MathUtilities.parseToMinimalNumericType("2147483648");
        assertThat(n, Matchers.instanceOf(Long.class));
        assertEquals(2147483648L, n.longValue());

        // Very large integer – should be a BigInteger
        n = MathUtilities.parseToMinimalNumericType("9223372036854775808");
        assertThat(n, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger("9223372036854775808"), n);

        // Decimal that fits exactly in Float – Float
        n = MathUtilities.parseToMinimalNumericType("123.0");
        assertThat(n, Matchers.instanceOf(Float.class));
        assertEquals(123.0f, n.floatValue(), 0.0f);

        // Decimal requiring Double precision – Double
        n = MathUtilities.parseToMinimalNumericType("1.23456789");
        assertThat(n, Matchers.instanceOf(Double.class));
        assertEquals(1.23456789, n.doubleValue(), 1e-12);

        // Scientific notation – Double
        n = MathUtilities.parseToMinimalNumericType("1e3");
        assertThat(n, Matchers.instanceOf(Double.class));
        assertEquals(1000.0, n.doubleValue(), 0.0);

        // Invalid numeric string should throw NumberFormatException
        try {
            MathUtilities.parseToMinimalNumericType("abc");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
