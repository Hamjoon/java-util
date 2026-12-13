package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class MapConversions_toCalendar_22_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – create a map that contains DATE, TIME and ZONE entries
        Map<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.DATE, "2023-05-10");
        map.put(MapConversions.TIME, "13:45:30");
        map.put(MapConversions.ZONE, "America/New_York");

        // Mock a Converter that knows how to convert the supplied strings
        Converter converter = mock(Converter.class);

        // Date conversion
        when(converter.convert(eq("2023-05-10"), eq(LocalDate.class)))
                .thenReturn(LocalDate.of(2023, 5, 10));

        // Time conversion
        when(converter.convert(eq("13:45:30"), eq(LocalTime.class)))
                .thenReturn(LocalTime.of(13, 45, 30));

        // Zone conversion
        when(converter.convert(eq("America/New_York"), eq(ZoneId.class)))
                .thenReturn(ZoneId.of("America/New_York"));

        // Act – invoke the method under test
        Calendar cal = MapConversions.toCalendar(map, converter);

        // Assert – verify the calendar fields are set correctly
        assertNotNull("Calendar should not be null", cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        // Calendar months are zero‑based (May = 4)
        assertEquals(4, cal.get(Calendar.MONTH));
        assertEquals(10, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        // Milliseconds should be zero because the source string has no fraction
        assertEquals(0, cal.get(Calendar.MILLISECOND));

        // Verify the timezone matches the supplied zone
        TimeZone expectedTz = TimeZone.getTimeZone(ZoneId.of("America/New_York"));
        assertEquals(expectedTz.getID(), cal.getTimeZone().getID());

        // Verify that the converter was called exactly as expected and no extra interactions occurred
        verify(converter).convert(eq("2023-05-10"), eq(LocalDate.class));
        verify(converter).convert(eq("13:45:30"), eq(LocalTime.class));
        verify(converter).convert(eq("America/New_York"), eq(ZoneId.class));
        verifyNoMoreInteractions(converter);
    }
}
