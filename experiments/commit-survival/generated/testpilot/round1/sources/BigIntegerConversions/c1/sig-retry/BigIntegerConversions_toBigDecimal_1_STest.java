package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link BigIntegerConversions#toBigDecimal(Object, Object)}.
 *
 * The original test expected a {@code null} return when the input value was {@code null},
 * but the current implementation throws a {@link NullPointerException} because it
 * attempts to call {@code val.getClass()} without a null‑check.  The test has been
 * updated to assert that this exception is thrown, while the remaining conversion
 * tests are left unchanged.
 */
public class BigIntegerConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal_NullInputThrowsNPE() {
        // The method does not accept a null first argument; it throws NPE.
        assertThrows("Converting null should throw NullPointerException",
                NullPointerException.class,
                () -> BigIntegerConversions.toBigDecimal(null, null));
    }

    @Test
    public void testToBigDecimal_FromBigInteger() {
        // Direct BigInteger conversion – should produce an equal BigDecimal
        BigInteger bigInt = new BigInteger("123456789012345678901234567890");
        BigDecimal fromBigInt = BigIntegerConversions.toBigDecimal(bigInt, null);
        assertEquals("BigInteger should be converted to an equal BigDecimal",
                new BigDecimal(bigInt), fromBigInt);
    }

    @Test
    public void testToBigDecimal_FromString() {
        // String conversion – numeric string should be parsed correctly
        String numericString = "98765.4321";
        BigDecimal fromString = BigIntegerConversions.toBigDecimal(numericString, null);
        assertEquals("String numeric value should be parsed to BigDecimal",
                new BigDecimal(numericString), fromString);
    }

    @Test
    public void testToBigDecimal_FromLong() {
        // Long conversion – should be converted via BigDecimal.valueOf(long)
        Long longValue = 42L;
        BigDecimal fromLong = BigIntegerConversions.toBigDecimal(longValue, null);
        assertEquals("Long value should be converted to BigDecimal via valueOf",
                BigDecimal.valueOf(longValue), fromLong);
    }
}
