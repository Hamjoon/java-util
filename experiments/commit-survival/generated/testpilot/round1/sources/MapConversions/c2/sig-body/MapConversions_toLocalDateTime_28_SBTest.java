package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toLocalDateTime_28_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a map that contains a DATE entry and optionally a TIME entry
        Map<String, Object> mapWithTime = new CompactLinkedMap<>();
        mapWithTime.put("date", "2023-01-15");
        mapWithTime.put("time", "13:45:30");

        Map<String, Object> mapWithoutTime = new CompactLinkedMap<>();
        mapWithoutTime.put("date", "2022-12-31");

        // Mock the Converter that MapConversions expects
        Converter converter = Mockito.mock(Converter.class);
        // Define conversion behaviour for date strings
        Mockito.when(converter.convert("2023-01-15", LocalDate.class))
               .thenReturn(LocalDate.of(2023, 1, 15));
        Mockito.when(converter.convert("2022-12-31", LocalDate.class))
               .thenReturn(LocalDate.of(2022, 12, 31));
        // Define conversion behaviour for time strings
        Mockito.when(converter.convert("13:45:30", LocalTime.class))
               .thenReturn(LocalTime.of(13, 45, 30));

        // Act – invoke the method under test for both maps
        LocalDateTime resultWithTime = MapConversions.toLocalDateTime(mapWithTime, converter);
        LocalDateTime resultWithoutTime = MapConversions.toLocalDateTime(mapWithoutTime, converter);

        // Assert – verify the results are as expected
        assertEquals(LocalDateTime.of(2023, 1, 15, 13, 45, 30), resultWithTime);
        // When TIME is missing the method should default to LocalTime.MIDNIGHT
        assertEquals(LocalDateTime.of(2022, 12, 31, 0, 0), resultWithoutTime);
    }
}
