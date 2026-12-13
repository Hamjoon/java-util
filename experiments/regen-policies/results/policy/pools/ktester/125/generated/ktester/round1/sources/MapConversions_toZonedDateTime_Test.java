package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.time.zone.ZoneRulesException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class MapConversions_toZonedDateTime_Test {

    private static Converter converter;

    /* -----------------------------------------------------------
     *  Shared real Converter for the “happy‑path” tests.
     * ----------------------------------------------------------- */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use default options – they are sufficient for the built‑in conversions we need.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        // reuse the same instance for fallback tests
        realConverter = converter;
    }

    /**
     * Helper to build a map using the constant keys from {@link MapConversions}.
     */
    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            m.put((String) keyValues[i], keyValues[i + 1]);
        }
        return m;
    }

    /**
     * When the map contains the {@code epochMillis} key the method should delegate directly to
     * {@code Converter.convert(epochMillis, ZonedDateTime.class)}.
     */
    @Test
    void shouldConvertFromEpochMillis() {
        // 0 ms since the epoch → 1970‑01‑01T00:00:00Z
        Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, 0L);
        ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
        ZonedDateTime expected = Instant.ofEpochMilli(0L).atZone(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    /**
     * When the map contains {@code date}, {@code time} and {@code zone} keys the method must
     * convert each component and combine them with {@link ZonedDateTime#of(LocalDate, LocalTime, ZoneId)}.
     */
    @Test
    void shouldConvertFromDateTimeAndZone() {
        LocalDate date = LocalDate.of(2022, Month.MAY, 10);
        LocalTime time = LocalTime.of(15, 30, 45);
        String zoneIdString = "America/New_York";
        Map<String, Object> map = Map.of(MapConversions.DATE, date, MapConversions.TIME, time, MapConversions.ZONE, zoneIdString);
        ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
        ZoneId zoneId = ZoneId.of(zoneIdString);
        ZonedDateTime expected = ZonedDateTime.of(date, time, zoneId);
        assertEquals(expected, result);
    }

    /**
     * When the map contains {@code time} (as a {@link LocalDateTime}) and {@code zone} but no
     * {@code date}, the method should build a {@link ZonedDateTime} from those two values.
     */
    @Test
    void shouldConvertFromLocalDateTimeAndZone() {
        LocalDateTime dateTime = LocalDateTime.of(2022, Month.DECEMBER, 25, 10, 15, 30);
        String zoneIdString = "UTC";
        Map<String, Object> map = Map.of(MapConversions.TIME, dateTime, MapConversions.ZONE, zoneIdString);
        ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
        ZoneId zoneId = ZoneId.of(zoneIdString);
        ZonedDateTime expected = ZonedDateTime.of(dateTime, zoneId);
        assertEquals(expected, result);
    }

    /**
     * If none of the specific key‑sets match, the method falls back to {@code fromMap(...)}.
     * The fallback ultimately uses the generic conversion logic of {@link Converter},
     * which can parse an ISO‑8601 string into a {@link ZonedDateTime}.
     */
    @Test
    void shouldFallbackToFromMapWhenNoSpecialKeysPresent() {
        // A simple ISO‑8601 representation – Converter knows how to turn this into a ZonedDateTime.
        String isoString = "2023-03-15T12:34:56-05:00[America/New_York]";
        // any key not captured by earlier checks
        Map<String, Object> map = Map.of("value", isoString);
        ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
        ZonedDateTime expected = ZonedDateTime.parse(isoString);
        assertEquals(expected, result);
    }

//     @Test
//     void epochMillisDelegateToConverter() {
//         Converter mock = mock(Converter.class);
//         long epoch = 1622548800000L;
//         ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
//         when(mock.convert(epoch, ZonedDateTime.class)).thenReturn(expected);
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, epoch);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         assertEquals(expected, result);
//         verify(mock).convert(epoch, ZonedDateTime.class);
//     }

