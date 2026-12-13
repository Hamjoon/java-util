package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toLocalTime_6_STest {

    @Test
    public void testToLocalTime() {
        // Mock Converter – the implementation uses Converter.getOptions().getZoneId()
        // so we must stub both calls to avoid a NullPointerException.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 1. Convert from ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        LocalTime expectedFromZdt = zdt.toLocalTime();
        LocalTime actualFromZdt = ZonedDateTimeConversions.toLocalTime(zdt, mockConverter);
        assertEquals("ZonedDateTime should be converted to its LocalTime component",
                     expectedFromZdt, actualFromZdt);

        // 2. Convert from an existing LocalTime (should be returned unchanged)
        LocalTime originalLocalTime = LocalTime.of(12, 34, 56);
        LocalTime actualFromLocalTime = ZonedDateTimeConversions.toLocalTime(originalLocalTime, mockConverter);
        assertEquals("Passing a LocalTime should return the same instance",
                     originalLocalTime, actualFromLocalTime);

        // 3. Convert from a parsable String
        String timeString = "08:15:30";
        LocalTime expectedFromString = LocalTime.of(8, 15, 30);
        LocalTime actualFromString = ZonedDateTimeConversions.toLocalTime(timeString, mockConverter);
        assertEquals("String representation of time should be parsed to LocalTime",
                     expectedFromString, actualFromString);
    }
}
