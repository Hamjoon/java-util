package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalDate_5_STest {

    @Test
    public void testToLocalDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a ZonedDateTime – the method should extract
        //    the LocalDate part without delegating to the supplied Converter.
        // -----------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedFromZdt = LocalDate.of(2023, 5, 17);

        // Create a mock Converter that returns a non‑null ConverterOptions
        // (the method under test accesses getOptions().getZoneId()).
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        LocalDate actualFromZdt = ZonedDateTimeConversions.toLocalDate(zdt, mockConverter);
        assertEquals("ZonedDateTime should be converted to its LocalDate component",
                expectedFromZdt, actualFromZdt);

        // -----------------------------------------------------------------
        // 2) Conversion from a String – the method should fall back to the
        //    provided Converter. We verify that the Converter is invoked with
        //    the correct arguments and that its result is returned.
        // -----------------------------------------------------------------
        String dateString = "2023-05-17";
        LocalDate expectedFromString = LocalDate.of(2023, 5, 17);

        // Stub the converter to return the expected LocalDate when asked.
        Mockito.when(mockConverter.convert(dateString, LocalDate.class)).thenReturn(expectedFromString);

        LocalDate actualFromString = ZonedDateTimeConversions.toLocalDate(dateString, mockConverter);
        assertEquals("String should be converted via the supplied Converter",
                expectedFromString, actualFromString);

        // Verify that the converter was called exactly once with the expected parameters.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, LocalDate.class);
    }
}
