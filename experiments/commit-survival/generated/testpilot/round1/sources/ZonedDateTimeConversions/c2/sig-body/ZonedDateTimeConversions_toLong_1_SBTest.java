package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class ZonedDateTimeConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known epoch‑millisecond value and a ZonedDateTime representing it
        long expectedEpochMilli = 1622548800000L; // 2021‑06‑01T12:00:00Z
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(expectedEpochMilli), ZoneId.of("UTC"));

        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        long actual = ZonedDateTimeConversions.toLong(zdt, mockConverter);

        // Assert: the returned value matches the epoch‑millisecond of the ZonedDateTime
        assertEquals(expectedEpochMilli, actual);

        // Additional check: passing a null source should result in a NullPointerException
        try {
            ZonedDateTimeConversions.toLong(null, mockConverter);
            fail("Expected NullPointerException when source object is null");
        } catch (NullPointerException ignored) {
            // Expected path – test passes
        }
    }
}