//     @Test
//     void epochMillisInvalidValuePropagatesException() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert("not-a-number", ZonedDateTime.class)).thenThrow(new IllegalArgumentException("Not a number"));
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, "not-a-number");
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void epochMillisPrecedenceOverOtherKeys() {
//         Converter mock = mock(Converter.class);
//         long epoch = 1622548800000L;
//         ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.of("UTC"));
//         when(mock.convert(epoch, ZonedDateTime.class)).thenReturn(expected);
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, epoch, MapConversions.DATE, "2021-01-01", MapConversions.TIME, "00:00:00", MapConversions.ZONE, "Europe/London");
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         assertEquals(expected, result);
//         verify(mock, times(1)).convert(epoch, ZonedDateTime.class);
//         verifyNoMoreInteractions(mock);
//     }

//     @Test
//     void epochMillisWrongReturnTypeCausesClassCastException() {
//         Converter mock = mock(Converter.class);
//         long epoch = 1622548800000L;
//         when(mock.convert(epoch, ZonedDateTime.class)).thenReturn("not a ZonedDateTime");
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, epoch);
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void epochMillisNullReturnPropagatesNull() {
//         Converter mock = mock(Converter.class);
//         long epoch = 1622548800000L;
//         when(mock.convert(epoch, ZonedDateTime.class)).thenReturn(null);
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, epoch);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         assertNull(result);
//     }

//     @Test
//     void epochMillisAsIntegerHandledByConverter() {
//         Converter mock = mock(Converter.class);
//         int epochSec = 1622548800;
//         ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(epochSec), ZoneId.of("UTC"));
//         when(mock.convert(epochSec, ZonedDateTime.class)).thenReturn(expected);
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, epochSec);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         assertEquals(expected, result);
//     }

//     @Test
//     void epochMillisAsDoubleHandledByConverter() {
//         Converter mock = mock(Converter.class);
//         double epochDouble = 1622548800000.0;
//         ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(1622548800000L), ZoneId.of("UTC"));
//         when(mock.convert(epochDouble, ZonedDateTime.class)).thenReturn(expected);
//         Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, epochDouble);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         assertEquals(expected, result);
//     }

//     @Test
//     void dateTimeZoneAllComponentsConverted() {
//         Converter mock = mock(Converter.class);
//         LocalDate date = LocalDate.of(2021, 5, 1);
//         LocalTime time = LocalTime.of(12, 30, 45);
//         ZoneId zone = ZoneId.of("America/New_York");
//         when(mock.convert("2021-05-01", LocalDate.class)).thenReturn(date);
//         when(mock.convert("12:30:45", LocalTime.class)).thenReturn(time);
//         when(mock.convert("America/New_York", ZoneId.class)).thenReturn(zone);
//         Map<String, Object> map = map(MapConversions.DATE, "2021-05-01", MapConversions.TIME, "12:30:45", MapConversions.ZONE, "America/New_York");
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         ZonedDateTime expected = ZonedDateTime.of(date, time, zone);
//         assertEquals(expected, result);
//     }

//     @Test
//     void dateTimeZoneEdgeCaseMaximumNanos() {
//         Converter mock = mock(Converter.class);
//         LocalDate date = LocalDate.of(2022, 2, 28);
//         LocalTime time = LocalTime.of(23, 59, 59, 999_999_999);
//         ZoneId zone = ZoneId.of("Europe/Paris");
//         when(mock.convert("2022-02-28", LocalDate.class)).thenReturn(date);
//         when(mock.convert("23:59:59.999999999", LocalTime.class)).thenReturn(time);
//         when(mock.convert("Europe/Paris", ZoneId.class)).thenReturn(zone);
//         Map<String, Object> map = map(MapConversions.DATE, "2022-02-28", MapConversions.TIME, "23:59:59.999999999", MapConversions.ZONE, "Europe/Paris");
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         ZonedDateTime expected = ZonedDateTime.of(date, time, zone);
//         assertEquals(expected, result);
//     }

