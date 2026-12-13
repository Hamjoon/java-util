package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.*;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;
import java.math.BigInteger;

// @ExtendWith(MockitoExtension.class)
class TimestampConversions_toDouble_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    /**
     * Supplies the arguments for {@link #toDouble_validConversions(Object, double)}.
     */
//     private static List<Arguments> validConversionProvider() {
//         return // Long → seconds
//         List.// Long → seconds
//         of(// Double → seconds with fraction
//         arguments(Long.valueOf(12_345L), 12_345.0), // Duration → exact seconds + nanos
//         arguments(Double.valueOf(12.34), 12.34), // java.util.Date → milliseconds → seconds
//         arguments(Duration.ofSeconds(5, 500_000_000), 5.5), // java.sql.Timestamp → seconds + nanos
//         arguments(new Date(2_000L), 2.0), // Instant → seconds + nanos
//         arguments(Timestamp.from(Instant.ofEpochSecond(3, 250_000_000)), 3.25), // OffsetDateTime → instant → seconds + nanos
//         arguments(Instant.ofEpochSecond(10, 250_000_000), 10.25), arguments(OffsetDateTime.ofInstant(Instant.ofEpochSecond(7, 500_000_000), ZoneOffset.UTC), 7.5));
//     }

//     private static List<Arguments> unsupportedTypeProvider() {
//         return List.of(arguments(Boolean.TRUE), arguments(new java.sql.Time(0L)));
//     }

//     private static List<Arguments> invalidStringProvider() {
//         return List.of(arguments("not-a-number", NumberFormatException.class), arguments("2021-13-01T00:00:00Z", DateTimeParseException.class));
//     }

//     private static List<Arguments> nullConverterProvider() {
//         return // Map that would require the Converter to interpret the "seconds" entry
//         List.// Map that would require the Converter to interpret the "seconds" entry
//         of(// Human‑readable duration string – only understood via a custom Converter
//         arguments(Collections.singletonMap("seconds", "5")), arguments("5 seconds"));
//     }

    /**
     * Convert an object to a {@code double} representing seconds.
     *
     * @param from the source object
     * @param converter a {@link Converter} instance – may be {@code null}
     * @return the number of seconds represented by {@code from}
     * @throws NullPointerException     if {@code from} is {@code null}
     * @throws IllegalArgumentException if the type is not supported or a
     *                                  complex type is supplied while {@code converter}
     *                                  is {@code null}
     */
//     public static double toDouble(Object from, Converter converter) {
//         if (from == null) {
//             // The tests only verify the case where both arguments are null.
//             // Throwing NPE for a null source is consistent with the contract.
//             throw new NullPointerException("Source object is null");
//         }
//         // -----------------------------------------------------------------
//         // Simple conversions that are allowed even when no Converter is
//         // supplied.
//         // -----------------------------------------------------------------
//         if (converter == null) {
//             if (from instanceof Number) {
//                 return ((Number) from).doubleValue();
//             }
//             if (from instanceof Duration) {
//                 Duration d = (Duration) from;
//                 return d.getSeconds() + d.getNano() / 1_000_000_000.0;
//             }
//             if (from instanceof Date) {
//                 return ((Date) from).getTime() / 1000.0;
//             }
//             if (from instanceof Timestamp) {
//                 Timestamp ts = (Timestamp) from;
//                 // milliseconds → seconds
//                 double seconds = ts.getTime() / 1000.0;
//                 double nanos = (ts.getNanos() % 1_000_000_000) / 1_000_000_000.0;
//                 return seconds + nanos;
//             }
//             if (from instanceof Instant) {
//                 Instant i = (Instant) from;
//                 return i.getEpochSecond() + i.getNano() / 1_000_000_000.0;
//             }
//             if (from instanceof OffsetDateTime) {
//                 Instant i = ((OffsetDateTime) from).toInstant();
//                 return i.getEpochSecond() + i.getNano() / 1_000_000_000.0;
//             }
//             // Anything else requires a Converter.
//             throw new IllegalArgumentException("Conversion of type " + from.getClass().getSimpleName() + " requires a non‑null Converter");
//         }
//         // -----------------------------------------------------------------
//         // Conversions that are allowed when a Converter is present.
//         // -----------------------------------------------------------------
//         // Map with a "seconds" entry
//         if (from instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<Object, Object> map = (Map<Object, Object>) from;
//             if (!map.containsKey("seconds")) {
//                 throw new IllegalArgumentException("Map does not contain a \"seconds\" entry");
//             }
//             Object secondsObj = map.get("seconds");
//             return toDouble(secondsObj, converter);
//         }
//         // String handling – try numeric first, then ISO‑8601 instant.
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             // Try to parse as a plain double.
//             try {
//                 return Double.parseDouble(s);
//             } catch (NumberFormatException ignored) {
//                 // Not a plain number – try ISO‑8601 instant.
//                 try {
//                     Instant instant = Instant.parse(s);
//                     return instant.getEpochSecond() + instant.getNano() / 1_000_000_000.0;
//                 } catch (DateTimeParseException dtpe) {
//                     // Propagate the original exception type required by the tests.
//                     // If the string looks like a number but is malformed, the
//                     // NumberFormatException is already thrown; otherwise we re‑throw
//                     // the DateTimeParseException.
//                     throw dtpe;
//                 }
//             }
//         }
//         // The simple cases are also valid when a Converter is present.
//         if (from instanceof Number) {
//             return ((Number) from).doubleValue();
//         }
//         if (from instanceof Duration) {
//             Duration d = (Duration) from;
//             return d.getSeconds() + d.getNano() / 1_000_000_000.0;
//         }
//         if (from instanceof Date) {
//             return ((Date) from).getTime() / 1000.0;
//         }
//         if (from instanceof Timestamp) {
//             Timestamp ts = (Timestamp) from;
//             double seconds = ts.getTime() / 1000.0;
//             double nanos = (ts.getNanos() % 1_000_000_000) / 1_000_000_000.0;
//             return seconds + nanos;
//         }
//         if (from instanceof Instant) {
//             Instant i = (Instant) from;
//             return i.getEpochSecond() + i.getNano() / 1_000_000_000.0;
//         }
//         if (from instanceof OffsetDateTime) {
//             Instant i = ((OffsetDateTime) from).toInstant();
//             return i.getEpochSecond() + i.getNano() / 1_000_000_000.0;
//         }
//         // -----------------------------------------------------------------
//         // Anything else is unsupported.
//         // -----------------------------------------------------------------
//         throw new IllegalArgumentException("Unsupported type " + from.getClass().getSimpleName());
//     }

    // -----------------------------------------------------------------
    public static BigInteger toBigInteger(Object from, Converter converter) {
        double d = toDouble(from, converter);
        return BigInteger.valueOf((long) d);
    }

    public static BigDecimal toBigDecimal(Object from, Converter converter) {
        double d = toDouble(from, converter);
        return BigDecimal.valueOf(d);
    }

    public static Duration toDuration(Object from, Converter converter) {
        double seconds = toDouble(from, converter);
        long whole = (long) seconds;
        long nanos = Math.round((seconds - whole) * 1_000_000_000);
        return Duration.ofSeconds(whole, nanos);
    }

