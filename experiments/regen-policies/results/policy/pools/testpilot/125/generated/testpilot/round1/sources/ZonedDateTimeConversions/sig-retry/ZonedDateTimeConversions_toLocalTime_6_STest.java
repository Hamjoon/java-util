package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toLocalTime_6_STest {

    @Test
    public void testToLocalTime() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a ZonedDateTime – the method should return
        //    the LocalTime component of the supplied ZonedDateTime.
        // -----------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                14, 30, 45, 0,             // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone

        LocalTime expected = LocalTime.of(14, 30, 45);

        // The conversion method expects a non‑null Converter instance because it
        // accesses converter.getOptions() internally.  A simple mock that returns
        // null (or an empty map) for getOptions() is sufficient for the direct
        // conversion case.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        LocalTime actualFromZdt = ZonedDateTimeConversions.toLocalTime(zdt, mockConverter);
        assertEquals("Conversion from ZonedDateTime should yield its LocalTime part",
                     expected, actualFromZdt);

        // -----------------------------------------------------------------
        // 2) Delegation to the supplied Converter – when the source object is
        //    not a type that ZonedDateTimeConversions knows how to handle,
        //    it must call converter.convert(..., LocalTime.class) and return
        //    whatever the converter supplies.
        // -----------------------------------------------------------------
        String unsupportedInput = "unsupported-type";
        LocalTime delegatedResult = LocalTime.of(1, 2, 3);

        // Configure the same mock to return the delegatedResult when asked to
        // convert the unsupported input.
        Mockito.when(mockConverter.convert(unsupportedInput, LocalTime.class))
               .thenReturn(delegatedResult);

        LocalTime actualFromDelegate = ZonedDateTimeConversions.toLocalTime(unsupportedInput, mockConverter);
        assertSame("Result should be exactly what the mock converter returns",
                   delegatedResult, actualFromDelegate);

        // Verify that the convert method was invoked exactly once with the
        // expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unsupportedInput, LocalTime.class);
    }
}
