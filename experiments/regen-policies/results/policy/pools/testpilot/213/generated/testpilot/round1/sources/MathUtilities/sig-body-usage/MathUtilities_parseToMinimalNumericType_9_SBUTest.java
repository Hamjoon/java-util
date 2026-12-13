package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SBUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Integer within Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, Matchers.instanceOf(Long.class));
        assertEquals(123L, n1.longValue());

        // 2. Negative integer with leading zeros
        Number n2 = MathUtilities.parseToMinimalNumericType("-000456");
        assertThat(n2, Matchers.instanceOf(Long.class));
        assertEquals(-456L, n2.longValue());

        // 3. Decimal that fits in Double precision
        Number n3 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n3, Matchers.instanceOf(Double.class));
        assertEquals(123.45, n3.doubleValue(), 0.0);

        // 4. Decimal with a small exponent – still a Double
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertThat(n4, Matchers.instanceOf(Double.class));
        assertEquals(123.0, n4.doubleValue(), 0.0);

        // 5. Large integer beyond Long – should be BigInteger
        String bigIntStr = "999999999999999999999";
        Number n5 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertThat(n5, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger(bigIntStr), n5);

        // 6. Integer with many leading zeros – still a Long after stripping
        Number n6 = MathUtilities.parseToMinimalNumericType("00000000000000123");
        assertThat(n6, Matchers.instanceOf(Long.class));
        assertEquals(123L, n6.longValue());

        // 7. High‑precision decimal – requires BigDecimal
        String bigDecStr = "1.23456789012345678901";
        Number n7 = MathUtilities.parseToMinimalNumericType(bigDecStr);
        assertThat(n7, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal(bigDecStr), n7);

        // 8. Decimal with a huge exponent – should be BigDecimal
        Number n8 = MathUtilities.parseToMinimalNumericType("1.23e400");
        assertThat(n8, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1.23e400"), n8);

        // 9. Zero – should be a Long representing 0
        Number n9 = MathUtilities.parseToMinimalNumericType("0");
        assertThat(n9, Matchers.instanceOf(Long.class));
        assertEquals(0L, n9.longValue());

        // 10. Explicit plus sign – should be a Long
        Number n10 = MathUtilities.parseToMinimalNumericType("+42");
        assertThat(n10, Matchers.instanceOf(Long.class));
        assertEquals(42L, n10.longValue());
    }
}
