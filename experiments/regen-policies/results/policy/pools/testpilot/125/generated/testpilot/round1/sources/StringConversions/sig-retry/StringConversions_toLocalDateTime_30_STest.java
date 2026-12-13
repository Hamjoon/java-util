package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLocalDateTime(Object, Converter)}.
 */
public class StringConversions_toLocalDateTime_30_STest {

    @Test
    public void testToLocalDateTimeFromDate() {
        // 1. java.util.Date should be converted to an equivalent LocalDateTime.
        LocalDateTime now = LocalDateTime.now().withNano(0); // strip nanos for deterministic comparison
        Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());

        LocalDateTime resultFromDate = StringConversions.toLocalDateTime(date, null);
        assertEquals("Date should be converted to the same LocalDateTime", now, resultFromDate);
    }

    @Test
    public void testToLocalDateTimeFromString() {
        // 2. String representation of a LocalDateTime should be parsed correctly.
        LocalDateTime now = LocalDateTime.now().withNano(0); // strip nanos for deterministic comparison
        String isoString = now.toString(); // ISO‑8601 format, e.g. "2023-08-15T12:34:56"

        LocalDateTime resultFromString = StringConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to the same LocalDateTime", now, resultFromString);
    }

    @Test
    public void testToLocalDateTimeFallbackConverter() {
        // 3. Fallback to a supplied Converter when the type is unknown.
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime fallbackValue = LocalDateTime.of(2000, 1, 1, 0, 0);
        // Configure the mock to return fallbackValue when asked to convert any object to LocalDateTime.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(LocalDateTime.class)))
               .thenReturn(fallbackValue);

        Object unknown = new Object();
        LocalDateTime resultFromConverter = StringConversions.toLocalDateTime(unknown, mockConverter);
        assertSame("When the source type is unknown the supplied Converter should be used", fallbackValue, resultFromConverter);
        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.same(unknown), Mockito.eq(LocalDateTime.class));
    }
}
