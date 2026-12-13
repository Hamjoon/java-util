package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class NumberConversions_floatingPointToBigInteger_21_SBTest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Positive double should be floored
        BigInteger posResult = NumberConversions.floatingPointToBigInteger(123.9, null);
        assertEquals(new BigInteger("123"), posResult);

        // Positive float should be floored
        BigInteger posFloatResult = NumberConversions.floatingPointToBigInteger(45.7f, null);
        assertEquals(new BigInteger("45"), posFloatResult);

        // Negative double should be ceiled (rounded toward zero)
        BigInteger negResult = NumberConversions.floatingPointToBigInteger(-123.9, null);
        assertEquals(new BigInteger("-123"), negResult);

        // Negative float should be ceiled (rounded toward zero)
        BigInteger negFloatResult = NumberConversions.floatingPointToBigInteger(-45.7f, null);
        assertEquals(new BigInteger("-45"), negFloatResult);

        // Zero should stay zero
        BigInteger zeroResult = NumberConversions.floatingPointToBigInteger(0.0, null);
        assertEquals(BigInteger.ZERO, zeroResult);
    }
}
