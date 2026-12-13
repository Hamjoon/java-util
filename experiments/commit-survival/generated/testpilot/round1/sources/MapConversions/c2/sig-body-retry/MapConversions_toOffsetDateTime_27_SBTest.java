package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link MapConversions#toOffsetDateTime(Object, Converter)}.
 */
public class MapConversions_toOffsetDateTime_27_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // ----- Arrange -------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // common test data
        String timeStr   = "2023-08-01T12:34:56";
        String offsetStr = "+02:00";
        String dateStr   = "2023-08-01";

        LocalDateTime ldt = LocalDateTime.of(2023, 8, 1, 12, 34, 56);
        LocalDate     ld  = LocalDate.of(2023, 8, 1);
        LocalTime     lt  = LocalTime.of(12, 34, 56);
        ZoneOffset    zo  = ZoneOffset.ofHours(2);

        // mock conversion behaviour
        Mockito.when(converter.convert(eq(timeStr), eq(LocalDateTime.class))).thenReturn(ldt);
        Mockito.when(converter.convert(eq(timeStr), eq(LocalTime.class))).thenReturn(lt);
        Mockito.when(converter.convert(eq(dateStr), eq(LocalDate.class))).thenReturn(ld);
        Mockito.when(converter.convert(eq(offsetStr), eq(ZoneOffset.class))).thenReturn(zo);

        // ----- First scenario: time + offset, no date -----------------------
        CompactLinkedMap<String, Object> mapTimeOffset = new CompactLinkedMap<>();
        mapTimeOffset.put(MapConversions.TIME,   timeStr);
        mapTimeOffset.put(MapConversions.OFFSET, offsetStr);

        OffsetDateTime result1 = MapConversions.toOffsetDateTime(mapTimeOffset, converter);
        assertEquals(OffsetDateTime.of(ldt, zo), result1);

        // ----- Second scenario: date + time + offset ------------------------
        CompactLinkedMap<String, Object> mapFull = new CompactLinkedMap<>();
        mapFull.put(MapConversions.DATE,   dateStr);
        mapFull.put(MapConversions.TIME,   timeStr);
        mapFull.put(MapConversions.OFFSET, offsetStr);

        OffsetDateTime result2 = MapConversions.toOffsetDateTime(mapFull, converter);
        assertEquals(OffsetDateTime.of(ld, lt, zo), result2);

        // ----- Verify interactions -------------------------------------------
        Mockito.verify(converter).convert(eq(timeStr), eq(LocalDateTime.class));
        Mockito.verify(converter, Mockito.times(2)).convert(eq(offsetStr), eq(ZoneOffset.class));
        Mockito.verify(converter).convert(eq(dateStr), eq(LocalDate.class));
        Mockito.verify(converter).convert(eq(timeStr), eq(LocalTime.class));
    }
}
