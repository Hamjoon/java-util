package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toOffsetDateTime_12_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a mock Converter (the implementation does not use it for BigInteger)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – a non‑zero epoch millisecond value
        long epochMillis = 1_615_734_566_123L; // 2021‑03‑14T15:09:26.123Z
        BigInteger bigInt = BigInteger.valueOf(epochMillis);
        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(bigInt, mockConverter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
        assertEquals("Conversion of a positive epoch‑millis BigInteger should match", expected, actual);

        // Act & Assert – the zero epoch (1970‑01‑01T00:00:00Z)
        OffsetDateTime zeroActual = BigIntegerConversions.toOffsetDateTime(BigInteger.ZERO, mockConverter);
        OffsetDateTime zeroExpected = Instant.EPOCH.atOffset(ZoneOffset.UTC);
        assertEquals("Conversion of zero epoch BigInteger should be the epoch offset date‑time", zeroExpected, zeroActual);
    }
}
