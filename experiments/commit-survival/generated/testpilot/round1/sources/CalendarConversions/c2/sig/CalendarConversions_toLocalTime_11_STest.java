package com.cedarsoftware.util.convert;

// com.cedarsoftware.util.convert.CalendarConversions
// static LocalTime toLocalTime(Object from, Converter converter)
import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CalendarConversions_toLocalTime_11_STest {

    @Test
    public void testToLocalTime() {
        // ------------------------------------------------------------
        // 1) Verify conversion from java.util.Calendar works without using the Converter
        // ------------------------------------------------------------
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 0);

        // mock Converter – it should NOT be invoked for Calendar inputs
        Converter mockConverter = mock(Converter.class);

        LocalTime resultFromCalendar = CalendarConversions.toLocalTime(cal, mockConverter);
        assertEquals(LocalTime.of(13, 45, 30), resultFromCalendar);
        // ensure the mock was never used
        verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) Verify fallback to Converter for an unsupported type (String)
        // ------------------------------------------------------------
        String timeString = "12:34:56";
        Converter fallbackConverter = mock(Converter.class);
        when(fallbackConverter.convert(timeString, LocalTime.class))
                .thenReturn(LocalTime.of(12, 34, 56));

        LocalTime resultFromString = CalendarConversions.toLocalTime(timeString, fallbackConverter);
        assertEquals(LocalTime.of(12, 34, 56), resultFromString);
        // verify that the converter was called exactly once with the expected arguments
        verify(fallbackConverter, times(1)).convert(timeString, LocalTime.class);
    }
}
