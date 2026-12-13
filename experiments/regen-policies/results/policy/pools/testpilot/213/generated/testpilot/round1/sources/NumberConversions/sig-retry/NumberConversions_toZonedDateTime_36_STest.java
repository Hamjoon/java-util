package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class NumberConversions_toZonedDateTime_36_STest {

    @Test
    public void testToZonedDateTime_WithZonedDateTimeInput_ReturnsSameInstance() {
        // Arrange: a ZonedDateTime instance that should be returned unchanged
        ZonedDateTime expected = ZonedDateTime.parse("2023-01-01T12:00:00Z");

        // Act: invoke the overload that does not require a Converter
        ZonedDateTime actual = NumberConversions.toZonedDateTime(expected);

        // Assert: the returned value is equal to the input ZonedDateTime
        assertEquals("The returned ZonedDateTime should be equal to the input", expected, actual);
    }
}
