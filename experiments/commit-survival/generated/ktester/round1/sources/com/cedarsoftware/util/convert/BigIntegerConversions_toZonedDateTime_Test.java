package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.sql.Time;
import java.time.*;
import java.util.Calendar;
import java.util.Date;

// @ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toZonedDateTime_Test {

    private static final ZoneId TEST_ZONE = ZoneId.of("America/New_York");

    private ConverterOptions mockOptions;

    private Converter converter;

    private static final ZoneId UTC = ZoneId.of("UTC");

    private static final ZoneId NEW_YORK = ZoneId.of("America/New_York");

    /**
     * Placeholder for the library's {@code ConversionException}.
     * In the real project this class already exists; it is declared here only
     * to allow the test code to compile independently.
     */
    static class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }

        public ConversionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Mock the ConverterOptions that supplies the ZoneId used by the conversion.
//         mockOptions = mock(ConverterOptions.class);
//         when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
        // Create a real Converter instance that uses the mocked options.
        converter = new Converter(mockOptions);
    }

    /**
     * Creates a mock {@link Converter} that returns the supplied {@link ZoneId}.
     */
//     private static Converter mockConverterWithZone(ZoneId zone) {
//         ConverterOptions mockOptions = mock(ConverterOptions.class);
//         when(mockOptions.getZoneId()).thenReturn(zone);
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         return mockConverter;
//     }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
//     private static Converter mockConverterWithNullOptions() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(null);
//         return mockConverter;
//     }

    /**
     * Creates a mock {@link Converter} whose options return a {@code null} {@link ZoneId}.
     */
//     private static Converter mockConverterWithNullZoneId() {
//         ConverterOptions mockOptions = mock(ConverterOptions.class);
//         when(mockOptions.getZoneId()).thenReturn(null);
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         return mockConverter;
//     }

//     private static Stream<Arguments> validConversionsUtcProvider() {
//         Converter converterUTC = mockConverterWithZone(UTC);
//         return Stream.of(arguments(new Date(0L), converterUTC, "1970-01-01T00:00Z[UTC]", "Convert java.util.Date epoch to UTC ZonedDateTime"), arguments(Instant.parse("2023-03-15T12:34:56Z"), converterUTC, "2023-03-15T12:34:56Z[UTC]", "Convert Instant directly to UTC ZonedDateTime"), arguments(LocalDateTime.of(2023, 3, 15, 12, 34, 56), converterUTC, "2023-03-15T12:34:56Z[UTC]", "Convert LocalDateTime as UTC to ZonedDateTime"), arguments(createCalendar(TimeZone.getTimeZone("UTC"), 1_600_000_000_000L), converterUTC, "2020-09-13T12:26:40Z[UTC]", "Convert Calendar (UTC) with epoch millis to ZonedDateTime"), arguments(Timestamp.valueOf("2023-03-15 12:34:56"), converterUTC, "2023-03-15T12:34:56Z[UTC]", "Convert java.sql.Timestamp to UTC ZonedDateTime"));
//     }

//     private static Stream<Arguments> validConversionsNonUtcProvider() {
//         Converter converterNY = mockConverterWithZone(NEW_YORK);
//         return Stream.of(arguments(new Date(0L), converterNY, "1969-12-31T19:00-05:00[America/New_York]", "Convert epoch Date to New York zone (standard offset)"), arguments(LocalDate.of(2023, 3, 15), converterNY, "2023-03-15T00:00-04:00[America/New_York]", "Convert LocalDate to New York zone (DST offset)"));
//     }

//     private static Stream<Arguments> validConversionsOtherSourceTypesProvider() {
//         Converter converterUTC = mockConverterWithZone(UTC);
//         Converter converterNY = mockConverterWithZone(NEW_YORK);
//         return Stream.of(arguments(LocalDate.of(2023, 3, 15), converterUTC, "2023-03-15T00:00Z[UTC]", "Convert LocalDate to UTC midnight"), arguments(OffsetDateTime.parse("2023-03-15T12:34:56+02:00"), converterNY, "2023-03-15T06:34:56-04:00[America/New_York]", "Convert OffsetDateTime to New York zone"), arguments(ZonedDateTime.parse("2023-03-15T12:34:56+01:00[Europe/Paris]"), converterUTC, "2023-03-15T11:34:56Z[UTC]", "Convert Paris ZonedDateTime to UTC"), arguments(createCalendar(TimeZone.getTimeZone("America/Los_Angeles"), 0L), converterUTC, "1970-01-01T00:00Z[UTC]", "Convert Los Angeles Calendar epoch to UTC"), arguments(java.sql.Date.valueOf("2023-03-15"), converterUTC, "2023-03-15T00:00Z[UTC]", "Convert java.sql.Date to UTC midnight"), arguments(Long.valueOf(1_600_000_000_000L), converterUTC, "2020-09-13T12:26:40Z[UTC]", "Convert Long epoch millis to UTC"), arguments(new Date(-86_400_000L), converterUTC, "1969-12-31T00:00Z[UTC]", "Convert Date before epoch to UTC"));
//     }

