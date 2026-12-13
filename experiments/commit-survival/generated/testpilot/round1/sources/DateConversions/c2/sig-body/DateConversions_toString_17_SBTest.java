package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toString_17_SBTest {

    @Test
    public void testToString() {
        // Arrange – a known instant and a converter that forces a specific ZoneId
        Date date = new Date(123_456_789L); // 1970-01-01T00:02:03.456Z

        // Mock the Converter and its Options hierarchy
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Build the expected string using the same formatting logic as the production code
        ZonedDateTime zoned = date.toInstant().atZone(ZoneId.of("America/New_York"));
        DateTimeFormatter formatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
                .appendOffset("+HH:MM", "Z")
                .toFormatter();
        String expected = zoned.format(formatter);

        // Act
        String actual = DateConversions.toString(date, converter);

        // Assert
        assertEquals("Formatted date string does not match expected value", expected, actual);
    }
}
