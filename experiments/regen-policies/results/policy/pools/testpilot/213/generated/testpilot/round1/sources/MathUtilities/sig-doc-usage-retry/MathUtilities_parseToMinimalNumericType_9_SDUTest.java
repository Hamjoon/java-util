package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SDUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer value that fits in a Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, Matchers.instanceOf(Long.class));
        assertEquals(123L, n1.longValue());

        // Decimal value that fits in a Double
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n2, Matchers.instanceOf(Double.class));
        assertEquals(123.45, n2.doubleValue(), 0.000001);

        // Very large integer that exceeds Long range → BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("999999999999999999999");
        assertThat(n3, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger("999999999999999999999"), n3);

        // High‑precision decimal that exceeds Double precision → BigDecimal
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23456789012345678901");
        assertThat(n4, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1.23456789012345678901"), n4);

        // Null argument should raise NullPointerException (as current implementation does)
        assertThrows(NullPointerException.class,
                () -> MathUtilities.parseToMinimalNumericType(null));

        // Non‑numeric string should raise NumberFormatException
        assertThrows(NumberFormatException.class,
                () -> MathUtilities.parseToMinimalNumericType("not-a-number"));
    }
}
