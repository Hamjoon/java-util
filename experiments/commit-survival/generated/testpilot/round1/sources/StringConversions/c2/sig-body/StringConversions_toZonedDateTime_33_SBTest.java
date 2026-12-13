package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class StringConversions_toZonedDateTime_33_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – create a mock Converter that returns a known ZoneId (UTC)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act – convert a well‑formed ISO‑8601 date‑time string (no zone information)
        String dateString = "2022-01-01T12:00:00";
        ZonedDateTime result = StringConversions.toZonedDateTime(dateString, converter);

        // Assert – the returned ZonedDateTime should have the same local fields and the UTC zone
        ZonedDateTime expected = ZonedDateTime.of(2022, 1, 1, 12, 0, 0, 0, ZoneId.of("UTC"));
        assertEquals("The ZonedDateTime should be parsed using the converter's ZoneId (UTC).",
                     expected, result);

        // Act & Assert – passing a non‑String argument should cause a ClassCastException
        try {
            StringConversions.toZonedDateTime(12345, converter);
            fail("Expected ClassCastException when the source object is not a String");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}
