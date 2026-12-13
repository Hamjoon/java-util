package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 */
public class MathUtilities_parseToMinimalNumericType_9_SDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Simple integer within Long range → Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, Matchers.instanceOf(Long.class));
        assertEquals(123L, n1.longValue());

        // 2. Long.MAX_VALUE → Long
        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertThat(n2, Matchers.instanceOf(Long.class));
        assertEquals(Long.MAX_VALUE, n2.longValue());

        // 3. Integer just beyond Long.MAX_VALUE → BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("9223372036854775808"); // Long.MAX_VALUE + 1
        assertThat(n3, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger("9223372036854775808"), n3);

        // 4. Negative integer just beyond Long.MIN_VALUE → BigInteger
        Number n4 = MathUtilities.parseToMinimalNumericType("-9223372036854775809"); // Long.MIN_VALUE - 1
        assertThat(n4, Matchers.instanceOf(BigInteger.class));
        assertEquals(new BigInteger("-9223372036854775809"), n4);

        // 5. Decimal that fits in Double → Double
        Number n5 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n5, Matchers.instanceOf(Double.class));
        assertEquals(123.45, n5.doubleValue(), 0.0);

        // 6. Decimal at Double.MAX_VALUE → BigDecimal (MathUtilities returns BigDecimal for this edge case)
        Number n6 = MathUtilities.parseToMinimalNumericType("1.7976931348623157E308");
        assertThat(n6, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1.7976931348623157E308"), n6);

        // 7. Decimal beyond Double range → BigDecimal
        Number n7 = MathUtilities.parseToMinimalNumericType("1.7976931348623157E309");
        assertThat(n7, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1.7976931348623157E309"), n7);

        // 8. High‑precision decimal → BigDecimal
        String highPrec = "0.123456789012345678901234567890123456789";
        Number n8 = MathUtilities.parseToMinimalNumericType(highPrec);
        assertThat(n8, Matchers.instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal(highPrec), n8);
    }
}
