package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known instant and the equivalent LocalDateTime in UTC
        Instant instant = Instant.parse("2023-01-01T12:34:56.789Z");
        long expected = instant.toEpochMilli();
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);

        // Act: call the method under test with the LocalDateTime and a null converter
        long actual = LocalDateTimeConversions.toLong(ldt, null);

        // Assert: the returned epoch‑millis matches the instant's epoch‑millis
        assertEquals("Epoch milliseconds should match the Instant's epoch milliseconds",
                     expected, actual);
    }
}