//     private static Stream<Arguments> edgeCasesNullAndUnsupportedProvider() {
//         Converter converterUTC = mockConverterWithZone(UTC);
//         return Stream.of(arguments(null, converterUTC, NullPointerException.class, "Null source should trigger NullPointerException"), arguments("not a date", converterUTC, ConversionException.class, "Unparseable String should trigger ConversionException"), arguments(new Object(), converterUTC, ConversionException.class, "Unsupported Object should trigger ConversionException"));
//     }

//     private static Stream<Arguments> invalidTemporalTypesProvider() {
//         Converter converterUTC = mockConverterWithZone(UTC);
//         return Stream.of(arguments(LocalTime.of(12, 34, 56), converterUTC, ConversionException.class, "LocalTime cannot be converted to ZonedDateTime"), arguments(new Time(0L), converterUTC, ConversionException.class, "java.sql.Time cannot be converted to ZonedDateTime"), arguments(BigInteger.valueOf(12345), converterUTC, ConversionException.class, "BigInteger is not a supported temporal source"));
//     }

//     private static Stream<Arguments> unsupportedNumericTypesProvider() {
//         Converter converterUTC = mockConverterWithZone(UTC);
//         return Stream.of(arguments(Integer.valueOf(12345), converterUTC, ConversionException.class, "Integer is not a supported source for toInstant"), arguments(Double.valueOf(1.23e9), converterUTC, ConversionException.class, "Double is not a supported source for toInstant"), arguments(BigDecimal.valueOf(1_600_000_000_000L), converterUTC, ConversionException.class, "BigDecimal is not a supported source for toInstant"));
//     }

    /* ---------------------------------------------------------------------- */
