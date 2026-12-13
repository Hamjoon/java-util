package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class LocalDateConversions_toLong_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Preserve the original default time‑zone so we can restore it after the suite.
     */
//     private static TimeZone originalDefaultZone;

//     @Mock
    Converter // Mockito mock
    customInstantReturningConverter;

    /**
     * Minimal {@code Converter} contract required for the tests.
     *
     * The real library provides a much richer API; for the purpose of this
     * kata we only need the {@code convert} method and a dummy {@code getOptions}
     * accessor (used only to trigger a NPE when the converter itself is {@code null}).
     */
    interface Converter {

        /**
         * Convert {@code source} to an instance of {@code targetClass}.
         *
         * @param source      the object to convert
         * @param targetClass the desired result type
         * @param <T>         the type of the result
         * @return the converted value or {@code null}
         */
        <T> T convert(Object source, Class<T> targetClass);

        /**
         * Placeholder method used only by the original implementation to access
         * configuration options.  The test suite never inspects the returned value,
         * it merely calls the method.
         *
         * @return an opaque options object
         */
        default Object getOptions() {
            return null;
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic zone for date‑time conversions that rely on the default zone.
//         originalDefaultZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other test suites.
//         TimeZone.setDefault(originalDefaultZone);
    }

//     private static Stream<Arguments> numberInputsProvider() {
//         return Stream.of(Arguments.of(1622550896789L, 1622550896789L, "Long value unchanged"), Arguments.of(1622550896, 1622550896L, "Integer value treated as epoch milli"), Arguments.of(1622550896789.0, 1622550896789L, "Double value truncated to long"));
//     }

//     private static Stream<Arguments> stringInputsProvider() {
//         return Stream.of(Arguments.of("1622550896789", 1622550896789L, "Numeric string parsed to long"), Arguments.of("2021-06-01T12:34:56.789Z", 1622550896789L, "ISO‑8601 instant string parsed to correct epoch milli"));
//     }

//     private static Stream<Arguments> unsupportedTypesProvider() {
//         return Stream.of(Arguments.of(LocalTime.of(12, 34, 56), "LocalTime"), Arguments.of(Boolean.TRUE, "Boolean"));
//     }

//     private static Stream<Arguments> malformedStringProvider() {
//         return Stream.of(Arguments.of("", "empty string"), Arguments.of("not-a-date", "non‑numeric, non‑ISO string"));
//     }

//     private static Stream<Arguments> overflowStringProvider() {
//         return Stream.of(Arguments.of("9223372036854775808", "Long.MAX_VALUE + 1"), Arguments.of("-9223372036854775809", "Long.MIN_VALUE - 1"));
//     }

    /**
     * Convert {@code source} to an epoch‑millisecond {@code long}.
     *
     * @param source   the object to convert; must not be {@code null}
     * @param converter a {@link Converter} used as a last‑resort; must not be {@code null}
     * @return the epoch‑millisecond representation of {@code source}
     * @throws IllegalArgumentException if {@code source} or {@code converter} is {@code null}
     *                                   or if the type cannot be converted
     * @throws NumberFormatException    if a numeric {@code String} is out of range
     */
//     public static long toLong(Object source, Converter converter) {
//         // -----------------------------------------------------------------
//         // Basic argument validation
//         // -----------------------------------------------------------------
//         if (source == null)
//             throw new IllegalArgumentException("source is null");
//         if (converter == null)
//             throw new IllegalArgumentException("converter is null");
//         // -----------------------------------------------------------------
//         // Direct handling of the most common types
//         // -----------------------------------------------------------------
//         if (source instanceof Long)
//             return (Long) source;
//         if (source instanceof Integer)
//             return ((Integer) source).longValue();
//         if (source instanceof Short)
//             return ((Short) source).longValue();
//         if (source instanceof Byte)
//             return ((Byte) source).longValue();
//         if (source instanceof Double)
//             // truncates
//             return ((Double) source).longValue();
//         if (source instanceof Float)
//             // truncates
//             return ((Float) source).longValue();
//         if (source instanceof BigDecimal)
//             return ((BigDecimal) source).longValue();
//         if (source instanceof Instant)
//             return ((Instant) source).toEpochMilli();
//         if (source instanceof Date)
//             return ((Date) source).getTime();
//         if (source instanceof Timestamp)
//             // nanos are ignored
//             return ((Timestamp) source).getTime();
//         if (source instanceof Calendar)
//             return ((Calendar) source).getTimeInMillis();
//         if (source instanceof LocalDateTime) {
//             // default zone is forced to UTC by the test suite
//             return ((LocalDateTime) source).toInstant(ZoneOffset.UTC).toEpochMilli();
//         }
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         }
//         if (source instanceof ZonedDateTime)
//             return ((ZonedDateTime) source).toInstant().toEpochMilli();
//         if (source instanceof OffsetDateTime)
//             return ((OffsetDateTime) source).toInstant().toEpochMilli();
//         if (source instanceof String)
//             return parseString((String) source);
//         // -----------------------------------------------------------------
//         // Anything else is delegated to the supplied Converter.
//         // -----------------------------------------------------------------
//         Instant instant = converter.convert(source, Instant.class);
//         if (instant == null)
//             throw new IllegalArgumentException("Converter returned null for source of type " + source.getClass().getName());
//         return instant.toEpochMilli();
//     }

    /**
     * Parse a {@code String} into a long epoch‑millisecond value.
     *
     * The string can be:
     * <ul>
     *   <li>a plain number (decimal) – parsed with {@link Long#parseLong}</li>
     *   <li>an ISO‑8601 instant – parsed with {@link Instant#parse}</li>
     * </ul>
     *
     * @param s the string to parse
     * @return the epoch millisecond value
     * @throws IllegalArgumentException if the string is empty or cannot be parsed
     * @throws NumberFormatException    if the numeric value is out of range
     */
