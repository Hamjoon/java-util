package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toLocalTime_6_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – create a known ZonedDateTime and a mock Converter that returns it
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                LocalDateTime.of(2023, 1, 1, 15, 30, 45),
                ZoneId.of("Europe/Paris")
        );

        Converter mockConverter = mock(Converter.class);
        // The static method toLocalTime ultimately calls converter.convert(..., ZonedDateTime.class)
        when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(expectedZdt);

        // Act – invoke the method under test
        LocalTime actual = ZonedDateTimeConversions.toLocalTime("any input", mockConverter);

        // Assert – the LocalTime part of the ZonedDateTime is returned correctly
        assertEquals(LocalTime.of(15, 30, 45), actual);

        // Verify that the converter was asked to convert the supplied object to ZonedDateTime
        verify(mockConverter, times(1)).convert(eq("any input"), eq(ZonedDateTime.class));
    }
}
