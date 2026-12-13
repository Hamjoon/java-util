package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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
        // Arrange – a mock Converter with a non‑null options object (UTC zone)
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Act & Assert – epoch 0 (1970‑01‑01T00:00:00Z)
        BigInteger zero = BigInteger.ZERO;
        OffsetDateTime resultZero = BigIntegerConversions.toOffsetDateTime(zero, mockConverter);
        OffsetDateTime expectedZero = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
        assertEquals("Conversion of BigInteger.ZERO should yield the epoch offset date‑time",
                     expectedZero, resultZero);

        // Act & Assert – a non‑zero timestamp (2021‑01‑01T00:00:00.123Z)
        long millis = 1609459200123L; // 2021‑01‑01T00:00:00.123Z
        BigInteger bigMillis = BigInteger.valueOf(millis);
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(bigMillis, mockConverter);
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC);
        assertEquals("Conversion of a positive millisecond value should match the expected OffsetDateTime",
                     expected, result);
    }
}
