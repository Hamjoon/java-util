package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toCalendar_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * The time‑zone that the {@link Converter} will use for conversions.
     */
    private static final TimeZone TEST_TIME_ZONE = TimeZone.getTimeZone("UTC");

    /**
     * The time‑zone that the {@link Converter} will use for conversions in the default tests.
     */
    private static final TimeZone DEFAULT_TEST_ZONE = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Use the default Converter and configure its options with the known time‑zone.
        // <-- new API
//         ConverterOptions options = new ConverterOptions();
        // <-- constructor now requires options
        converter = new Converter(options);
        /* The API of ConverterOptions uses a zone‑ID string rather than a java.util.TimeZone
           object (the older setTimeZone(TimeZone) method no longer exists). */
        // <-- updated method name
//         converter.getOptions().setTimeZone(TEST_TIME_ZONE.getID());
    }

    private static Stream<Arguments> zonedDateTimeProvider() {
        ZonedDateTime src = ZonedDateTime.of(2023, 5, 1, 12, 30, 45, 0, ZoneId.of("America/New_York"));
        long epoch = src.toInstant().toEpochMilli();
        return Stream.of(Arguments.of(src, TimeZone.getTimeZone("Europe/Paris"), epoch));
    }

    private static Stream<Arguments> localDateTimeProvider() {
        LocalDateTime src = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        long epochUtc = src.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        return Stream.of(Arguments.of(src, TimeZone.getTimeZone("UTC"), epochUtc));
    }

    private static Stream<Arguments> dateProvider() {
        // 2022‑01‑01T00:00:00Z
        long millis = 1_640_995_200_000L;
        return Stream.of(Arguments.of(TimeZone.getTimeZone("Asia/Tokyo"), millis, millis));
    }

    private static Stream<Arguments> longProvider() {
        // 2022‑12‑31T23:59:59Z
        long epoch = 1_672_531_199_000L;
        return Stream.of(Arguments.of(TimeZone.getTimeZone("America/Los_Angeles"), epoch, epoch));
    }

    private static Stream<Arguments> isoStringProvider() {
        String iso = "2023-07-15T08:45:30+02:00";
        // Convert to UTC instant
        long epoch = Instant.parse("2023-07-15T06:45:30Z").toEpochMilli();
        return Stream.of(Arguments.of(TimeZone.getTimeZone("Europe/London"), iso, epoch));
    }

    private static Stream<Arguments> timestampProvider() {
        Instant instant = Instant.parse("2023-04-10T15:20:30.123Z");
        Timestamp ts = new Timestamp(instant.toEpochMilli());
        return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), ts, instant.toEpochMilli()));
    }

    private static Stream<Arguments> instantProvider() {
        Instant instant = Instant.parse("2021-07-01T08:15:00Z");
        long epoch = instant.toEpochMilli();
        return Stream.of(Arguments.of(TimeZone.getTimeZone("America/New_York"), instant, epoch));
    }

    private static Stream<Arguments> localDateProvider() {
        LocalDate date = LocalDate.of(2022, 5, 20);
        // midnight 2022‑05‑20 in Europe/Berlin (UTC+2 at that date)
        ZonedDateTime zdt = date.atStartOfDay(ZoneId.of("Europe/Berlin"));
        long epoch = zdt.toInstant().toEpochMilli();
        return Stream.of(Arguments.of(TimeZone.getTimeZone("Europe/Berlin"), date, epoch));
    }

    private static Stream<Arguments> localTimeProvider() {
        LocalTime time = LocalTime.of(13, 45, 0);
        // 1970‑01‑01T13:45:00 in UTC = 49,500,000 ms
        long epoch = time.toSecondOfDay() * 1000L;
        return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), time, epoch));
    }

    private static Stream<Arguments> offsetDateTimeProvider() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-09-10T10:30:00+05:00");
        long epoch = odt.toInstant().toEpochMilli();
        return Stream.of(Arguments.of(TimeZone.getTimeZone("America/Los_Angeles"), odt, epoch));
    }

    private static Stream<Arguments> yearMonthProvider() {
        YearMonth ym = YearMonth.of(2021, 12);
        ZonedDateTime zdt = ym.atDay(1).atStartOfDay(ZoneId.of("UTC"));
        long epoch = zdt.toInstant().toEpochMilli();
        return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), ym, epoch));
    }

    private static Stream<Arguments> yearProvider() {
        Year year = Year.of(2020);
        ZonedDateTime zdt = year.atMonth(1).atDay(1).atStartOfDay(ZoneId.of("UTC"));
        long epoch = zdt.toInstant().toEpochMilli();
        return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), year, epoch));
    }

    private static Stream<Arguments> calendarProvider() {
        // UTC+5:30
        TimeZone source = TimeZone.getTimeZone("Asia/Kolkata");
        // UTC+3
        TimeZone converter = TimeZone.getTimeZone("Europe/Moscow");
        // 2022‑08‑15 10:00 in Kolkata = 2022‑08‑15T04:30:00Z => epoch 1660588200000L
        long expected = 1_660_588_200_000L;
        return Stream.of(Arguments.of(source, converter, expected));
    }

    private static Stream<Arguments> negativeEpochProvider() {
        // 1969‑12‑31T00:00:00Z
        long neg = -86_400_000L;
        return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), neg, neg));
    }

    /**
     * Creates a {@link Converter} that uses the supplied {@link TimeZone}.
     */
