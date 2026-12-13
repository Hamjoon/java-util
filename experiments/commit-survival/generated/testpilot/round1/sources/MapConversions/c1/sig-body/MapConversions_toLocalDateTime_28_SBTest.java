package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link MapConversions#toLocalDateTime(Object, Converter)}.
 */
public class MapConversions_toLocalDateTime_28_SBTest {

    @Test
    public void testToLocalDateTime() {
        // -------------------------------------------------
        // Scenario 1: map contains both DATE and TIME entries
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        CompactLinkedMap<String, Object> mapWithDateTime = new CompactLinkedMap<>();
        String dateStr1 = "2023-01-01";
        String timeStr1 = "12:34:56";

        mapWithDateTime.put(MapConversions.DATE, dateStr1);
        mapWithDateTime.put(MapConversions.TIME, timeStr1);

        LocalDate expectedDate1 = LocalDate.of(2023, 1, 1);
        LocalTime expectedTime1 = LocalTime.of(12, 34, 56);

        Mockito.when(converter.convert(dateStr1, LocalDate.class)).thenReturn(expectedDate1);
        Mockito.when(converter.convert(timeStr1, LocalTime.class)).thenReturn(expectedTime1);

        LocalDateTime result1 = MapConversions.toLocalDateTime(mapWithDateTime, converter);
        assertEquals(LocalDateTime.of(expectedDate1, expectedTime1), result1);

        // -------------------------------------------------
        // Scenario 2: map contains only DATE entry (TIME missing)
        // -------------------------------------------------
        CompactLinkedMap<String, Object> mapWithOnlyDate = new CompactLinkedMap<>();
        String dateStr2 = "2024-02-02";

        mapWithOnlyDate.put(MapConversions.DATE, dateStr2);

        LocalDate expectedDate2 = LocalDate.of(2024, 2, 2);
        Mockito.when(converter.convert(dateStr2, LocalDate.class)).thenReturn(expectedDate2);
        // No stub for TIME – the method should default to LocalTime.MIDNIGHT

        LocalDateTime result2 = MapConversions.toLocalDateTime(mapWithOnlyDate, converter);
        assertEquals(LocalDateTime.of(expectedDate2, LocalTime.MIDNIGHT), result2);
    }
}
