package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toLong_1_SBTest {

    @Test
    public void testToLong() {
        // Arrange: a known instant and its epoch milli
        long expectedEpochMilli = 1_617_283_945_123L; // arbitrary epoch millis
        Instant instant = Instant.ofEpochMilli(expectedEpochMilli);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));

        // A mock Converter – the method does not use it, but we provide one to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        long actual = ZonedDateTimeConversions.toLong(zdt, mockConverter);

        // Assert: the returned value matches the epoch milli of the ZonedDateTime
        assertEquals("Epoch milli should match the ZonedDateTime's instant", expectedEpochMilli, actual);

        // Additional check: passing an incompatible type should result in a ClassCastException
        try {
            ZonedDateTimeConversions.toLong("not a ZonedDateTime", mockConverter);
            fail("Expected ClassCastException when converting a non‑ZonedDateTime object");
        } catch (ClassCastException e) {
            // Expected path – optionally verify the message contains the offending class name
            assertTrue(e.getMessage().contains("java.lang.String"));
        }
    }
}
