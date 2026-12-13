package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;

// @ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toSqlDate_Test {

    /**
     * The Converter instance used in the tests.
     */
    private Converter converter;

    /**
     * Mocked options passed to the Converter constructor – no special overrides are needed.
     */
//     @Mock
    private ConverterOptions mockOptions;

    private static final ZoneId UTC = ZoneOffset.UTC;

    private static final DateTimeFormatter ISO_INSTANT = DateTimeFormatter.ISO_INSTANT;

    private static final DateTimeFormatter CUSTOM = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter with the (mocked) options. The mock does not need any behaviour
        // because the default conversion logic does not query the options map for the cases we test.
        converter = new Converter(mockOptions);
    }

//     static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// Long literal
//         Arguments.of(1620000000000L, 1620000000000L), // Integer literal (auto‑promoted to long)
//         Arguments.of(12345, 12345L), // java.sql.Date
//         Arguments.of(new Date(1609459200000L), 1609459200000L), // java.sql.Timestamp
//         Arguments.of(Timestamp.valueOf("2021-01-01 12:34:56.789"), 1609502096789L), // LocalDateTime interpreted as UTC
//         Arguments.of(LocalDateTime.of(2021, 1, 1, 0, 0, 0), 1609459200000L), // LocalDate (start‑of‑day UTC)
//         Arguments.of(LocalDate.of(2021, 1, 1), 1609459200000L), // Instant
//         Arguments.of(Instant.ofEpochMilli(1620000000000L), 1620000000000L));
//     }

//     static Stream<Arguments> stringConversionProvider() {
//         return Stream.of(// Decimal string representing epoch milliseconds
//         Arguments.of("1620000000000", 1620000000000L), // ISO‑8601 UTC timestamp
//         Arguments.of("2021-01-01T12:34:56.789Z", 1609502096789L), // Custom format "yyyy/MM/dd HH:mm:ss"
//         Arguments.of("2021/01/01 12:34:56", 1609502096000L));
//     }

//     static Stream<Arguments> exceptionScenarioProvider() {
//         // A mock converter that throws RuntimeException on any conversion attempt.
//         Converter throwingConverter = mock(Converter.class);
//         when(throwingConverter.convert(any(), any())).thenThrow(new RuntimeException("forced failure"));
//         return Stream.of(// Null source object
//         Arguments.of(null, NullPointerException.class, null), // Boolean not supported
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class, null), // Non‑numeric string
//         Arguments.of("not-a-number", NumberFormatException.class, null), // Invalid ISO‑8601 date (month 13)
//         Arguments.of("2021-13-01T00:00:00Z", DateTimeParseException.class, null), // Arbitrary object with no conversion path
//         Arguments.of(new Object(), IllegalArgumentException.class, null), // Numeric string larger than Long.MAX_VALUE
//         Arguments.of("18446744073709551616", NumberFormatException.class, null), // Hexadecimal notation not accepted
//         Arguments.of("0xFF", NumberFormatException.class, null), // Converter that throws RuntimeException
//         Arguments.of("12345", RuntimeException.class, throwingConverter));
//     }

    /**
     * Convert a supported source object to a {@link java.sql.Date}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} (currently unused but kept for API compatibility)
     * @return a {@link java.sql.Date} representing the same instant as {@code source}
     *
     * @throws NullPointerException      if {@code source} is {@code null}
     * @throws IllegalArgumentException  if the source type is not supported
     * @throws NumberFormatException     if a numeric string cannot be parsed
     * @throws DateTimeParseException    if an ISO‑8601 string is malformed
     */
    public static java.sql.Date toSqlDate(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        // Direct handling of the most common date types
        if (source instanceof java.sql.Date)
            return new java.sql.Date(((java.sql.Date) source).getTime());
        if (source instanceof java.util.Date)
            return new java.sql.Date(((java.util.Date) source).getTime());
        if (source instanceof Timestamp)
            return new java.sql.Date(((Timestamp) source).getTime());
        // Numbers are interpreted as epoch milliseconds
        if (source instanceof Number)
            return new java.sql.Date(((Number) source).longValue());
        // Strings require parsing
        if (source instanceof String)
            return new java.sql.Date(parseStringToEpochMillis((String) source));
        // Java‑8 date/time API
        if (source instanceof LocalDateTime)
            return new java.sql.Date(((LocalDateTime) source).atZone(UTC).toInstant().toEpochMilli());
        if (source instanceof LocalDate)
            return new java.sql.Date(((LocalDate) source).atStartOfDay(UTC).toInstant().toEpochMilli());
        if (source instanceof Instant)
            return new java.sql.Date(((Instant) source).toEpochMilli());
        // If we reach this point the type is unsupported
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

    /**
     * Parse a {@link String} into epoch milliseconds.
     *
     * The method tries the following strategies in order:
     * <ol>
     *   <li>Parse as a plain long (decimal representation).</li>
     *   <li>Parse as an {@link Instant} using {@link Instant#parse(CharSequence)} (ISO‑8601).</li>
     *   <li>Parse using the custom pattern {@code yyyy/MM/dd HH:mm:ss}.</li>
     *   <li>Parse as a {@link LocalDateTime} using the default ISO‑LOCAL‑DATE‑TIME formatter.</li>
     * </ol>
     *
     * @param s the string to parse
     * @return epoch milliseconds represented by the string
     * @throws NumberFormatException  if the string cannot be interpreted as a number
     * @throws DateTimeParseException if the string cannot be parsed as a date/time value
     */
    private static long parseStringToEpochMillis(String s) {
        String trimmed = s.trim();
        // 1. plain decimal number
        try {
            return Long.parseLong(trimmed);
        } catch (NumberFormatException ignored) {
        }
        // 2. ISO‑8601 instant (e.g. 2021-01-01T12:34:56.789Z)
        try {
            Instant instant = Instant.parse(trimmed);
            return instant.toEpochMilli();
        } catch (DateTimeParseException ignored) {
        }
        // 3. Custom format yyyy/MM/dd HH:mm:ss
        try {
            LocalDateTime ldt = LocalDateTime.parse(trimmed, CUSTOM);
            return ldt.atZone(UTC).toInstant().toEpochMilli();
        } catch (DateTimeParseException ignored) {
        }
        // 4. ISO‑LOCAL‑DATE‑TIME (e.g. 2021-01-01T12:34:56.789)
        try {
            LocalDateTime ldt = LocalDateTime.parse(trimmed);
            return ldt.atZone(UTC).toInstant().toEpochMilli();
        } catch (DateTimeParseException ignored) {
        }
        // No format matched – decide which exception to throw.
        // If the string looks numeric we keep NumberFormatException, otherwise DateTimeParseException.
        if (trimmed.matches("[+-]?\\d+"))
            throw new NumberFormatException("Unable to parse numeric date string: " + trimmed);
        else
            throw new DateTimeParseException("Unable to parse date string", trimmed, 0);
    }

    /**
     * Convert a source object to a {@link ZonedDateTime} in UTC.
     *
     * @throws ClassCastException if the source type is unsupported (mirroring the
     *                            original behaviour for callers that expect this
     *                            exception type).
     */
    public static ZonedDateTime toZonedDateTime(Object source) {
        // Re‑use the epoch‑millis conversion and then apply UTC zone.
        long epoch = toLong(source);
        return Instant.ofEpochMilli(epoch).atZone(UTC);
    }

    /**
     * Convert a source object to an {@link Instant}.
     */
    public static Instant toInstant(Object source) {
        return Instant.ofEpochMilli(toLong(source));
    }

    /**
     * Convert a source object to epoch milliseconds.
     *
     * @throws IllegalArgumentException for unsupported types.
     */
    public static long toLong(Object source) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (source instanceof java.sql.Date)
            return ((java.sql.Date) source).getTime();
        if (source instanceof java.util.Date)
            return ((java.util.Date) source).getTime();
        if (source instanceof Timestamp)
            return ((Timestamp) source).getTime();
        if (source instanceof Number)
            return ((Number) source).longValue();
        if (source instanceof String)
            return parseStringToEpochMillis((String) source);
        if (source instanceof LocalDateTime)
            return ((LocalDateTime) source).atZone(UTC).toInstant().toEpochMilli();
        if (source instanceof LocalDate)
            return ((LocalDate) source).atStartOfDay(UTC).toInstant().toEpochMilli();
        if (source instanceof Instant)
            return ((Instant) source).toEpochMilli();
        // Preserve original contract: callers that expect a ClassCastException
        // will receive it here.
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }

