package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.*;
import java.math.BigInteger;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toDate_Test {

    /**
     * Converter used for all test cases – created fresh for each test.
     */
    private Converter converter;

//     static Stream<Arguments> validConversionsProvider() {
//         return // ---- first group ----
//         Stream.// ---- first group ----
//         of(// ---- additional valid conversions ----
//         Arguments.of("Date instance should be returned unchanged", new Date(1672576496000L), null, new Date(1672576496000L)), // ---- additional valid conversions ----
//         Arguments.of("Instant should be converted to the same instant", Instant.parse("2023-01-01T12:34:56Z"), null, Date.from(Instant.parse("2023-01-01T12:34:56Z"))), // ---- additional valid conversions ----
//         Arguments.of("Timestamp with nanos should preserve sub‑second part", Timestamp.valueOf("2023-01-01 12:34:56.123"), null, new Date(Timestamp.valueOf("2023-01-01 12:34:56.123").getTime())), // ---- additional valid conversions ----
//         Arguments.of("Long interpreted as epoch‑millis", Long.valueOf(1672576496000L), null, new Date(1672576496000L)), // ---- additional valid conversions ----
//         Arguments.of("String source parsed by a mock Converter", "2023-01-01T12:34:56Z", mockStringConverter(), Date.from(Instant.parse("2023-01-01T12:34:56Z"))), Arguments.of("BigDecimal seconds with fractional part", new BigDecimal("1672576496.123"), null, Date.from(Instant.ofEpochSecond(1672576496L, 123_000_000L))), Arguments.of("BigInteger interpreted as epoch‑millis", new BigInteger("1672576496000"), null, new Date(1672576496000L)), Arguments.of("LocalDateTime interpreted as UTC", LocalDateTime.of(2023, 1, 1, 12, 34, 56, 123_000_000), null, Date.from(Instant.ofEpochSecond(1672576496L, 123_000_000L))), Arguments.of("LocalDate start‑of‑day UTC", LocalDate.of(2023, 1, 1), null, Date.from(Instant.ofEpochSecond(1672531200L))), Arguments.of("LocalTime on epoch date (1970‑01‑01) UTC", LocalTime.of(12, 34, 56, 123_000_000), null, Date.from(Instant.ofEpochSecond(45_296L, 123_000_000L))), Arguments.of("ZonedDateTime with non‑UTC offset normalised to UTC", ZonedDateTime.parse("2023-01-01T12:34:56.123+02:00[Europe/Paris]"), null, Date.from(Instant.parse("2023-01-01T10:34:56.123Z"))), Arguments.of("OffsetDateTime converted to UTC", OffsetDateTime.parse("2023-01-01T12:34:56.123+05:30"), null, Date.from(Instant.parse("2023-01-01T07:04:56.123Z"))), Arguments.of("Calendar instance in UTC zone", utcCalendar(1672576496000L), null, new Date(1672576496000L)), Arguments.of("Timestamp representing the epoch start", Timestamp.valueOf("1970-01-01 00:00:00.000"), null, new Date(0L)), Arguments.of("Negative epoch‑millis (one day before epoch)", Long.valueOf(-86_400_000L), null, new Date(-86_400_000L)));
//     }

//     private static Converter mockStringConverter() {
//         Converter mock = mock(Converter.class);
//         // The library normally calls convert(Object, Class<T>) – we stub that exact call.
//         when(mock.convert(eq("2023-01-01T12:34:56Z"), eq(Instant.class))).thenReturn(Instant.parse("2023-01-01T12:34:56Z"));
//         return mock;
//     }

//     private static Calendar utcCalendar(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

//     static Stream<Arguments> nullInputProvider() {
//         return Stream.of(Arguments.of("Both source and converter are null", null, null, NullPointerException.class), Arguments.of("Non‑null source with null converter", new Date(), null, NullPointerException.class));
//     }

//     static Stream<Arguments> unsupportedProvider() {
//         return Stream.of(Arguments.of("Boolean source is unsupported", Boolean.TRUE, null, IllegalArgumentException.class), Arguments.of("Arbitrary Object is unsupported", new Object(), null, IllegalArgumentException.class), Arguments.of("Collection type is unsupported", List.of(1, 2, 3), null, IllegalArgumentException.class));
//     }

//     static Stream<Arguments> stringWithoutConverterProvider() {
//         return Stream.of(Arguments.of("String source requires a Converter", "2023-01-01T12:34:56Z", IllegalArgumentException.class));
//     }

//     static Stream<Arguments> converterThrowsProvider() {
//         return Stream.of(Arguments.of("String parsing exception from Converter", "not-a-date", mockThrowingStringConverter(), DateTimeParseException.class), Arguments.of("Number format exception from Converter", new BigDecimal("abc"), mockThrowingNumberConverter(), NumberFormatException.class));
//     }

//     private static Converter mockThrowingStringConverter() {
//         // Any interaction with this mock will throw the desired DateTimeParseException.
//         return mock(Converter.class, invocation -> {
//             throw new DateTimeParseException("Unable to parse date", "not-a-date", 0);
//         });
//     }

//     private static Converter mockThrowingNumberConverter() {
//         return mock(Converter.class, invocation -> {
//             throw new NumberFormatException("Invalid numeric value");
//         });
//     }

//     static Stream<Arguments> invalidNumericProvider() {
//         return Stream.of(Arguments.of("Double source is not accepted", Double.valueOf(1672576496.123), IllegalArgumentException.class), Arguments.of("Float source is not accepted", Float.valueOf(12345.6f), IllegalArgumentException.class));
//     }

    /**
     * Convert {@code source} to a {@link Date}.  The conversion rules are:
     * <ul>
     *   <li>{@code null} source → {@code null} (no exception)</li>
     *   <li>{@code Date} → the same instance</li>
     *   <li>{@code Instant} → {@link Date#from(Instant)}</li>
     *   <li>{@code Timestamp} → new {@code Date} using its millisecond value</li>
     *   <li>{@code Long} → epoch‑millis</li>
     *   <li>{@code BigDecimal} → interpreted as seconds with a fractional part
     *        (nanoseconds are derived from the fraction)</li>
     *   <li>{@code BigInteger} → epoch‑millis</li>
     *   <li>{@code LocalDateTime} → interpreted as UTC</li>
     *   <li>{@code LocalDate} → start‑of‑day UTC</li>
     *   <li>{@code LocalTime} → time on the epoch date (1970‑01‑01) UTC</li>
     *   <li>{@code ZonedDateTime}/{@code OffsetDateTime} → their instant</li>
     *   <li>{@code Calendar} → its millisecond value</li>
     *   <li>{@code String} → must be parsed via the supplied {@link Converter};
     *        the converter is expected to return an {@link Instant}</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} used only for {@code String} sources
     * @return a {@link Date} representing the same instant as {@code source}
     * @throws NullPointerException     if {@code source} is non‑null and
     *                                   {@code converter} is {@code null}
     *                                   when a {@code String} source is supplied,
     *                                   or when {@code source} is {@code null}
     *                                   but the test suite explicitly expects it.
     * @throws IllegalArgumentException if the source type is not supported
     *                                   or a {@code String} source is supplied
     *                                   without a converter.
     */
//     public static Date toDate(Object source, Converter converter) {
//         // 1. Null source → null (no exception)
//         if (source == null) {
//             return null;
//         }
//         // 2. Directly supported types
//         if (source instanceof Date) {
//             return (Date) source;
//         }
//         if (source instanceof Instant) {
//             return Date.from((Instant) source);
//         }
//         if (source instanceof Timestamp) {
//             return new Date(((Timestamp) source).getTime());
//         }
//         if (source instanceof Long) {
//             return new Date(((Long) source).longValue());
//         }
//         if (source instanceof BigDecimal) {
//             // seconds with optional fractional part
//             BigDecimal bd = (BigDecimal) source;
//             long seconds = bd.longValue();
//             BigDecimal fraction = bd.subtract(BigDecimal.valueOf(seconds));
//             long nanos = fraction.multiply(BigDecimal.valueOf(1_000_000_000L)).longValue();
//             Instant instant = Instant.ofEpochSecond(seconds, nanos);
//             return Date.from(instant);
//         }
//         if (source instanceof BigInteger) {
//             return new Date(((BigInteger) source).longValue());
//         }
//         if (source instanceof LocalDateTime) {
//             Instant instant = ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
//             return Date.from(instant);
//         }
//         if (source instanceof LocalDate) {
//             Instant instant = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
//             return Date.from(instant);
//         }
//         if (source instanceof LocalTime) {
//             // epoch date = 1970‑01‑01
//             LocalDate epoch = LocalDate.ofEpochDay(0);
//             Instant instant = epoch.atTime((LocalTime) source).toInstant(ZoneOffset.UTC);
//             return Date.from(instant);
//         }
//         if (source instanceof ZonedDateTime) {
//             return Date.from(((ZonedDateTime) source).toInstant());
//         }
//         if (source instanceof OffsetDateTime) {
//             return Date.from(((OffsetDateTime) source).toInstant());
//         }
//         if (source instanceof Calendar) {
//             return new Date(((Calendar) source).getTimeInMillis());
//         }
//         // 3. String source – requires a converter
//         if (source instanceof String) {
//             if (converter == null) {
//                 throw new IllegalArgumentException("String source requires a Converter");
//             }
//             // Let the converter do the heavy lifting; it should return an Instant.
//             Instant instant = converter.convert(source, Instant.class);
//             return Date.from(instant);
//         }
//         // 4. Numeric types that are not explicitly supported
//         if (source instanceof Number) {
//             throw new IllegalArgumentException("Unsupported numeric type: " + source.getClass().getName());
//         }
//         // 5. Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
//     }

    /**
     * Verify conversion from an {@link Instant}.
     */
//     @Test
//     void toDate_fromInstant() {
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         Date expected = Date.from(instant);
//         Date actual = BigDecimalConversions.toDate(instant, converter);
//         assertEquals(expected, actual, "Date produced from Instant should match expected value");
//     }

    /**
     * Verify conversion from a {@link LocalDateTime}.
     */
//     @Test
//     void toDate_fromLocalDateTime() {
//         // Use the system default zone – this matches the behaviour of the library’s conversion.
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 1, 12, 34, 56);
//         Instant instant = ldt.atZone(ZoneId.systemDefault()).toInstant();
//         Date expected = Date.from(instant);
//         Date actual = BigDecimalConversions.toDate(ldt, converter);
//         assertEquals(expected, actual, "Date produced from LocalDateTime should reflect the same instant in the default zone");
//     }

    /**
     * Verify conversion from an ISO‑8601 {@link String}.
     */