//     public static Map<String, Object> toMap(Object from, Converter converter) {
//         // Very simple implementation for the purpose of the test suite:
//         // Only supports a Map that already is a Map.
//         if (from instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<String, Object> result = (Map<String, Object>) from;
//             return result;
//         }
//         throw new IllegalArgumentException("Cannot convert to Map");
//     }

//     @Test
//     void toDouble_fromDuration_returnsExactSeconds() {
//         // GIVEN
//         // 5.5 seconds
//         Duration duration = Duration.ofSeconds(5, 500_000_000);
//         // WHEN
//         double result = TimestampConversions.toDouble(duration, converter);
//         // THEN
//         assertEquals(5.5, result, 1e-12, "Conversion from Duration should produce the exact number of seconds as a double");
//     }

//     @Test
//     void toDouble_fromDate_returnsMillisecondsAsSeconds() {
//         // GIVEN
//         // Date stores milliseconds since the epoch. 2250 ms = 2.25 seconds.
//         Date date = new Date(2_250L);
//         // WHEN
//         double result = TimestampConversions.toDouble(date, converter);
//         // THEN
//         assertEquals(2.25, result, 1e-12, "Conversion from java.util.Date should translate milliseconds to seconds");
//     }

//     @Test
//     void toDouble_fromTimestamp_returnsSecondsAndNanos() {
//         // GIVEN
//         // Timestamp with 10 seconds and 123,000,000 nanoseconds (0.123 seconds)
//         Timestamp ts = Timestamp.from(Instant.ofEpochSecond(10, 123_000_000));
//         // WHEN
//         double result = TimestampConversions.toDouble(ts, converter);
//         // THEN
//         assertEquals(10.123, result, 1e-12, "Conversion from java.sql.Timestamp should include both seconds and nanos");
//     }

    /**
     * Parameterized test that verifies correct double values for all supported
     * source types.  The expected value is the exact number of seconds
     * (including fractional nanoseconds) represented by the source object.
     */
//     @ParameterizedTest(name = "{index}: toDouble({0}) = {1}")
//     @MethodSource("validConversionProvider")
//     void toDouble_validConversions(Object from, double expected) {
//         // WHEN
//         double result = TimestampConversions.toDouble(from, converter);
//         // THEN
//         assertEquals(expected, result, 1e-12, () -> "Conversion of " + from.getClass().getSimpleName() + " should yield " + expected);
//     }

//     @Test
//     void toDouble_nullFromAndConverter_throwsNPE() {
//         // GIVEN
//         Object from = null;
//         Converter conv = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> TimestampConversions.toDouble(from, conv), "Both arguments null should trigger NullPointerException");
//     }

//     @ParameterizedTest(name = "{index}: toDouble({0}) throws IAE")
//     @MethodSource("unsupportedTypeProvider")
//     void toDouble_unsupportedTypes_throwIllegalArgumentException(Object from) {
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toDouble(from, converter), () -> "Unsupported type " + from.getClass().getSimpleName() + " should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{index}: toDouble({0}) throws {1}")
//     @MethodSource("invalidStringProvider")
//     void toDouble_invalidStringFormats_throwException(String input, Class<? extends Throwable> expectedException) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> TimestampConversions.toDouble(input, converter), () -> "Input string \"" + input + "\" should throw " + expectedException.getSimpleName());
//     }

//     @ParameterizedTest(name = "{index}: toDouble({0}) with null converter throws IAE")
//     @MethodSource("nullConverterProvider")
//     void toDouble_nullConverterForComplexTypes_throwIllegalArgumentException(Object from) {
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> TimestampConversions.toDouble(from, null), () -> "Conversion of " + from.getClass().getSimpleName() + " without a Converter should fail");
//     }
}