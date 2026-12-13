package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.util.Calendar;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class LocalDateConversions_toCalendar_9_STest {

    @Test
    public void testToCalendar() {
        // Arrange: a known LocalDate and a mock Converter (which should not be used)
        LocalDate localDate = LocalDate.of(2021, 12, 31);
        Converter mockConverter = mock(Converter.class);

        // Act: convert the LocalDate to a Calendar
        Calendar cal = LocalDateConversions.toCalendar(localDate, mockConverter);

        // Assert: the mock Converter was never interacted with
        verifyZeroInteractions(mockConverter);

        // Assert: the Calendar reflects the same date with time fields cleared
        assertNotNull("Resulting Calendar should not be null", cal);
        assertEquals("Year should match", 2021, cal.get(Calendar.YEAR));
        assertEquals("Month should match (Calendar months are zero‑based)", Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals("Day of month should match", 31, cal.get(Calendar.DAY_OF_MONTH));

        // Time components should be set to the start of the day
        assertEquals("Hour of day should be zero", 0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should be zero", 0, cal.get(Calendar.MINUTE));
        assertEquals("Second should be zero", 0, cal.get(Calendar.SECOND));
        assertEquals("Millisecond should be zero", 0, cal.get(Calendar.MILLISECOND));
    }
}