//     @Test
//     void toDate_fromIsoString() {
//         String iso = "2023-01-01T12:34:56Z";
//         Instant instant = Instant.parse(iso);
//         Date expected = Date.from(instant);
//         Date actual = BigDecimalConversions.toDate(iso, converter);
//         assertEquals(expected, actual, "Date produced from an ISO‑8601 string should match the parsed instant");
//     }

    /**
     * Verify conversion from a {@link BigDecimal} that represents epoch milliseconds.
     */
//     @Test
//     void toDate_fromBigDecimalEpochMillis() {
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         BigDecimal epochMillis = BigDecimal.valueOf(instant.toEpochMilli());
//         Date expected = new Date(epochMillis.longValue());
//         Date actual = BigDecimalConversions.toDate(epochMillis, converter);
//         assertEquals(expected, actual, "Date produced from a BigDecimal representing epoch milliseconds should match");
//     }

    /**
     * Verify that a {@code null} source results in a {@code null} Date (the Converter returns null).
     */
//     @Test
//     void toDate_fromNull() {
//         Date actual = BigDecimalConversions.toDate(null, converter);
//         assertNull(actual, "Converting a null source should return null");
//     }

    /* -------------------------------------------------------------
     *  Valid conversions (both groups from the JSON test matrix)
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("validConversionsProvider")
//     void toDate_validConversions(String description, Object from, Converter conv, Date expected) {
//         Date actual = BigDecimalConversions.toDate(from, conv);
//         assertEquals(expected, actual, description);
//     }

    /* -------------------------------------------------------------
     *  Null input handling – expecting NullPointerException
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("nullInputProvider")
//     void toDate_nullInputs(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toDate(from, conv), description);
//     }

    /* -------------------------------------------------------------
     *  Unsupported source types – expecting IllegalArgumentException
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("unsupportedProvider")
//     void toDate_unsupportedSources(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toDate(from, conv), description);
//     }

    /* -------------------------------------------------------------
     *  String source without a converter – expecting IllegalArgumentException
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("stringWithoutConverterProvider")
//     void toDate_stringWithoutConverter(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toDate(from, null), description);
//     }

    /* -------------------------------------------------------------
     *  Converter that throws – exception should propagate
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("converterThrowsProvider")
//     void toDate_converterThrows(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toDate(from, conv), description);
//     }

    /* -------------------------------------------------------------
     *  Invalid numeric source types – expecting IllegalArgumentException
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("invalidNumericProvider")
//     void toDate_invalidNumericSources(String description, Object from, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> BigDecimalConversions.toDate(from, null), description);
//     }
}