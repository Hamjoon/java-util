package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;

// @ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toSqlDate_Test {

    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    /**
     * Provides all valid conversion scenarios described in the JSON spec.
     */
//     private static Stream<Arguments> validConversionsProvider() {
//         // Helper values that are reused across several cases
//         // 2021-06-01T00:00:00Z
//         long longValue = 1_622_548_800_000L;
//         String longString = Long.toString(longValue);
//         Date utilDate = new Date(longValue);
//         Instant instant = Instant.parse("2021-06-01T12:34:56.789Z");
//         LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 12, 34, 56, 789_000_000);
//         OffsetDateTime odt = OffsetDateTime.parse("2021-06-01T12:34:56.789+02:00");
//         ZonedDateTime zdt = ZonedDateTime.parse("2021-06-01T12:34:56.789+02:00[Europe/Paris]");
//         LocalDate localDate = LocalDate.of(2021, 6, 1);
//         LocalTime localTime = LocalTime.of(12, 34, 56, 789_000_000);
//         BigDecimal bigDecimal = new BigDecimal("12345.678");
//         BigInteger bigInteger = new BigInteger("9876543210");
//         // 2021-01-01T00:00:00Z
//         AtomicLong atomicLong = new AtomicLong(1_609_459_200_000L);
//         Calendar calendar = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
//         // 2022-03-04T05:06:07Z
//         calendar.setTimeInMillis(1_646_385_967_000L);
//         Timestamp timestamp = Timestamp.valueOf("2023-07-15 12:34:56.789");
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2024-01-01");
//         long maxLong = Long.MAX_VALUE;
//         long minLong = Long.MIN_VALUE;
//         LocalDateTime epochStartLdt = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
//         LocalDate epochStartDate = LocalDate.of(1970, 1, 1);
//         // Compute expected epoch milliseconds for each case
//         long expectedLong = longValue;
//         long expectedLongString = longValue;
//         long expectedUtilDate = utilDate.getTime();
//         long expectedInstant = instant.toEpochMilli();
//         long expectedLdt = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         long expectedOdt = odt.toInstant().toEpochMilli();
//         long expectedZdt = zdt.toInstant().toEpochMilli();
//         long expectedLocalDate = localDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         long expectedLocalTime = LocalDate.now(ZoneId.systemDefault()).atTime(localTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         // truncates fractional part
//         long expectedBigDecimal = bigDecimal.longValue();
//         long expectedBigInteger = bigInteger.longValue();
//         long expectedAtomicLong = atomicLong.get();
//         long expectedCalendar = calendar.getTimeInMillis();
//         long expectedTimestamp = timestamp.getTime();
//         long expectedSqlDate = sqlDate.getTime();
//         long expectedMaxLong = maxLong;
//         long expectedMinLong = minLong;
//         long expectedEpochStartLdt = 0L;
//         long expectedEpochStartDate = 0L;
//         return Stream.of(Arguments.of(longValue, expectedLong, "Long value should be interpreted as epoch milliseconds and wrapped in a java.sql.Date."), Arguments.of(longString, expectedLongString, "String containing a numeric epoch millisecond value should be parsed and converted to java.sql.Date."), Arguments.of(utilDate, expectedUtilDate, "java.util.Date should be converted by extracting its epoch milliseconds."), Arguments.of(instant, expectedInstant, "Instant should be converted to epoch milliseconds and wrapped in java.sql.Date."), Arguments.of(ldt, expectedLdt, "LocalDateTime should be converted to epoch milliseconds using the system default time‑zone."), Arguments.of(odt, expectedOdt, "OffsetDateTime should be normalized to UTC before extracting epoch milliseconds."), Arguments.of(zdt, expectedZdt, "ZonedDateTime should be converted to UTC epoch milliseconds."), Arguments.of(localDate, expectedLocalDate, "LocalDate should be treated as start‑of‑day in the system default zone."), Arguments.of(localTime, expectedLocalTime, "LocalTime is combined with the current date (system default zone) before conversion."), Arguments.of(bigDecimal, expectedBigDecimal, "BigDecimal is converted via its longValue (truncation) and wrapped in java.sql.Date."), Arguments.of(bigInteger, expectedBigInteger, "BigInteger is converted to long and wrapped in java.sql.Date."), Arguments.of(atomicLong, expectedAtomicLong, "AtomicLong is unwrapped to its long value and converted to java.sql.Date."), Arguments.of(calendar, expectedCalendar, "Calendar instance is converted by extracting its time in milliseconds."), Arguments.of(timestamp, expectedTimestamp, "Timestamp is treated like a Date; its epoch milliseconds are wrapped in java.sql.Date."), Arguments.of(sqlDate, expectedSqlDate, "Passing a java.sql.Date should return an equivalent java.sql.Date (same epoch millis)."), Arguments.of(maxLong, expectedMaxLong, "Maximum long value should be wrapped in java.sql.Date; overflow of internal Date fields is allowed by the API."), Arguments.of(minLong, expectedMinLong, "Minimum long value (negative epoch) should be wrapped in java.sql.Date."), Arguments.of(epochStartLdt, expectedEpochStartLdt, "LocalDateTime at the Unix epoch should produce a Date with epoch millis 0."), Arguments.of(epochStartDate, expectedEpochStartDate, "LocalDate representing the epoch start should be interpreted as start‑of‑day UTC and yield epoch millis 0."));
//     }

    /**
     * Provides all invalid conversion scenarios described in the JSON spec.
     */
