package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link OffsetDateTimeConversions#toString(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toString_15_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a deterministic OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the OffsetDateTime to its ISO‑8601 string representation
        String actual = OffsetDateTimeConversions.toString(offsetDateTime, mockConverter);

        // Assert – the result must match the standard ISO_OFFSET_DATE_TIME format
        String expected = offsetDateTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        assertEquals("The formatted string should match ISO_OFFSET_DATE_TIME", expected, actual);

        // Additional check – passing an incompatible type should result in a ClassCastException
        try {
            OffsetDateTimeConversions.toString("not an OffsetDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException ignored) {
            // Expected path – nothing to do
        }
    }
}