//     @Test
//     void dateTimeZoneWrongLocalDateReturnType() {
//         Converter mock = mock(Converter.class);
//         // Integer instead of LocalDate
//         when(mock.convert(any(), eq(LocalDate.class))).thenReturn(42);
//         when(mock.convert(any(), eq(LocalTime.class))).thenReturn(LocalTime.NOON);
//         when(mock.convert(any(), eq(ZoneId.class))).thenReturn(ZoneId.of("UTC"));
//         Map<String, Object> map = map(MapConversions.DATE, "2021-01-01", MapConversions.TIME, "12:00:00", MapConversions.ZONE, "UTC");
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void dateTimeZoneWrongLocalTimeReturnType() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(LocalDate.class))).thenReturn(LocalDate.of(2021, 1, 1));
//         when(mock.convert(any(), eq(LocalTime.class))).thenReturn("not a time");
//         when(mock.convert(any(), eq(ZoneId.class))).thenReturn(ZoneId.of("UTC"));
//         Map<String, Object> map = map(MapConversions.DATE, "2021-01-01", MapConversions.TIME, "12:00:00", MapConversions.ZONE, "UTC");
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void dateTimeZoneWrongZoneIdReturnType() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(LocalDate.class))).thenReturn(LocalDate.of(2021, 1, 1));
//         when(mock.convert(any(), eq(LocalTime.class))).thenReturn(LocalTime.NOON);
//         // Integer instead of ZoneId
//         when(mock.convert(any(), eq(ZoneId.class))).thenReturn(7);
//         Map<String, Object> map = map(MapConversions.DATE, "2021-01-01", MapConversions.TIME, "12:00:00", MapConversions.ZONE, "UTC");
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void dateTimeZoneConverterThrowsDuringDateConversion() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert("invalid-date", LocalDate.class)).thenThrow(new DateTimeParseException("bad date", "invalid-date", 0));
//         // The other conversions are irrelevant because the exception occurs first.
//         Map<String, Object> map = map(MapConversions.DATE, "invalid-date", MapConversions.TIME, "12:00:00", MapConversions.ZONE, "UTC");
//         assertThrows(DateTimeParseException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void dateTimeZoneComponentNullLeadsToNPE() {
//         Converter mock = mock(Converter.class);
//         // simulate null date
//         when(mock.convert(any(), eq(LocalDate.class))).thenReturn(null);
//         when(mock.convert(any(), eq(LocalTime.class))).thenReturn(LocalTime.NOON);
//         when(mock.convert(any(), eq(ZoneId.class))).thenReturn(ZoneId.of("UTC"));
//         Map<String, Object> map = map(MapConversions.DATE, "2021-01-01", MapConversions.TIME, "12:00:00", MapConversions.ZONE, "UTC");
//         assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void extraUnrelatedKeysAreIgnored() {
//         Converter mock = mock(Converter.class);
//         LocalDate date = LocalDate.of(2021, 8, 15);
//         LocalTime time = LocalTime.of(8, 30);
//         ZoneId zone = ZoneId.of("America/Los_Angeles");
//         when(mock.convert("2021-08-15", LocalDate.class)).thenReturn(date);
//         when(mock.convert("08:30:00", LocalTime.class)).thenReturn(time);
//         when(mock.convert("America/Los_Angeles", ZoneId.class)).thenReturn(zone);
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.DATE, "2021-08-15");
//         map.put(MapConversions.TIME, "08:30:00");
//         map.put(MapConversions.ZONE, "America/Los_Angeles");
//         map.put("UNRELATED", "some value");
//         map.put("ANOTHER", 123);
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         ZonedDateTime expected = ZonedDateTime.of(date, time, zone);
//         assertEquals(expected, result);
//     }

//     @Test
//     void zoneAndTimeOnlyLocalDateTimeAndZone() {
//         Converter mock = mock(Converter.class);
//         LocalDateTime ldt = LocalDateTime.of(2021, 5, 1, 12, 30, 45);
//         ZoneId zone = ZoneId.of("Asia/Tokyo");
//         when(mock.convert("2021-05-01T12:30:45", LocalDateTime.class)).thenReturn(ldt);
//         when(mock.convert("Asia/Tokyo", ZoneId.class)).thenReturn(zone);
//         Map<String, Object> map = map(MapConversions.TIME, "2021-05-01T12:30:45", MapConversions.ZONE, "Asia/Tokyo");
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         ZonedDateTime expected = ZonedDateTime.of(ldt, zone);
//         assertEquals(expected, result);
//     }