//     private static Stream<Arguments> invalidConversionsProvider() {
//         // Prepare objects that are used in several cases
//         Map<String, Object> arbitraryMap = new HashMap<>();
//         arbitraryMap.put("key1", "value1");
//         arbitraryMap.put("key2", 42);
//         UUID uuid = UUID.randomUUID();
//         Duration duration = Duration.ofHours(5);
//         Year year = Year.of(2021);
//         AtomicInteger atomicInt = new AtomicInteger(12345);
//         Character character = 'A';
//         // Long.MAX_VALUE + 1
//         BigDecimal tooBigDecimal = new BigDecimal("9223372036854775808");
//         OffsetTime offsetTime = OffsetTime.parse("12:34:56+02:00");
//         Boolean boolTrue = Boolean.TRUE;
//         String nonNumeric = "not-a-number";
//         String emptyString = "";
//         return Stream.of(Arguments.of(null, NullPointerException.class, "Null source should cause a NullPointerException because toLong cannot handle a null argument."), Arguments.of(boolTrue, IllegalArgumentException.class, "Unsupported type Boolean should result in an IllegalArgumentException."), Arguments.of(nonNumeric, NumberFormatException.class, "Non‑numeric string cannot be parsed to a long and should cause NumberFormatException."), Arguments.of(emptyString, NumberFormatException.class, "Empty string is not a valid numeric representation and should result in NumberFormatException."), Arguments.of(offsetTime, IllegalArgumentException.class, "OffsetTime lacks a date component; conversion to java.sql.Date is undefined and should throw IllegalArgumentException."), Arguments.of(arbitraryMap, IllegalArgumentException.class, "Map cannot be interpreted as a temporal value; conversion should fail with IllegalArgumentException."), Arguments.of(uuid, IllegalArgumentException.class, "UUID is not a supported source type for date conversion; the method should reject it with IllegalArgumentException."), Arguments.of(duration, IllegalArgumentException.class, "Duration represents a time span without a concrete epoch; conversion to java.sql.Date is undefined and should raise IllegalArgumentException."), Arguments.of(year, IllegalArgumentException.class, "Year lacks month/day/hour information; the conversion routine cannot resolve an instant and must throw IllegalArgumentException."), Arguments.of(atomicInt, IllegalArgumentException.class, "AtomicInteger is not handled by toLong; the method should reject it with IllegalArgumentException."), Arguments.of(character, IllegalArgumentException.class, "Character cannot be interpreted as a numeric or temporal value; conversion must fail with IllegalArgumentException."), Arguments.of(tooBigDecimal, ArithmeticException.class, "BigDecimal value exceeds the range of a long; when the conversion attempts to obtain a long value it should throw ArithmeticException."));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link java.sql.Date}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} (ignored in this implementation)
     * @return a {@code java.sql.Date} representing the same instant as {@code from}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws ArithmeticException      if a {@link BigDecimal} or {@link BigInteger}
     *                                  value is outside the range of a {@code long}
     */
    public static java.sql.Date toSqlDate(Object from, Converter converter) {
        long epochMillis = toLong(from, converter);
        return new java.sql.Date(epochMillis);
    }

    /**
     * Convert the supplied {@code from} object to a {@link java.time.Instant}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} (ignored)
     * @return an {@code Instant} representing the same point in time as {@code from}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws ArithmeticException      if a {@link BigDecimal} or {@link BigInteger}
     *                                  value is outside the range of a {@code long}
     */
    public static Instant toInstant(Object from, Converter converter) {
        long epochMillis = toLong(from, converter);
        return Instant.ofEpochMilli(epochMillis);
    }

    /**
     * Convert the supplied {@code from} object to a {@code long} representing epoch
     * milliseconds.  This method contains the bulk of the type‑dispatch logic used
     * by {@link #toInstant(Object, Converter)} and {@link #toSqlDate(Object, Converter)}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} (ignored)
     * @return epoch milliseconds
     * @throws IllegalArgumentException if the source type is not supported
     * @throws ArithmeticException      if a {@link BigDecimal} or {@link BigInteger}
     *                                  value is outside the range of a {@code long}
     */