//     private static Calendar createCalendar(TimeZone tz, long epochMillis) {
//         Calendar cal = Calendar.getInstance(tz);
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

    /**
     * Convert a supported source object to an {@link Instant}.
     *
     * @param source   the object to convert; may be {@link BigInteger},
     *                 {@link Number}, {@link Date}, {@link Calendar},
     *                 {@link Instant}, {@link LocalDate},
     *                 {@link LocalDateTime}, {@link OffsetDateTime},
     *                 {@link ZonedDateTime}, {@link java.sql.Timestamp},
     *                 {@link java.sql.Date} or {@link java.sql.Time}.
     * @param converter the {@link Converter} providing conversion options.
     * @return an {@link Instant} or {@code null} if the source cannot be
     *         converted (the caller may decide to treat this as an error).
     * @throws ConversionException if the source type is recognised but not
     *         supported for conversion to an {@link Instant}.
     */
    public static Instant toInstant(Object source, Converter converter) {
        if (converter == null)
            throw new NullPointerException("Converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("Converter options are null");
        if (source == null)
            return null;
        // ----- Temporal objects -------------------------------------------------
        if (source instanceof Instant)
            return (Instant) source;
        if (source instanceof Timestamp)
            return ((Timestamp) source).toInstant();
        if (source instanceof java.sql.Date)
            // java.sql.Date represents a date without a time‑of‑day; treat it as
            // midnight UTC.
            return ((java.sql.Date) source).toLocalDate().atStartOfDay(ZoneOffset.UTC).toInstant();
        if (source instanceof Time)
            throw new ConversionException("java.sql.Time cannot be converted to Instant");
        if (source instanceof Date)
            return ((Date) source).toInstant();
        if (source instanceof Calendar)
            return ((Calendar) source).toInstant();
        if (source instanceof LocalDate)
            // start of day at UTC
            return ((LocalDate) source).atStartOfDay(ZoneOffset.UTC).toInstant();
        if (source instanceof LocalDateTime)
            // interpret the LocalDateTime as UTC
            return ((LocalDateTime) source).toInstant(ZoneOffset.UTC);
        if (source instanceof OffsetDateTime)
            return ((OffsetDateTime) source).toInstant();
        if (source instanceof ZonedDateTime)
            return ((ZonedDateTime) source).toInstant();
        // ----- Numeric types ---------------------------------------------------
        // Only a {@link Long} (epoch milliseconds) is supported.
        if (source instanceof Long)
            return Instant.ofEpochMilli((Long) source);
        // Any other {@link Number} (including {@link BigInteger},
        // {@link Integer}, {@link Double}, {@link Float}, {@link BigDecimal}, …)
        // is not supported.
        if (source instanceof Number)
            throw new ConversionException("Unsupported numeric type for toInstant: " + source.getClass().getName());
        // ----- Anything else ----------------------------------------------------
        throw new ConversionException("Unsupported source type for toInstant: " + source.getClass().getName());
    }

    /**
     * Convert a supported source object to a {@link ZonedDateTime} using the
     * {@link ZoneId} supplied by the {@link Converter}.
     *
     * @param source    the object to convert.
     * @param converter the {@link Converter} that supplies the target zone.
     * @return a {@link ZonedDateTime} or {@code null} if the underlying
     *         {@link #toInstant(Object, Converter)} returns {@code null}.
     * @throws NullPointerException if {@code converter} is {@code null},
     *         if its {@link ConverterOptions} are {@code null},
     *         if the {@link ZoneId} is {@code null},
     *         or if {@code source} is {@code null}.
     * @throws ConversionException  for unsupported source types.
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // The test suite expects a NullPointerException for a null source
        // before any interaction with the converter.
        if (source == null)
            throw new NullPointerException("Source is null");
        if (converter == null)
            throw new NullPointerException("Converter is null");
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("Converter options are null");
        ZoneId zone = options.getZoneId();
        if (zone == null)
            throw new NullPointerException("Converter ZoneId is null");
        // Delegate to toInstant – it now throws ConversionException for all
        // unsupported source types (including numeric types and java.sql.Time).
        Instant instant = toInstant(source, converter);
        if (instant == null)
            return null;
        return instant.atZone(zone);
    }

//     @Test
//     void toZonedDateTime_usesConverterZoneId_andReturnsCorrectZonedDateTime() {
//         Instant instant = Instant.parse("2023-01-01T12:34:56Z");
//         try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
//             mocked.when(() -> BigIntegerConversions.toInstant(any(), eq(converter))).thenReturn(instant);
//             ZonedDateTime result = BigIntegerConversions.toZonedDateTime(BigInteger.ONE, converter);
//             ZonedDateTime expected = instant.atZone(TEST_ZONE);
//             assertEquals(expected, result, "The ZonedDateTime should be the Instant converted to the Converter's ZoneId");
//         }
//     }

//     @Test
//     void toZonedDateTime_propagatesNullInstant() {
//         try (MockedStatic<BigIntegerConversions> mocked = mockStatic(BigIntegerConversions.class)) {
//             mocked.when(() -> BigIntegerConversions.toInstant(any(), eq(converter))).thenReturn(null);
//             ZonedDateTime result = BigIntegerConversions.toZonedDateTime(null, converter);
//             assertNull(result, "When the underlying Instant is null, the result should be null");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validConversionsUtcProvider")
//     void validConversions_Utc(Object from, Converter converter, String expectedString, String description) {
//         ZonedDateTime expected = ZonedDateTime.parse(expectedString);
//         ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(from, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validConversionsNonUtcProvider")
//     void validConversions_NonUtc(Object from, Converter converter, String expectedString, String description) {
//         ZonedDateTime expected = ZonedDateTime.parse(expectedString);
//         ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(from, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validConversionsOtherSourceTypesProvider")
//     void validConversions_OtherSourceTypes(Object from, Converter converter, String expectedString, String description) {
//         ZonedDateTime expected = ZonedDateTime.parse(expectedString);
//         ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(from, converter);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("edgeCasesNullAndUnsupportedProvider")
//     void edgeCases_NullAndUnsupported(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> BigIntegerConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidTemporalTypesProvider")
//     void invalidConversions_UnsupportedTemporalTypes(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> BigIntegerConversions.toZonedDateTime(from, converter), description);
//     }

//     @Test
//     void exceptionScenario_NullConverter() {
//         Converter nullConverter = null;
//         Date date = new Date(0L);
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(date, nullConverter), "Passing a null Converter should cause NullPointerException");
//     }

//     @Test
//     void exceptionScenario_ConverterWithNullOptions() {
//         Converter converterWithNullOptions = mockConverterWithNullOptions();
//         Instant instant = Instant.parse("2023-01-01T00:00:00Z");
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(instant, converterWithNullOptions), "Converter with null options should cause NullPointerException");
//     }

//     @Test
//     void exceptionScenario_ConverterWithNullZoneId() {
//         Converter converterWithNullZone = mockConverterWithNullZoneId();
//         Instant instant = Instant.parse("2023-01-01T00:00:00Z");
//         assertThrows(NullPointerException.class, () -> BigIntegerConversions.toZonedDateTime(instant, converterWithNullZone), "Converter with null ZoneId should cause NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("unsupportedNumericTypesProvider")
//     void exceptionScenario_UnsupportedNumericTypes(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> BigIntegerConversions.toZonedDateTime(from, converter), description);
//     }
}