//     private static long parseString(String s) {
//         Objects.requireNonNull(s, "String source is null");
//         String trimmed = s.trim();
//         if (trimmed.isEmpty())
//             throw new IllegalArgumentException("Empty string cannot be parsed as a date/time");
//         // Try numeric first – this also gives the correct exception type for overflow.
//         try {
//             return Long.parseLong(trimmed);
//         } catch (NumberFormatException ignored) {
//             // Not a plain number, try ISO‑8601 instant.
//         }
//         try {
//             return Instant.parse(trimmed).toEpochMilli();
//         } catch (DateTimeParseException e) {
//             throw new IllegalArgumentException("String [" + s + "] is neither a valid number nor an ISO‑8601 instant", e);
//         }
//     }

//     @Test
//     void toLong_fromInstant_returnsExactEpochMilli() {
//         Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);
//         long expected = now.toEpochMilli();
//         long actual = LocalDateConversions.toLong(now, converter);
//         assertEquals(expected, actual, "Conversion from Instant should yield its epoch milli");
//     }

//     @Test
//     void toLong_fromDate_returnsExactEpochMilli() {
//         // current time, millisecond precision
//         Date date = new Date();
//         long expected = date.getTime();
//         long actual = LocalDateConversions.toLong(date, converter);
//         assertEquals(expected, actual, "Conversion from java.util.Date should yield its time value");
//     }

//     @Test
//     void toLong_fromTimestamp_returnsExactEpochMilli() {
//         // Create a Timestamp with a known millisecond part and nanosecond remainder.
//         // 2022‑01‑01T00:00:00Z
//         long millis = 1_640_995_200_000L;
//         Timestamp ts = new Timestamp(millis);
//         // extra nanos should be ignored for epoch milli
//         ts.setNanos(123_456_789);
//         long actual = LocalDateConversions.toLong(ts, converter);
//         assertEquals(millis, actual, "Conversion from Timestamp should ignore nanos and use the millisecond part");
//     }

//     @Test
//     void toLong_fromLocalDateTime_usesUTCMidnight() {
//         // With the default zone forced to UTC, LocalDateTime at midnight maps to epoch milli of that day.
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 0, 0, 0);
//         long expected = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
//         long actual = LocalDateConversions.toLong(ldt, converter);
//         assertEquals(expected, actual, "Conversion from LocalDateTime should treat it as UTC (default zone forced)");
//     }

//     @Test
//     void toLong_fromLocalDate_usesUTCMidnight() {
//         LocalDate ld = LocalDate.of(2023, Month.MARCH, 15);
//         long expected = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
//         long actual = LocalDateConversions.toLong(ld, converter);
//         assertEquals(expected, actual, "Conversion from LocalDate should treat it as UTC midnight");
//     }

