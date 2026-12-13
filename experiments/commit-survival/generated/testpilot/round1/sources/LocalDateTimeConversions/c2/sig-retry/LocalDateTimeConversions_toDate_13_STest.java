package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_STest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // Arrange – a mock Converter that supplies a non‑null ConverterOptions
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        // The conversion logic uses the zone from the options; provide the system default.
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // If the method under test unexpectedly delegates back to the converter,
        // return null – the test focuses on the java.time handling.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Date.class))).thenReturn(null);

        // -----------------------------------------------------------------
        // 1. Convert a LocalDateTime to java.util.Date
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 10, 30, 45, 123_000_000);
        Date expectedLdtDate = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());

        Date actualLdtDate = LocalDateTimeConversions.toDate(ldt, mockConverter);
        assertNotNull("Conversion of LocalDateTime should not return null", actualLdtDate);
        assertEquals("LocalDateTime conversion produced an unexpected instant",
                expectedLdtDate.getTime(), actualLdtDate.getTime());

        // -----------------------------------------------------------------
        // 2. Convert a LocalDate (should become start‑of‑day in the default zone)
        // -----------------------------------------------------------------
        LocalDate ld = LocalDate.of(2021, 5, 15);
        Date expectedLdDate = Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Date actualLdDate = LocalDateTimeConversions.toDate(ld, mockConverter);
        assertNotNull("Conversion of LocalDate should not return null", actualLdDate);
        assertEquals("LocalDate conversion produced an unexpected instant",
                expectedLdDate.getTime(), actualLdDate.getTime());

        // -----------------------------------------------------------------
        // 3. Null input should yield null output
        // -----------------------------------------------------------------
        assertNull("Null input must result in null output",
                LocalDateTimeConversions.toDate(null, mockConverter));
    }
}
