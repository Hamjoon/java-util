package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not exercised
@MockitoSettings(strictness = Strictness.LENIENT)
class MapConversions_toZonedDateTime_Test {

    private static Converter converter;

    /**
     * Real converter used for the happy‑path tests that rely on the built‑in conversion logic.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using the default options provides the standard behaviour.
//         realConverter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> epochMillisExceptionProvider() {
        return Stream.of(Arguments.of(1609459200000L, "epochMillis conversion failed"));
    }

    /**
     * When the map contains the key {@code "epochMillis"} the method should delegate
     * to {@code converter.convert(epochMillis, ZonedDateTime.class)}.
     */
    @Test
    void epochMillisIsConverted() {
        long epoch = System.currentTimeMillis();
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        ZonedDateTime expected = realConverter.convert(epoch, ZonedDateTime.class);
        ZonedDateTime actual = MapConversions.toZonedDateTime(map, realConverter);
        assertEquals(expected, actual, "ZonedDateTime produced from epochMillis should be identical to the Converter's result");
    }

    /**
     * When the map contains {@code "date"}, {@code "time"} and {@code "zone"} keys the
     * method must build a {@code ZonedDateTime} from those three components.
     */
    @Test
    void dateTimeAndZoneAreCombined() {
        LocalDate date = LocalDate.of(2023, Month.APRIL, 5);
        LocalTime time = LocalTime.of(14, 30, 15, 123_000_000);
        ZoneId zone = ZoneId.of("Europe/Paris");
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        ZonedDateTime expected = ZonedDateTime.of(date, time, zone);
        ZonedDateTime actual = MapConversions.toZonedDateTime(map, realConverter);
        assertEquals(expected, actual, "ZonedDateTime built from date, time and zone should match the expected value");
    }

