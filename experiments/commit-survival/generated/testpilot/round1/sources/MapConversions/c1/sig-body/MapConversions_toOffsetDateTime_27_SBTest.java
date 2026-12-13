package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class MapConversions_toOffsetDateTime_27_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Mock the Converter that MapConversions expects
        Converter converter = Mockito.mock(Converter.class);

        // ---------- Scenario 1: time + offset, no date ----------
        CompactLinkedMap<String, Object> map1 = new CompactLinkedMap<>();
        String timeStr = "2023-01-01T12:34:56";
        String offsetStr = "+02:00";

        map1.put(MapConversions.TIME, timeStr);
        map1.put(MapConversions.OFFSET, offsetStr);

        // Define what the mock should return for the conversions used in this branch
        LocalDateTime expectedLdt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);

        Mockito.when(converter.convert(timeStr, LocalDateTime.class)).thenReturn(expectedLdt);
        Mockito.when(converter.convert(offsetStr, ZoneOffset.class)).thenReturn(expectedOffset);

        OffsetDateTime result1 = MapConversions.toOffsetDateTime(map1, converter);
        assertEquals(OffsetDateTime.of(expectedLdt, expectedOffset), result1);

        // ---------- Scenario 2: time + offset + date ----------
        CompactLinkedMap<String, Object> map2 = new CompactLinkedMap<>();
        String dateStr = "2023-01-01";

        map2.put(MapConversions.TIME, timeStr);
        map2.put(MapConversions.OFFSET, offsetStr);
        map2.put(MapConversions.DATE, dateStr);

        // Define what the mock should return for the conversions used in this branch
        LocalDate expectedLd = LocalDate.of(2023, 1, 1);
        LocalTime expectedLt = LocalTime.of(12, 34, 56);

        Mockito.when(converter.convert(dateStr, LocalDate.class)).thenReturn(expectedLd);
        Mockito.when(converter.convert(timeStr, LocalTime.class)).thenReturn(expectedLt);
        // offset conversion is the same as before; reuse the stub
        Mockito.when(converter.convert(offsetStr, ZoneOffset.class)).thenReturn(expectedOffset);

        OffsetDateTime result2 = MapConversions.toOffsetDateTime(map2, converter);
        assertEquals(OffsetDateTime.of(expectedLd, expectedLt, expectedOffset), result2);
    }
}
