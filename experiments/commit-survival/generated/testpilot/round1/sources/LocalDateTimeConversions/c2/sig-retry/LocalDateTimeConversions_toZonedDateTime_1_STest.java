package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that returns a non‑null ConverterOptions
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // --------------------------------------------------------------------
        // 1. Convert a LocalDateTime – should become a ZonedDateTime in the
        //    system default zone and must not use the Converter for any other
        //    conversion work.
        // --------------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZonedDateTime fromLdt = LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter);

        assertNotNull("Result must not be null", fromLdt);
        assertEquals("LocalDateTime part must be preserved", ldt, fromLdt.toLocalDateTime());
        assertEquals("Zone must be the system default", ZoneId.systemDefault(), fromLdt.getZone());

        // Verify that only getOptions() (and consequently getZoneId()) were called.
        Mockito.verify(mockConverter, Mockito.atLeastOnce()).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
        Mockito.verifyNoInteractions(mockOptions); // getZoneId() is called inside the method, not by the test

        // --------------------------------------------------------------------
        // 2. Pass a ZonedDateTime – the method should return the same instance
        //    (i.e., act as a pass‑through) and again not touch the Converter.
        // --------------------------------------------------------------------
        ZonedDateTime originalZdt = ZonedDateTime.of(ldt, ZoneId.of("UTC"));
        ZonedDateTime passThrough = LocalDateTimeConversions.toZonedDateTime(originalZdt, mockConverter);

        assertSame("When a ZonedDateTime is supplied it should be returned unchanged",
                originalZdt, passThrough);
    }
}
