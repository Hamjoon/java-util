package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toDate_Test {

    /**
     * Converter used for all tests – created once for the whole test class.
     */
    private static Converter converter;

    /**
     * Simple POJO used only for custom‑converter demonstration.
     */
    static class MyCustomObject {

        private final int year;

        private final int month;

        private final int day;

        MyCustomObject(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }

        long toEpochSecond() {
            return LocalDate.of(year, month, day).atStartOfDay(ZoneOffset.UTC).toEpochSecond();
        }
    }

    /**
     * Minimal concrete implementation of the {@link ConverterOptions}
     * required for constructing a {@link Converter}.  No special options are needed
     * for the tests, so the class is empty.
     */
    static class SimpleConverterOptions implements ConverterOptions {
        // No additional behaviour required for the test suite.
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance; we supply a simple concrete subclass.
        converter = new Converter(new SimpleConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but we null‑out the reference for completeness.
        converter = null;
    }

    private static Stream<Arguments> numericSourceProvider() {
        return Stream.of(Arguments.of(123456789L, 123456789L, "Convert a Long value directly to Date; toLong should return the same long value."), Arguments.of(42, 42L, "Convert an Integer value; numeric widening should be handled by toLong."), Arguments.of("987654321", 987654321L, "Convert a numeric String; toLong should parse the string to a long."));
    }

    private static Stream<Arguments> dateAndTimestampProvider() {
        return Stream.of(Arguments.of(new Date(1_609_459_200_000L), 1_609_459_200_000L, "When the source is already a java.util.Date, toLong should return its time value."), Arguments.of(Timestamp.valueOf("2021-01-01 00:00:00"), 1_609_459_200_000L, "Convert a java.sql.Timestamp; toLong should use its getTime() value."));
    }

    private static Stream<Arguments> javaTimeProvider() {
        ZoneId defaultZone = ZoneId.systemDefault();
        return Stream.of(Arguments.of(LocalDate.of(2021, 1, 1), LocalDate.of(2021, 1, 1).atStartOfDay(defaultZone).toInstant().toEpochMilli(), "LocalDate is interpreted as start of day in the default zone; toLong should compute epoch millis."), Arguments.of(LocalDateTime.of(2021, 1, 1, 12, 34, 56), LocalDateTime.of(2021, 1, 1, 12, 34, 56).atZone(defaultZone).toInstant().toEpochMilli(), "LocalDateTime should be converted using the default ZoneId."), Arguments.of(Instant.parse("2021-01-01T00:00:00Z"), 1_609_459_200_000L, "Instant maps directly to epoch milliseconds."), Arguments.of(ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), 1_609_459_200_000L, "ZonedDateTime should be converted to the same instant."), Arguments.of(OffsetDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), 1_609_477_200_000L, "OffsetDateTime must be normalized to UTC before extracting epoch millis."));
    }

    private static Stream<Arguments> calendarProvider() {
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setTimeInMillis(1_609_459_200_000L);
        Calendar ny = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        ny.setTimeInMillis(1_609_459_200_000L);
        return Stream.of(Arguments.of(utc, 1_609_459_200_000L, "Calendar's timeInMillis should be used directly (UTC)."), Arguments.of(ny, 1_609_459_200_000L, "Calendar's internal millis are zone‑independent; conversion must ignore the Calendar's TimeZone."));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(LocalTime.of(12, 34, 56), "LocalTime does not contain a date component; conversion to epoch millis is undefined."), Arguments.of(new BigDecimal("12345.67"), "BigDecimal is not directly convertible to a Date; should raise an exception."), Arguments.of(new BigInteger("12345678901234567890"), "BigInteger exceeds the range of epoch milliseconds; conversion is unsupported."), Arguments.of(new AtomicLong(123456789L), "AtomicLong is not a recognized source type for toDate."));
    }

    private static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("   987654321   ", 987654321L, null, "String containing numeric value with surrounding whitespace should be trimmed and parsed."), Arguments.of("-12345", -12345L, null, "Negative numeric string should be parsed correctly."), Arguments.of("1.23E3", null, IllegalArgumentException.class, "Scientific notation is not supported for epoch‑millis parsing; should throw."), Arguments.of("2021-01-01T00:00:00Z", null, IllegalArgumentException.class, "ISO‑8601 date‑time string is not a plain number; conversion should fail."));
    }

    private static Stream<Arguments> epochBoundaryProvider() {
        return Stream.of(Arguments.of(0L, "Zero epoch should be converted to the exact start of 1970‑01‑01 UTC."), Arguments.of(-86_400_000L, "Negative long values represent dates before the epoch; verify correct handling."), Arguments.of(Long.MAX_VALUE, "Maximum long value should be accepted and wrapped in a Date without overflow."), Arguments.of(Long.MIN_VALUE, "Minimum long value should be accepted and wrapped in a Date without overflow."));
    }

    private static Stream<Arguments> invalidStringProvider() {
        return Stream.of(Arguments.of("", "Empty string cannot be parsed to a long; toLong should throw IllegalArgumentException."), Arguments.of("notANumber", "String containing non‑numeric characters should cause a NumberFormatException wrapped as IllegalArgumentException."));
    }

    @Test
    void toDate_fromJavaUtilDate_returnsSameInstant() {
        // 2022‑01‑01T00:00:00Z
        Date source = new Date(1_640_995_200_000L);
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "Date conversion should preserve the instant");
    }

    @Test
    void toDate_fromSqlTimestamp_returnsSameInstant() {
        Timestamp source = new Timestamp(1_640_995_200_000L);
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "Timestamp conversion should preserve the instant");
    }

    @Test
    void toDate_fromLocalDate_returnsStartOfDayInDefaultZone() {
        LocalDate source = LocalDate.of(2022, 1, 1);
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "LocalDate conversion should map to start‑of‑day Date");
    }

    @Test
    void toDate_fromLocalDateTime_returnsSameInstant() {
        LocalDateTime source = LocalDateTime.of(2022, 1, 1, 12, 34, 56);
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "LocalDateTime conversion should preserve the instant");
    }

    @Test
    void toDate_fromLong_returnsDateWithSameEpochMillis() {
        Long source = 1_640_995_200_000L;
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "Long conversion should produce Date with same epoch millis");
    }

    @Test
    void toDate_fromStringRepresentingEpochMillis_returnsCorrectDate() {
        // same instant as above
        String source = "1640995200000";
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "String conversion (epoch millis) should produce correct Date");
    }

    @Test
    void toDate_fromStringRepresentingDatePattern_returnsCorrectDate() {
        // The built‑in Converter can parse a common date pattern.
        String source = "2022-01-01T00:00:00Z";
        Date expected = converter.convert(source, Date.class);
        Date actual = LocalDateConversions.toDate(source, converter);
        assertEquals(expected, actual, "String conversion (ISO‑8601) should produce correct Date");
    }

    @Test
    void toDate_fromNull_returnsEpochDate() {
        // According to the implementation, null is converted to 0L (epoch start).
        Date expected = new Date(0L);
        Date actual = LocalDateConversions.toDate(null, converter);
        assertEquals(expected, actual, "Null source should be converted to epoch Date (0 ms)");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("numericSourceProvider")
    void toDate_numericTypes(Object from, long expectedMillis, String description) {
        Date expected = new Date(expectedMillis);
        Date actual = LocalDateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("dateAndTimestampProvider")
    void toDate_dateAndTimestamp(Object from, long expectedMillis, String description) {
        Date expected = new Date(expectedMillis);
        Date actual = LocalDateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("javaTimeProvider")
    void toDate_javaTimeApi(Object from, long expectedMillis, String description) {
        Date expected = new Date(expectedMillis);
        Date actual = LocalDateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => zone={0}")
    @MethodSource("calendarProvider")
    void toDate_calendar(Calendar calendar, long expectedMillis, String description) {
        Date expected = new Date(expectedMillis);
        Date actual = LocalDateConversions.toDate(calendar, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_nullSourceAndNullConverter_throwsNPE() {
        // Both parameters are null – the implementation cannot derive a value and should NPE.
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toDate(null, null), "Passing null as the source object and null converter should result in NPE.");
    }

    @Test
    void toDate_unsupportedBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDate(Boolean.TRUE, converter), "Unsupported source type (Boolean) should cause an IllegalArgumentException.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("unsupportedSourceProvider")
    void toDate_unsupportedSources(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDate(from, converter), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => input={0}")
    @MethodSource("numericStringProvider")
    void toDate_numericStringVariations(String input, Long expectedMillis, Class<? extends Throwable> expectedException, String description) {
        if (expectedException == null) {
            Date expected = new Date(expectedMillis);
            Date actual = LocalDateConversions.toDate(input, converter);
            assertEquals(expected, actual, description);
        } else {
            assertThrows(expectedException, () -> LocalDateConversions.toDate(input, converter), description);
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => millis={0}")
    @MethodSource("epochBoundaryProvider")
    void toDate_epochBoundaries(Long millis, String description) {
        Date expected = new Date(millis);
        Date actual = LocalDateConversions.toDate(millis, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_sqlDate_isTreatedLikeUtilDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-12-31");
        // The default converter interprets java.sql.Date as a util Date at midnight in the default zone.
        Date expected = converter.convert(sqlDate, Date.class);
        Date actual = LocalDateConversions.toDate(sqlDate, converter);
        assertEquals(expected, actual, "java.sql.Date should be treated like java.util.Date; epoch millis correspond to midnight of the given date.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => input={0}")
    @MethodSource("invalidStringProvider")
    void toDate_invalidStringInputs(String input, String description) {
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDate(input, converter), description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_numericOverflowString_throwsIllegalArgumentException() {
        // Long.MAX_VALUE + 1
        String overflow = "9223372036854775808";
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDate(overflow, converter), "String value larger than Long.MAX_VALUE cannot be parsed; conversion should fail with IllegalArgumentException.");
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_customConverterReturnsDate() {
        // Custom converter that directly returns a Date instance.
        Converter custom = mock(Converter.class);
        Date customDate = new Date(1_640_995_200_000L);
        when(custom.convert(any(), eq(Date.class))).thenReturn(customDate);
        Date actual = LocalDateConversions.toDate(new Object(), custom);
        assertEquals(customDate, actual, "Custom converter should supply the Date returned by its convert method.");
    }

    @Test
    void toDate_customConverterReturnsLong() {
        // Custom converter that returns epoch‑millis as Long.
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(Long.class))).thenReturn(1_640_995_200_000L);
        Date actual = LocalDateConversions.toDate(new Object(), custom);
        assertEquals(new Date(1_640_995_200_000L), actual, "Custom converter returning a Long should be wrapped in a Date.");
    }

    @Test
    void toDate_customConverterReturnsNull_throwsIllegalArgumentException() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDate(new Object(), custom), "Custom converter returns null; toLong cannot derive a value and should raise an exception.");
    }

    @Test
    void toDate_customConverterThrowsRuntimeException_propagates() {
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), any())).thenThrow(new RuntimeException("conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateConversions.toDate(new Object(), custom), "When the custom converter throws an exception, it should propagate up to the caller.");
        assertEquals("conversion failed", ex.getMessage());
    }

    @Test
    void toDate_customConverterTypeMismatchString_throwsClassCastException() {
        Converter custom = mock(Converter.class);
        // Return a String where a Long is expected – force a ClassCastException later.
        when(custom.convert(any(), eq(Long.class))).thenReturn((Long) (Object) "123456");
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toDate(new Object(), custom), "Custom converter returns a String instead of a Long; toLong attempts to cast and throws ClassCastException.");
    }

    @Test
    void toDate_customConverterTypeMismatchDate_throwsClassCastException() {
        Converter custom = mock(Converter.class);
        // Return a Date where a Long is expected.
        when(custom.convert(any(), eq(Long.class))).thenReturn((Long) (Object) new Date());
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toDate(new Object(), custom), "Custom converter returns a Date object where a Long is expected; casting fails with ClassCastException.");
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_customObjectViaRealConverter() {
        // Simulate the example from the JSON: MyCustomObject -> epoch seconds -> Date
        MyCustomObject src = new MyCustomObject(2022, 5, 15);
        Converter custom = mock(Converter.class);
        when(custom.convert(any(), eq(Date.class))).thenAnswer(invocation -> {
            Object source = invocation.getArgument(0);
            if (source instanceof MyCustomObject) {
                MyCustomObject o = (MyCustomObject) source;
                return Date.from(Instant.ofEpochSecond(o.toEpochSecond()));
            }
            return null;
        });
        Date expected = Date.from(Instant.ofEpochSecond(src.toEpochSecond()));
        Date actual = LocalDateConversions.toDate(src, custom);
        assertEquals(expected, actual, "Custom Converter should translate MyCustomObject to the correct Date.");
    }
}
