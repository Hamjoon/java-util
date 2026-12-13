package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversions_toOffsetTime_14_STest {

    @Test
    public void testToOffsetTime() {
        // Arrange
        Converter converter = mock(Converter.class);
        Object customObj = new Object();
        OffsetTime expectedFromConverter = OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHoursMinutes(5, 30));
        // Note: Converter.convert(source, targetClass)
        when(converter.convert(customObj, OffsetTime.class)).thenReturn(expectedFromConverter);

        // Act & Assert

        // 1. Null input should return null (converter should not be invoked)
        assertNull(OffsetDateTimeConversions.toOffsetTime(null, converter));
        verifyNoMoreInteractions(converter);

        // 2. String input should be parsed directly to OffsetTime
        String timeString = "13:45:30+02:00";
        OffsetTime expectedFromString = OffsetTime.parse(timeString);
        OffsetTime resultFromString = OffsetDateTimeConversions.toOffsetTime(timeString, converter);
        assertEquals(expectedFromString, resultFromString);
        // No conversion via the Converter for a String that can be parsed
        verifyNoMoreInteractions(converter);

        // 3. An object that cannot be directly converted should be delegated to the Converter
        OffsetTime resultFromCustom = OffsetDateTimeConversions.toOffsetTime(customObj, converter);
        assertEquals(expectedFromConverter, resultFromCustom);
        verify(converter, times(1)).convert(customObj, OffsetTime.class);
    }
}
