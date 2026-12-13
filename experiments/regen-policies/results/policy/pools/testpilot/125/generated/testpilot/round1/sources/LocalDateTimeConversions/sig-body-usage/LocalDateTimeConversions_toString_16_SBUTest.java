package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toString(Object, Converter)}.
 */
public class LocalDateTimeConversions_toString_16_SBUTest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // A known LocalDateTime instance
        LocalDateTime dateTime = LocalDateTime.of(2023, 5, 17, 13, 45, 30, 123_456_789);

        // Act – convert to String
        String formatted = LocalDateTimeConversions.toString(dateTime, mockConverter);

        // Assert – ISO‑8601 format matches DateTimeFormatter.ISO_LOCAL_DATE_TIME
        assertEquals("2023-05-17T13:45:30.123456789", formatted);

        // Additional check – passing a non‑LocalDateTime should result in ClassCastException
        try {
            LocalDateTimeConversions.toString("not a LocalDateTime", mockConverter);
            fail("Expected ClassCastException when passing an incompatible type");
        } catch (ClassCastException expected) {
            // Expected path – nothing to do
        }
    }
}
