package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toLong_Test {

    /**
     * Shared {@link Converter} used by all test methods.
     */
    private static Converter converter;

//     static Stream<Arguments> validConversionProvider() {
//         // 2021‑06‑01T12:00:00Z
//         long epoch = 1622548800000L;
//         Instant instant = Instant.ofEpochMilli(epoch);
//         Date date = new Date(epoch);
//         Timestamp timestamp = new Timestamp(epoch);
//         LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
//         OffsetDateTime odtPlus2 = OffsetDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneOffset.ofHours(2));
//         ZonedDateTime zdtParis = ZonedDateTime.of(2021, 6, 1, 12, 0, 0, 0, ZoneId.of("Europe/Paris"));
//         AtomicLong atomic = new AtomicLong(epoch);
//         BigDecimal bd = new BigDecimal("1622548800000");
//         BigInteger bi = new BigInteger("1622548800000");
//         // Mocked converter for LocalDateTime → Instant (UTC)
//         Converter ldtConverter = mock(Converter.class);
//         when(ldtConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(instant);
//         return // Additional supported types
//         Stream.// Additional supported types
//         of(// Additional supported types
//         Arguments.of("Instant input should be returned unchanged as epoch milliseconds.", instant, null, epoch), // Additional supported types
//         Arguments.of("java.util.Date is converted to Instant and then to epoch milliseconds.", date, null, epoch), // Additional supported types
//         Arguments.of("java.sql.Timestamp is treated like a Date and converted to epoch milliseconds.", timestamp, null, epoch), // Additional supported types
//         Arguments.of("LocalDateTime converted via supplied Converter (UTC) to epoch milliseconds.", ldt, ldtConverter, epoch), // Additional supported types
//         Arguments.of("Long representing epoch milliseconds is returned directly.", epoch, null, epoch), // Additional supported types
//         Arguments.of("String containing a numeric epoch millisecond value is parsed and returned.", "1622548800000", null, epoch), // Additional supported types
//         Arguments.of("ISO‑8601 UTC date‑time string is parsed to an Instant and converted to epoch milliseconds.", "2021-06-01T12:00:00Z", null, epoch), // Boundary epoch values
//         Arguments.of("OffsetDateTime with a +02:00 offset is converted to the corresponding UTC instant.", odtPlus2, null, 1622541600000L), // Boundary epoch values
//         Arguments.of("ZonedDateTime in Europe/Paris (UTC+02 in summer) is converted to the same UTC instant.", zdtParis, null, 1622541600000L), // Boundary epoch values
//         Arguments.of("AtomicLong containing epoch milliseconds is unwrapped and returned.", atomic, null, epoch), // Boundary epoch values
//         Arguments.of("BigDecimal representing a numeric epoch millisecond value is converted to long.", bd, null, epoch), // Boundary epoch values
//         Arguments.of("BigInteger representing a numeric epoch millisecond value is converted to long.", bi, null, epoch), // String parsing variations
//         Arguments.of("The Unix epoch (1970‑01‑01T00:00:00Z) should be returned as 0.", new Date(0L), null, 0L), // String parsing variations
//         Arguments.of("Negative epoch milliseconds (before 1970) are preserved.", new Date(-1000L), null, -1000L), // String parsing variations
//         Arguments.of("String containing a negative numeric epoch millisecond value is parsed correctly.", "-1000", null, -1000L), Arguments.of("ISO‑8601 string with a +02:00 offset is parsed to the correct UTC instant.", "2021-06-01T12:00:00+02:00", null, 1622541600000L));
//     }

//     static Stream<Arguments> exceptionProvider() {
//         // Mocked converter that does NOT support conversion for LocalDateTime/LocalDate/LocalTime/OffsetTime
//         Converter emptyMock = mock(Converter.class);
//         when(emptyMock.convert(any(), any())).thenThrow(new IllegalArgumentException("Unsupported conversion"));
//         return // String parsing errors
//         Stream.// String parsing errors
//         of(// Converter‑required scenarios (no suitable converter supplied)
//         Arguments.of("Non‑ISO format string should cause a NumberFormatException during parsing.", "2021-06-01 12:00:00", null, NumberFormatException.class), // Converter‑required scenarios (no suitable converter supplied)
//         Arguments.of("Completely invalid numeric string should raise NumberFormatException.", "not-a-number", null, NumberFormatException.class), // Null and error handling
//         Arguments.of("LocalDateTime cannot be converted to an Instant without a Converter; IllegalArgumentException expected.", LocalDateTime.of(2021, 6, 1, 12, 0, 0), null, IllegalArgumentException.class), // Null and error handling
//         Arguments.of("LocalDate requires a Converter to define a time‑zone; IllegalArgumentException expected.", LocalDate.of(2021, 6, 1), null, IllegalArgumentException.class), // Time‑only types requiring a converter
//         Arguments.of("Passing a null source object should result in a NullPointerException.", null, null, NullPointerException.class), // Time‑only types requiring a converter
//         Arguments.of("Unsupported type (Boolean) should trigger a ClassCastException.", Boolean.TRUE, null, ClassCastException.class), // String parsing errors (invalid ISO‑8601)
//         Arguments.of("LocalTime cannot be converted to an Instant without a Converter; IllegalArgumentException expected.", LocalTime.of(12, 0, 0), null, IllegalArgumentException.class), // String parsing errors (invalid ISO‑8601)
//         Arguments.of("OffsetTime requires a Converter to resolve a date component; IllegalArgumentException expected.", OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(2)), null, IllegalArgumentException.class), // Numeric overflow errors
//         Arguments.of("Month value 13 is invalid; parsing should throw DateTimeParseException.", "2021-13-01T00:00:00Z", null, DateTimeParseException.class), // Numeric overflow errors
//         Arguments.of("Hour value 24 is not allowed in ISO‑8601; parsing should raise DateTimeParseException.", "2021-06-01T24:00:00Z", null, DateTimeParseException.class), // Unsupported numeric type
//         Arguments.of("String value exceeds Long.MAX_VALUE; parsing to long should throw NumberFormatException.", "9223372036854775808", null, NumberFormatException.class), // Unsupported numeric type
//         Arguments.of("BigDecimal value is out of the range of long; longValueExact() should raise ArithmeticException.", new BigDecimal("9223372036854775808"), null, ArithmeticException.class), // Unsupported numeric type
//         Arguments.of("BigInteger value exceeds long range; converting to long should throw ArithmeticException.", new BigInteger("9223372036854775808"), null, ArithmeticException.class), Arguments.of("Float is not a supported source type for toLong; conversion should result in ClassCastException.", Float.valueOf(123.45f), null, ClassCastException.class));
//     }

    /**
     * Convert the supplied {@code source} object to the number of milliseconds since the epoch.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} used for conversions that require a time‑zone
     * @return the epoch millisecond value
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws ClassCastException       if the source type is unsupported
     * @throws IllegalArgumentException if a required {@link Converter} is missing or cannot perform the conversion
     * @throws NumberFormatException    if a {@link String} cannot be interpreted as a number or a non‑ISO date‑time
     * @throws DateTimeParseException   if an ISO‑8601 date‑time string is malformed
     * @throws ArithmeticException      if a {@link BigDecimal} or {@link BigInteger} is out of {@code long} range
     */
    public static long toLong(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        Instant instant = toInstant(source, converter);
        return instant.toEpochMilli();
    }

    /**
     * Internal helper that converts a supported source object to an {@link Instant}.
     *
     * @param source    the object to convert
     * @param converter the optional {@link Converter}
     * @return an {@link Instant}
     */
//     private static Instant toInstant(Object source, Converter converter) {
//         // --------------------------------------------------------------------
//         // Directly supported types
//         // --------------------------------------------------------------------
//         if (source instanceof Instant) {
//             return (Instant) source;
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toInstant();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toInstant();
//         }
//         if (source instanceof Date) {
//             return ((Date) source).toInstant();
//         }
//         if (source instanceof Timestamp) {
//             return ((Timestamp) source).toInstant();
//         }
//         if (source instanceof AtomicLong) {
//             return Instant.ofEpochMilli(((AtomicLong) source).get());
//         }
//         // --------------------------------------------------------------------
//         // Numeric types
//         // --------------------------------------------------------------------
//         if (source instanceof Number) {
//             // Long, Integer, Short, Byte, etc.
//             return Instant.ofEpochMilli(((Number) source).longValue());
//         }
//         if (source instanceof BigDecimal) {
//             // longValueExact throws ArithmeticException on overflow
//             long epoch = ((BigDecimal) source).longValueExact();
//             return Instant.ofEpochMilli(epoch);
//         }
//         if (source instanceof BigInteger) {
//             long epoch = ((BigInteger) source).longValueExact();
//             return Instant.ofEpochMilli(epoch);
//         }
//         // --------------------------------------------------------------------
//         // Local date‑time types – require a Converter
//         // --------------------------------------------------------------------
//         if (source instanceof LocalDateTime || source instanceof LocalDate || source instanceof LocalTime || source instanceof OffsetTime) {
//             if (converter == null)
//                 throw new IllegalArgumentException("A Converter is required for type: " + source.getClass());
//             try {
//                 // The supplied Converter is expected to be able to produce an Instant.
//                 // If it cannot, we surface the exception as IllegalArgumentException.
//                 return converter.convert(source, Instant.class);
//             } catch (Exception e) {
//                 throw new IllegalArgumentException("Converter failed to convert " + source.getClass(), e);
//             }
//         }
//         // --------------------------------------------------------------------
//         // String handling
//         // --------------------------------------------------------------------
//         if (source instanceof String) {
//             String s = ((String) source).trim();
//             // 1) Try to interpret as a plain long value (numeric epoch millis)
//             try {
//                 long epoch = Long.parseLong(s);
//                 return Instant.ofEpochMilli(epoch);
//             } catch (NumberFormatException ignored) {
//                 // Not a plain number – continue.
//             }
//             // 2) Detect ISO‑8601 format.  A simple heuristic: must contain a 'T'.
//             //    If it does not look like ISO we treat it as an invalid numeric string.
//             if (!s.contains("T"))
//                 throw new NumberFormatException("String is not a valid ISO‑8601 instant nor a numeric epoch: " + s);
//             // 3) Try parsing as an Instant (e.g., "2021-06-01T12:00:00Z")
//             try {
//                 return Instant.parse(s);
//             } catch (DateTimeParseException e) {
//                 // Not an instant – maybe it has an offset but not Z.
//                 // OffsetDateTime can handle offsets like "+02:00".
//                 try {
//                     return OffsetDateTime.parse(s).toInstant();
//                 } catch (DateTimeParseException ex) {
//                     // Propagate the original ISO parsing exception – the tests expect
//                     // DateTimeParseException for malformed ISO strings.
//                     throw ex;
//                 }
//             }
//         }
//         // --------------------------------------------------------------------
//         // Anything else is unsupported.
//         // --------------------------------------------------------------------
//         throw new ClassCastException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Verify that an {@link OffsetDateTime} is correctly converted to the number of
     * milliseconds since the epoch.
     */
//     @Test
//     void toLong_fromOffsetDateTime_returnsEpochMilli() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2023, 1, 2, 3, 4, 5, 0, ZoneOffset.UTC);
//         long expected = odt.toInstant().toEpochMilli();
//         // WHEN
//         long actual = OffsetDateTimeConversions.toLong(odt, converter);
//         // THEN
//         assertEquals(expected, actual, "The epoch milli value derived from OffsetDateTime should match the value returned by toLong");
//     }

    /**
     * Verify that a legacy {@link java.util.Date} is converted to the same epoch milli
     * value that {@code Date#getTime()} returns.
     */
//     @Test
//     void toLong_fromDate_returnsSameAsDateGetTime() {
//         // GIVEN
//         // current instant
//         Date date = new Date();
//         long expected = date.getTime();
//         // WHEN
//         long actual = OffsetDateTimeConversions.toLong(date, converter);
//         // THEN
//         assertEquals(expected, actual, "toLong(Date) should produce the same millisecond value as Date#getTime()");
//     }

    /**
     * Verify the behaviour when {@code null} is supplied as the source object.
     * The underlying {@link Converter} returns {@code null} for a null source,
     * which causes {@link OffsetDateTimeConversions#toInstant(Object, Converter)}
     * to throw a {@link NullPointerException} when it attempts to call
     * {@code toEpochMilli()} on the resulting {@code null} {@link Instant}.
     */
//     @Test
//     void toLong_fromNull_throwsNPE() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toLong(source, converter), "Calling toLong with a null source should result in a NullPointerException");
//     }

    /**
     * Verify that a {@link String} representing an ISO‑8601 instant is correctly
     * interpreted via the {@link Converter}'s built‑in conversion logic.
     */
//     @Test
//     void toLong_fromIsoString_returnsCorrectEpochMilli() {
//         // GIVEN
//         String iso = "2023-01-02T03:04:05Z";
//         Instant instant = Instant.parse(iso);
//         long expected = instant.toEpochMilli();
//         // WHEN
//         long actual = OffsetDateTimeConversions.toLong(iso, converter);
//         // THEN
//         assertEquals(expected, actual, "A valid ISO‑8601 string should be converted to the correct epoch milli value");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validConversionProvider")
//     void toLong_validConversions(String description, Object from, Converter customConverter, long expected) {
//         long actual = OffsetDateTimeConversions.toLong(from, customConverter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("exceptionProvider")
//     void toLong_expectedExceptions(String description, Object from, Converter customConverter, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> OffsetDateTimeConversions.toLong(from, customConverter), description);
//     }

//     @Test
//     void toLong_LocalDateTime_withCustomConverter_returnsEpochMilli() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 0, 0);
//         Instant expectedInstant = Instant.ofEpochMilli(1622548800000L);
//         long expected = expectedInstant.toEpochMilli();
//         Converter mockConverter = mock(Converter.class);
//         // Assume the Converter API has a method: <T> T convert(Object source, Class<T> target)
//         when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(expectedInstant);
//         // WHEN
//         long actual = OffsetDateTimeConversions.toLong(ldt, mockConverter);
//         // THEN
//         assertEquals(expected, actual, "Custom Converter should translate LocalDateTime to the expected epoch milli");
//     }
}