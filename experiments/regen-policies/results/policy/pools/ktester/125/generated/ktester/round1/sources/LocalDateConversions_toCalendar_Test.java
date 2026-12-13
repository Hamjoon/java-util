package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Timestamp;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toCalendar_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private static final TimeZone TEST_TIME_ZONE = TimeZone.getTimeZone("UTC");

    private static final TimeZone DEFAULT_TIME_ZONE = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Default stubbing – each test can override the returned TimeZone.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(DEFAULT_TIME_ZONE);
    }

    /**
     * Provides a stream of arguments covering all “Valid conversions” cases.
     *
     * Each argument consists of:
     * <ul>
     *   <li>source object (LocalDate, LocalDateTime, Date, Timestamp, ZonedDateTime)</li>
     *   <li>the time‑zone ID that the mock {@link ConverterOptions} should return</li>
     *   <li>the expected epoch‑millisecond value of the resulting Calendar</li>
     *   <li>a short description (used only for readability in the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> validConversionProvider() {
        // 1. LocalDate → start of day in converter's zone (UTC)
        LocalDate ld = LocalDate.of(2023, 3, 15);
        ZonedDateTime zdtFromLd = ld.atStartOfDay(ZoneId.of("UTC"));
        long epochLd = zdtFromLd.toInstant().toEpochMilli();
        // 2. LocalDateTime with America/New_York zone
        LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 30, 45);
        ZonedDateTime zdtFromLdt = ldt.atZone(ZoneId.of("America/New_York"));
        long epochLdt = zdtFromLdt.toInstant().toEpochMilli();
        // 3. java.util.Date (UTC)
        Instant instantDate = Instant.parse("2023-03-15T08:00:00Z");
        Date date = Date.from(instantDate);
        long epochDate = instantDate.toEpochMilli();
        // 4. java.sql.Timestamp with Asia/Tokyo zone
        Timestamp ts = Timestamp.valueOf("2023-03-15 14:45:30");
        // Timestamp has no zone; conversion treats it as a local date‑time in the
        // converter's zone (Asia/Tokyo). Build expected instant accordingly.
        ZonedDateTime zdtFromTs = ts.toLocalDateTime().atZone(ZoneId.of("Asia/Tokyo"));
        long epochTs = zdtFromTs.toInstant().toEpochMilli();
        // 5. ZonedDateTime source already in Europe/Paris
        ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 3, 15, 9, 0, 0, 0, ZoneId.of("Europe/Paris"));
        long epochZdt = sourceZdt.toInstant().toEpochMilli();
        return Stream.of(Arguments.of(ld, "UTC", epochLd, "LocalDate → start of day in UTC"), Arguments.of(ldt, "America/New_York", epochLdt, "LocalDateTime interpreted in America/New_York"), Arguments.of(date, "UTC", epochDate, "java.util.Date transferred unchanged (UTC)"), Arguments.of(ts, "Asia/Tokyo", epochTs, "Timestamp interpreted in Asia/Tokyo"), Arguments.of(sourceZdt, "Europe/Paris", epochZdt, "ZonedDateTime preserved with Europe/Paris zone"));
    }

    @Test
    void toCalendar_givenZonedDateTime_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(// 123 ms nanos
        2023, // 123 ms nanos
        5, // 123 ms nanos
        15, // 123 ms nanos
        10, // 123 ms nanos
        30, // 123 ms nanos
        45, // 123 ms nanos
        123_000_000, ZoneId.of("America/New_York"));
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(DEFAULT_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
        assertEquals(source.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch milli should match the source ZonedDateTime instant");
    }

    @Test
    void toCalendar_givenDate_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN
        long epochMilli = Instant.parse("2022-12-01T08:15:30.250Z").toEpochMilli();
        Date source = new Date(epochMilli);
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(DEFAULT_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
        assertEquals(epochMilli, result.getTimeInMillis(), "Calendar epoch milli should match the source Date instant");
    }

    @Test
    void toCalendar_givenLocalDateTime_assumesConverterTimeZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, 3, 10, 14, 20, 5, 500_000_000);
        // The conversion will treat the LocalDateTime as being in the converter's time‑zone.
        // Hence we first build the expected ZonedDateTime using that zone.
        ZonedDateTime expected = ldt.atZone(DEFAULT_TIME_ZONE.toZoneId());
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(ldt, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(DEFAULT_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone supplied by ConverterOptions");
        assertEquals(expected.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch milli should reflect LocalDateTime interpreted in the converter's time‑zone");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionProvider")
    void toCalendar_validConversions(Object source, String zoneId, long expectedEpochMilli, String _description) {
        // GIVEN – configure the mock converter to return the required zone
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        when(mockOptions.getTimeZone()).thenReturn(tz);
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(tz, result.getTimeZone(), "Calendar must use the time‑zone supplied by ConverterOptions");
        assertEquals(expectedEpochMilli, result.getTimeInMillis(), "Calendar epoch milli does not match expected value for source: " + source);
    }

    @Test
    void toCalendar_nullSource_throwsNullPointerException() {
        // GIVEN – source is null, converter is a valid mock (already set up)
        Object source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toCalendar(source, mockConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        // GIVEN – a valid source but converter is null
        LocalDate source = LocalDate.of(2023, 3, 15);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toCalendar(source, nullConverter), "Passing a null Converter should result in NullPointerException");
    }
}
