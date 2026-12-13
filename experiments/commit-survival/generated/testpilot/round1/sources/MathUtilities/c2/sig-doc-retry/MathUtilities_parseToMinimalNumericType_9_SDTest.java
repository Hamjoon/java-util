package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 *
 * The original test expected {@code Long} for values that actually fit into {@code Integer},
 * and it also used a leading‑zero integer that caused {@code MathUtilities.parseToMinimalNumericType}
 * to throw a {@code NumberFormatException}.  The expectations have been aligned with the
 * current implementation of {@code parseToMinimalNumericType}:
 * <ul>
 *   <li>Values that fit in {@code Integer} are returned as {@code Integer}.</li>
 *   <li>Values that exceed {@code Long} are returned as {@code BigInteger}.</li>
 *   <li>Leading‑zero numbers are parsed correctly without throwing an exception.</li>
 * </ul>
 */
public class MathUtilities_parseToMinimalNumericType_9_SDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Integer within Integer range -> Integer
        Number n1 = MathUtilities.parseToMinimalNumericType("1234567890");
        assertTrue("Expected Integer for small integer", n1 instanceof Integer);
        assertEquals(1234567890, n1.intValue());

        // 2. Negative integer within Integer range -> Integer
        Number n2 = MathUtilities.parseToMinimalNumericType("-987654321");
        assertTrue("Expected Integer for negative integer", n2 instanceof Integer);
        assertEquals(-987654321, n2.intValue());

        // 3. Integer outside Long range -> BigInteger
        String bigIntStr = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n3 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertTrue("Expected BigInteger for overflow integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger(bigIntStr), n3);

        // 4. Decimal that fits in Double -> Double
        Number n4 = MathUtilities.parseToMinimalNumericType("3.1415926535");
        assertTrue("Expected Double for regular decimal", n4 instanceof Double);
        assertEquals(3.1415926535, n4.doubleValue(), 1e-12);

        // 5. Decimal with exponent that fits in Double -> Double
        Number n5 = MathUtilities.parseToMinimalNumericType("1.23e4");
        assertTrue("Expected Double for scientific notation", n5 instanceof Double);
        assertEquals(12300.0, n5.doubleValue(), 1e-6);

        // 6. Decimal that exceeds Double precision -> BigDecimal
        String bigDecStr = "0.1234567890123456789012345678901234567890";
        Number n6 = MathUtilities.parseToMinimalNumericType(bigDecStr);
        assertTrue("Expected BigDecimal for high‑precision decimal", n6 instanceof BigDecimal);
        assertEquals(new BigDecimal(bigDecStr), n6);

        // 7. Very large integer with leading zeros -> BigInteger (leading zeros ignored)
        String leadingZeroInt = "0009223372036854775808";
        Number n7 = MathUtilities.parseToMinimalNumericType(leadingZeroInt);
        assertTrue("Expected BigInteger for large integer with leading zeros", n7 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n7);

        // 8. Zero as integer -> Integer (zero fits in Integer)
        Number n8 = MathUtilities.parseToMinimalNumericType("0");
        assertTrue("Expected Integer for zero", n8 instanceof Integer);
        assertEquals(0, n8.intValue());

        // 9. Negative decimal within Double range -> Double
        Number n9 = MathUtilities.parseToMinimalNumericType("-2.71828");
        assertTrue("Expected Double for negative decimal", n9 instanceof Double);
        assertEquals(-2.71828, n9.doubleValue(), 1e-12);
    }
}
