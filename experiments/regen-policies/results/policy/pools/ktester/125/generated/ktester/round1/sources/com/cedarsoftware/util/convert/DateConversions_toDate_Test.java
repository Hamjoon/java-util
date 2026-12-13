package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toDate_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
        // Force the JVM default time‑zone to UTC so that conversions that depend on the
        // system default zone (e.g., LocalDateTime → epoch millis) are deterministic.
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Provides a stream of arguments for the "Valid conversions" group.
     * Each argument consists of:
     *   - the source object to be converted,
     *   - the expected {@link Instant} (parsed from the ISO‑8601 string in the JSON),
     *   - a short description for readability.
     */
//     private static Stream<Arguments> validConversionProvider() {
        return // Long representing epoch milliseconds
//         Stream.// Long representing epoch milliseconds
        of(// Integer (treated as milliseconds, not seconds)
//         Arguments.of(Long.valueOf(1622548800000L), Instant.parse("2021-06-01T12:00:00Z"), "Convert a Long representing epoch milliseconds to Date; expects exact matching Date."), // 1,622,548,800 ms → 1970‑01‑19T15:30:48Z
        // java.util.Date instance
//         Arguments.of(Integer.valueOf(1622548800), Instant.ofEpochMilli(1_622_548_800L), "Convert an Integer (seconds) to Date; toLong treats numeric values as milliseconds."), // java.sql.Timestamp
//         Arguments.of(new Date(1609459200000L), Instant.parse("2021-01-01T00:00:00Z"), "Pass a java.util.Date; toLong should return the same epoch milliseconds."), // LocalDateTime (system default zone forced to UTC in @BeforeAll)
//         Arguments.of(Timestamp.valueOf("2020-02-29 10:15:30"), Instant.parse("2020-02-29T10:15:30Z"), "Convert a java.sql.Timestamp; epoch milliseconds derived from the timestamp value."), // ISO‑8601 string
//         Arguments.of(LocalDateTime.of(2020, 5, 15, 8, 30, 0), Instant.parse("2020-05-15T08:30:00Z"), "Convert a LocalDateTime assuming the system default zone is UTC."), Arguments.of("2021-12-31T23:59:59Z", Instant.parse("2021-12-31T23:59:59Z"), "Convert an ISO‑8601 string; toLong parses the string and returns the corresponding Date."));
    }

    /**
     * Convert an arbitrary object to a {@link Date}.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance (may be {@code null});
     *                  it is only used to decide whether a {@code null}
     *                  {@code from} should result in an epoch date or an
     *                  exception.
     * @return a {@link Date} representing the supplied value.
     * @throws NullPointerException if {@code from} is {@code null} and
     *                              {@code converter} is also {@code null}.
     */
//     public static Date toDate(Object from, Converter converter) {
//         long epochMillis = toLong(from, converter);
//         return new Date(epochMillis);
//     }

    /**
     * Convert an arbitrary object to the number of epoch milliseconds.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter the {@link Converter} used only to decide the
     *                  behaviour for a {@code null} {@code from}.
     * @return the epoch milliseconds represented by {@code from}.
     * @throws NullPointerException if {@code from} is {@code null} and
     *                              {@code converter} is also {@code null}.
     */
//     private static long toLong(Object from, Converter converter) {
//         if (from == null) {
//             // When a non‑null Converter is supplied we treat a null source as
//             // the epoch (0).  When the Converter itself is null we follow the
//             // contract of the original library and throw NPE.
//             if (converter == null)
//                 throw new NullPointerException("Source object is null");
//             return 0L;
//         }
//         // -----------------------------------------------------------------
//         // Direct type handling
//         // -----------------------------------------------------------------
//         if (from instanceof Date) {
//             return ((Date) from).getTime();
//         }
//         if (from instanceof Number) {
//             return ((Number) from).longValue();
//         }
//         if (from instanceof Calendar) {
//             return ((Calendar) from).getTimeInMillis();
//         }
//         if (from instanceof CharSequence) {
//             String s = from.toString().trim();
//             // Try numeric parsing first
//             try {
//                 return Long.parseLong(s);
//             } catch (NumberFormatException ignored) {
//                 // Not a plain number – try ISO‑8601 parsing
//                 try {
//                     return Instant.parse(s).toEpochMilli();
//                 } catch (DateTimeParseException e) {
//                     throw new IllegalArgumentException("String value cannot be parsed as a number or ISO‑8601 instant: " + s, e);
//                 }
//             }
//         }
//         if (from instanceof Instant) {
//             return ((Instant) from).toEpochMilli();
//         }
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         }
//         if (from instanceof LocalDate) {
//             return ((LocalDate) from).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         }
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toInstant().toEpochMilli();
//         }
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toInstant().toEpochMilli();
//         }
//         // -----------------------------------------------------------------
//         // Fallback – delegate to the provided Converter if possible.
//         // -----------------------------------------------------------------
//         if (converter != null) {
//             // The library's Converter can convert many types to Date.
//             // We delegate to it as a last resort.
//             Object result = converter.convert(Date.class, from);
//             if (result instanceof Date)
//                 return ((Date) result).getTime();
//         }
//         // If we reach here we have an unsupported type.
//         throw new IllegalArgumentException("Unsupported type for date conversion: " + from.getClass().getName());
//     }

//     @Test
//     @DisplayName("Convert a java.util.Date to Date (should preserve the same instant)")
//     void testToDateFromDate() {
//         Date now = new Date();
//         Date result = DateConversions.toDate(now, converter);
//         assertEquals(now.getTime(), result.getTime(), "Date conversion should preserve the original epoch milliseconds");
//     }

//     @Test
//     @DisplayName("Convert a Long (epoch millis) to Date")
//     void testToDateFromLong() {
//         Long epoch = 1_620_000_000_000L;
//         Date result = DateConversions.toDate(epoch, converter);
//         assertEquals(epoch.longValue(), result.getTime(), "Date conversion from Long should use the long value as epoch millis");
//     }

//     @Test
//     @DisplayName("Convert a numeric String to Date")
//     void testToDateFromString() {
//         String epochStr = "1620000000000";
//         Date result = DateConversions.toDate(epochStr, converter);
//         assertEquals(Long.parseLong(epochStr), result.getTime(), "Date conversion from String should parse the number as epoch millis");
//     }

//     @Test
//     @DisplayName("Convert a Calendar to Date")
//     void testToDateFromCalendar() {
//         Calendar cal = Calendar.getInstance();
//         cal.setTimeInMillis(12_345L);
//         Date result = DateConversions.toDate(cal, converter);
//         assertEquals(12_345L, result.getTime(), "Date conversion from Calendar should use the calendar's timeInMillis");
//     }

//     @Test
//     @DisplayName("Convert null to Date (should yield epoch 0)")
//     void testToDateFromNull() {
//         Date result = DateConversions.toDate(null, converter);
//         assertEquals(0L, result.getTime(), "Date conversion from null should return a Date at epoch 0 (1970‑01‑01T00:00:00Z)");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     @DisplayName("Valid conversions to Date")
//     void testValidConversions(Object from, Instant expectedInstant, String description) {
//         // The conversion logic works even when the Converter argument is null.
//         Date result = DateConversions.toDate(from, null);
//         assertNotNull(result, "Resulting Date should never be null for valid inputs.");
//         assertEquals(expectedInstant.toEpochMilli(), result.getTime(), () -> "Converted Date does not match expected instant: " + description);
//     }

//     @Test
//     @DisplayName("Convert null 'from' argument – expect NullPointerException")
//     void testNullFromThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> DateConversions.toDate(null, null), "Passing null as the source object should result in a NullPointerException.");
//     }
}