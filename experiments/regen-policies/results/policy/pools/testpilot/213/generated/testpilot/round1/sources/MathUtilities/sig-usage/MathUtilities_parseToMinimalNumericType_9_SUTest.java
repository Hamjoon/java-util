package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer within Long range -> Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, Matchers.instanceOf(Long.class));
        assertEquals(123L, n1.longValue());

        // Decimal within Double precision -> Double
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n2, Matchers.instanceOf(Double.class));
        assertEquals(123.45, n2.doubleValue(), 0.000001);

        // Very large integer -> BigInteger
        String bigIntStr = "999999999999999999999";
        Number n3 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertThat(n3, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger(bigIntStr), n3);

        // High‑precision decimal -> BigDecimal
        String bigDecStr = "1.23456789012345678901";
        Number n4 = MathUtilities.parseToMinimalNumericType(bigDecStr);
        assertThat(n4, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal(bigDecStr), n4);

        // Negative long value
        Number n5 = MathUtilities.parseToMinimalNumericType("-42");
        assertThat(n5, Matchers.instanceOf(Long.class));
        assertEquals(-42L, n5.longValue());

        // Zero as integer
        Number n6 = MathUtilities.parseToMinimalNumericType("0");
        assertThat(n6, Matchers.instanceOf(Long.class));
        assertEquals(0L, n6.longValue());

        // Scientific notation that fits Double
        Number n7 = MathUtilities.parseToMinimalNumericType("1e6");
        assertThat(n7, Matchers.instanceOf(Double.class));
        assertEquals(1_000_000.0, n7.doubleValue(), 0.000001);
    }
}
