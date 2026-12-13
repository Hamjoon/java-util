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
 */
public class BigIntegerConversions_toTimestamp_5_STest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // 1) Normal conversion – a positive epoch millisecond value
        // -------------------------------------------------
        BigInteger positive = BigInteger.valueOf(1_622_548_800_123L); // 2021‑06‑01T12:00:00.123Z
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
