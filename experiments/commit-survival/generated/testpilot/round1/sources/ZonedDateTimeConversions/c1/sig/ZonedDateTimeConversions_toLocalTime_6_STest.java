package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalTime_6_STest {

    @Test
    public void testToLocalTime() {
        // 1. Direct conversion from ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneId.of("UTC"));
        LocalTime fromZdt = ZonedDateTimeConversions.toLocalTime(zdt, null);
        assertEquals(LocalTime.of(14, 30, 45), fromZdt);

        // 2. Conversion from a valid time string
        String timeString = "23:59:59";
        LocalTime fromString = ZonedDateTimeConversions.toLocalTime(timeString, null);
        assertEquals(LocalTime.of(23, 59, 59), fromString);

        // 3. Null input should return null
        assertNull(ZonedDateTimeConversions.toLocalTime(null, null));

        // 4. Fallback conversion using a mocked Converter for an unknown type
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalTime expectedFallback = LocalTime.of(1, 2, 3);
        Mockito.when(mockConverter.convert(unknown, LocalTime.class)).thenReturn(expectedFallback);

        LocalTime fromUnknown = ZonedDateTimeConversions.toLocalTime(unknown, mockConverter);
        assertEquals(expectedFallback, fromUnknown);
    }
}
