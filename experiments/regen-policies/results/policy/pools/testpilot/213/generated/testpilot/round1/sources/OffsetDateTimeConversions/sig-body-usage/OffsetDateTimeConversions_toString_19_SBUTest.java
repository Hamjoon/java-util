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
public class OffsetDateTimeConversions_toString_19_SBUTest {

    @Test
    public void testToString() {
        // Arrange: a known OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Expected string using the same formatter the conversion method uses
        String expected = odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        // A mock Converter – the method does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        String actual = OffsetDateTimeConversions.toString(odt, mockConverter);

        // Assert: the formatted string matches the ISO‑OFFSET‑DATE‑TIME representation
        assertEquals("The formatted OffsetDateTime string should match ISO_OFFSET_DATE_TIME", expected, actual);

        // Additional negative tests in the same method (allowed by the task)

        // 1. Passing an object of the wrong type should result in a ClassCastException
        try {
            OffsetDateTimeConversions.toString("not an OffsetDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException e) {
            // expected
        }

        // 2. Passing null should result in a NullPointerException when the method tries to call format()
        try {
            OffsetDateTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null as the source object");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
