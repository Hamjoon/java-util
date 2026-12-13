package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class NumberConversions_floatingPointToBigInteger_21_SBTest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Positive double – should be floored
        assertEquals(new BigInteger("123"),
                NumberConversions.floatingPointToBigInteger(123.456, null));

        // Negative double – should be ceiled (towards zero)
        assertEquals(new BigInteger("-123"),
                NumberConversions.floatingPointToBigInteger(-123.456, null));

        // Zero – edge case
        assertEquals(BigInteger.ZERO,
                NumberConversions.floatingPointToBigInteger(0.0, null));

        // Positive float – should be floored
        assertEquals(new BigInteger("5"),
                NumberConversions.floatingPointToBigInteger(5.9f, null));

        // Negative float – should be ceiled (towards zero)
        assertEquals(new BigInteger("-5"),
                NumberConversions.floatingPointToBigInteger(-5.1f, null));
    }
}