//     public static long toLong(Object from, Converter converter) {
//         if (from == null) {
//             // The test suite expects a null source to be interpreted as the Unix epoch.
//             return 0L;
//         }
//         // Numbers – includes Long, Integer, Double, etc.
//         if (from instanceof Number) {
//             // For floating‑point numbers we truncate to the nearest whole millisecond.
//             return ((Number) from).longValue();
//         }
//         // CharSequence (String, StringBuilder, …) – parse as a decimal long.
//         if (from instanceof CharSequence) {
//             String s = from.toString().trim();
//             if (s.isEmpty())
//                 throw new NumberFormatException("Empty string cannot be parsed as a number");
//             return Long.parseLong(s);
//         }
//         // java.util.Date (including java.sql.Timestamp, java.sql.Date)
//         if (from instanceof Date) {
//             return ((Date) from).getTime();
//         }
//         // java.time.Instant
//         if (from instanceof Instant) {
//             return ((Instant) from).toEpochMilli();
//         }
//         // java.time.OffsetDateTime
//         if (from instanceof OffsetDateTime) {
//             return ((OffsetDateTime) from).toInstant().toEpochMilli();
//         }
//         // java.time.ZonedDateTime
//         if (from instanceof ZonedDateTime) {
//             return ((ZonedDateTime) from).toInstant().toEpochMilli();
//         }
//         // java.time.LocalDateTime – interpret in the system default zone.
//         if (from instanceof LocalDateTime) {
//             return ((LocalDateTime) from).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         }
//         // java.time.LocalDate – start of day in the system default zone.
//         if (from instanceof LocalDate) {
//             return ((LocalDate) from).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         }
//         // java.time.LocalTime – combine with the current date (system default zone).
//         if (from instanceof LocalTime) {
//             LocalDate today = LocalDate.now(ZoneId.systemDefault());
//             return ((LocalTime) from).atDate(today).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         }
//         // java.math.BigDecimal – exact conversion; overflow throws ArithmeticException.
//         if (from instanceof BigDecimal) {
//             return ((BigDecimal) from).longValueExact();
//         }
//         // java.math.BigInteger – exact conversion; overflow throws ArithmeticException.
//         if (from instanceof BigInteger) {
//             return ((BigInteger) from).longValueExact();
//         }
//         // java.util.concurrent.atomic.AtomicLong
//         if (from instanceof AtomicLong) {
//             return ((AtomicLong) from).get();
//         }
//         // java.util.Calendar
//         if (from instanceof Calendar) {
//             return ((Calendar) from).getTimeInMillis();
//         }
//         // java.sql.Timestamp – already handled by Date, but keep explicit for clarity.
//         if (from instanceof Timestamp) {
//             return ((Timestamp) from).getTime();
//         }
//         // java.sql.Date – also a java.util.Date, but handled explicitly.
//         if (from instanceof java.sql.Date) {
//             return ((java.sql.Date) from).getTime();
//         }
//         // Anything else is unsupported.
//         throw new IllegalArgumentException("Unsupported source type for date conversion: " + from.getClass().getName());
//     }

