package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampConversions_toLocalDateTime_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled by MockitoExtension) and stub the converter hierarchy
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockConverter, mockOptions);
    }

    private static Stream<Arguments> normalConversionProvider() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
        // UTC conversion – the timestamp represents the same instant in UTC
        LocalDateTime utcExpected = LocalDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000);
        // New York (UTC‑5) conversion – same instant shifted back 5 hours
        LocalDateTime nyExpected = LocalDateTime.of(2023, 1, 1, 7, 34, 56, 789_000_000);
        return Stream.of(Arguments.of(ts, ZoneId.of("UTC"), utcExpected), Arguments.of(ts, ZoneId.of("America/New_York"), nyExpected));
    }

    private static Stream<Arguments> epochBoundaryProvider() {
        // 1970-01-01T00:00:00Z
        Timestamp zero = new Timestamp(0L);
        LocalDateTime zeroExpected = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        Instant justBefore = Instant.ofEpochSecond(-1, 999_999_999);
        Timestamp before = Timestamp.from(justBefore);
        LocalDateTime beforeExpected = LocalDateTime.of(1969, 12, 31, 23, 59, 59, 999_999_999);
        return Stream.of(Arguments.of(zero, zeroExpected), Arguments.of(before, beforeExpected));
    }

    private static Stream<Arguments> extremeZoneOffsetProvider() {
        // 2023-01-01T00:30:00Z shifted to +14 => 2023-01-01T14:30
        Timestamp ts1 = Timestamp.from(Instant.parse("2023-01-01T00:30:00Z"));
        LocalDateTime exp1 = LocalDateTime.of(2023, 1, 1, 14, 30, 0, 0);
        // 2023-01-01T23:45:00.123Z shifted to -12 => 2023-01-01T11:45:00.123
        Timestamp ts2 = Timestamp.from(Instant.parse("2023-01-01T23:45:00.123Z"));
        LocalDateTime exp2 = LocalDateTime.of(2023, 1, 1, 11, 45, 0, 123_000_000);
        return Stream.of(Arguments.of(ts1, ZoneId.of("Pacific/Kiritimati"), exp1), Arguments.of(ts2, ZoneId.of("Etc/GMT+12"), exp2));
    }

    private static Stream<Arguments> dstTransitionProvider() {
        // Spring forward: 2023-03-12 07:00Z => 2023-03-12 03:00-04:00 (EDT)
        Instant spring = Instant.parse("2023-03-12T07:00:00Z");
        LocalDateTime springExpected = LocalDateTime.of(2023, 3, 12, 3, 0, 0, 0);
        // Fall back: 2023-11-05 06:30Z => 2023-11-05 01:30-05:00 (EST)
        Instant fall = Instant.parse("2023-11-05T06:30:00Z");
        LocalDateTime fallExpected = LocalDateTime.of(2023, 11, 5, 1, 30, 0, 0);
        ZoneId ny = ZoneId.of("America/New_York");
        return Stream.of(Arguments.of(spring, ny, springExpected), Arguments.of(fall, ny, fallExpected));
    }

    @Test
    void toLocalDateTime_convertsTimestampUsingConverterZone() {
        // GIVEN
        ZoneId zone = ZoneId.of("UTC");
        Instant instant = Instant.parse("2023-03-15T10:20:30.123456789Z");
        Timestamp timestamp = Timestamp.from(instant);
        when(mockOptions.getZoneId()).thenReturn(zone);
        // WHEN
        LocalDateTime result = TimestampConversions.toLocalDateTime(timestamp, mockConverter);
        // THEN
        LocalDateTime expected = instant.atZone(zone).toLocalDateTime();
        assertEquals(expected, result, "The converted LocalDateTime should match the expected value for the given zone");
    }

    @Test
    void toLocalDateTime_usesNonUtcZoneWhenProvided() {
        // GIVEN
        ZoneId zone = ZoneId.of("America/New_York");
        Instant instant = Instant.parse("2023-06-01T12:00:00Z");
        Timestamp timestamp = Timestamp.from(instant);
        when(mockOptions.getZoneId()).thenReturn(zone);
        // WHEN
        LocalDateTime result = TimestampConversions.toLocalDateTime(timestamp, mockConverter);
        // THEN
        LocalDateTime expected = instant.atZone(zone).toLocalDateTime();
        assertEquals(expected, result, "The conversion must respect the zone supplied by ConverterOptions");
    }

    @Test
    void toLocalDateTime_throwsClassCastExceptionWhenSourceIsNotTimestamp() {
        // GIVEN
        Object notATimestamp = "2023-01-01";
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimestampConversions.toLocalDateTime(notATimestamp, mockConverter), "A non‑Timestamp source should trigger a ClassCastException");
    }

    @Test
    void toLocalDateTime_throwsNullPointerExceptionWhenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(nullSource, mockConverter), "A null source should result in a NullPointerException");
    }

    // ---------- Normal conversion ----------
    @ParameterizedTest(name = "{index} => zone={1}, expected={2}")
    @MethodSource("normalConversionProvider")
    void toLocalDateTime_normalConversion(Timestamp timestamp, ZoneId zone, LocalDateTime expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDateTime result = TimestampConversions.toLocalDateTime(timestamp, mockConverter);
        assertEquals(expected, result);
    }

    // ---------- Null handling ----------
    @Test
    void toLocalDateTime_nullConverterThrowsNPE() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, null), "Passing a null Converter should cause a NullPointerException");
    }

    @Test
    void toLocalDateTime_nullZoneIdThrowsNPE() {
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:34:56.789");
        when(mockOptions.getZoneId()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> TimestampConversions.toLocalDateTime(ts, mockConverter), "A null ZoneId in ConverterOptions should cause a NullPointerException");
    }

    // ---------- Epoch boundary ----------
    @ParameterizedTest(name = "{index} => timestamp={0}, expected={1}")
    @MethodSource("epochBoundaryProvider")
    void toLocalDateTime_epochBoundary(Timestamp timestamp, LocalDateTime expected) {
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        LocalDateTime result = TimestampConversions.toLocalDateTime(timestamp, mockConverter);
        assertEquals(expected, result);
    }

    // ---------- Extreme zone offsets ----------
    @ParameterizedTest(name = "{index} => zone={1}, expected={2}")
    @MethodSource("extremeZoneOffsetProvider")
    void toLocalDateTime_extremeZoneOffsets(Timestamp timestamp, ZoneId zone, LocalDateTime expected) {
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDateTime result = TimestampConversions.toLocalDateTime(timestamp, mockConverter);
        assertEquals(expected, result);
    }

    // ---------- Daylight Saving Time transition ----------
    @ParameterizedTest(name = "{index} => instant={0}, zone={1}, expected={2}")
    @MethodSource("dstTransitionProvider")
    void toLocalDateTime_dstTransitions(Instant instant, ZoneId zone, LocalDateTime expected) {
        Timestamp ts = Timestamp.from(instant);
        when(mockOptions.getZoneId()).thenReturn(zone);
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, mockConverter);
        assertEquals(expected, result);
    }

    // ---------- Large future date ----------
    @Test
    void toLocalDateTime_largeFutureDate() {
        Timestamp ts = Timestamp.valueOf("9999-12-31 23:59:59.999");
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        LocalDateTime expected = LocalDateTime.of(9999, 12, 31, 23, 59, 59, 999_000_000);
        LocalDateTime result = TimestampConversions.toLocalDateTime(ts, mockConverter);
        assertEquals(expected, result);
    }
}
