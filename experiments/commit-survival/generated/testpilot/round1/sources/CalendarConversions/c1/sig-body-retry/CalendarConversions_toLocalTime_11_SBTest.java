package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.GregorianCalendar;
import org.mockito.Mockito;

public class CalendarConversions_toLocalTime_11_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: create a known ZonedDateTime and mock a Converter that returns it
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 1, 2,               // year, month, day
                15, 30, 45, 0,            // hour, minute, second, nano
                ZoneId.of("Europe/Paris") // zone
        );
        LocalTime expectedLocalTime = expectedZdt.toLocalTime();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Use a Calendar instance as the input – this satisfies the internal cast in CalendarConversions
        GregorianCalendar dummyInput = new GregorianCalendar();

        // Act: invoke the method under test
        LocalTime actualLocalTime = CalendarConversions.toLocalTime(dummyInput, mockConverter);

        // Assert: the returned LocalTime matches the one derived from the mocked ZonedDateTime
        assertEquals("The LocalTime should be extracted from the mocked ZonedDateTime",
                     expectedLocalTime, actualLocalTime);

        // Verify: the converter was asked to convert the input to ZonedDateTime exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dummyInput, ZonedDateTime.class);
    }
}
