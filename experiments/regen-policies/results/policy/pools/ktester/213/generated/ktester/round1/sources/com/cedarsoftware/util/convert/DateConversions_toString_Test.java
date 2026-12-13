package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import java.time.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toString_Test {

    /**
     * Shared {@link Converter} instance – the method under test does not use it,
     *  but the signature requires it.
     */
    private static Converter converter;

    /**
     * Dummy {@link Converter} implementation – used to prove the argument is ignored.
     */
//     static final class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * Simple concrete {@link ConverterOptions} implementation required because the
     * base class is abstract.
     */
//     private static final class SimpleOptions extends ConverterOptions {
        // No additional behaviour required for the tests.
    }

    /**
     * Custom subclass of {@link java.util.Date} used in the “Subclass handling” group.
     */
    @SuppressWarnings("serial")
    static final class MyDate extends java.util.Date {

        /**
         * Constructs a {@code MyDate} from the supplied calendar fields interpreted as UTC.
         *
         * @param year   full year (e.g. 2024)
         * @param month  month 1‑12
         * @param day    day of month 1‑31
         * @param hour   hour 0‑23
         * @param minute minute 0‑59
         * @param second second 0‑59
         * @param milli  millisecond 0‑999
         */
        MyDate(int year, int month, int day, int hour, int minute, int second, int milli) {
            super(Instant.ofEpochMilli(ZonedDateTime.of(year, month, day, hour, minute, second, milli * 1_000_000, ZoneOffset.UTC).toInstant().toEpochMilli()).toEpochMilli());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter needs a non‑null options object; an anonymous implementation is sufficient.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Creates a {@link java.util.Date} from an ISO‑8601 instant string.
     */
    private static Date dateFromIso(String iso) {
        return java.util.Date.from(Instant.parse(iso));
    }

    private static Stream<Arguments> standardConversionsProvider() {
        return Stream.of(// Unix epoch
        Arguments.of(dateFromIso("1970-01-01T00:00:00.000Z"), "1970-01-01T00:00:00.000Z", "Date representing the Unix epoch should be formatted with three millisecond digits."), // Typical date with exact milliseconds
        Arguments.of(dateFromIso("2021-03-14T15:09:26.535Z"), "2021-03-14T15:09:26.535Z", "Typical date with exact millisecond precision should be rendered unchanged."), // Single‑digit millisecond (500 ms) – must be padded to .500
        Arguments.of(dateFromIso("2021-03-14T15:09:26.500Z"), "2021-03-14T15:09:26.500Z", "Date containing only a single‑digit millisecond (500 ms) must be zero‑padded to three digits."), // Negative epoch (pre‑1970)
        Arguments.of(new java.util.Date(-123_456_789L), "1969-12-30T13:42:23.211Z", "Negative epoch milliseconds (pre‑1970) should be correctly converted and formatted."), // java.sql.Timestamp with nanosecond precision – truncated/rounded to ms
        Arguments.of(Timestamp.valueOf("2022-01-01 12:00:00.123456789"), "2022-01-01T12:00:00.123Z", "Timestamp carries nanosecond precision; the formatter rounds/truncates to three fractional digits (milliseconds)."));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Null input → NPE
        Arguments.of(null, NullPointerException.class, "Passing a null `from` leads to a NullPointerException when `date.toInstant()` is invoked."), // Wrong type → ClassCastException
        Arguments.of(Integer.valueOf(42), ClassCastException.class, "Providing an object that is not a `java.util.Date` results in a ClassCastException at the cast line."));
    }

    private static Stream<Arguments> roundingBehaviorProvider() {
        return Stream.of(// 999.4 µs → 999 ms (down)
        Arguments.of(Timestamp.valueOf("2022-01-01 12:00:00.999400000"), "2022-01-01T12:00:00.999Z", "Timestamp with 999.4 µs (nanoseconds 999400000) should round down to 999 ms."), // 999.5 µs → 1000 ms → next second
        Arguments.of(Timestamp.valueOf("2022-01-01 12:00:00.999500000"), "2022-01-01T12:00:01.000Z", "Timestamp with 999.5 µs (nanoseconds 999500000) should round up to the next whole millisecond, resulting in a carry‑over to the next second."));
    }

    private static Stream<Arguments> subclassHandlingProvider() {
        return Stream.of(// java.sql.Date (date only) → midnight UTC
        Arguments.of(java.sql.Date.valueOf("2023-07-15"), "2023-07-15T00:00:00.000Z", "java.sql.Date represents only a calendar date; the time component should be midnight UTC with three zeroed millisecond digits."), // Custom subclass MyDate
        Arguments.of(new MyDate(2024, 6, 20, 14, 30, 45, 123), "2024-06-20T14:30:45.123Z", "A custom subclass of java.util.Date (MyDate) should be treated identically to a plain Date; its overridden constructors must not affect formatting."));
    }

    private static Stream<Arguments> largeEpochProvider() {
        return Stream.of(// Long.MAX_VALUE milliseconds
        Arguments.of(new java.util.Date(Long.MAX_VALUE), "292278994-08-17T07:12:55.807Z", "The maximum long millisecond value should be converted to the correct far‑future ISO‑8601 instant."), // Long.MIN_VALUE milliseconds
        Arguments.of(new java.util.Date(Long.MIN_VALUE), "-292275055-08-17T17:12:55.808Z", "The minimum long millisecond value should be converted to the correct far‑past ISO‑8601 instant."));
    }

    @Test
    void toString_formatsInstantWithMilliseconds() {
        // 2021‑06‑01T12:30:01.234Z  (epoch millis = 1622547801234)
        long epochMillis = 1_622_547_801_234L;
        java.util.Date date = new java.util.Date(epochMillis);
        String result = DateConversions.toString(date, converter);
        // Instant.toString() already uses the same formatter (exactly 3 fraction digits)
        String expected = Instant.ofEpochMilli(epochMillis).toString();
        assertEquals(expected, result, "The formatted string should match the ISO‑8601 instant with three millisecond digits");
    }

    @Test
    void toString_formatsEpochZero() {
        // The Unix epoch should be rendered with three zeroes.
        java.util.Date epoch = new java.util.Date(0L);
        String result = DateConversions.toString(epoch, converter);
        assertEquals("1970-01-01T00:00:00.000Z", result, "The epoch instant must be formatted with .000 milliseconds");
    }

    @Test
    void toString_nullDate_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DateConversions.toString(null, converter), "Passing a null Date should result in NPE because the method casts to Date");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("standardConversionsProvider")
    void toString_standardConversions(Object from, String expected, String description) {
        String result = DateConversions.toString(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("errorHandlingProvider")
    void toString_errorHandling(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> DateConversions.toString(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("roundingBehaviorProvider")
    void toString_roundingBehavior(Timestamp timestamp, String expected, String description) {
        String result = DateConversions.toString(timestamp, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("subclassHandlingProvider")
    void toString_subclassHandling(Object from, String expected, String description) {
        String result = DateConversions.toString(from, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("largeEpochProvider")
    void toString_largeEpochValues(Date date, String expected, String description) {
        String result = DateConversions.toString(date, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toString_converterParameterIgnored() {
        java.util.Date date = dateFromIso("2021-12-31T23:59:59.999Z");
        // Create a separate Converter instance – it is not used by the method.
        Converter dummy = new Converter(new ConverterOptions() {
        });
        String result = DateConversions.toString(date, dummy);
        assertEquals("2021-12-31T23:59:59.999Z", result, "A non‑null Converter instance is passed but the method never uses it; the output must remain identical to the case with a null converter.");
    }
}