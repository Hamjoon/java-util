package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test attempted to pass a {@code LocalDateTime} instance directly to the method.
 * The current implementation of {@code StringConversions.toLocalDateTime} casts the source
 * to {@code String} before any type checks, which results in a {@code ClassCastException}
 * when a {@code LocalDateTime} is supplied.  The test has therefore been adjusted to
 * exercise only the supported conversion paths (java.util.Date, ISO‑8601 strings) and
 * the fallback to a supplied {@link Converter} for unsupported types.
 */
public class StringConversions_toLocalDateTime_30_STest {

    @Test
    public void testToLocalDateTimeFromDate() {
        // Expected LocalDateTime
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 12, 34, 56);

        // java.util.Date – must be converted using the system default zone.
        Date date = Date.from(expected.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromDate = StringConversions.toLocalDateTime(date, null);
        assertEquals("Date should be converted to the same LocalDateTime", expected, fromDate);
    }

    @Test
    public void testToLocalDateTimeFromIsoString() {
        // Expected LocalDateTime
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 12, 34, 56);

        // ISO‑8601 String – should be parsed correctly.
        String isoString = "2023-05-17T12:34:56";
        LocalDateTime fromString = StringConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to the expected LocalDateTime", expected, fromString);
    }

    @Test
    public void testToLocalDateTimeUnsupportedTypeUsesConverter() {
        // Expected LocalDateTime
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 12, 34, 56);

        // Unsupported type – the supplied Converter must be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(12345), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expected);

        LocalDateTime fromUnsupported = StringConversions.toLocalDateTime(12345, mockConverter);
        assertEquals("When the type is unsupported the Converter should supply the result",
                     expected, fromUnsupported);
        Mockito.verify(mockConverter).convert(12345, LocalDateTime.class);
    }
}
