package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toZonedDateTime(Object, Converter)}.
 */
public class MapConversions_toZonedDateTime_31_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a well‑formed ISO‑8601 ZonedDateTime string
        String isoString = "2023-03-15T10:15:30+01:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);

        // A dummy Converter – the method under test does not need it for String inputs,
        // but the signature requires a non‑null argument.
        Converter dummyConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        ZonedDateTime actual = MapConversions.toZonedDateTime(isoString, dummyConverter);

        // Assert: the result matches the expected ZonedDateTime
        assertEquals("The converted ZonedDateTime should match the parsed value", expected, actual);
    }
}
