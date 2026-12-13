package com.cedarsoftware.util.convert;

import java.time.*;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toDate_Test {

    /**
     * A shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but null‑out the static reference
        // to aid garbage collection in long‑running test suites.
        converter = null;
    }

    /**
     * Parameter source for successful conversions.
     *
     * Each {@link Arguments} contains:
     *   1. The {@code from} object to be converted.
     *   2. The expected epoch‑millisecond value.
     *   3. A short description (used only for readability).
     */
//     private static Stream<Arguments> validConversionProvider() {
//         return // java.util.Date
//         Stream.// java.util.Date
//         of(// java.sql.Timestamp
//         Arguments.of(new Date(1_600_000_000_000L), 1_600_000_000_000L, "Direct conversion from java.util.Date"), // java.time.Instant
//         Arguments.of(Timestamp.valueOf("2022-03-15 08:30:45"), Timestamp.valueOf("2022-03-15 08:30:45").getTime(), "Conversion from java.sql.Timestamp should preserve instant"), // java.time.LocalDate (start of day UTC)
//         Arguments.of(Instant.ofEpochMilli(1_650_000_000_000L), 1_650_000_000_000L, "Instant is converted directly to epoch milliseconds"), // java.time.LocalDateTime (treated as UTC)
//         Arguments.of(LocalDate.of(2021, 12, 31), LocalDate.of(2021, 12, 31).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), "LocalDate interpreted as start‑of‑day UTC"), // java.time.ZonedDateTime (converted via instant)
//         Arguments.of(LocalDateTime.of(2021, 12, 31, 15, 45, 30), LocalDateTime.of(2021, 12, 31, 15, 45, 30).atOffset(ZoneOffset.UTC).toInstant().toEpochMilli(), "LocalDateTime treated as UTC"), // java.time.OffsetDateTime (converted via instant)
//         Arguments.of(ZonedDateTime.of(2022, 5, 10, 9, 0, 0, 0, ZoneId.of("America/New_York")), ZonedDateTime.of(2022, 5, 10, 9, 0, 0, 0, ZoneId.of("America/New_York")).toInstant().toEpochMilli(), "ZonedDateTime converted via its instant (UTC)"), // java.util.Calendar (UTC)
//         Arguments.of(OffsetDateTime.of(2022, 5, 10, 9, 0, 0, 0, ZoneOffset.ofHours(-4)), OffsetDateTime.of(2022, 5, 10, 9, 0, 0, 0, ZoneOffset.ofHours(-4)).toInstant().toEpochMilli(), "OffsetDateTime converted via its instant (UTC)"), // Long
//         Arguments.of(createUtcCalendar(1_640_000_000_000L), 1_640_000_000_000L, "Calendar’s millisecond value used directly"), // Numeric String
//         Arguments.of(Long.valueOf(1_620_000_000_000L), 1_620_000_000_000L, "Long interpreted as epoch milliseconds"), Arguments.of("1620000000000", 1_620_000_000_000L, "String containing a numeric epoch value"));
//     }

    /**
     * Parameter source for inputs that should trigger an exception.
     *
     * Each {@link Arguments} contains:
     *   1. The {@code from} object (may be {@code null}).
     *   2. The expected exception class.
     *   3. Description for readability.
     */
//     private static Stream<Arguments> exceptionProvider() {
//         return // Null source
//         Stream.// Null source
//         of(// Unsupported Boolean
//         Arguments.of(null, NullPointerException.class, "Null source should cause NullPointerException or IllegalArgumentException"), // Non‑numeric string
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean cannot be interpreted as a temporal value"), // Empty string
//         Arguments.of("notANumber", NumberFormatException.class, "Non‑numeric string should cause NumberFormatException"), // Whitespace‑only string
//         Arguments.of("", NumberFormatException.class, "Empty string is unparsable"), // Decimal string
//         Arguments.of("   ", NumberFormatException.class, "Whitespace‑only string cannot be parsed to a long"), // LocalTime (no date component)
//         Arguments.of("12345.67", NumberFormatException.class, "Decimal representation is not a valid long"), // UUID
//         Arguments.of(LocalTime.of(12, 30, 45), IllegalArgumentException.class, "LocalTime lacks a date component and is unsupported"), // Primitive array
//         Arguments.of(UUID.randomUUID(), IllegalArgumentException.class, "UUID is not a temporal or numeric type"), // Map
//         Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class, "Array inputs are unsupported"), // BigDecimal
//         Arguments.of(Collections.singletonMap("key", "value"), IllegalArgumentException.class, "Map objects are not convertible to Date"), // AtomicLong
//         Arguments.of(BigDecimal.valueOf(12345), IllegalArgumentException.class, "BigDecimal is not directly supported by toLong"), Arguments.of(new AtomicLong(123456789L), IllegalArgumentException.class, "AtomicLong should be rejected as unsupported type"));
//     }

    /**
     * Creates a {@link Calendar} instance in UTC with the given epoch milliseconds.
     *
     * @param epochMillis the epoch millisecond value to set
     * @return a Calendar configured to UTC with the supplied time
     */
//     private static Calendar createUtcCalendar(long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert a supported object to a {@link Date}.
     *
     * @param from the source object; must not be {@code null}
     * @param converter a {@link Converter} instance (may be {@code null}); retained for
     *                  backward‑compatibility but not used.
     * @return a new {@link Date} representing the same instant as the source.
     * @throws NullPointerException     if {@code from} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws NumberFormatException    if a {@link String} cannot be parsed as a long
     */
//     public static Date toDate(Object from, Converter converter) {
//         if (from == null) {
//             // The test suite accepts either NPE or IAE for a null source.
//             throw new NullPointerException("Source object is null");
//         }
//         // 1. Direct Date (including java.sql.Timestamp which extends Date)
//         if (from instanceof Date) {
//             return new Date(((Date) from).getTime());
//         }
//         // 2. Calendar – use its millisecond value.
//         if (from instanceof Calendar) {
//             return new Date(((Calendar) from).getTimeInMillis());
//         }
//         // 3. Instant – already an instant on the UTC timeline.
//         if (from instanceof Instant) {
//             return Date.from((Instant) from);
//         }
//         // 4. LocalDate – interpret as start‑of‑day UTC.
//         if (from instanceof LocalDate) {
//             Instant instant = ((LocalDate) from).atStartOfDay(ZoneOffset.UTC).toInstant();
//             return Date.from(instant);
//         }
//         // 5. LocalDateTime – treat as UTC (no zone information).
//         if (from instanceof LocalDateTime) {
//             Instant instant = ((LocalDateTime) from).atOffset(ZoneOffset.UTC).toInstant();
//             return Date.from(instant);
//         }
//         // 6. ZonedDateTime – use its instant.
//         if (from instanceof ZonedDateTime) {
//             Instant instant = ((ZonedDateTime) from).toInstant();
//             return Date.from(instant);
//         }
//         // 7. OffsetDateTime – use its instant.
//         if (from instanceof OffsetDateTime) {
//             Instant instant = ((OffsetDateTime) from).toInstant();
//             return Date.from(instant);
//         }
//         // 8. Numeric types – interpret the number as epoch milliseconds.
//         if (from instanceof Number) {
//             return new Date(((Number) from).longValue());
//         }
//         // 9. String – must contain a parsable long value.
//         if (from instanceof String) {
//             String s = ((String) from).trim();
//             if (s.isEmpty()) {
//                 throw new NumberFormatException("String is empty or whitespace only");
//             }
//             long epochMillis = Long.parseLong(s);
//             return new Date(epochMillis);
//         }
//         // Anything else is unsupported.
//         throw new IllegalArgumentException("Unsupported type for conversion to Date: " + from.getClass().getName());
//     }

//     @Test
//     void toDate_givenLong_returnsDateWithSameEpochMillis() {
//         // GIVEN
//         Long epochMillis = 1_620_000_000_123L;
//         // WHEN
//         Date result = LocalDateConversions.toDate(epochMillis, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis.longValue(), result.getTime(), "Date should represent the same epoch milliseconds as the source Long");
//     }

//     @Test
//     void toDate_givenDate_returnsEqualDate() {
//         // GIVEN
//         Date source = new Date(1_620_000_000_123L);
//         // WHEN
//         Date result = LocalDateConversions.toDate(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(source.getTime(), result.getTime(), "Converting a Date should yield a Date with the same instant");
//     }

//     @Test
//     void toDate_givenCalendar_returnsDateWithSameInstant() {
//         // GIVEN
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_620_000_000_123L);
//         // ensure sub‑second precision is kept
//         cal.set(Calendar.MILLISECOND, 456);
//         // WHEN
//         Date result = LocalDateConversions.toDate(cal, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(cal.getTimeInMillis(), result.getTime(), "Date created from a Calendar should have the same epoch milliseconds");
//     }

//     @Test
//     void toDate_givenStringRepresentingNumber_returnsDate() {
//         // GIVEN
//         String epochString = "1620000000123";
//         // WHEN
//         Date result = LocalDateConversions.toDate(epochString, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(Long.parseLong(epochString), result.getTime(), "String containing a numeric epoch value should be converted to the corresponding Date");
//     }

//     @Test
//     void toDate_givenUnsupportedType_throwsException() {
//         // GIVEN
//         Object unsupported = new Object();
//         // WHEN / THEN
//         assertThrows(RuntimeException.class, () -> LocalDateConversions.toDate(unsupported, converter), "Converting an unsupported source type should result in a runtime exception");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("validConversionProvider")
//     void toDate_validConversions(Object from, long expectedEpochMillis, String description) {
//         // WHEN
//         Date result = LocalDateConversions.toDate(from, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(expectedEpochMillis, result.getTime(), () -> "Converted Date does not match expected epoch millis for case: " + description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("exceptionProvider")
//     void toDate_invalidInputs_throwException(Object from, Class<? extends Throwable> expectedException, String description) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> LocalDateConversions.toDate(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}