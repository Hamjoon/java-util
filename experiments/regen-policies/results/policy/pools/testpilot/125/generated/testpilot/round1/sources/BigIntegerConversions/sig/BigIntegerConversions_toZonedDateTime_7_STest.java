package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link BigIntegerConversions#toZonedDateTime(Object, Converter)}.
 */
public class BigIntegerConversions_toZonedDateTime_7_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known epoch‑second value and a mock Converter that supplies UTC.
        BigInteger epochSeconds = BigInteger.valueOf(1_600_000_000L); // 2020‑09‑13T12:26:40Z
        Converter converter = Mockito.mock(Converter.class);
        ZoneId utc = ZoneId.of("UTC");
        Mockito.when(converter.getDefaultZoneId()).thenReturn(utc);

        // Act: perform the conversion.
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(epochSeconds, converter);

        // Assert: the result must match the expected ZonedDateTime in UTC.
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds.longValue()), utc);
        assertEquals("Converted ZonedDateTime does not match expected value", expected, actual);
    }
}
