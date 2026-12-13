package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Integer that fits in a Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, Matchers.instanceOf(Long.class));
        assertEquals(123L, n1.longValue());

        // 2. Integer that exceeds Long range → BigInteger
        Number n2 = MathUtilities.parseToMinimalNumericType("999999999999999999999");
        assertThat(n2, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger("999999999999999999999"), n2);

        // 3. Decimal that fits in Double precision
        Number n3 = MathUtilities.parseToMinimalNumericType("1.23");
        assertThat(n3, Matchers.instanceOf(Double.class));
        assertEquals(1.23, n3.doubleValue(), 0.0);

        // 4. Decimal that requires more than Double precision → BigDecimal
        Number n4 = MathUtilities.parseToMinimalNumericType("0.123456789123456789123456789");
        assertThat(n4, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("0.123456789123456789123456789"), n4);

        // 5. Null argument should throw IllegalArgumentException or NullPointerException
        try {
            MathUtilities.parseToMinimalNumericType(null);
            fail("Expected IllegalArgumentException or NullPointerException for null input");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // expected
        }

        // 6. Non‑numeric string should throw NumberFormatException
        try {
            MathUtilities.parseToMinimalNumericType("not-a-number");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException expected) {
            // expected
        }
    }
}
