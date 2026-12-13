package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toZonedDateTime(Object, Converter)}.
 */
public class DoubleConversions_toZonedDateTime_8_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known instant and its epoch‑millisecond representation as a Double
        Instant instant = Instant.parse("2020-01-02T03:04:05.123Z");
        Double epochMillis = (double) instant.toEpochMilli();

        // A mock Converter – the method under test does not need it for a Double input,
        // but the signature requires a non‑null value.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Double to a ZonedDateTime
        ZonedDateTime result = DoubleConversions.toZonedDateTime(epochMillis, mockConverter);

        // Assert: the result should represent the same instant in the system default zone
        ZonedDateTime expected = instant.atZone(ZoneId.systemDefault());

        // Compare the underlying instant (epoch‑millis) to avoid zone‑offset differences
        assertEquals("Epoch milliseconds should match",
                expected.toInstant().toEpochMilli(),
                result.toInstant().toEpochMilli());

        // Verify that the zone is the system default zone
        assertEquals("ZoneId should be the system default",
                ZoneId.systemDefault(),
                result.getZone());
    }
}
