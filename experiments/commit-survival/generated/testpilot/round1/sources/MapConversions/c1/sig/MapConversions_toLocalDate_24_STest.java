package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toLocalDate_24_STest {

    @Test
    public void testToLocalDate() {
        // 1. null input should return null
        assertNull(MapConversions.toLocalDate(null, null));

        // 2. Already a LocalDate – should be returned unchanged (same instance)
        LocalDate now = LocalDate.now();
        assertSame(now, MapConversions.toLocalDate(now, null));

        // 3. java.util.Date – should be converted to the corresponding LocalDate
        Calendar cal = Calendar.getInstance();
        cal.set(2022, Calendar.MARCH, 5, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        LocalDate expectedFromDate = LocalDate.of(2022, 3, 5);
        assertEquals(expectedFromDate, MapConversions.toLocalDate(date, null));

        // 4. String – ISO‑8601 format should be parsed to LocalDate
        String isoString = "2021-12-31";
        LocalDate expectedFromString = LocalDate.of(2021, 12, 31);
        assertEquals(expectedFromString, MapConversions.toLocalDate(isoString, null));

        // 5. Map (CompactLinkedMap) with year/month/day entries
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("year", 2020);
        map.put("month", 2);
        map.put("day", 29);
        LocalDate expectedFromMap = LocalDate.of(2020, 2, 29);
        assertEquals(expectedFromMap, MapConversions.toLocalDate(map, null));

        // 6. Unknown type – should delegate to the provided Converter
        Object unknown = new Object();
        LocalDate converterResult = LocalDate.of(1999, 1, 1);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknown, LocalDate.class)).thenReturn(converterResult);

        assertEquals(converterResult, MapConversions.toLocalDate(unknown, mockConverter));
        Mockito.verify(mockConverter).convert(unknown, LocalDate.class);
    }
}
