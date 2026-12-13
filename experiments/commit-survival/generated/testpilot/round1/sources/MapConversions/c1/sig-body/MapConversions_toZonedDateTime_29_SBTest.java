package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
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
        // -----------------------------------------------------------------
        // Mock a Converter that simply returns the value it is asked to convert
        // (or a pre‑computed value for the specific conversions we need).
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // -----------------------------------------------------------------
        // 1) Path: map contains EPOCH_MILLIS
        // -----------------------------------------------------------------
        long epoch = 1_600_000_000_000L; // some epoch millis
        ZonedDateTime expectedFromEpoch = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());

        Mockito.when(converter.convert(epoch, ZonedDateTime.class)).thenReturn(expectedFromEpoch);

        Map<String, Object> epochMap = new CompactLinkedMap<>();
        epochMap.put(MapConversions.EPOCH_MILLIS, epoch);

        ZonedDateTime resultEpoch = MapConversions.toZonedDateTime(epochMap, converter);
        assertSame("Epoch branch should return the converter's result", expectedFromEpoch, resultEpoch);
        Mockito.verify(converter, Mockito.times(1)).convert(epoch, ZonedDateTime.class);

        // -----------------------------------------------------------------
        // 2) Path: map contains DATE, TIME and ZONE
        // -----------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        LocalTime localTime = LocalTime.of(10, 30, 45);
        ZoneId zoneId = ZoneId.of("America/New_York");
        ZonedDateTime expectedFromDateTime = ZonedDateTime.of(localDate, localTime, zoneId);

        // Mock the individual conversions
        Mockito.when(converter.convert("2023-03-15", LocalDate.class)).thenReturn(localDate);
        Mockito.when(converter.convert("10:30:45", LocalTime.class)).thenReturn(localTime);
        Mockito.when(converter.convert("America/New_York", ZoneId.class)).thenReturn(zoneId);

        Map<String, Object> dateTimeMap = new CompactLinkedMap<>();
        dateTimeMap.put(MapConversions.DATE, "2023-03-15");
        dateTimeMap.put(MapConversions.TIME, "10:30:45");
        dateTimeMap.put(MapConversions.ZONE, "America/New_York");

        ZonedDateTime resultDateTime = MapConversions.toZonedDateTime(dateTimeMap, converter);
        assertEquals("Date/Time/Zone branch should build correct ZonedDateTime", expectedFromDateTime, resultDateTime);
        Mockito.verify(converter, Mockito.times(1)).convert("2023-03-15", LocalDate.class);
        Mockito.verify(converter, Mockito.times(1)).convert("10:30:45", LocalTime.class);
        Mockito.verify(converter, Mockito.times(1)).convert("America/New_York", ZoneId.class);

        // -----------------------------------------------------------------
        // 3) Path: map contains TIME and ZONE but no DATE
        // -----------------------------------------------------------------
        LocalDateTime localDateTime = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZoneId zoneId2 = ZoneId.of("Europe/Paris");
        ZonedDateTime expectedFromTimeZone = ZonedDateTime.of(localDateTime, zoneId2);

        Mockito.when(converter.convert("2022-12-31T23:59:59", LocalDateTime.class)).thenReturn(localDateTime);
        Mockito.when(converter.convert("Europe/Paris", ZoneId.class)).thenReturn(zoneId2);

        Map<String, Object> timeZoneMap = new CompactLinkedMap<>();
        timeZoneMap.put(MapConversions.TIME, "2022-12-31T23:59:59");
        timeZoneMap.put(MapConversions.ZONE, "Europe/Paris");

        ZonedDateTime resultTimeZone = MapConversions.toZonedDateTime(timeZoneMap, converter);
        assertEquals("Time/Zone (no date) branch should build correct ZonedDateTime", expectedFromTimeZone, resultTimeZone);
        Mockito.verify(converter, Mockito.times(1)).convert("2022-12-31T23:59:59", LocalDateTime.class);
        Mockito.verify(converter, Mockito.times(1)).convert("Europe/Paris", ZoneId.class);
    }
}
