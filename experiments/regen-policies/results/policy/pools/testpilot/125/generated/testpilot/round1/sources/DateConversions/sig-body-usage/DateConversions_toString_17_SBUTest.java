package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class DateConversions_toString_17_SBUTest {

    @Test
    public void testToString() {
        // -------------------------------------------------
        // Test case 1 – UTC zone (offset should be "Z")
        // -------------------------------------------------
        Date utcDate = Date.from(Instant.parse("2023-01-02T15:04:05.123Z"));

        Converter utcConverter = Mockito.mock(Converter.class);
        ConverterOptions utcOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(utcConverter.getOptions()).thenReturn(utcOptions);
        Mockito.when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        String utcResult = DateConversions.toString(utcDate, utcConverter);
        assertEquals("2023-01-02T15:04:05.123Z", utcResult);

        // -------------------------------------------------
        // Test case 2 – America/New_York zone (offset should be "-05:00")
        // -------------------------------------------------
        Converter nyConverter = Mockito.mock(Converter.class);
        ConverterOptions nyOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(nyConverter.getOptions()).thenReturn(nyOptions);
        Mockito.when(nyOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        String nyResult = DateConversions.toString(utcDate, nyConverter);
        // 2023‑01‑02T15:04:05.123Z is 5 hours behind New York standard time
        assertEquals("2023-01-02T10:04:05.123-05:00", nyResult);
    }
}
