package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toZonedDateTime_29_SBTest {

    @Test
    public void testToZonedDateTime() {
        // -------------------------------------------------
        // 1) Epoch‑millis path
        // -------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> epochMap = new CompactLinkedMap<>();
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        epochMap.put(MapConversions.EPOCH_MILLIS, epochMillis);

        ZonedDateTime expectedFromEpoch = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        Mockito.when(converter.convert(epochMillis, ZonedDateTime.class)).thenReturn(expectedFromEpoch);

        ZonedDateTime resultEpoch = MapConversions.toZonedDateTime(epochMap, converter);
        assertThat(resultEpoch, is(expectedFromEpoch));

        // -------------------------------------------------
        // 2) DATE + TIME + ZONE path
        // -------------------------------------------------
        Map<String, Object> dateTimeMap = new CompactLinkedMap<>();
        String dateStr = "2021-01-02";
        String timeStr = "12:34:56";
        String zoneStr = "America/New_York";

        dateTimeMap.put(MapConversions.DATE, dateStr);
        dateTimeMap.put(MapConversions.TIME, timeStr);
        dateTimeMap.put(MapConversions.ZONE, zoneStr);

        LocalDate localDate = LocalDate.of(2021, 1, 2);
        LocalTime localTime = LocalTime.of(12, 34, 56);
        ZoneId zoneId = ZoneId.of("America/New_York");

        Mockito.when(converter.convert(dateStr, LocalDate.class)).thenReturn(localDate);
        Mockito.when(converter.convert(timeStr, LocalTime.class)).thenReturn(localTime);
        Mockito.when(converter.convert(zoneStr, ZoneId.class)).thenReturn(zoneId);

        ZonedDateTime expectedFromDateTime = ZonedDateTime.of(localDate, localTime, zoneId);
        ZonedDateTime resultDateTime = MapConversions.toZonedDateTime(dateTimeMap, converter);
        assertThat(resultDateTime, is(expectedFromDateTime));

        // -------------------------------------------------
        // 3) ZONE + TIME (as LocalDateTime) path
        // -------------------------------------------------
        Map<String, Object> zoneTimeMap = new CompactLinkedMap<>();
        String ldtStr = "2021-01-03T15:00:00";
        String zoneStr2 = "Europe/Paris";

        zoneTimeMap.put(MapConversions.TIME, ldtStr);
        zoneTimeMap.put(MapConversions.ZONE, zoneStr2);

        LocalDateTime ldt = LocalDateTime.of(2021, 1, 3, 15, 0, 0);
        ZoneId zoneId2 = ZoneId.of("Europe/Paris");

        Mockito.when(converter.convert(ldtStr, LocalDateTime.class)).thenReturn(ldt);
        Mockito.when(converter.convert(zoneStr2, ZoneId.class)).thenReturn(zoneId2);

        ZonedDateTime expectedFromZoneTime = ZonedDateTime.of(ldt, zoneId2);
        ZonedDateTime resultZoneTime = MapConversions.toZonedDateTime(zoneTimeMap, converter);
        assertThat(resultZoneTime, is(expectedFromZoneTime));

        // Verify that the mock was called the expected number of times
        Mockito.verify(converter).convert(epochMillis, ZonedDateTime.class);
        Mockito.verify(converter).convert(dateStr, LocalDate.class);
        Mockito.verify(converter).convert(timeStr, LocalTime.class);
        Mockito.verify(converter).convert(zoneStr, ZoneId.class);
        Mockito.verify(converter).convert(ldtStr, LocalDateTime.class);
        Mockito.verify(converter).convert(zoneStr2, ZoneId.class);
    }
}
