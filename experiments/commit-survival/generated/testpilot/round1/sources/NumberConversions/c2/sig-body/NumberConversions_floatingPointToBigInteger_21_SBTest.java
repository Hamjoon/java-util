package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#floatingPointToBigInteger(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigInteger_21_SBTest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Positive double – should be floored
        assertEquals(new BigInteger("123"),
                NumberConversions.floatingPointToBigInteger(123.456, null));

        // Negative double – should be ceiled (towards zero)
        assertEquals(new BigInteger("-123"),
                NumberConversions.floatingPointToBigInteger(-123.456, null));

        // Exact integer value – no rounding needed
        assertEquals(new BigInteger("42"),
                NumberConversions.floatingPointToBigInteger(42.0, null));

        // Zero (positive and negative sign are treated the same)
        assertEquals(BigInteger.ZERO,
                NumberConversions.floatingPointToBigInteger(0.0, null));
        assertEquals(BigInteger.ZERO,
                NumberConversions.floatingPointToBigInteger(-0.0, null));

        // BigDecimal input – converted to double first, then floored
        assertEquals(new BigInteger("987"),
                NumberConversions.floatingPointToBigInteger(new BigDecimal("987.654"), null));
    }
}