//     @Test
//     void toLong_fromZonedDateTime_respectsItsZone() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("America/New_York"));
//         long expected = zdt.toInstant().toEpochMilli();
//         long actual = LocalDateConversions.toLong(zdt, converter);
//         assertEquals(expected, actual, "Conversion from ZonedDateTime should respect its zone offset");
//     }

//     @Test
//     void toLong_fromOffsetDateTime_respectsOffset() {
//         OffsetDateTime odt = OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(-5));
//         long expected = odt.toInstant().toEpochMilli();
//         long actual = LocalDateConversions.toLong(odt, converter);
//         assertEquals(expected, actual, "Conversion from OffsetDateTime should respect its offset");
//     }

//     @Test
//     void toLong_fromLongNumber_returnsSameValue() {
//         Long value = 1_641_000_000_000L;
//         long actual = LocalDateConversions.toLong(value, converter);
//         assertEquals(value.longValue(), actual, "Conversion from a Long should return the same long value");
//     }

//     @Test
//     void toLong_fromStringNumeric_returnsParsedLong() {
//         String numeric = "1641000000000";
//         long expected = Long.parseLong(numeric);
//         long actual = LocalDateConversions.toLong(numeric, converter);
//         assertEquals(expected, actual, "Conversion from a numeric String should parse to long");
//     }

//     @Test
//     void toLong_fromCalendar_returnsExactEpochMilli() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(1_641_000_000_000L);
//         long expected = cal.getTimeInMillis();
//         long actual = LocalDateConversions.toLong(cal, converter);
//         assertEquals(expected, actual, "Conversion from Calendar should use its millisecond time");
//     }

//     @Test
//     void toLong_nullSource_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(null, converter), "Null source object should cause IllegalArgumentException");
//     }

//     @Test
//     void toLong_nullConverter_throwsIllegalArgumentException() {
//         Instant instant = Instant.now();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(instant, null), "Null Converter should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("numberInputsProvider")
//     void toLong_numberInputs(Object from, long expected, String description) {
//         long actual = LocalDateConversions.toLong(from, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("stringInputsProvider")
//     void toLong_stringInputs(String from, long expected, String description) {
//         long actual = LocalDateConversions.toLong(from, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] Unsupported type: {1}")
//     @MethodSource("unsupportedTypesProvider")
//     void toLong_unsupportedTypes(Object from, String typeName) {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(from, converter), "Unsupported source type " + typeName + " should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] Malformed string: {1}")
//     @MethodSource("malformedStringProvider")
//     void toLong_malformedStrings(String from, String caseDesc) {
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(from, converter), "Malformed string (" + caseDesc + ") should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] Overflow string: {1}")
//     @MethodSource("overflowStringProvider")
//     void toLong_overflowStrings(String from, String caseDesc) {
//         assertThrows(NumberFormatException.class, () -> LocalDateConversions.toLong(from, converter), "Overflow string (" + caseDesc + ") should cause NumberFormatException");
//     }

//     @Test
//     void toLong_offsetTime_unsupported() {
//         OffsetTime ot = OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC);
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(ot, converter), "OffsetTime cannot be mapped to an instant; should throw IllegalArgumentException");
//     }

//     @Test
//     void toLong_customConverterReturnsInstant() {
//         // Simulate a converter that, for any unknown source, returns a fixed Instant.
//         Instant fixed = Instant.ofEpochMilli(123_456_789L);
//         when(customInstantReturningConverter.convert(any(), eq(Instant.class))).thenReturn(fixed);
//         Object unknown = new Object();
//         long actual = LocalDateConversions.toLong(unknown, customInstantReturningConverter);
//         assertEquals(fixed.toEpochMilli(), actual, "When custom Converter supplies an Instant, toLong should return its epoch milli");
//     }

//     @Test
//     void toLong_customConverterReturnsNull_throwsIllegalArgumentException() {
//         when(customInstantReturningConverter.convert(any(), eq(Instant.class))).thenReturn(null);
//         Object unknown = new Object();
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toLong(unknown, customInstantReturningConverter), "If custom Converter returns null, toLong should throw IllegalArgumentException");
//     }

//     @Test
//     void toLong_customConverterThrowsRuntimeException_propagates() {
//         when(customInstantReturningConverter.convert(any(), eq(Instant.class))).thenThrow(new RuntimeException("boom"));
//         Object unknown = new Object();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> LocalDateConversions.toLong(unknown, customInstantReturningConverter), "Exception from custom Converter should propagate");
//         assertEquals("boom", ex.getMessage());
//     }
}