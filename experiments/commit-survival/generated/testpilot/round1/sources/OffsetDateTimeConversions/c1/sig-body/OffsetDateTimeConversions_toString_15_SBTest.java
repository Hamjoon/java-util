package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_15_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a known OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected string using the same formatter the conversion method uses
        String expected = offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        // A mock Converter – the method does not use it, but it must be non‑null
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        String actual = OffsetDateTimeConversions.toString(offsetDateTime, mockConverter);

        // Assert: the result matches the ISO‑8601 representation
        assertEquals("The string representation should match ISO_OFFSET_DATE_TIME format",
                     expected, actual);
    }
}
