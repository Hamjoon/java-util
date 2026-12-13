package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.Calendar;

public class LocalTimeConversions_toCalendar_10_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a LocalTime with known hour, minute, second and millisecond
        LocalTime time = LocalTime.of(13, 45, 30, 123_000_000); // 123 ms = 123_000_000 ns
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the LocalTime to a Calendar
        Calendar cal = LocalTimeConversions.toCalendar(time, mockConverter);

        // Assert: the Calendar reflects the same time components
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Hour of day should match", 13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should match", 45, cal.get(Calendar.MINUTE));
        assertEquals("Second should match", 30, cal.get(Calendar.SECOND));
        assertEquals("Millisecond should match", 123, cal.get(Calendar.MILLISECOND));

        // Verify that the Converter was never invoked for a LocalTime input
        Mockito.verifyNoInteractions(mockConverter);
    }
}
