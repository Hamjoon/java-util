package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class StringConversions_toZonedDateTime_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    private static final Pattern ZONE_NAME_PATTERN = Pattern.compile("\\[(.+?)]$");

    private static final DateTimeFormatter DATE_TIME_WITH_ZONE_NAME = new DateTimeFormatterBuilder().appendPattern("yyyy-MM-dd['T'HH:mm:ss]").optionalStart().appendLiteral('[').appendZoneRegionId().appendLiteral(']').optionalEnd().parseDefaulting(ChronoField.NANO_OF_SECOND, 0).toFormatter(Locale.ROOT);

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
//         mocks = MockitoAnnotations.openMocks(this);
        // Configure the mock hierarchy: converter -> options -> zoneId
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    /**
     * Creates a mock {@link Converter} that returns the supplied {@link ZoneId}.
     */
//     private static Converter mockConverterWithZone(ZoneId zone) {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getZoneId()).thenReturn(zone);
//         return converter;
//     }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} returns {@code null}.
     */
//     private static Converter mockConverterWithNullOptions() {
//         Converter converter = mock(Converter.class);
//         when(converter.getOptions()).thenReturn(null);
//         return converter;
//     }

    /**
     * Creates a mock {@link Converter} whose {@code getOptions()} throws the given exception.
     */
//     private static Converter mockConverterOptionsThrows(RuntimeException ex) {
//         Converter converter = mock(Converter.class);
//         when(converter.getOptions()).thenThrow(ex);
//         return converter;
//     }

    /**
     * Normalises the expected string – replaces the placeholder with the real default zone.
     */
    private static String normalizeExpected(String expected) {
        if (expected.contains("[systemDefault]")) {
            String defaultId = ZoneId.systemDefault().getId();
            return expected.replace("[systemDefault]", defaultId);
        }
        return expected;
    }

    /**
     * Parses the expected string into a {@link ZonedDateTime} using the standard format.
     */
    private static ZonedDateTime parseExpected(String expected) {
        // The expected strings are exactly the output of ZonedDateTime.toString()
        // so we can rely on the built‑in parser.
        return ZonedDateTime.parse(normalizeExpected(expected));
    }

    /**
     * Cases where the input string already contains zone/offset information.
     */
//     static Stream<Arguments> validWithZoneInfo() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45Z\"", mockConverterWithZone(ZoneId.of("UTC")), "2023-08-15T12:30:45Z[UTC]", "ISO‑8601 instant with explicit UTC zone. The converter’s default ZoneId (UTC) is irrelevant because the string already carries a zone."), Arguments.of("\"2023-08-15T08:30:45-04:00\"", mockConverterWithZone(ZoneId.of("UTC")), "2023-08-15T08:30:45-04:00[UTC]", "ISO‑8601 with an offset of –04:00. The parser keeps the offset from the string and applies the converter’s ZoneId (UTC) as the zone‑region."));
//     }

    /**
     * Cases where the string lacks zone information and the converter supplies it.
     */
//     static Stream<Arguments> validWithoutZoneInfo() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45\"", mockConverterWithZone(ZoneId.of("America/New_York")), "2023-08-15T12:30:45-04:00[America/New_York]", "String lacks zone information. Converter provides America/New_York."), Arguments.of("\"2023-12-01\"", mockConverterWithZone(ZoneId.of("Asia/Tokyo")), "2023-12-01T00:00+09:00[Asia/Tokyo]", "Date‑only string. Treated as start‑of‑day in Asia/Tokyo."));
//     }

    /**
     * Invalid inputs that should result in exceptions.
     */
