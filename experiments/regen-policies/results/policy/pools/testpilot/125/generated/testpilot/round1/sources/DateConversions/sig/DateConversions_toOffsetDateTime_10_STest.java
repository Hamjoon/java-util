package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class DateConversions_toOffsetDateTime_10_STest {

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------------
        // 1) Direct OffsetDateTime instance – should be returned unchanged.
        // --------------------------------------------------------------------
        OffsetDateTime now = OffsetDateTime.now();
        Converter dummyConverter = mock(Converter.class);
        OffsetDateTime fromOffset = DateConversions.toOffsetDateTime(now, dummyConverter);
        assertEquals("OffsetDateTime should be returned unchanged", now, fromOffset);

        // --------------------------------------------------------------------
        // 2) java.util.Date – should be converted to an OffsetDateTime at UTC.
        // --------------------------------------------------------------------
        Date date = new Date(1633072800000L); // 2021‑10‑01T00:00:00Z
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
        OffsetDateTime fromDate = DateConversions.toOffsetDateTime(date, dummyConverter);
        assertEquals("Date should be converted to UTC OffsetDateTime", expectedFromDate, fromDate);

        // --------------------------------------------------------------------
        // 3) String – conversion is delegated to the supplied Converter.
        // --------------------------------------------------------------------
        String isoString = "2022-01-01T12:34:56+02:00";
        OffsetDateTime parsed = OffsetDateTime.parse(isoString);
        Converter stringConverter = mock(Converter.class);
        when(stringConverter.convert(OffsetDateTime.class, isoString)).thenReturn(parsed);

        OffsetDateTime fromString = DateConversions.toOffsetDateTime(isoString, stringConverter);
        assertEquals("String should be converted via the supplied Converter", parsed, fromString);
        verify(stringConverter).convert(OffsetDateTime.class, isoString);
    }
}