//     @Test
//     void zoneAndTimeOnlyLeapDay() {
//         Converter mock = mock(Converter.class);
//         LocalDateTime ldt = LocalDateTime.of(2020, 2, 29, 0, 0, 0);
//         ZoneId zone = ZoneId.of("UTC");
//         when(mock.convert("2020-02-29T00:00:00", LocalDateTime.class)).thenReturn(ldt);
//         when(mock.convert("UTC", ZoneId.class)).thenReturn(zone);
//         Map<String, Object> map = map(MapConversions.TIME, "2020-02-29T00:00:00", MapConversions.ZONE, "UTC");
//         ZonedDateTime result = MapConversions.toZonedDateTime(map, mock);
//         ZonedDateTime expected = ZonedDateTime.of(ldt, zone);
//         assertEquals(expected, result);
//     }

//     @Test
//     void zoneAndTimeOnlyWrongZoneIdReturnType() {
//         Converter mock = mock(Converter.class);
//         LocalDateTime ldt = LocalDateTime.of(2021, 5, 1, 12, 30, 45);
//         when(mock.convert(any(), eq(LocalDateTime.class))).thenReturn(ldt);
//         // wrong type
//         when(mock.convert(any(), eq(ZoneId.class))).thenReturn(Boolean.TRUE);
//         Map<String, Object> map = map(MapConversions.TIME, "2021-05-01T12:30:45", MapConversions.ZONE, "Europe/Paris");
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

//     @Test
//     void zoneAndTimeOnlyWrongLocalDateTimeReturnType() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(LocalDateTime.class))).thenReturn("not a LocalDateTime");
//         when(mock.convert(any(), eq(ZoneId.class))).thenReturn(ZoneId.of("Europe/Paris"));
//         Map<String, Object> map = map(MapConversions.TIME, "2021-05-01T12:30:45", MapConversions.ZONE, "Europe/Paris");
//         assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }

    @Test
    void zoneAndTimeOnlyMissingComponentFallsBackToFromMap() {
        // Map has only TIME but no ZONE – should trigger fallback.
        Map<String, Object> map = map(MapConversions.TIME, "2021-07-04T15:30:00");
        // Using the real converter – fromMap will attempt generic conversion and return null (no suitable conversion)
        ZonedDateTime result = MapConversions.toZonedDateTime(map, realConverter);
        assertNull(result);
    }

    @Test
    void fallbackReturnsNullWhenNoConversionPossible() {
        // The map does not contain any of the recognised key‑sets.
        Map<String, Object> map = map("year", 2021, "month", 5);
        // Using the real converter – it cannot turn this into a ZonedDateTime, so fromMap returns null.
        ZonedDateTime result = MapConversions.toZonedDateTime(map, realConverter);
        assertNull(result);
    }

    @Test
    void fallbackWithEmptyMapReturnsNull() {
        Map<String, Object> map = Collections.emptyMap();
        ZonedDateTime result = MapConversions.toZonedDateTime(map, realConverter);
        assertNull(result);
    }

    @Test
    void nullFromArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(null, realConverter));
    }

    @Test
    void nonMapFromArgumentThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime("I am not a map", realConverter));
    }

    @Test
    void nullConverterThrowsNPE() {
        Map<String, Object> map = map(MapConversions.EPOCH_MILLIS, 1622548800000L);
        assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(map, null));
    }

//     @Test
//     void converterThrowsRuntimeExceptionDuringTimeConversion() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(LocalDateTime.class))).thenThrow(new RuntimeException("unexpected"));
//         Map<String, Object> map = map(MapConversions.TIME, "2021-05-01T12:00:00", MapConversions.ZONE, "UTC");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toZonedDateTime(map, mock));
//         assertEquals("unexpected", ex.getMessage());
//     }

//     @Test
//     void converterThrowsZoneRulesExceptionDuringZoneConversion() {
//         Converter mock = mock(Converter.class);
//         when(mock.convert(any(), eq(LocalDateTime.class))).thenReturn(LocalDateTime.now());
//         when(mock.convert("invalid/zone", ZoneId.class)).thenThrow(new ZoneRulesException("Invalid zone"));
//         Map<String, Object> map = map(MapConversions.TIME, "2021-05-01T12:00:00", MapConversions.ZONE, "invalid/zone");
//         assertThrows(ZoneRulesException.class, () -> MapConversions.toZonedDateTime(map, mock));
//     }
}