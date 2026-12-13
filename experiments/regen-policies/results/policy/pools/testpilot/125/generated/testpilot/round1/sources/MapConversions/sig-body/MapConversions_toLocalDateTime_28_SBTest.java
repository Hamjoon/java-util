package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class MapConversions_toLocalDateTime_28_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // First scenario: map contains both DATE and TIME
        Object dateKey = new Object();   // dummy key object for the date value
        Object timeKey = new Object();   // dummy key object for the time value

        LocalDate expectedDate = LocalDate.of(2021, 5, 17);
        LocalTime expectedTime = LocalTime.of(14, 30, 45);
        LocalDateTime expectedDateTime = LocalDateTime.of(expectedDate, expectedTime);

        // Stub the converter to return the expected LocalDate and LocalTime
        Mockito.when(converter.convert(dateKey, LocalDate.class)).thenReturn(expectedDate);
        Mockito.when(converter.convert(timeKey, LocalTime.class)).thenReturn(expectedTime);

        // Build the map that MapConversions will process
        Map<String, Object> mapWithTime = new CompactMap<>();
        mapWithTime.put("date", dateKey);
        mapWithTime.put("time", timeKey);

        // Act – invoke the method under test
        LocalDateTime actualDateTime = MapConversions.toLocalDateTime(mapWithTime, converter);

        // Assert – verify the combined LocalDateTime is correct
        assertEquals(expectedDateTime, actualDateTime);

        // -----------------------------------------------------------------
        // Second scenario: map contains DATE only (TIME is absent)
        LocalDate expectedDateOnly = LocalDate.of(2022, 12, 31);
        LocalDateTime expectedDateOnlyDateTime = LocalDateTime.of(expectedDateOnly, LocalTime.MIDNIGHT);

        // Stub the converter for the new date value
        Object dateOnlyKey = new Object();
        Mockito.when(converter.convert(dateOnlyKey, LocalDate.class)).thenReturn(expectedDateOnly);

        Map<String, Object> mapWithoutTime = new CompactMap<>();
        mapWithoutTime.put("date", dateOnlyKey);
        // note: no "time" entry

        // Act – invoke again with the map lacking a TIME entry
        LocalDateTime actualDateOnlyDateTime = MapConversions.toLocalDateTime(mapWithoutTime, converter);

        // Assert – the time part should default to MIDNIGHT
        assertEquals(expectedDateOnlyDateTime, actualDateOnlyDateTime);
    }
}
