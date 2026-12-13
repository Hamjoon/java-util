package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 */
public class MathUtilities_parseToMinimalNumericType_9_SDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // ----- Integer values that fit in Long -----
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for \"123\"", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue("Expected Long for Long.MAX_VALUE", n2 instanceof Long);
        assertEquals(Long.MAX_VALUE, n2.longValue());

        // ----- Integer values that exceed Long -> BigInteger -----
        String bigIntStr = new BigInteger("9223372036854775808").toString(); // Long.MAX_VALUE + 1
        Number n3 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertTrue("Expected BigInteger for value > Long.MAX_VALUE", n3 instanceof BigInteger);
        assertEquals(new BigInteger(bigIntStr), n3);

        // ----- Decimal values that fit in Double -----
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue("Expected Double for \"1.23\"", n4 instanceof Double);
        assertEquals(1.23, n4.doubleValue(), 0.0);

        // ----- Decimal values that need more precision -> BigDecimal -----
        String bigDecStr = "0.123456789012345678901234567890";
        Number n5 = MathUtilities.parseToMinimalNumericType(bigDecStr);
        assertTrue("Expected BigDecimal for high‑precision decimal", n5 instanceof BigDecimal);
        assertEquals(new BigDecimal(bigDecStr), n5);

        // ----- Invalid numeric string -----
        try {
            MathUtilities.parseToMinimalNumericType("not-a-number");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException expected) {
            // expected
        }

        // ----- Null argument -----
        try {
            MathUtilities.parseToMinimalNumericType(null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
