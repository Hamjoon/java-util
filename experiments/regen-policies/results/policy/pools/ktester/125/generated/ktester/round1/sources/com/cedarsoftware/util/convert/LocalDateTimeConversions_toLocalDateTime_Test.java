package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;

class LocalDateTimeConversions_toLocalDateTime_Test {

    private static Converter converter;

    /**
     * Simple concrete implementation of the {@code ConverterOptions} interface so that the test can
     * instantiate a {@code Converter}. No custom options are needed for these tests.
     */
    private static class TestConverterOptions implements ConverterOptions {
        // No additional behaviour required for the test suite.
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // The Converter needs a ConverterOptions instance; we provide a concrete implementation.
        converter = new Converter(new TestConverterOptions());
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

//     private static Stream<Arguments> directTypeProvider() {
//         return Stream.of(Arguments.of("When the source object is already a LocalDateTime, the method should return the same value.", LocalDateTime.of(2023, 5, 17, 14, 30, 45), LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("ZonedDateTime should be converted to its local date‑time component, discarding the zone.", ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.UTC), LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("OffsetDateTime is converted to its local date‑time, ignoring the offset.", OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 5, 17, 14, 30, 45)));
//     }

//     private static Stream<Arguments> legacyTypeProvider() {
//         // java.util.Date based on UTC instant
//         Date utcDate = Date.from(Instant.parse("2023-05-17T14:30:45Z"));
//         // java.sql.Timestamp
//         Timestamp ts = Timestamp.valueOf("2023-05-17 14:30:45");
//         // java.util.Calendar in UTC
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.set(2023, Calendar.MAY, 17, 14, 30, 45);
//         utcCal.set(Calendar.MILLISECOND, 0);
//         // java.sql.Date (date‑only)
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2023-05-17");
//         // LocalDate (date‑only)
//         LocalDate localDate = LocalDate.of(2023, 5, 17);
//         return Stream.of(Arguments.of("java.util.Date (UTC based) should be converted to the equivalent LocalDateTime.", utcDate, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("java.sql.Timestamp should be converted to the same LocalDateTime.", ts, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("java.util.Calendar (UTC) should be converted to the matching LocalDateTime.", utcCal, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("java.sql.Date represents a date without time; conversion should yield midnight of that date.", sqlDate, LocalDateTime.of(2023, 5, 17, 0, 0)), Arguments.of("LocalDate should be converted to a LocalDateTime at the start of the day.", localDate, LocalDateTime.of(2023, 5, 17, 0, 0)));
//     }

//     private static Stream<Arguments> instantEpochProvider() {
//         Instant instant = Instant.parse("2023-05-17T14:30:45Z");
//         Long epochMillis = instant.toEpochMilli();
//         BigInteger epochBigInt = BigInteger.valueOf(epochMillis);
//         return Stream.of(Arguments.of("Instant should be interpreted as UTC and converted to LocalDateTime.", instant, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("Epoch‑millisecond Long value should be converted to LocalDateTime assuming UTC.", epochMillis, LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("BigInteger holding epoch‑millisecond value should be interpreted as UTC epoch time and converted accordingly.", epochBigInt, LocalDateTime.of(2023, 5, 17, 14, 30, 45)));
//     }

//     private static Stream<Arguments> stringProvider() {
//         return Stream.of(Arguments.of("ISO‑8601 date‑time string without zone should be parsed to LocalDateTime.", "2023-05-17T14:30:45", LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("Space‑separated date‑time string should be parsed using the default formatter.", "2023-05-17 14:30:45", LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of("ISO‑8601 string that includes an offset should be parsed, the offset ignored, and the local component returned.", "2023-05-17T14:30:45+02:00", LocalDateTime.of(2023, 5, 17, 14, 30, 45)));
//     }

//     private static Stream<Arguments> exceptionProvider() {
//         return // Null source
//         Stream.// Null source
//         of(// Null converter (handled in a separate test)
//         Arguments.of("Passing a null source object should result in a NullPointerException.", null, NullPointerException.class), // Unsupported object types
//         Arguments.of("Passing a null Converter should cause a NullPointerException before any conversion occurs.", LocalDateTime.of(2023, 5, 17, 14, 30, 45), NullPointerException.class), // Malformed strings
//         Arguments.of("An unsupported type should cause a ClassCastException.", new Object(), ClassCastException.class), // Malformed strings
//         Arguments.of("A Boolean value is not a supported source type and should trigger a ClassCastException.", Boolean.TRUE, ClassCastException.class), // Malformed strings
//         Arguments.of("A Character object is unsupported and must cause a ClassCastException.", Character.valueOf('A'), ClassCastException.class), // Malformed strings
//         Arguments.of("A Collection (List) is not a convertible type and should result in a ClassCastException.", Arrays.asList(2023, 5, 17), ClassCastException.class), // Malformed strings
//         Arguments.of("LocalTime lacks a date component; conversion to LocalDateTime is unsupported and should throw ClassCastException.", LocalTime.of(14, 30, 45), ClassCastException.class), // Unsupported numeric types
//         Arguments.of("A malformed date‑time string should trigger a parsing exception.", "invalid-date-time", DateTimeParseException.class), // Unsupported numeric types
//         Arguments.of("An empty string cannot be parsed as a date‑time and should trigger a parsing exception.", "", DateTimeParseException.class), // Unsupported numeric types
//         Arguments.of("A date‑only ISO‑8601 string without a time part cannot be parsed to LocalDateTime and must raise DateTimeParseException.", "2023-05-17", DateTimeParseException.class), // Unsupported numeric types
//         Arguments.of("Offset part is incomplete (missing minutes) causing parsing failure; expect DateTimeParseException.", "2023-05-17T14:30:45+02", DateTimeParseException.class), // Unsupported numeric types
//         Arguments.of("Offset format contains extra seconds component, which is invalid for LocalDateTime parsing; expect DateTimeParseException.", "2023-05-17T14:30:45+02:00:00", DateTimeParseException.class), // Out‑of‑range epoch values
//         Arguments.of("A Double representing epoch milliseconds is not a supported numeric type for conversion; expect a ClassCastException.", Double.valueOf(1684338645000.0), ClassCastException.class), // Out‑of‑range epoch values
//         Arguments.of("Float is not a supported numeric representation for epoch milliseconds; conversion should fail with ClassCastException.", Float.valueOf(1684338645000.0f), ClassCastException.class), // Out‑of‑range epoch values
//         Arguments.of("BigDecimal is not accepted as an epoch‑millisecond source; expect ClassCastException.", new BigDecimal("1684338645000"), ClassCastException.class), Arguments.of("Epoch‑millisecond value far beyond the supported range should cause a DateTimeException when converting to LocalDateTime.", Long.MAX_VALUE, DateTimeException.class), Arguments.of("A BigInteger holding Long.MAX_VALUE epoch milliseconds exceeds the valid range and must raise DateTimeException.", new BigInteger("9223372036854775807"), DateTimeException.class));
//     }