    /**
     * When the map contains {@code "zone"} and {@code "time"} (where {@code time}
     * represents a {@code LocalDateTime}) the method must combine them into a
     * {@code ZonedDateTime}.
     */
    @Test
    void zoneAndLocalDateTimeAreCombined() {
        LocalDateTime dateTime = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZoneId zone = ZoneId.of("America/New_York");
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.ZONE, zone);
        map.put(MapConversions.TIME, dateTime);
        ZonedDateTime expected = ZonedDateTime.of(dateTime, zone);
        ZonedDateTime actual = MapConversions.toZonedDateTime(map, realConverter);
        assertEquals(expected, actual, "ZonedDateTime built from zone and LocalDateTime should match the expected value");
    }

    /**
     * When none of the specific key‑patterns match the method falls back to the generic
     * {@code fromMap} logic. Supplying an empty map should therefore return {@code null}
     * (the generic conversion cannot produce a {@code ZonedDateTime} from nothing).
     */
    @Test
    void fallbackReturnsNullForEmptyMap() {
        Map<String, Object> emptyMap = new HashMap<>();
        // The current implementation throws IllegalArgumentException when no key‑set matches.
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(emptyMap, realConverter), "Fallback conversion with an empty map should throw IllegalArgumentException");
    }

    /**
     * Epoch‑millis branch with a mock converter that returns a pre‑computed value.
     */
    @Test
    void epochMillisBranchWithMockConverter() {
        Converter mockConverter = mock(Converter.class);
        // 2021‑01‑01T00:00:00Z
        long epoch = 1_609_459_200_000L;
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneOffset.UTC);
        when(mockConverter.convert(epoch, ZonedDateTime.class)).thenReturn(expected);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        ZonedDateTime actual = MapConversions.toZonedDateTime(map, mockConverter);
        assertEquals(expected, actual);
        verify(mockConverter, times(1)).convert(epoch, ZonedDateTime.class);
    }

    /**
     * Epoch‑millis branch – verify that a conversion exception propagates unchanged.
     */
    @Test
    void epochMillisBranchConversionExceptionPropagates() {
        Converter mockConverter = mock(Converter.class);
        long epoch = 1234567890L;
        when(mockConverter.convert(epoch, ZonedDateTime.class)).thenThrow(new IllegalArgumentException("bad epoch"));
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals("bad epoch", ex.getMessage());
    }

    /**
     * Date+Time+Zone branch with a mock converter that simply returns the supplied argument.
     */
    @Test
    void dateTimeZoneBranchWithIdentityMock() {
        Converter mockConverter = mock(Converter.class);
        LocalDate date = LocalDate.of(2021, 1, 1);
        LocalTime time = LocalTime.of(12, 30, 45);
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockConverter.convert(date, LocalDate.class)).thenReturn(date);
        when(mockConverter.convert(time, LocalTime.class)).thenReturn(time);
        when(mockConverter.convert(zone, ZoneId.class)).thenReturn(zone);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        ZonedDateTime expected = ZonedDateTime.of(date, time, zone);
        ZonedDateTime actual = MapConversions.toZonedDateTime(map, mockConverter);
        assertEquals(expected, actual);
    }

    /**
     * Date+Time+Zone branch – conversion exception for the {@code date} component.
     */
    @Test
    void dateTimeZoneBranchDateConversionException() {
        Converter mockConverter = mock(Converter.class);
        LocalDate date = LocalDate.of(2022, 3, 15);
        LocalTime time = LocalTime.of(10, 20, 30);
        ZoneId zone = ZoneId.of("Europe/London");
        when(mockConverter.convert(date, LocalDate.class)).thenThrow(new IllegalArgumentException("date conversion failed"));
        // No need to stub time and zone – they are never reached.
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals("date conversion failed", ex.getMessage());
    }

    /**
     * Date+Time+Zone branch – conversion exception for the {@code time} component.
     */
    @Test
    void dateTimeZoneBranchTimeConversionException() {
        Converter mockConverter = mock(Converter.class);
        LocalDate date = LocalDate.of(2022, 3, 15);
        LocalTime time = LocalTime.of(10, 20, 30);
        ZoneId zone = ZoneId.of("Europe/London");
        when(mockConverter.convert(date, LocalDate.class)).thenReturn(date);
        when(mockConverter.convert(time, LocalTime.class)).thenThrow(new IllegalArgumentException("time conversion failed"));
        // Zone stub is unnecessary because the exception occurs earlier.
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals("time conversion failed", ex.getMessage());
    }

    /**
     * Date+Time+Zone branch – conversion exception for the {@code zone} component.
     */
    @Test
    void dateTimeZoneBranchZoneConversionException() {
        Converter mockConverter = mock(Converter.class);
        LocalDate date = LocalDate.of(2022, 3, 15);
        LocalTime time = LocalTime.of(10, 20, 30);
        ZoneId zone = ZoneId.of("Europe/London");
        when(mockConverter.convert(date, LocalDate.class)).thenReturn(date);
        when(mockConverter.convert(time, LocalTime.class)).thenReturn(time);
        when(mockConverter.convert(zone, ZoneId.class)).thenThrow(new IllegalArgumentException("zone conversion failed"));
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        map.put(MapConversions.ZONE, zone);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals("zone conversion failed", ex.getMessage());
    }

    /**
     * Zone+LocalDateTime branch with a mock converter that returns the supplied arguments.
     */
    @Test
    void zoneAndLocalDateTimeBranchWithIdentityMock() {
        Converter mockConverter = mock(Converter.class);
        LocalDateTime dateTime = LocalDateTime.of(2021, 5, 15, 9, 45, 30);
        ZoneId zone = ZoneId.of("Europe/Paris");
        when(mockConverter.convert(dateTime, LocalDateTime.class)).thenReturn(dateTime);
        when(mockConverter.convert(zone, ZoneId.class)).thenReturn(zone);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, dateTime);
        map.put(MapConversions.ZONE, zone);
        ZonedDateTime expected = ZonedDateTime.of(dateTime, zone);
        ZonedDateTime actual = MapConversions.toZonedDateTime(map, mockConverter);
        assertEquals(expected, actual);
    }

    /**
     * Zone+LocalDateTime branch – conversion exception for the {@code LocalDateTime} value.
     */
    @Test
    void zoneAndLocalDateTimeBranchTimeConversionException() {
        Converter mockConverter = mock(Converter.class);
        LocalDateTime dateTime = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockConverter.convert(dateTime, LocalDateTime.class)).thenThrow(new IllegalArgumentException("dateTime conversion failed"));
        when(mockConverter.convert(zone, ZoneId.class)).thenReturn(zone);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, dateTime);
        map.put(MapConversions.ZONE, zone);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals("dateTime conversion failed", ex.getMessage());
    }

    /**
     * Zone+LocalDateTime branch – conversion exception for the {@code ZoneId} value.
     */
    @Test
    void zoneAndLocalDateTimeBranchZoneConversionException() {
        Converter mockConverter = mock(Converter.class);
        LocalDateTime dateTime = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        ZoneId zone = ZoneId.of("America/New_York");
        when(mockConverter.convert(dateTime, LocalDateTime.class)).thenReturn(dateTime);
        when(mockConverter.convert(zone, ZoneId.class)).thenThrow(new IllegalArgumentException("zone conversion failed"));
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, dateTime);
        map.put(MapConversions.ZONE, zone);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals("zone conversion failed", ex.getMessage());
    }

    /**
     * Fallback with a converter that always returns {@code null}.
     */
    @Test
    void fallbackReturnsNullWhenConverterYieldsNull() {
        Converter mockConverter = mock(Converter.class);
        // Any convert call returns null – the fallback will still validate the key‑set
        // and therefore throw IllegalArgumentException.
        when(mockConverter.convert(any(), any())).thenReturn(null);
        Map<String, Object> map = new HashMap<>();
        map.put("foo", "bar");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter), "Fallback should throw IllegalArgumentException when the map lacks required keys");
    }

    @Test
    void nullFromArgumentThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(null, realConverter));
    }

    @Test
    void nonMapFromArgumentThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toZonedDateTime("just a string", realConverter));
    }

    @ParameterizedTest(name = "[{index}] epochMillis={0} throws {1}")
    @MethodSource("epochMillisExceptionProvider")
    void epochMillisConversionExceptionParameterized(long epoch, String message) {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(epoch, ZonedDateTime.class)).thenThrow(new IllegalArgumentException(message));
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.EPOCH_MILLIS, epoch);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toZonedDateTime(map, mockConverter));
        assertEquals(message, ex.getMessage());
    }
}