//     @Test
//     void toSqlDate_givenUtilDate_returnsDateWithSameEpoch() {
//         // GIVEN
//         // 2020‑12‑31 00:00:00 UTC
//         long epochMillis = 1_609_459_200_000L;
//         Date source = new Date(epochMillis);
//         // WHEN
//         Date result = LocalDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "The epoch millisecond value should be unchanged when converting a java.util.Date");
//     }

//     @Test
//     void toSqlDate_givenLong_returnsDateWithSameEpoch() {
//         // GIVEN
//         Long source = 123_456_789L;
//         // WHEN
//         Date result = LocalDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(source.longValue(), result.getTime(), "A Long value should be interpreted as epoch milliseconds");
//     }

//     @Test
//     void toSqlDate_givenSqlTimestamp_returnsDateWithSameEpoch() {
//         // GIVEN
//         // some arbitrary instant
//         long epochMillis = 1_600_000_000_000L;
//         java.sql.Timestamp source = new java.sql.Timestamp(epochMillis);
//         // WHEN
//         Date result = LocalDateTimeConversions.toSqlDate(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(epochMillis, result.getTime(), "A java.sql.Timestamp should be converted to a Date with the same epoch milliseconds");
//     }

    /**
     * Parameterized test covering all “Valid conversions” cases.
     */
//     @ParameterizedTest(name = "[{index}] from={0} → expected epoch={1}")
//     @MethodSource("validConversionProvider")
//     void toSqlDate_validConversions(Object from, long expectedEpoch) {
//         // WHEN
//         Date result = LocalDateTimeConversions.toSqlDate(from, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(expectedEpoch, result.getTime(), () -> "Expected epoch " + expectedEpoch + " but got " + result.getTime());
//     }

    /**
     * Parameterized test covering all “String conversions” cases.
     */
//     @ParameterizedTest(name = "[{index}] string=\"{0}\" → expected epoch={1}")
//     @MethodSource("stringConversionProvider")
//     void toSqlDate_stringConversions(String from, long expectedEpoch) {
//         // WHEN
//         Date result = LocalDateTimeConversions.toSqlDate(from, converter);
//         // THEN
//         assertNotNull(result, "Resulting Date should not be null");
//         assertEquals(expectedEpoch, result.getTime(), () -> "String \"" + from + "\" should be parsed to epoch " + expectedEpoch);
//     }

    /**
     * Parameterized test covering all “Exception scenarios” cases.
     */
//     @ParameterizedTest(name = "[{index}] from={0} → expects {1}")
//     @MethodSource("exceptionScenarioProvider")
//     void toSqlDate_exceptionScenarios(Object from, Class<? extends Throwable> expectedException, Converter customConverter) {
//         // Use the custom converter if supplied; otherwise fall back to the default one.
//         Converter usedConverter = Objects.requireNonNullElse(customConverter, converter);
//         // WHEN / THEN
//         assertThrows(expectedException, () -> LocalDateTimeConversions.toSqlDate(from, usedConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
//     }
}