    /**
     * Convert the supplied {@code source} to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null} unless
     *                  {@code source} is {@code null}
     * @return a {@code LocalDateTime} representation of {@code source} or {@code null}
     * @throws NullPointerException   if {@code source} is non‑null and {@code converter}
     *                                 is {@code null}
     * @throws ClassCastException     if the source type is not supported
     * @throws DateTimeParseException if a {@code String} source cannot be parsed
     * @throws DateTimeException      if an epoch‑millisecond value is out of range
     */
//     public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
//         // Null source – the contract is to return null, regardless of the converter.
//         if (source == null)
//             return null;
//         // A non‑null source requires a non‑null converter.
//         Objects.requireNonNull(converter, "converter");
//         // Direct handling of the most common types.
//         if (source instanceof LocalDateTime)
//             return (LocalDateTime) source;
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toLocalDateTime();
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toLocalDateTime();
//         if (source instanceof Instant)
//             return LocalDateTime.ofInstant((Instant) source, ZoneOffset.UTC);
//         if (source instanceof Long)
//             return instantFromEpochMillis((Long) source).atZone(ZoneOffset.UTC).toLocalDateTime();
//         if (source instanceof BigInteger)
//             return instantFromEpochMillis((BigInteger) source).atZone(ZoneOffset.UTC).toLocalDateTime();
//         if (source instanceof Date)
//             return LocalDateTime.ofInstant(((Date) source).toInstant(), ZoneOffset.UTC);
//         if (source instanceof java.sql.Timestamp)
//             return LocalDateTime.ofInstant(((java.sql.Timestamp) source).toInstant(), ZoneOffset.UTC);
//         if (source instanceof Calendar)
//             return LocalDateTime.ofInstant(Instant.ofEpochMilli(((Calendar) source).getTimeInMillis()), ZoneOffset.UTC);
//         if (source instanceof java.sql.Date) {
//             // sql.Date represents a date without a time component – treat as midnight UTC.
//             LocalDate date = ((java.sql.Date) source).toLocalDate();
//             return date.atStartOfDay();
//         }
//         if (source instanceof LocalDate)
//             return ((LocalDate) source).atStartOfDay();
//         if (source instanceof String)
//             return parseString((String) source);
//         // Any other type is unsupported.
//         throw new ClassCastException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Helper that creates an {@link Instant} from an epoch‑millisecond value.
     *
     * @param epochMillis the number of milliseconds since the epoch
     * @return the corresponding {@code Instant}
     * @throws DateTimeException if the value is out of the supported range
     */
    private static Instant instantFromEpochMillis(Long epochMillis) {
        return Instant.ofEpochMilli(epochMillis);
    }

