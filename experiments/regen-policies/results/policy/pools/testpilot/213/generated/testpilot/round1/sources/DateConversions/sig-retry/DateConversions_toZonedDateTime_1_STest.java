package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 */
public class DateConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime_withDate() {
        // When the source object is a java.util.Date it should be converted to a ZonedDateTime
        // using the system default time‑zone.
        ZonedDateTime originalZdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        Date javaUtilDate = Date.from(originalZdt.toInstant());

        ZonedDateTime expected = originalZdt.withZoneSameInstant(ZoneId.systemDefault());
        ZonedDateTime result = DateConversions.toZonedDateTime(javaUtilDate, null);

        assertEquals("Date should be converted to ZonedDateTime with system default zone",
                expected, result);
    }

    @Test
    public void testToZonedDateTime_withZonedDateTime_andConverter() {
        // When the source object is already a ZonedDateTime the method should delegate to the
        // supplied Converter (the current implementation casts to Date first, so we must use a
        // Converter to avoid a ClassCastException).
        ZonedDateTime originalZdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(originalZdt, ZonedDateTime.class)).thenReturn(originalZdt);

        ZonedDateTime result = DateConversions.toZonedDateTime(originalZdt, mockConverter);

        assertEquals("ZonedDateTime conversion should be delegated to the Converter",
                originalZdt, result);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(originalZdt, ZonedDateTime.class);
    }

    @Test
    public void testToZonedDateTime_withString_andConverter() {
        // When the source object is a String the method should delegate to the supplied Converter.
        String isoString = "2023-05-10T12:30:00Z";
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(expectedZdt);

        ZonedDateTime result = DateConversions.toZonedDateTime(isoString, mockConverter);

        assertEquals("String conversion should be delegated to the Converter", expectedZdt, result);
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(isoString, ZonedDateTime.class);
    }
}
