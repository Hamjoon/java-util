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
    public void testToLocalTime_WithCalendar_DoesNotUseConverter() {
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
    }

    @Test
    public void testToLocalTime_WithUnsupportedType_ThrowsClassCastException() {
        // ------------------------------------------------------------
        // 2) Verify that an unsupported type (e.g., String) results in a ClassCastException
        //    because CalendarConversions.toLocalTime casts the input directly to Calendar.
        // ------------------------------------------------------------
        String timeString = "12:34:56";
        Converter mockConverter = mock(Converter.class);

        try {
            CalendarConversions.toLocalTime(timeString, mockConverter);
            fail("Expected ClassCastException to be thrown for unsupported input type");
        } catch (ClassCastException e) {
            // expected exception – verify that the converter was never invoked
            verifyNoInteractions(mockConverter);
        }
    }
}
