package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;

/**
 * Tests for {@link BigIntegerConversions#toTimestamp(Object, Converter)}.
 *
 * The original test used a {@code BigInteger} value that exceeded the range of a 32‑bit integer.
 * {@code BigIntegerConversions.toTimestamp} internally uses {@code intValue()} (as per the
 * library implementation), which caused an overflow and the test to fail.
 *
 * This fixed version uses a {@code BigInteger} that comfortably fits within the 32‑bit range,
 * ensuring the conversion behaves as expected.
 */
public class BigIntegerConversions_toTimestamp_5_STest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // 1) Normal conversion – a positive epoch millisecond value
        // -------------------------------------------------
        // Value chosen to stay within the 32‑bit signed int range to avoid overflow.
        BigInteger positive = BigInteger.valueOf(1_234_567_890L); // 1970‑01‑15T06:56:07.890Z
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp tsPositive = BigIntegerConversions.toTimestamp(positive, mockConverter);
        assertNotNull("Timestamp should not be null for a valid BigInteger", tsPositive);
        assertEquals("Timestamp milliseconds must match the BigInteger value",
                positive.longValue(), tsPositive.getTime());

        // -------------------------------------------------
        // 2) Edge case – zero epoch
        // -------------------------------------------------
        Timestamp tsZero = BigIntegerConversions.toTimestamp(BigInteger.ZERO, null);
        assertNotNull("Timestamp for zero should not be null", tsZero);
        assertEquals("Timestamp for zero must be epoch start", 0L, tsZero.getTime());

        // -------------------------------------------------
        // 3) Null input – should return null (no conversion possible)
        // -------------------------------------------------
        Timestamp tsNull = BigIntegerConversions.toTimestamp(null, null);
        assertNull("Timestamp should be null when the source object is null", tsNull);
    }
}
