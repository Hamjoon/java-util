package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toZonedDateTime_29_SBTest {

    @Test
    public void testToZonedDateTime() {
        // -------------------------------------------------
        // Prepare a mock Converter that will be used for all scenarios
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);

        // -------------------------------------------------
        // Scenario 1: map contains EPOCH_MILLIS
        // -------------------------------------------------
        Long epochMillis = 1_600_000_000_000L; // some epoch value
        ZonedDateTime expectedFromEpoch = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        Mockito.when(converter.convert(epochMillis, ZonedDateTime.class)).thenReturn(expectedFromEpoch);

        Map<String, Object> mapEpoch = new HashMap<>();
        mapEpoch.put(MapConversions.EPOCH_MILLIS, epochMillis);

        ZonedDateTime resultFromEpoch = MapConversions.toZonedDateTime(mapEpoch, converter);
        assertEquals("Conversion using EPOCH_MILLIS failed", expectedFromEpoch, resultFromEpoch);

        // -------------------------------------------------
        // Scenario 2: map contains DATE, TIME and ZONE
        // -------------------------------------------------
        String dateObj = "2023-01-01";
        String timeObj = "12:34:56";
        String zoneObj = "America/New_York";

        LocalDate localDate = LocalDate.of(2023, 1, 1);
        LocalTime localTime = LocalTime.of(12, 34, 56);
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZonedDateTime expectedFromDateTime = ZonedDateTime.of(localDate, localTime, zoneId);

        Mockito.when(converter.convert(dateObj, LocalDate.class)).thenReturn(localDate);
        Mockito.when(converter.convert(timeObj, LocalTime.class)).thenReturn(localTime);
        Mockito.when(converter.convert(zoneObj, ZoneId.class)).thenReturn(zoneId);

        Map<String, Object> mapDateTime = new HashMap<>();
        mapDateTime.put(MapConversions.DATE, dateObj);
        mapDateTime.put(MapConversions.TIME, timeObj);
        mapDateTime.put(MapConversions.ZONE, zoneObj);

        ZonedDateTime resultFromDateTime = MapConversions.toZonedDateTime(mapDateTime, converter);
        assertEquals("Conversion using DATE/TIME/ZONE failed", expectedFromDateTime, resultFromDateTime);

        // -------------------------------------------------
        // Scenario 3: map contains ZONE and TIME (as LocalDateTime)
        // -------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 6, 7, 8, 9);
        String zoneObj2 = "Europe/Paris";

        ZoneId zoneId2 = ZoneId.of("Europe/Paris");
        ZonedDateTime expectedFromLDT = ZonedDateTime.of(ldt, zoneId2);

        Mockito.when(converter.convert(zoneObj2, ZoneId.class)).thenReturn(zoneId2);
        Mockito.when(converter.convert(ldt, LocalDateTime.class)).thenReturn(ldt);

        Map<String, Object> mapLdt = new HashMap<>();
        mapLdt.put(MapConversions.ZONE, zoneObj2);
        mapLdt.put(MapConversions.TIME, ldt);

        ZonedDateTime resultFromLDT = MapConversions.toZonedDateTime(mapLdt, converter);
        assertEquals("Conversion using ZONE + TIME (LocalDateTime) failed", expectedFromLDT, resultFromLDT);
    }
}
