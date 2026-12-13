package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#floatingPointToBigInteger(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigInteger_21_STest {

    @Test
    public void testFloatingPointToBigInteger() {
        // null input should throw NullPointerException (the method does not accept null)
        assertThrows(NullPointerException.class,
                () -> NumberConversions.floatingPointToBigInteger(null, null));

        // Double – positive value truncates fractional part
        Double dPos = 123.987;
        BigInteger biPos = NumberConversions.floatingPointToBigInteger(dPos, null);
        assertEquals(BigInteger.valueOf(123), biPos);

        // Double – negative value truncates toward zero
        Double dNeg = -123.987;
        BigInteger biNeg = NumberConversions.floatingPointToBigInteger(dNeg, null);
        assertEquals(BigInteger.valueOf(-123), biNeg);

        // Float – positive value
        Float fPos = 45.67f;
        BigInteger biFPos = NumberConversions.floatingPointToBigInteger(fPos, null);
        assertEquals(BigInteger.valueOf(45), biFPos);

        // Float – negative value
        Float fNeg = -45.67f;
        BigInteger biFNeg = NumberConversions.floatingPointToBigInteger(fNeg, null);
        assertEquals(BigInteger.valueOf(-45), biFNeg);

        // BigDecimal – should also truncate fractional part
        BigDecimal bd = new BigDecimal("9876543210.999");
        BigInteger biBd = NumberConversions.floatingPointToBigInteger(bd, null);
        assertEquals(new BigInteger("9876543210"), biBd);
    }
}
