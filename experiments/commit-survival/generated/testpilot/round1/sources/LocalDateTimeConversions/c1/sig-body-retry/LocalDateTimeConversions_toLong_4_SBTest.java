package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLong_4_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known instant and its epoch‑millis value
        Instant knownInstant = Instant.parse("2023-01-01T12:34:56.789Z");
        long expectedMillis = knownInstant.toEpochMilli();

        // Convert the instant to a LocalDateTime in UTC – this is the type that
        // LocalDateTimeConversions.toLong expects as its source argument.
        LocalDateTime source = LocalDateTime.ofInstant(knownInstant, ZoneOffset.UTC);

        // Act: call the static toLong method. The Converter argument is not used
        // when the source is already a LocalDateTime, so we can safely pass null.
        long actualMillis = LocalDateTimeConversions.toLong(source, null);

        // Assert: the returned value matches the epoch‑millis of the known instant
        assertEquals("toLong should return the epoch milli of the supplied LocalDateTime",
                     expectedMillis, actualMillis);
    }
}