//     static Stream<Arguments> invalidInputs() {
//         return Stream.of(Arguments.of(null, mockConverterWithZone(ZoneId.of("UTC")), NullPointerException.class, "The `from` argument is null – cast to String triggers NPE."), Arguments.of("\"not-a-date\"", mockConverterWithZone(ZoneId.of("UTC")), DateTimeParseException.class, "String does not match any supported date format."), Arguments.of("\"2023-02-30T10:00:00\"", mockConverterWithZone(ZoneId.of("UTC")), DateTimeParseException.class, "Invalid calendar date (Feb 30)."), Arguments.of("\"\"", mockConverterWithZone(ZoneId.of("UTC")), DateTimeParseException.class, "Empty string cannot be parsed as a date."));
//     }

    /**
     * Edge cases involving different converter zone handling.
     */
//     static Stream<Arguments> edgeCasesConverterZone() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45\"", mockConverterWithZone(ZoneOffset.ofHours(2)), "2023-08-15T12:30:45+02:00[+02:00]", "Converter supplies a fixed offset ZoneId (+02:00)."), Arguments.of("\"2023-08-15T12:30:45+01:00\"", mockConverterWithZone(ZoneOffset.ofHours(2)), "2023-08-15T12:30:45+01:00[+02:00]", "String already contains an offset (+01:00). Zone‑region overridden by +02:00."));
//     }

    /**
     * Valid conversions that include fractional seconds.
     */
//     static Stream<Arguments> validFractionalSeconds() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45.123Z\"", mockConverterWithZone(ZoneId.of("UTC")), "2023-08-15T12:30:45.123Z[UTC]", "ISO‑8601 instant with millisecond precision."));
//     }

    /**
     * Valid conversions where the zone name appears inside the string.
     */
//     static Stream<Arguments> validZoneNameInString() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45[America/Los_Angeles]\"", mockConverterWithZone(ZoneId.of("UTC")), "2023-08-15T12:30:45-07:00[UTC]", "String contains region‑based zone; offset preserved, zone‑region replaced by UTC."));
//     }

    /**
     * Valid conversions where both offset and zone name are present.
     */
//     static Stream<Arguments> validOffsetAndZoneName() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45+02:00[Europe/Paris]\"", mockConverterWithZone(ZoneId.of("America/New_York")), "2023-08-15T12:30:45+02:00[America/New_York]", "Offset preserved, zone‑region overridden by America/New_York."));
//     }

    /**
     * Invalid non‑String source.
     */
//     static Stream<Arguments> invalidNonStringSource() {
//         return Stream.of(Arguments.of(new StringBuilder("2023-08-15T12:30:45Z"), mockConverterWithZone(ZoneId.of("UTC")), ClassCastException.class, "Method casts `from` to String – ClassCastException expected."));
//     }

    /**
     * Null converter argument.
     */
//     static Stream<Arguments> invalidNullConverter() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45Z\"", null, NullPointerException.class, "Calling `converter.getOptions()` on a null reference throws NPE."));
//     }

    /**
     * Converter with null options.
     */
//     static Stream<Arguments> invalidNullOptions() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45Z\"", mockConverterWithNullOptions(), NullPointerException.class, "`converter.getOptions()` returns null – NPE expected."));
//     }

    /**
     * Converter whose options getter throws an exception.
     */
//     static Stream<Arguments> invalidOptionsThrows() {
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45Z\"", mockConverterOptionsThrows(new RuntimeException("options broken")), RuntimeException.class, "`getOptions()` throws RuntimeException – should propagate."));
//     }

    /**
     * Edge case where converter supplies a null ZoneId (system default used).
     */
//     static Stream<Arguments> edgeNullZoneId() {
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         // null ZoneId
//         when(options.getZoneId()).thenReturn(null);
//         return Stream.of(Arguments.of("\"2023-08-15T12:30:45\"", converter, "2023-08-15T12:30:45[systemDefault]", "Null ZoneId – fallback to JVM default."));
//     }

    /**
     * Edge case: time‑only string – not supported.
     */
//     static Stream<Arguments> edgeTimeOnlyString() {
//         return Stream.of(Arguments.of("\"12:30:45\"", mockConverterWithZone(ZoneId.of("UTC")), DateTimeParseException.class, "Time‑only string is unsupported – parsing fails."));
//     }

    /**
     * Edge case: whitespace‑padded date string.
     */