//     private static Converter createConverterWithZone(TimeZone tz) {
//         // <-- new API
//         ConverterOptions opts = new ConverterOptions();
//         // <-- updated method name
//         opts.setTimeZone(tz.getID());
//         // <-- constructor requires options
//         Converter conv = new Converter(opts);
//         return conv;
//     }

    @Test
    void toCalendar_fromDate_returnsCalendarWithSameInstantAndConfiguredZone() {
        // GIVEN
        // 2021‑10‑01T00:00:00Z
        long epochMillis = 1_633_072_800_000L;
        Date source = new Date(epochMillis);
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(source, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(epochMillis, result.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the source Date");
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone configured in ConverterOptions");
    }

    @Test
    void toCalendar_fromLocalDateTime_usesConverterTimeZone() {
        // GIVEN
        LocalDateTime ldt = LocalDateTime.of(2021, Month.OCTOBER, 1, 12, 30, 45);
        // The expected instant is the LocalDateTime interpreted in the converter's UTC zone.
        long expectedMillis = ldt.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(ldt, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should represent the same instant as the LocalDateTime interpreted in UTC");
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone configured in ConverterOptions");
    }

    @Test
    void toCalendar_fromZonedDateTime_preservesInstantAndZone() {
        // GIVEN
        ZonedDateTime zdt = ZonedDateTime.of(2022, 3, 15, 9, 45, 0, 0, ZoneId.of("America/New_York"));
        long expectedMillis = zdt.toInstant().toEpochMilli();
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(zdt, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should contain the same instant as the source ZonedDateTime");
        // The Calendar is created with the Converter's time‑zone (UTC), not the source zone.
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone configured in ConverterOptions");
    }

    @Test
    void toCalendar_fromInstant_convertsCorrectly() {
        // GIVEN
        Instant instant = Instant.parse("2023-01-01T12:00:00Z");
        long expectedMillis = instant.toEpochMilli();
        // WHEN
        Calendar result = LocalDateTimeConversions.toCalendar(instant, converter);
        // THEN
        assertNotNull(result, "Resulting Calendar should not be null");
        assertEquals(expectedMillis, result.getTimeInMillis(), "Calendar should contain the same epoch milliseconds as the source Instant");
        assertEquals(TEST_TIME_ZONE, result.getTimeZone(), "Calendar should use the time‑zone configured in ConverterOptions");
    }

    // ---------- Null Input ----------
    @Test
    void toCalendar_nullSource_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateTimeConversions.toCalendar(null, converter), "Passing null as source should raise IllegalArgumentException");
    }

    // ---------- Null Converter ----------
    @Test
    void toCalendar_nullConverter_throwsNullPointerException() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 1, 12, 30, 45, 0, ZoneId.of("UTC"));
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toCalendar(zdt, null), "Passing null as Converter should raise NullPointerException");
    }

    // ---------- Converter Options Null ----------
    @Test
    void toCalendar_converterWithNullOptions_throwsNullPointerException() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toCalendar(instant, mockConverter), "Converter with null options should cause NPE when accessing time zone");
    }

    // ---------- ZonedDateTime Input ----------
    @ParameterizedTest
    @MethodSource("zonedDateTimeProvider")
    void toCalendar_fromZonedDateTime_usesConverterZone(ZonedDateTime source, TimeZone converterZone, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(source, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis(), "Instant must match source ZonedDateTime");
        assertEquals(converterZone, result.getTimeZone(), "Calendar must use the Converter's time‑zone");
    }

    // ---------- LocalDateTime Input ----------
    @ParameterizedTest
    @MethodSource("localDateTimeProvider")
    void toCalendar_fromLocalDateTime_interpretedInConverterZone(LocalDateTime source, TimeZone converterZone, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(source, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis(), "LocalDateTime should be interpreted in the Converter's zone");
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- java.util.Date Input ----------
    @ParameterizedTest
    @MethodSource("dateProvider")
    void toCalendar_fromDate_preservesInstant(TimeZone converterZone, long sourceMillis, long expectedMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Date source = new Date(sourceMillis);
        Calendar result = LocalDateTimeConversions.toCalendar(source, conv);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- Long (epoch millis) Input ----------
    @ParameterizedTest
    @MethodSource("longProvider")
    void toCalendar_fromLongEpochMillis_preservesValue(TimeZone converterZone, long sourceMillis, long expectedMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(sourceMillis, conv);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- ISO‑8601 String Input ----------
    @ParameterizedTest
    @MethodSource("isoStringProvider")
    void toCalendar_fromIsoString_parsesCorrectly(TimeZone converterZone, String isoString, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(isoString, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- Timestamp Input ----------
    @ParameterizedTest
    @MethodSource("timestampProvider")
    void toCalendar_fromTimestamp_preservesInstant(TimeZone converterZone, Timestamp ts, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(ts, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- Instant Input ----------
    @ParameterizedTest
    @MethodSource("instantProvider")
    void toCalendar_fromInstant_keepsInstant(TimeZone converterZone, Instant instant, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(instant, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- LocalDate Input ----------
    @ParameterizedTest
    @MethodSource("localDateProvider")
    void toCalendar_fromLocalDate_midnightInConverterZone(TimeZone converterZone, LocalDate date, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(date, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- LocalTime Input ----------
    @ParameterizedTest
    @MethodSource("localTimeProvider")
    void toCalendar_fromLocalTime_usesEpochDate(TimeZone converterZone, LocalTime time, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(time, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis(), "LocalTime should be interpreted on 1970‑01‑01 in the converter's zone");
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- OffsetDateTime Input ----------
    @ParameterizedTest
    @MethodSource("offsetDateTimeProvider")
    void toCalendar_fromOffsetDateTime_keepsInstant(TimeZone converterZone, OffsetDateTime odt, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(odt, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- YearMonth Input ----------
    @ParameterizedTest
    @MethodSource("yearMonthProvider")
    void toCalendar_fromYearMonth_firstDayMidnight(TimeZone converterZone, YearMonth ym, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(ym, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- Year Input ----------
    @ParameterizedTest
    @MethodSource("yearProvider")
    void toCalendar_fromYear_januaryFirstMidnight(TimeZone converterZone, Year year, long expectedEpochMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(year, conv);
        assertNotNull(result);
        assertEquals(expectedEpochMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- Calendar Input ----------
    @ParameterizedTest
    @MethodSource("calendarProvider")
    void toCalendar_fromCalendar_keepsInstantButUsesConverterZone(TimeZone sourceZone, TimeZone converterZone, long expectedEpochMillis) {
        // Build source Calendar with the supplied source zone
        Calendar src = Calendar.getInstance(sourceZone);
        src.set(2022, Calendar.AUGUST, 15, 10, 0, 0);
        src.set(Calendar.MILLISECOND, 0);
        // Expected epoch is calculated from the source's instant
        long srcInstant = src.getTimeInMillis();
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(src, conv);
        assertNotNull(result);
        assertEquals(srcInstant, result.getTimeInMillis(), "Instant must be taken unchanged from source Calendar");
        assertEquals(converterZone, result.getTimeZone(), "Resulting Calendar must use the Converter's zone");
        assertEquals(expectedEpochMillis, srcInstant, "Pre‑calculated expected epoch matches source Calendar");
    }

    // ---------- Negative Epoch Millis Input ----------
    @ParameterizedTest
    @MethodSource("negativeEpochProvider")
    void toCalendar_fromNegativeLong_preservesNegativeValue(TimeZone converterZone, long sourceMillis, long expectedMillis) {
        Converter conv = createConverterWithZone(converterZone);
        Calendar result = LocalDateTimeConversions.toCalendar(sourceMillis, conv);
        assertNotNull(result);
        assertEquals(expectedMillis, result.getTimeInMillis());
        assertEquals(converterZone, result.getTimeZone());
    }

    // ---------- Malformed String Input ----------
    @Test
    void toCalendar_malformedString_throwsDateTimeParseException() {
        String bad = "not-a-date-time";
        assertThrows(DateTimeParseException.class, () -> LocalDateTimeConversions.toCalendar(bad, converter));
    }

    // ---------- Unsupported Numeric Type Input ----------
//     @Test
//     void toCalendar_unsupportedNumeric_throwsConversionException() {
//         Double unsupported = 12_345.678;
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toCalendar(unsupported, converter));
//     }

    // ---------- Unsupported ZoneId Input ----------
//     @Test
//     void toCalendar_unsupportedZoneId_throwsConversionException() {
//         ZoneId zoneId = ZoneId.of("Europe/Paris");
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toCalendar(zoneId, converter));
//     }

    // ---------- Unsupported Type (Object) ----------
//     @Test
//     void toCalendar_unsupportedObject_throwsConversionException() {
//         Object obj = new Object();
//         assertThrows(ConversionException.class, () -> LocalDateTimeConversions.toCalendar(obj, converter));
//     }
}