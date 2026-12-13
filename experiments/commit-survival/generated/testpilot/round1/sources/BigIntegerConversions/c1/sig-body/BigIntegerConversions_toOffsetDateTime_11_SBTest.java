package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

public class BigIntegerConversions_toOffsetDateTime_11_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a mock Converter (the implementation does not use it for BigInteger)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – epoch 0 (1970‑01‑01T00:00:00Z)
        BigInteger zero = BigInteger.ZERO;
        OffsetDateTime resultZero = BigIntegerConversions.toOffsetDateTime(zero, mockConverter);
        OffsetDateTime expectedZero = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
        assertEquals("Conversion of BigInteger.ZERO should yield the epoch offset date‑time", expectedZero, resultZero);

        // Act & Assert – a non‑zero timestamp (2021‑01‑01T00:00:00.123Z)
        long millis = 1609459200123L; // 2021‑01‑01T00:00:00.123Z
        BigInteger bigMillis = BigInteger.valueOf(millis);
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(bigMillis, mockConverter);
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC);
        assertEquals("Conversion of a positive millisecond value should match the expected OffsetDateTime", expected, result);
    }
}
