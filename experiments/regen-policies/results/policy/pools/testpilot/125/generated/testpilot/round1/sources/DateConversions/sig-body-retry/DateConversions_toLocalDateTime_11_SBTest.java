package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.eq;

public class DateConversions_toLocalDateTime_11_SBTest {

    @Test
    public void testToLocalDateTime() {
        // 1. java.util.Date input – should be converted using the system default zone
        Instant instant = Instant.parse("2023-01-02T10:15:30Z");
        Date date = Date.from(instant);
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime actualFromDate = DateConversions.toLocalDateTime(date, null);
        assertEquals("Date should be converted to LocalDateTime using system default zone",
                     expectedFromDate, actualFromDate);

        // 2. ISO‑8601 string input – should be parsed directly
        String isoString = "2023-03-04T12:34:56";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        LocalDateTime actualFromString = DateConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to LocalDateTime",
                     expectedFromString, actualFromString);

        // 3. Map input – conversion is delegated to the supplied Converter
        Map<String, Object> map = new CompactMap();
        map.put("year", 2022);
        map.put("month", 5);
        map.put("day", 10);
        map.put("hour", 14);
        map.put("minute", 20);
        map.put("second", 30);
        map.put("zone", "UTC");

        // Mock a Converter that knows how to turn the map into a ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub getOptions() to avoid NPE inside DateConversions
        Mockito.when(mockConverter.getOptions()).thenReturn(null);
        ZonedDateTime zonedFromMap = ZonedDateTime.of(2022, 5, 10, 14, 20, 30, 0, ZoneId.of("UTC"));
        Mockito.when(mockConverter.convert(eq(map), eq(ZonedDateTime.class))).thenReturn(zonedFromMap);

        LocalDateTime expectedFromMap = zonedFromMap.toLocalDateTime();
        LocalDateTime actualFromMap = DateConversions.toLocalDateTime(map, mockConverter);
        assertEquals("Map should be converted via the supplied Converter to LocalDateTime",
                     expectedFromMap, actualFromMap);

        // Verify that the mock Converter was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(map), eq(ZonedDateTime.class));
    }
}
