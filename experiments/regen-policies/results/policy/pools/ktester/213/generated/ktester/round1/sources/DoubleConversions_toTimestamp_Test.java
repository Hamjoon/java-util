package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toTimestamp_Test {

    /**
     * Shared Converter instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Explicitly release the reference; not strictly required but keeps the pattern symmetrical.
        converter = null;
    }

    private static Stream<Arguments> provideInstantCases() {
        return Stream.of(Arguments.of(Instant.parse("2023-03-15T10:20:30.123Z"), Timestamp.valueOf("2023-03-15 10:20:30.123")));
    }

    private static Stream<Arguments> provideDateCases() {
        return Stream.of(Arguments.of(// 2023‑03‑15T10:20:30.123Z
        new Date(1678879230123L), Timestamp.valueOf("2023-03-15 10:20:30.123")));
    }

    private static Stream<Arguments> provideSqlTimestampCases() {
        Timestamp ts = Timestamp.valueOf("2022-12-31 23:59:59.999");
        return Stream.of(Arguments.of(ts, ts));
    }

    private static Stream<Arguments> provideZonedDateTimeCases() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 5, 10, 14, 30, 45, 0, ZoneId.of("America/New_York"));
        // Expected UTC instant is 2021‑05‑10 18:30:45
        Timestamp expected = Timestamp.valueOf("2021-05-10 18:30:45.0");
        return Stream.of(Arguments.of(zdt, expected));
    }

    private static Stream<Arguments> provideOffsetDateTimeCases() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 2, 29, 23, 59, 59, 0, ZoneOffset.ofHoursMinutes(-5, -30));
        // UTC instant = 2020‑03‑01 05:29:59
        Timestamp expected = Timestamp.valueOf("2020-03-01 05:29:59.0");
        return Stream.of(Arguments.of(odt, expected));
    }

    private static Stream<Arguments> provideCalendarCases() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // 2021‑01‑01T00:00:00.123Z
        cal.setTimeInMillis(1609459200123L);
        Timestamp expected = Timestamp.valueOf("2021-01-01 00:00:00.123");
        return Stream.of(Arguments.of(cal, expected));
    }

    private static Stream<Arguments> provideLongCases() {
        return Stream.of(// Normal epoch value
        Arguments.of(0L, Timestamp.valueOf("1970-01-01 00:00:00.0")), // Value that exceeds the range representable by java.sql.Timestamp
        Arguments.of(Long.valueOf(9223372036854775807L), IllegalArgumentException.class));
    }

    @Test
    @DisplayName("Convert java.util.Date to Timestamp")
    void testDateToTimestamp() {
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        Timestamp expected = new Timestamp(date.getTime());
        Timestamp actual = DoubleConversions.toTimestamp(date, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Timestamp derived from Date should match the original epoch milliseconds");
    }

    @Test
    @DisplayName("Convert java.time.Instant to Timestamp")
    void testInstantToTimestamp() {
        Instant instant = Instant.parse("2021-03-15T10:15:30.123Z");
        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = DoubleConversions.toTimestamp(instant, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Timestamp derived from Instant should match the instant's epoch milliseconds");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part should be preserved when converting from Instant");
    }

    @Test
    @DisplayName("Convert java.time.LocalDateTime (system default zone) to Timestamp")
    void testLocalDateTimeToTimestamp() {
        // LocalDateTime does not contain zone information; DoubleConversions uses the system default zone.
        LocalDateTime ldt = LocalDateTime.of(2022, Month.JUNE, 5, 14, 30, 45, 987_654_321);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        Timestamp expected = Timestamp.from(zdt.toInstant());
        Timestamp actual = DoubleConversions.toTimestamp(ldt, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Timestamp derived from LocalDateTime should match the instant at the system default zone");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part should be preserved when converting from LocalDateTime");
    }

    @Test
    @DisplayName("Convert java.time.ZonedDateTime to Timestamp")
    void testZonedDateTimeToTimestamp() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 31, 23, 59, 59, 123_456_789, ZoneId.of("America/New_York"));
        Timestamp expected = Timestamp.from(zdt.toInstant());
        Timestamp actual = DoubleConversions.toTimestamp(zdt, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Timestamp derived from ZonedDateTime should match the instant in UTC");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part should be preserved when converting from ZonedDateTime");
    }

    @Test
    @DisplayName("Convert java.sql.Timestamp (already a Timestamp) to Timestamp")
    void testTimestampToTimestamp() {
        Timestamp original = new Timestamp(1_700_000_000_000L);
        // add nanos component
        original.setNanos(555_000_000);
        Timestamp actual = DoubleConversions.toTimestamp(original, converter);
        assertNotNull(actual);
        // The conversion should be effectively a no‑op – the same epoch millis and nanos.
        assertEquals(original.getTime(), actual.getTime(), "Converting a Timestamp should preserve the epoch milliseconds");
        assertEquals(original.getNanos(), actual.getNanos(), "Converting a Timestamp should preserve the nanos component");
    }

    @Test
    @DisplayName("Convert Long (epoch milliseconds) to Timestamp")
    void testLongToTimestamp() {
        // 2027‑01‑01T00:00:00Z
        Long epochMillis = 1_800_000_000_000L;
        Timestamp expected = new Timestamp(epochMillis);
        Timestamp actual = DoubleConversions.toTimestamp(epochMillis, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Timestamp derived from Long epoch milliseconds should match the expected value");
    }

    @Test
    @DisplayName("Convert null source to null Timestamp")
    void testNullSourceReturnsNull() {
        Timestamp actual = DoubleConversions.toTimestamp(null, converter);
        assertNull(actual, "Converting a null source should result in a null Timestamp");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Instant -> Timestamp")
    @MethodSource("provideInstantCases")
    void toTimestamp_fromInstant(Instant source, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(source, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Epoch milliseconds must match for Instant conversion");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part must be preserved for Instant conversion");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Date -> Timestamp")
    @MethodSource("provideDateCases")
    void toTimestamp_fromDate(Date source, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(source, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Epoch milliseconds must match for Date conversion");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part must be preserved for Date conversion");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Timestamp -> Timestamp (no‑op)")
    @MethodSource("provideSqlTimestampCases")
    void toTimestamp_fromSqlTimestamp(Timestamp source, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(source, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Epoch milliseconds must be unchanged for Timestamp input");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos must be unchanged for Timestamp input");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] ZonedDateTime -> Timestamp")
    @MethodSource("provideZonedDateTimeCases")
    void toTimestamp_fromZonedDateTime(ZonedDateTime source, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(source, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Epoch milliseconds must match after zone normalisation");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part must be preserved for ZonedDateTime conversion");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] OffsetDateTime -> Timestamp")
    @MethodSource("provideOffsetDateTimeCases")
    void toTimestamp_fromOffsetDateTime(OffsetDateTime source, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(source, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Epoch milliseconds must match after offset conversion");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part must be preserved for OffsetDateTime conversion");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Calendar -> Timestamp")
    @MethodSource("provideCalendarCases")
    void toTimestamp_fromCalendar(Calendar source, Timestamp expected) {
        Timestamp actual = DoubleConversions.toTimestamp(source, converter);
        assertNotNull(actual);
        assertEquals(expected.getTime(), actual.getTime(), "Epoch milliseconds must match for Calendar conversion");
        assertEquals(expected.getNanos(), actual.getNanos(), "Nanos part must be zero for Calendar conversion (no sub‑millis precision)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] Long -> Timestamp")
    @MethodSource("provideLongCases")
    void toTimestamp_fromLongMillis(Long source, Object expected) {
        if (expected instanceof Timestamp) {
            Timestamp actual = DoubleConversions.toTimestamp(source, converter);
            assertNotNull(actual);
            Timestamp exp = (Timestamp) expected;
            assertEquals(exp.getTime(), actual.getTime(), "Epoch milliseconds must match for Long conversion");
            assertEquals(exp.getNanos(), actual.getNanos(), "Nanos part must be zero for Long conversion");
        } else if (expected instanceof Class) {
            // Expected exception class
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> DoubleConversions.toTimestamp(source, converter), "Conversion should throw " + exClass.getSimpleName());
        }
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Null source object should result in NullPointerException")
    void toTimestamp_nullInput() {
        assertThrows(NullPointerException.class, () -> DoubleConversions.toTimestamp(null, converter), "Passing null as source must throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("Unsupported source type (String) should cause IllegalArgumentException")
    void toTimestamp_unsupportedType() {
        String unsupported = "2021-01-01T00:00:00Z";
        assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(unsupported, converter), "Unsupported source type must result in IllegalArgumentException");
    }
}