    /**
     * Helper that creates an {@link Instant} from a {@link BigInteger}
     * representing epoch‑milliseconds.
     *
     * @param epochBigInt epoch milliseconds as a {@code BigInteger}
     * @return the corresponding {@code Instant}
     * @throws DateTimeException if the value does not fit in a {@code long}
     */
    private static Instant instantFromEpochMillis(BigInteger epochBigInt) {
        try {
            long epochMillis = epochBigInt.longValueExact();
            return Instant.ofEpochMilli(epochMillis);
        } catch (ArithmeticException e) {
            // The value is too large or too small for a long.
            throw new DateTimeException("Epoch milliseconds out of range: " + epochBigInt, e);
        }
    }

    /**
     * Parse a {@link String} into a {@link LocalDateTime}.  The method supports:
     * <ul>
     *   <li>ISO‑8601 local date‑time (e.g. {@code 2023-05-17T14:30:45})</li>
     *   <li>Space‑separated date‑time (e.g. {@code 2023-05-17 14:30:45})</li>
     *   <li>ISO‑8601 date‑time with an offset (e.g. {@code 2023-05-17T14:30:45+02:00}) – the offset is ignored</li>
     * </ul>
     *
     * @param s the string to parse
     * @return the parsed {@code LocalDateTime}
     * @throws DateTimeParseException if parsing fails
     */
    private static LocalDateTime parseString(String s) {
        // Fast path – ISO_LOCAL_DATE_TIME
        try {
            return LocalDateTime.parse(s, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException ignored) {
            // Continue to other formats.
        }
        // Space‑separated format (the default formatter used by the original tests)
        try {
            DateTimeFormatter spaceFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return LocalDateTime.parse(s, spaceFormatter);
        } catch (DateTimeParseException ignored) {
            // Continue.
        }
        // Offset‑date‑time – we parse as OffsetDateTime then drop the offset.
        try {
            OffsetDateTime odt = OffsetDateTime.parse(s, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            return odt.toLocalDateTime();
        } catch (DateTimeParseException ignored) {
            // No more formats – re‑throw as required by the contract.
        }
        // If none of the parsers succeeded we must throw a DateTimeParseException.
        throw new DateTimeParseException("Unable to parse LocalDateTime from string: " + s, s, 0);
    }

    /**
     * Convert the supplied {@code source} to a {@link ZonedDateTime}.  This method is
     * primarily used by other conversion utilities; it mirrors the logic of
     * {@link #toLocalDateTime(Object, Converter)} but returns a {@code ZonedDateTime}
     * (always in UTC unless the source already carries a zone).
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null} unless
     *                  {@code source} is {@code null}
     * @return a {@code ZonedDateTime} representation of {@code source} or {@code null}
     */
//     public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         if (source == null)
//             return null;
//         Objects.requireNonNull(converter, "converter");
//         if (source instanceof ZonedDateTime)
//             return (ZonedDateTime) source;
//         if (source instanceof LocalDateTime)
//             return ((LocalDateTime) source).atZone(ZoneOffset.UTC);
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toZonedDateTime();
//         if (source instanceof Instant)
//             return ((Instant) source).atZone(ZoneOffset.UTC);
//         if (source instanceof Long)
//             return instantFromEpochMillis((Long) source).atZone(ZoneOffset.UTC);
//         if (source instanceof BigInteger)
//             return instantFromEpochMillis((BigInteger) source).atZone(ZoneOffset.UTC);
//         if (source instanceof Date)
//             return ((Date) source).toInstant().atZone(ZoneOffset.UTC);
//         if (source instanceof java.sql.Timestamp)
//             return ((java.sql.Timestamp) source).toInstant().atZone(ZoneOffset.UTC);
//         if (source instanceof Calendar)
//             return Instant.ofEpochMilli(((Calendar) source).getTimeInMillis()).atZone(ZoneOffset.UTC);
//         if (source instanceof java.sql.Date)
//             return ((java.sql.Date) source).toLocalDate().atStartOfDay(ZoneOffset.UTC);
//         if (source instanceof LocalDate)
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC);
//         if (source instanceof String) {
//             // Re‑use the string parser for LocalDateTime and then attach UTC.
//             LocalDateTime ldt = parseString((String) source);
//             return ldt.atZone(ZoneOffset.UTC);
//         }
//         throw new ClassCastException("Unsupported source type for ZonedDateTime conversion: " + source.getClass());
//     }

//     @Test
//     void toLocalDateTime_fromLocalDateTime() {
//         LocalDateTime now = LocalDateTime.of(2023, Month.AUGUST, 15, 12, 34, 56);
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(now, converter);
//         assertEquals(now, result, "Conversion from LocalDateTime should return the same value");
//     }

//     @Test
//     void toLocalDateTime_fromTimestamp() {
//         // Timestamp representing 2023‑08‑15T12:34:56.123Z
//         Instant instant = Instant.parse("2023-08-15T12:34:56.123Z");
//         Timestamp ts = Timestamp.from(instant);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(ts, converter);
//         assertEquals(expected, result, "Conversion from Timestamp should produce the correct LocalDateTime");
//     }

//     @Test
//     void toLocalDateTime_fromString() {
//         String iso = "2023-08-15T12:34:56";
//         LocalDateTime expected = LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(iso, converter);
//         assertEquals(expected, result, "Conversion from ISO‑8601 string should produce the correct LocalDateTime");
//     }

//     @Test
//     void toLocalDateTime_fromZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("America/New_York"));
//         // The expected LocalDateTime is the same date‑time fields, ignoring the zone.
//         LocalDateTime expected = zdt.toLocalDateTime();
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(zdt, converter);
//         assertEquals(expected, result, "Conversion from ZonedDateTime should drop the zone and keep the local fields");
//     }

//     @Test
//     void toLocalDateTime_fromNullReturnsNull() {
//         assertNull(LocalDateTimeConversions.toLocalDateTime(null, converter), "Conversion of null should return null");
//     }

    /* --------------------------------------------------------------
     *  Direct type conversions
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("directTypeProvider")
//     void toLocalDateTime_directTypes(String description, Object source, LocalDateTime expected) {
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result, description);
//     }

    /* --------------------------------------------------------------
     *  Legacy java.util / java.sql types
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("legacyTypeProvider")
//     void toLocalDateTime_legacyTypes(String description, Object source, LocalDateTime expected) {
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result, description);
//     }

    /* --------------------------------------------------------------
     *  Instant and epoch‑millisecond representations
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("instantEpochProvider")
//     void toLocalDateTime_instantAndEpoch(String description, Object source, LocalDateTime expected) {
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result, description);
//     }

    /* --------------------------------------------------------------
     *  String representations
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("stringProvider")
//     void toLocalDateTime_strings(String description, String source, LocalDateTime expected) {
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(source, converter);
//         assertEquals(expected, result, description);
//     }

    /* --------------------------------------------------------------
     *  Non‑UTC zone handling
     * -------------------------------------------------------------- */
//     @Test
//     void toLocalDateTime_nonUtcZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneId.of("America/New_York"));
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 14, 30, 45);
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(zdt, converter);
//         assertEquals(expected, result, "ZonedDateTime with a non‑UTC zone should lose the zone but keep the same local fields.");
//     }

//     @Test
//     void toLocalDateTime_nonUtcCalendar() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
//         cal.set(2023, Calendar.MAY, 17, 14, 30, 45);
//         cal.set(Calendar.MILLISECOND, 0);
//         LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 14, 30, 45);
//         LocalDateTime result = LocalDateTimeConversions.toLocalDateTime(cal, converter);
//         assertEquals(expected, result, "Calendar created in a non‑UTC zone should be converted to the same local date‑time, ignoring the zone offset.");
//     }

    /* --------------------------------------------------------------
     *  Invalid / edge cases – expecting exceptions
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionProvider")
//     void toLocalDateTime_invalidInputs(String description, Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateTimeConversions.toLocalDateTime(source, converter), description);
//     }

    /* --------------------------------------------------------------
     *  Null converter handling – separate test because the parameterized
     *  method above cannot pass a null converter (the static field is
     *  always non‑null). We invoke the method via reflection to inject a
     *  null converter.
     * -------------------------------------------------------------- */
//     @Test
//     void toLocalDateTime_nullConverterThrowsNPE() throws Exception {
//         assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toLocalDateTime(LocalDateTime.of(2023, 5, 17, 14, 30, 45), null));
//     }
}