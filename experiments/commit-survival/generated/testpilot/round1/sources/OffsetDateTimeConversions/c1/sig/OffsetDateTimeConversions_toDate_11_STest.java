package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDate_11_STest {

    @Test
    public void testToDate() {
        // Create a deterministic OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_000_000,   // hour, minute, second, nanosecond
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected epoch milliseconds derived from the OffsetDateTime
        long expectedMillis = offsetDateTime.toInstant().toEpochMilli();

        // Mock a Converter – the implementation under test does not use it for OffsetDateTime inputs,
        // but the method signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Invoke the method under test
        Date result = OffsetDateTimeConversions.toDate(offsetDateTime, mockConverter);

        // Verify the result
        assertNotNull("Resulting Date should not be null", result);
        assertEquals("Date should represent the same instant as the OffsetDateTime",
                expectedMillis, result.getTime());
    }
}
