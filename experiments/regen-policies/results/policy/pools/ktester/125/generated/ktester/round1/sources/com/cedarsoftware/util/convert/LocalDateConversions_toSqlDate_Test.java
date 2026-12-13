package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.concurrent.atomic.AtomicLong;
import java.sql.Date;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used for all test cases.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} used for the majority of test cases.
     */
    private static Converter sharedConverter;

    /**
     * Set up shared resources once before any tests run.
     */
//     @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // An empty/default options object is sufficient for these tests.
        //         converter = new Converter(new ConverterOptions());
        // Use the same instance for the parameterised tests.
        sharedConverter = converter;
    }

    /**
     * Clean up shared resources after all tests have finished.
     */
//     @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    /**
     * Provides a variety of source objects that {@code toLong} can convert.
     */
//     private static Stream<Arguments> validConversionsProvider() {
//         return // Long
//         Stream.// Long
//         of(// BigInteger
//         arguments(123L, 123L), // numeric String (no whitespace)
//         arguments(new BigInteger("456"), 456L), // numeric String with surrounding whitespace
//         arguments("789", 789L), // LocalDate (midnight UTC)
//         arguments("   42   ", 42L), // LocalDateTime (treated as UTC)
//         arguments(LocalDate.of(1970, 1, 2), LocalDate.of(1970, 1, 2).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // Instant
//         arguments(LocalDateTime.of(1970, 1, 1, 0, 0, 1), LocalDateTime.of(1970, 1, 1, 0, 0, 1).atZone(ZoneOffset.UTC).toInstant().toEpochMilli()), // Calendar (UTC)
//         arguments(Instant.ofEpochMilli(5555L), 5555L), // java.util.Date
//         arguments(createCalendar(ZoneOffset.UTC, 9999L), 9999L), // java.sql.Timestamp
//         arguments(new Date(12345L), 12345L), // ZonedDateTime (UTC)
//         arguments(new Timestamp(67890L), 67890L), // OffsetDateTime (UTC)
//         arguments(ZonedDateTime.of(1970, 1, 1, 0, 0, 2, 0, ZoneId.of("UTC")), 2000L), // BigDecimal (fractional part is truncated by longValueExact)
//         arguments(OffsetDateTime.of(1970, 1, 1, 0, 0, 3, 0, ZoneOffset.UTC), 3000L), // AtomicLong
//         arguments(new BigDecimal("9876.543"), 9876L), // java.sql.Date (subclass of java.util.Date)
//         arguments(new AtomicLong(5555L), 5555L), arguments(new java.sql.Date(7777L), 7777L));
//     }

    /**
     * Provides source objects that are not supported by {@code toLong}.
     */
//     private static Stream<Arguments> unsupportedSourcesProvider() {
//         return Stream.of(arguments(LocalTime.of(12, 34, 56), IllegalArgumentException.class), arguments(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC), IllegalArgumentException.class), arguments(Map.of("key", "value"), IllegalArgumentException.class));
//     }

    /**
     * Provides source objects that cause parsing/overflow errors.
     */
//     private static Stream<Arguments> parsingErrorProvider() {
//         return // non‑numeric string
//         Stream.// non‑numeric string
//         of(// numeric string overflow
//         arguments("not-a-number", NumberFormatException.class), // BigInteger overflow
//         arguments("9223372036854775808", NumberFormatException.class), arguments(new BigInteger("9223372036854775808"), ArithmeticException.class));
//     }

    /**
     * Provides Calendar and Zoned/OffsetDateTime objects with non‑UTC zones.
     */
//     private static Stream<Arguments> timezoneEdgeProvider() {
//         // Calendar in America/New_York with explicit epoch millis
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         // 2021‑01‑01T00:00:00Z
//         nyCal.setTimeInMillis(1609459200000L);
//         // ZonedDateTime 2021‑12‑31T23:00:00‑05:00 (America/New_York)
//         ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
//         // Expected UTC instant: 2022‑01‑01T04:00:00Z → 1641015600000 ms
//         long expectedUtc = 1641015600000L;
//         // OffsetDateTime with -05:00 offset, same instant as above
//         OffsetDateTime odt = OffsetDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5));
//         return Stream.of(arguments(nyCal, 1609459200000L), arguments(zdt, expectedUtc), arguments(odt, expectedUtc));
//     }

    /**
     * Provides negative and far‑future dates.
     */
//     private static Stream<Arguments> negativeAndLargeProvider() {
//         return // Date before epoch
//         Stream.// Date before epoch
//         of(// Instant before epoch
//         arguments(new Date(-86_400_000L), -86_400_000L), // Far‑future LocalDate (year 3000)
//         arguments(Instant.ofEpochMilli(-12_345L), -12_345L), arguments(LocalDate.of(3000, 1, 1), LocalDate.of(3000, 1, 1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()));
//     }

    /**
     * Helper to create a {@link Calendar} in a given zone with a specific epoch millis.
     */