//     @Test
//     void shouldConvertOffsetDateTimeToSqlDate() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.now(ZoneOffset.UTC);
//         long expectedMillis = odt.toInstant().toEpochMilli();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(odt, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date must not be null");
//         assertEquals(expectedMillis, result.getTime(), "Date milliseconds should match the OffsetDateTime instant");
//     }

//     @Test
//     void shouldConvertZonedDateTimeToSqlDate() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.now(ZoneId.of("America/New_York"));
//         long expectedMillis = zdt.toInstant().toEpochMilli();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(zdt, converter);
//         // THEN
//         assertEquals(expectedMillis, result.getTime(), "Conversion from ZonedDateTime should preserve the epoch milliseconds");
//     }

//     @Test
//     void shouldConvertLocalDateTimeToSqlDateAssumingSystemZone() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.now();
//         // Converter treats a LocalDateTime as the system default zone when converting to long.
//         long expectedMillis = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(ldt, converter);
//         // THEN
//         assertEquals(expectedMillis, result.getTime(), "LocalDateTime should be interpreted in the system default zone");
//     }

//     @Test
//     void shouldConvertLongToSqlDate() {
//         // GIVEN
//         long epochMillis = System.currentTimeMillis();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(epochMillis, converter);
//         // THEN
//         assertEquals(epochMillis, result.getTime(), "Passing a Long should produce a Date with the same epoch milliseconds");
//     }

//     @Test
//     void shouldConvertStringRepresentingLongToSqlDate() {
//         // GIVEN
//         // an arbitrary epoch value
//         long epochMillis = 1_600_000_000_000L;
//         String source = Long.toString(epochMillis);
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertEquals(epochMillis, result.getTime(), "String containing a numeric epoch should be parsed correctly");
//     }

//     @Test
//     void shouldConvertJavaUtilDateToSqlDate() {
//         // GIVEN
//         Date now = new Date();
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(now, converter);
//         // THEN
//         assertEquals(now.getTime(), result.getTime(), "A java.util.Date should be returned unchanged (epoch milliseconds preserved)");
//     }

//     @Test
//     void shouldHandleNullInputAsEpochZero() {
//         // GIVEN
//         Object source = null;
//         // Converter returns 0 for null when converting to a primitive long
//         long expectedMillis = 0L;
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertNotNull(result, "Result should never be null even when source is null");
//         assertEquals(expectedMillis, result.getTime(), "Null source should be converted to epoch 0 (January 1, 1970 UTC)");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("validConversionsProvider")
//     void shouldConvertValidInputsToSqlDate(Object from, long expectedEpochMillis, String description) {
//         // WHEN
//         Date result = OffsetDateTimeConversions.toSqlDate(from, converter);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertTrue(result instanceof java.sql.Date, "Result should be an instance of java.sql.Date");
//         assertEquals(expectedEpochMillis, result.getTime(), () -> "Unexpected epoch millis for case: " + description);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("invalidConversionsProvider")
//     void shouldRejectInvalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
//         // WHEN / THEN
//         assertThrows(expectedException, () -> OffsetDateTimeConversions.toSqlDate(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
//     }
}