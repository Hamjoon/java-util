package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DateConversions_toDate_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class can be instantiated with default options.
        // Using the no‑arg constructor provides a Converter with default configuration.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally.
        converter = null;
    }

    private static Stream<Arguments> primitiveAndWrapperProvider() {
        return Stream.of(// Long value
        arguments(1622548800000L, 1622548800000L, "Long value should be directly used as epoch milliseconds to construct the Date."), // Integer (auto‑boxed)
        arguments(12345, 12345L, "Integer is auto‑boxed to Number; toLong should treat it as milliseconds."), // ISO‑8601 string
        arguments("2021-06-01T12:00:00Z", 1622548800000L, "ISO‑8601 string should be parsed to an Instant, then to epoch milliseconds."));
    }

    private static Stream<Arguments> dateAndTimestampProvider() {
        return Stream.of(arguments(new Date(0L), 0L, "A java.util.Date instance should be returned unchanged as a new Date with the same epoch milliseconds."), arguments(new java.sql.Timestamp(1622548800123L), 1622548800123L, "java.sql.Timestamp extends Date; its nanosecond part is truncated to milliseconds."));
    }

    private static Stream<Arguments> instantAndZonedProvider() {
        return Stream.of(arguments(Instant.parse("2022-01-01T00:00:00Z"), 1640995200000L, "Instant should be converted directly to epoch milliseconds."), arguments(ZonedDateTime.of(2022, 3, 4, 5, 6, 7, 0, ZoneId.of("UTC")), 1646382367000L, "ZonedDateTime in UTC should be converted to the corresponding epoch milliseconds."), arguments(OffsetDateTime.of(2022, 3, 4, 5, 6, 7, 0, ZoneOffset.ofHours(-5)), 1646400367000L, "OffsetDateTime with a -05:00 offset is normalized to UTC before extracting epoch milliseconds."));
    }

    private static Stream<Arguments> localDateProvider() {
        return Stream.of(arguments(LocalDate.of(2022, 5, 6), 1651804800000L, "LocalDate is interpreted as start of day at UTC and converted to epoch milliseconds."), arguments(LocalDateTime.of(2022, 5, 6, 14, 30, 15), 1651840215000L, "LocalDateTime is treated as UTC (no zone information) and converted to epoch milliseconds."));
    }

    private static Stream<Arguments> numericWrapperProvider() {
        return Stream.of(arguments(BigDecimal.valueOf(1622548800000L), 1622548800000L, "BigDecimal containing epoch milliseconds should be converted to a Date."), arguments(BigInteger.valueOf(12345L), 12345L, "BigInteger is treated as a millisecond count."), arguments(new AtomicLong(9876543210L), 9876543210L, "AtomicLong value is interpreted as epoch milliseconds."));
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(arguments("not-a-date", "A non‑parseable string should cause an IllegalArgumentException."), arguments(new Object(), "An object of an unsupported type should result in an IllegalArgumentException."));
    }

    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(arguments(LocalTime.of(12, 34, 56), "LocalTime does not contain date information; conversion to Date should fail."), arguments(MonthDay.of(2, 29), "MonthDay lacks a year component, making epoch conversion impossible."), arguments(YearMonth.of(2022, 5), "YearMonth does not specify a day; conversion to Date should be rejected."), arguments(Year.of(2022), "Year alone cannot be mapped to an instant without month/day information."));
    }

    @Test
    void toDate_fromLong_returnsCorrectDate() {
        // given
        // 2021‑01‑01T00:00:00Z
        Long epochMillis = 1_609_459_200_000L;
        Date expected = new Date(epochMillis);
        // when
        Date actual = DateConversions.toDate(epochMillis, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toDate_fromString_returnsCorrectDate() {
        // given
        // same instant as above
        String epochString = "1609459200000";
        Date expected = new Date(Long.parseLong(epochString));
        // when
        Date actual = DateConversions.toDate(epochString, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toDate_fromDate_returnsSameInstanceValue() {
        // given
        Date now = new Date();
        // when
        Date actual = DateConversions.toDate(now, converter);
        // then
        assertEquals(now, actual);
    }

    @Test
    void toDate_fromNull_returnsEpochZeroDate() {
        // given
        // Converter returns 0 for null numeric conversion
        Date expected = new Date(0L);
        // when
        Date actual = DateConversions.toDate(null, converter);
        // then
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("primitiveAndWrapperProvider")
    void toDate_primitiveAndWrapper(Object from, long expectedEpoch, String description) {
        Date expected = new Date(expectedEpoch);
        Date actual = DateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("dateAndTimestampProvider")
    void toDate_dateAndTimestamp(Object from, long expectedEpoch, String description) {
        Date expected = new Date(expectedEpoch);
        Date actual = DateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("instantAndZonedProvider")
    void toDate_instantAndZoned(Object from, long expectedEpoch, String description) {
        Date expected = new Date(expectedEpoch);
        Date actual = DateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("localDateProvider")
    void toDate_localDateAndDateTime(Object from, long expectedEpoch, String description) {
        Date expected = new Date(expectedEpoch);
        Date actual = DateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_calendar_returnsSameInstant() {
        // given: a Calendar set to a known instant in UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1622548800123L);
        long expectedEpoch = cal.getTimeInMillis();
        // when
        Date actual = DateConversions.toDate(cal, converter);
        // then
        assertEquals(new Date(expectedEpoch), actual, "Calendar should be converted by reading its internal epoch milliseconds.");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("numericWrapperProvider")
    void toDate_numericWrappers(Object from, long expectedEpoch, String description) {
        Date expected = new Date(expectedEpoch);
        Date actual = DateConversions.toDate(from, converter);
        assertEquals(expected, actual, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unsupportedTypeProvider")
    void toDate_unsupportedType_throwsIllegalArgumentException(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate(from, converter), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("unsupportedTemporalProvider")
    void toDate_unsupportedTemporal_throwsIllegalArgumentException(Object from, String description) {
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toDate(from, converter), description);
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_malformedNumericString_throwsNumberFormatException() {
        String malformed = "123abc";
        assertThrows(NumberFormatException.class, () -> DateConversions.toDate(malformed, converter), "String that looks numeric but contains non‑digit characters should cause NumberFormatException.");
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_numericOverflowString_throwsNumberFormatException() {
        // Long.MAX_VALUE + 1
        String overflow = "9223372036854775808";
        assertThrows(NumberFormatException.class, () -> DateConversions.toDate(overflow, converter), "String representing a value larger than Long.MAX_VALUE should trigger NumberFormatException.");
    }

    // -----------------------------------------------------------------
    @Test
    void toDate_converterThrowsException_propagatesIt() {
        // Create a mock Converter that throws IllegalStateException on any method call.
        Converter explodingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter exploded");
        });
        String isoString = "2022-01-01T00:00:00Z";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DateConversions.toDate(isoString, explodingConverter), "When a non‑null Converter throws an exception, toDate should propagate that exception unchanged.");
        assertEquals("Converter exploded", ex.getMessage());
    }
}