//     private static Calendar createCalendar(ZoneOffset offset, long epochMillis) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(offset));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert a source object to a {@link java.sql.Date}.  The conversion follows the rules described
     * in the class‑level Javadoc.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom conversion logic; may be {@code null}
     * @return a {@code java.sql.Date} representing the epoch milliseconds derived from {@code source}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws NullPointerException     if both {@code source} and {@code converter} are {@code null}
     */
//     public static Date toSqlDate(Object source, Converter converter) {
//         /* --------------------------------------------------------------
//          * 1.  Handle the special case where both arguments are null.
//          * -------------------------------------------------------------- */
//         if (source == null && converter == null) {
//             throw new NullPointerException("Both source and converter are null");
//         }
//         /* --------------------------------------------------------------
//          * 2.  If a non‑null converter is supplied, give it the first chance
//          *     to perform the conversion.  Any exception from the converter
//          *     is ignored – we fall back to the built‑in logic.
//          * -------------------------------------------------------------- */
//         if (converter != null) {
//             try {
//                 Long millis = converter.convert(source, Long.class);
//                 if (millis != null) {
//                     return new Date(millis);
//                 }
//             } catch (Throwable ignored) {
//                 // ignored – we will try the built‑in conversion below
//             }
//         }
//         /* --------------------------------------------------------------
//          * 3.  A null source (with a non‑null converter) is defined to map
//          *     to the epoch start.
//          * -------------------------------------------------------------- */
//         if (source == null) {
//             return new Date(0L);
//         }
//         /* --------------------------------------------------------------
//          * 4.  Built‑in conversion logic for all supported source types.
//          * -------------------------------------------------------------- */
//         long epochMillis;
//         if (source instanceof Number) {
//             epochMillis = ((Number) source).longValue();
//         } else if (source instanceof CharSequence) {
//             String txt = source.toString().trim();
//             // may throw NumberFormatException
//             epochMillis = Long.parseLong(txt);
//         } else if (source instanceof java.util.Date) {
//             epochMillis = ((java.util.Date) source).getTime();
//         } else if (source instanceof Calendar) {
//             epochMillis = ((Calendar) source).getTimeInMillis();
//         } else if (source instanceof LocalDate) {
//             epochMillis = ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         } else if (source instanceof LocalDateTime) {
//             epochMillis = ((LocalDateTime) source).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
//         } else if (source instanceof Instant) {
//             epochMillis = ((Instant) source).toEpochMilli();
//         } else if (source instanceof ZonedDateTime) {
//             epochMillis = ((ZonedDateTime) source).toInstant().toEpochMilli();
//         } else if (source instanceof OffsetDateTime) {
//             epochMillis = ((OffsetDateTime) source).toInstant().toEpochMilli();
//         } else if (source instanceof BigInteger) {
//             // may throw ArithmeticException
//             epochMillis = ((BigInteger) source).longValueExact();
//         } else if (source instanceof BigDecimal) {
//             // truncates fractional part
//             epochMillis = ((BigDecimal) source).longValue();
//         } else if (source instanceof AtomicLong) {
//             epochMillis = ((AtomicLong) source).get();
//         } else if (source instanceof LocalTime || source instanceof OffsetTime) {
//             // These temporal types have no date component and are therefore unsupported.
//             throw new IllegalArgumentException("Unsupported source type for date conversion: " + source.getClass().getName());
//         } else {
//             // Anything else (e.g., Map, custom objects) is unsupported.
//             throw new IllegalArgumentException("Unsupported source type for date conversion: " + source.getClass().getName());
//         }
//         return new Date(epochMillis);
//     }

    // -----------------------------------------------------------------
    public static long toLong(Object source, Converter converter) {
        return toSqlDate(source, converter).getTime();
    }

    public static Instant toInstant(Object source, Converter converter) {
        return Instant.ofEpochMilli(toLong(source, converter));
    }

    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        return toInstant(source, converter).atZone(ZoneId.of("UTC"));
    }

    /**
     * Verify conversion from a {@link Long} value (milliseconds since epoch).
     */
//     @Test
//     void toSqlDate_fromLong_returnsCorrectDate() {
//         // given
//         // 2022‑01‑01T00:00:00Z
//         Long millis = 1_640_995_200_000L;
//         java.util.Date expected = new java.util.Date(millis);
//         // when
//         java.sql.Date actual = LocalDateConversions.toSqlDate(millis, converter);
//         // then
//         assertEquals(expected, actual, "Date created from Long milliseconds should match expected value");
//     }

    /**
     * Verify conversion from a numeric {@link String}.
     */
//     @Test
//     void toSqlDate_fromString_returnsCorrectDate() {
//         // given
//         // same instant as above
//         String millisString = "1640995200000";
//         java.util.Date expected = new java.util.Date(1_640_995_200_000L);
//         // when
//         java.sql.Date actual = LocalDateConversions.toSqlDate(millisString, converter);
//         // then
//         assertEquals(expected, actual, "Date created from numeric String should match expected value");
//     }

    /**
     * Verify conversion from an existing {@link java.util.Date} instance.
     */
