package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BigIntegerConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // Normal conversion from BigInteger to BigDecimal
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal result = BigIntegerConversions.toBigDecimal(bigInt, mockConverter);
        assertEquals(new BigDecimal(bigInt), result);

        // Passing an object that is not a BigInteger should cause a ClassCastException
        try {
            BigIntegerConversions.toBigDecimal("not a BigInteger", mockConverter);
            fail("Expected ClassCastException when input is not a BigInteger");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Passing null should cause a NullPointerException
        try {
            BigIntegerConversions.toBigDecimal(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
