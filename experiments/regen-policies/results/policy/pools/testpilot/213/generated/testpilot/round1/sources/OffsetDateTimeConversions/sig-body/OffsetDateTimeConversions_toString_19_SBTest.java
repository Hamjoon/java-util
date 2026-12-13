package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import org.mockito.Mockito;

public class OffsetDateTimeConversions_toString_19_SBTest {

    @Test
    public void testToString() {
        // Arrange – a concrete OffsetDateTime instance and a mock Converter (not used by the method)
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        String result = OffsetDateTimeConversions.toString(odt, mockConverter);

        // Assert – the result must match the ISO‑OFFSET‑DATE‑TIME format
        assertEquals(odt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME), result);

        // Additional negative tests in the same method (allowed by the task)

        // 1. Passing an object of the wrong type should cause a ClassCastException
        try {
            OffsetDateTimeConversions.toString("not an OffsetDateTime", mockConverter);
            fail("Expected ClassCastException when passing a non‑OffsetDateTime object");
        } catch (ClassCastException expected) {
            // expected path – nothing to do
        }

        // 2. Passing null should result in a NullPointerException (the cast succeeds, but format() is called on null)
        try {
            OffsetDateTimeConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path – nothing to do
        }
    }
}