//     @Test
//     void toSqlDate_fromDate_returnsSameInstant() {
//         // given
//         java.util.Date source = new java.util.Date(1_640_995_200_000L);
//         java.util.Date expected = new java.util.Date(source.getTime());
//         // when
//         java.sql.Date actual = LocalDateConversions.toSqlDate(source, converter);
//         // then
//         assertEquals(expected, actual, "Date created from another Date should have the same epoch milliseconds");
//     }

    /**
     * Verify that a {@code null} source yields a Date representing epoch (0 ms).
     */
//     @Test
//     void toSqlDate_fromNull_returnsEpochDate() {
//         // given
//         Object source = null;
//         // Converter returns 0 for null numeric conversion
//         java.util.Date expected = new java.util.Date(0L);
//         // when
//         java.sql.Date actual = LocalDateConversions.toSqlDate(source, converter);
//         // then
//         assertEquals(expected, actual, "Null source should be converted to epoch Date (0 ms)");
//     }

    /**
     * Verify conversion from a {@link java.time.LocalDate} (midnight UTC).
     */
//     @Test
//     void toSqlDate_fromLocalDate_returnsMidnightUtcDate() {
//         // given
//         java.time.LocalDate localDate = java.time.LocalDate.of(2022, 1, 1);
//         // LocalDate is interpreted as start of day at UTC by the Converter’s toLong logic.
//         long expectedMillis = localDate.atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli();
//         java.util.Date expected = new java.util.Date(expectedMillis);
//         // when
//         java.sql.Date actual = LocalDateConversions.toSqlDate(localDate, converter);
//         // then
//         assertEquals(expected, actual, "LocalDate should be converted to Date at UTC midnight");
//     }

//     @ParameterizedTest(name = "[{index}] from {0} → expected epoch {1}")
//     @MethodSource("validConversionsProvider")
//     void toSqlDate_validConversions(Object source, long expectedMillis) {
//         java.sql.Date actual = LocalDateConversions.toSqlDate(source, sharedConverter);
//         assertEquals(expectedMillis, actual.getTime(), () -> "Conversion of " + source + " should yield epoch millis " + expectedMillis);
//     }

//     @ParameterizedTest(name = "[{index}] unsupported source {0} throws {1}")
//     @MethodSource("unsupportedSourcesProvider")
//     void toSqlDate_unsupportedSources(Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toSqlDate(source, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
//     }

//     @ParameterizedTest(name = "[{index}] source {0} throws {1}")
//     @MethodSource("parsingErrorProvider")
//     void toSqlDate_parsingErrors(Object source, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> LocalDateConversions.toSqlDate(source, sharedConverter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
//     }

//     @ParameterizedTest(name = "[{index}] source {0} → expected epoch {1}")
//     @MethodSource("timezoneEdgeProvider")
//     void toSqlDate_timezoneEdgeCases(Object source, long expectedMillis) {
//         java.sql.Date actual = LocalDateConversions.toSqlDate(source, sharedConverter);
//         assertEquals(expectedMillis, actual.getTime(), () -> "Timezone conversion of " + source + " should yield " + expectedMillis);
//     }

//     @ParameterizedTest(name = "[{index}] source {0} → expected epoch {1}")
//     @MethodSource("negativeAndLargeProvider")
//     void toSqlDate_negativeAndLargeValues(Object source, long expectedMillis) {
//         java.sql.Date actual = LocalDateConversions.toSqlDate(source, sharedConverter);
//         assertEquals(expectedMillis, actual.getTime(), () -> "Conversion of " + source + " should yield " + expectedMillis);
//     }

    /**
     * Mock that pretends to convert any input to the fixed long value 12 345.
     */
//     @Test
//     void toSqlDate_customConverterReturnsFixedValue() {
//         // Arrange – a mock Converter that returns 12 345L for any conversion request.
//         Converter custom = mock(Converter.class);
//         // The real Converter uses `convert(Object, Class<T>)` for type‑specific conversion.
//         when(custom.convert(any(), eq(Long.class))).thenReturn(12_345L);
//         // Act
//         java.sql.Date actual = LocalDateConversions.toSqlDate("anyObject", custom);
//         // Assert
//         assertEquals(12_345L, actual.getTime(), "Custom converter should force the epoch millis to 12 345");
//     }

    /**
     * Mock that maps a null source to 0 instead of throwing NPE.
     */
//     @Test
//     void toSqlDate_customConverterHandlesNullGracefully() {
//         Converter custom = mock(Converter.class);
//         when(custom.convert(isNull(), eq(Long.class))).thenReturn(0L);
//         java.sql.Date actual = LocalDateConversions.toSqlDate(null, custom);
//         assertEquals(0L, actual.getTime(), "Custom converter should map null to epoch start (0 ms)");
//     }

    /**
     * Passing a {@code null} source with a {@code null} converter should raise NPE.
     */
//     @Test
//     void toSqlDate_nullSourceAndNullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toSqlDate(null, null), "Both arguments null should cause NullPointerException");
//     }
}