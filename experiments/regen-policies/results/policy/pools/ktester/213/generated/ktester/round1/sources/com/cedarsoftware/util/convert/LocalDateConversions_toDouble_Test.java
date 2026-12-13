package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

class LocalDateConversions_toDouble_Test {

    private static TimeZone originalTimeZone;

    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic zone for the tests
        originalTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options provides the same behaviour as the historic no‑arg constructor.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore original zone
        TimeZone.setDefault(originalTimeZone);
    }

    // ---------- Group: Valid conversions to double ----------
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(Arguments.of(Instant.ofEpochSecond(1609459200L), 1609459200.0, "Instant → seconds"), Arguments.of(new Date(1609459200000L), 1609459200.0, "Date → seconds"), Arguments.of(Timestamp.valueOf("2021-01-01 12:34:56"), 1609503296.0, "Timestamp → seconds"), Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0, 0), 1609459200.0, "LocalDateTime → seconds"), Arguments.of(LocalDate.of(2021, 1, 1), 1609459200.0, "LocalDate → seconds"), Arguments.of(Long.valueOf(1609459200000L), 1609459200.0, "Long ms → seconds"), Arguments.of("1609459200", 1609459200.0, "String → seconds"));
    }

    // ---------- Group: Conversions from other temporal types ----------
    private static Stream<Arguments> otherTemporalProvider() {
        return Stream.of(Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1609459200.0, "ZonedDateTime UTC midnight → seconds"), Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), 1609477200.0, "OffsetDateTime -05:00 → seconds (+5h)"), Arguments.of(Year.of(2021), 1609459200.0, "Year → seconds (start of year)"), Arguments.of(YearMonth.of(2021, 1), 1609459200.0, "YearMonth → seconds (first day)"), // Exception cases are handled in a separate test method
        Arguments.of(LocalTime.of(12, 34, 56), null, "LocalTime → IllegalArgumentException"), Arguments.of(MonthDay.of(1, 1), null, "MonthDay → IllegalArgumentException"));
    }

    // ---------- Group: Numeric wrappers and primitives ----------
    private static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(Arguments.of(Double.valueOf(1609459200.123), 1609459200.123, "Double wrapper"), Arguments.of(Float.valueOf(1609459200.5f), 1609459200.5, "Float wrapper"), Arguments.of(new BigDecimal("1609459200.75"), 1609459200.75, "BigDecimal"), Arguments.of(BigInteger.valueOf(1609459200L), 1609459200.0, "BigInteger"), Arguments.of(new AtomicLong(1609459200000L), 1609459200.0, "AtomicLong"));
    }

    // ---------- Group: Invalid inputs and exception handling ----------
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "null source → NPE"), Arguments.of("not-a-number", NumberFormatException.class, "non‑numeric String → NFE"), Arguments.of(new Object(), IllegalArgumentException.class, "unsupported Object → IAE"));
    }

    // ---------- Group: Boundary epoch values ----------
    private static Stream<Arguments> boundaryEpochProvider() {
        return Stream.of(Arguments.of(Instant.MIN, -3.15570141672192e+16, "Instant.MIN"), Arguments.of(Instant.MAX, 3.15568898644032e+16, "Instant.MAX"), Arguments.of(new Date(Long.MIN_VALUE), -9223372036854776.0, "Date(Long.MIN_VALUE)"), Arguments.of(new Date(Long.MAX_VALUE), 9223372036854776.0, "Date(Long.MAX_VALUE)"));
    }

    // ---------- Group: Invalid string formats ----------
    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("", NumberFormatException.class, "empty string"), Arguments.of("   ", NumberFormatException.class, "whitespace only"));
    }

    // ---------- Group: Unsupported temporal types ----------
    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(Arguments.of(ZoneId.of("UTC"), IllegalArgumentException.class, "ZoneId → IAE"), Arguments.of(new StringBuilder("1609459200"), IllegalArgumentException.class, "StringBuilder → IAE"));
    }

    @Test
    void toDouble_fromInstant() {
        // 2021‑09‑01T00:00:00Z
        Instant instant = Instant.ofEpochMilli(1630454400000L);
        double result = LocalDateConversions.toDouble(instant, converter);
        assertEquals(1630454400.0, result, 0.000001);
    }

    @Test
    void toDouble_fromDate() {
        // java.util.Date stores milliseconds since epoch
        Date date = new Date(1630454400000L);
        double result = LocalDateConversions.toDouble(date, converter);
        assertEquals(1630454400.0, result, 0.000001);
    }

    @Test
    void toDouble_fromLocalDateTime() {
        // 2021‑09‑01T12:34:56 (treated as UTC because we forced the default zone)
        LocalDateTime ldt = LocalDateTime.of(2021, 9, 1, 12, 34, 56);
        double result = LocalDateConversions.toDouble(ldt, converter);
        // Expected epoch seconds for the same moment in UTC
        long expectedEpochMilli = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        assertEquals(expectedEpochMilli / 1000.0, result, 0.000001);
    }

    @Test
    void toDouble_fromLocalDate() {
        // 2021‑09‑01 (midnight)
        LocalDate ld = LocalDate.of(2021, 9, 1);
        double result = LocalDateConversions.toDouble(ld, converter);
        long expectedEpochMilli = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        assertEquals(expectedEpochMilli / 1000.0, result, 0.000001);
    }

    @Test
    void toDouble_fromCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1630454400000L);
        double result = LocalDateConversions.toDouble(cal, converter);
        assertEquals(1630454400.0, result, 0.000001);
    }

    @Test
    void toDouble_fromNull_returnsZero() {
        double result = LocalDateConversions.toDouble(null, converter);
        assertEquals(0.0, result, 0.000001);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toDouble_validConversions(Object from, double expected, String description) {
        double result = LocalDateConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-9, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("otherTemporalProvider")
    void toDouble_otherTemporal(Object from, Double expected, String description) {
        if (expected != null) {
            double result = LocalDateConversions.toDouble(from, converter);
            assertEquals(expected, result, 1e-9, description);
        } else {
            // Expected exception cases
            assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDouble(from, converter), description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericWrapperProvider")
    void toDouble_numericWrappers(Object from, double expected, String description) {
        double result = LocalDateConversions.toDouble(from, converter);
        assertEquals(expected, result, 1e-9, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputProvider")
    void toDouble_invalidInputs(Object from, Class<? extends Throwable> exceptionClass, String description) {
        assertThrows(exceptionClass, () -> LocalDateConversions.toDouble(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundaryEpochProvider")
    void toDouble_boundaryEpochs(Object from, double expected, String description) {
        double result = LocalDateConversions.toDouble(from, converter);
        // tolerance relaxed for huge numbers
        assertEquals(expected, result, 1e-3, description);
    }

    // ---------- Group: Null converter handling ----------
    @Test
    void toDouble_nullConverter_throwsNPE() {
        Instant instant = Instant.ofEpochSecond(0);
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toDouble(instant, null), "Null converter should cause NPE");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidStringProvider")
    void toDouble_invalidStringFormats(String str, Class<? extends Throwable> exceptionClass, String description) {
        assertThrows(exceptionClass, () -> LocalDateConversions.toDouble(str, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedTemporalProvider")
    void toDouble_unsupportedTemporal(Object from, Class<? extends Throwable> exceptionClass, String description) {
        assertThrows(exceptionClass, () -> LocalDateConversions.toDouble(from, converter), description);
    }
}