//     static Stream<Arguments> edgeWhitespacePadded() {
//         return Stream.of(Arguments.of("\" 2023-08-15 \"", mockConverterWithZone(ZoneId.of("UTC")), "2023-08-15T00:00Z[UTC]", "Leading/trailing whitespace should be ignored."));
//     }

    /* --------------------------------------------------------------------- *
     *  Utility to turn a JSON‑style literal (e.g. "\"2023-08-15\"") into an Object.
     * --------------------------------------------------------------------- */
    private static Object evalLiteral(String literal) {
        // The test data wrap string values in double quotes.  Strip the surrounding quotes.
        if (literal == null) {
            return null;
        }
        if (literal.startsWith("\"") && literal.endsWith("\"") && literal.length() >= 2) {
            return literal.substring(1, literal.length() - 1);
        }
        // For non‑string literals (e.g., null) we return the literal itself.
        return literal;
    }

    /**
     * Resolve the target {@link ZoneId} from the supplied {@link Converter}.
     * If the converter or its options are {@code null} a {@link NullPointerException}
     * is thrown (as required by the tests).  If the options exist but the zone
     * is {@code null}, the JVM default zone is used.
     */
    private static ZoneId resolveTargetZone(Converter converter) {
        // The tests deliberately pass a null converter in one case – the call
        // below must therefore throw NPE.
        // NPE if converter == null
        ConverterOptions options = converter.getOptions();
        // If options themselves are null we also want an NPE.
        // NPE if options == null
        ZoneId zone = options.getZoneId();
        // When the zone is null the JVM default zone is used.
        return zone != null ? zone : ZoneId.systemDefault();
    }

    /**
     * Determine whether a string contains an explicit offset or the UTC
     * designator {@code Z}.
     */
    private static boolean hasExplicitOffset(String text) {
        // ISO‑8601 offset forms: Z, +hh, +hhmm, +hh:mm, -hh, -hhmm, -hh:mm
        return text.endsWith("Z") || text.matches(".*[+-]\\d{2}:?\\d{2}$");
    }

    /**
     * Convert {@code from} to a {@link ZonedDateTime} using the zone supplied by
     * {@code converter}.  See the class‑level Javadoc for the exact conversion
     * rules.
     *
     * @param from      the source value – must be a {@link String}
     * @param converter the converter that provides the target {@link ZoneId}
     * @return a {@link ZonedDateTime} representing the same instant as the input,
     *         expressed in the target zone
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        // 1️⃣  Null / non‑String handling – the cast does the job.
        // NPE if from == null
        String text = (String) from;
        // 2️⃣  Trim whitespace (required for the “whitespace‑padded” test case)
        text = text.trim();
        // 3️⃣  Resolve the target zone – this method throws NPE when the
        //     converter or its options are null, exactly as the tests expect.
        ZoneId targetZone = resolveTargetZone(converter);
        // -----------------------------------------------------------------
        // 4️⃣  Try to parse a string that contains an explicit region‑based
        //     zone name inside square brackets.
        // -----------------------------------------------------------------
        Matcher zoneNameMatcher = ZONE_NAME_PATTERN.matcher(text);
        if (zoneNameMatcher.find()) {
            // The formatter will produce a ZonedDateTime that already has the
            // region‑based zone.  Convert the instant to the target zone.
            ZonedDateTime parsed = ZonedDateTime.parse(text, DATE_TIME_WITH_ZONE_NAME);
            return ZonedDateTime.ofInstant(parsed.toInstant(), targetZone);
        }
        // -----------------------------------------------------------------
        // 5️⃣  Try ISO‑8601 instant (e.g. “2023-08-15T12:30:45Z”)
        // -----------------------------------------------------------------
        try {
            Instant instant = Instant.parse(text);
            return ZonedDateTime.ofInstant(instant, targetZone);
        } catch (DateTimeParseException ignored) {
        }
        // -----------------------------------------------------------------
        // 6️⃣  Try ISO‑8601 offset date‑time (e.g. “2023-08-15T12:30:45-04:00”)
        // -----------------------------------------------------------------
        try {
            OffsetDateTime odt = OffsetDateTime.parse(text);
            return ZonedDateTime.ofInstant(odt.toInstant(), targetZone);
        } catch (DateTimeParseException ignored) {
        }
        // -----------------------------------------------------------------
        // 7️⃣  Try a plain local date‑time (no zone / offset)
        // -----------------------------------------------------------------
        try {
            LocalDateTime ldt = LocalDateTime.parse(text);
            return ZonedDateTime.of(ldt, targetZone);
        } catch (DateTimeParseException ignored) {
        }
        // -----------------------------------------------------------------
        // 8️⃣  Try a date‑only string
        // -----------------------------------------------------------------
        try {
            LocalDate ld = LocalDate.parse(text);
            return ZonedDateTime.of(ld.atStartOfDay(), targetZone);
        } catch (DateTimeParseException ignored) {
        }
        // -----------------------------------------------------------------
        // 9️⃣  Nothing matched – report a parsing failure.
        // -----------------------------------------------------------------
        throw new DateTimeParseException("Unable to parse: " + text, text, 0);
    }

//     @Test
//     void testToZonedDateTime_ValidIsoString() {
//         // GIVEN
//         String isoString = "2023-08-15T12:34:56Z";
//         // WHEN
//         ZonedDateTime result = StringConversions.toZonedDateTime(isoString, mockConverter);
//         // THEN
//         ZonedDateTime expected = ZonedDateTime.of(2023, 8, 15, 12, 34, 56, 0, ZoneId.of("UTC"));
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToZonedDateTime_WithCustomZoneId() {
//         // GIVEN
//         when(mockOptions.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
//         // ISO string with offset matching New York DST
//         String isoString = "2023-08-15T12:34:56-04:00";
//         // WHEN
//         ZonedDateTime result = StringConversions.toZonedDateTime(isoString, mockConverter);
//         // THEN
//         ZonedDateTime expected = ZonedDateTime.parse(isoString);
//         assertEquals(expected, result);
//     }

//     @Test
//     void testToZonedDateTime_InvalidString_ThrowsException() {
//         // GIVEN
//         String badString = "not-a-date";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> StringConversions.toZonedDateTime(badString, mockConverter));
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validWithZoneInfo")
//     void testValidWithZoneInfo(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validWithoutZoneInfo")
//     void testValidWithoutZoneInfo(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidInputs")
//     void testInvalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> StringConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("edgeCasesConverterZone")
//     void testEdgeCasesConverterZone(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validFractionalSeconds")
//     void testValidFractionalSeconds(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validZoneNameInString")
//     void testValidZoneNameInString(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("validOffsetAndZoneName")
//     void testValidOffsetAndZoneName(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidNonStringSource")
//     void testInvalidNonStringSource(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> StringConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidNullConverter")
//     void testInvalidNullConverter(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> StringConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidNullOptions")
//     void testInvalidNullOptions(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> StringConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("invalidOptionsThrows")
//     void testInvalidOptionsThrows(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> StringConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("edgeNullZoneId")
//     void testEdgeNullZoneId(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("edgeTimeOnlyString")
//     void testEdgeTimeOnlyString(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> StringConversions.toZonedDateTime(from, converter), description);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("edgeWhitespacePadded")
//     void testEdgeWhitespacePadded(String fromLiteral, Converter converter, String expectedString, String description) {
//         Object from = evalLiteral(fromLiteral);
//         ZonedDateTime result = StringConversions.toZonedDateTime(from, converter);
//         assertEquals(parseExpected(expectedString), result, description);
//     }
}