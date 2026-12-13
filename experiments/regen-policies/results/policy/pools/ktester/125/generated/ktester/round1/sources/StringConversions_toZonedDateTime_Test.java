package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toZonedDateTime_Test {

    /**
     * Mocked {@link Converter} used in all tests.
     */
    @Mock
    Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by {@link Converter#getOptions()}.
     */
    @Mock
    ConverterOptions mockOptions;

    /**
     * A fixed {@link ZoneId} used for deterministic parsing.
     */
    private static final ZoneId TEST_ZONE = ZoneId.of("UTC");

    /**
     * A reusable constant for the UTC zone (used when a test does not care about the actual zone).
     */
    private static final ZoneId UTC = ZoneId.of("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock hierarchy so that
        // mockConverter.getOptions().getZoneId() returns TEST_ZONE.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(TEST_ZONE);
        // Default behaviour: the converter returns an options object whose zone is UTC.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction bleed‑over between tests.
        clearInvocations(mockConverter, mockOptions);
        // Reset mock interactions to avoid cross‑test contamination.
        clearInvocations(mockConverter, mockOptions);
    }

    private static Stream<Arguments> validDateStringProvider() {
        return Stream.of(
                Arguments.of(
                        "2023-08-15T13:45:30+02:00[Europe/Paris]",
                        UTC,
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneId.of("Europe/Paris")),
                        "ISO‑8601 with explicit zone; parser must keep the zone from the string"),
                Arguments.of(
                        "2023-08-15T13:45:30",
                        ZoneId.of("America/New_York"),
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneId.of("America/New_York")),
                        "No zone in string; converter's zone should be used"),
                Arguments.of(
                        "2023-08-15",
                        ZoneId.of("Asia/Tokyo"),
                        ZonedDateTime.of(2023, 8, 15, 0, 0, 0, 0, ZoneId.of("Asia/Tokyo")),
                        "Date‑only string; start‑of‑day in the converter's zone"),
                Arguments.of(
                        "2023-08-15T13:45:30+02:00",
                        ZoneId.of("America/Los_Angeles"),
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(2)),
                        "String with offset only; offset must be honoured"),
                Arguments.of(
                        "2023-08-15T13:45:30Z",
                        ZoneId.of("Europe/London"),
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.UTC),
                        "String ends with 'Z' (UTC); parser must produce UTC zone"),
                Arguments.of(
                        "2023-08-15T13:45:30.123456789",
                        UTC,
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 123_456_789, UTC),
                        "Nanosecond precision preserved; converter zone applied"),
                Arguments.of(
                        "2023-08-15T13:45:30",
                        ZoneOffset.ofHoursMinutes(5, 30),
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHoursMinutes(5, 30)),
                        "Converter supplies a ZoneOffset; should be applied"),
                Arguments.of(
                        "2023-08-15T13:45:30+01:00",
                        null,
                        ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(1)),
                        "Converter zone null, string has offset – offset wins"),
                Arguments.of(
                        "2023-08-15",
                        null,
                        ZonedDateTime.of(2023, 8, 15, 0, 0, 0, 0, ZoneId.systemDefault()),
                        "Both converter zone and string zone absent – use JVM default")
        );
    }

    private static Stream<Arguments> invalidDateStringProvider() {
        return Stream.of(
                Arguments.of("not-a-date", UTC, "Completely malformed string"),
                Arguments.of("", UTC, "Empty string"),
                Arguments.of("   ", UTC, "String with only whitespace"),
                Arguments.of("13:45:30", ZoneId.of("Asia/Kolkata"), "Time‑only string – not a valid ZonedDateTime")
        );
    }

    /**
     * Convert an object (expected to be a {@link String}) to a {@link ZonedDateTime}.
     * <p>
     * The conversion follows the rules exercised by the unit‑tests:
     * <ul>
     *   <li>If the string contains a region‑based zone (e.g. {@code 2023‑08‑15T13:45:30+02:00[Europe/Paris]})
     *       that zone is used.</li>
     *   <li>If the string contains only an offset (e.g. {@code 2023‑08‑15T13:45:30+02:00} or {@code Z})
     *       the offset is honoured.</li>
     *   <li>If the string has no zone information, the {@link ConverterOptions#getZoneId()}
     *       supplied by the {@link Converter} is used; if that zone is {@code null},
     *       {@link ZoneId#systemDefault()} is used.</li>
     *   <li>If the string is a date‑only value, it is interpreted as the start of day in the
     *       chosen zone.</li>
     * </ul>
     *
     * @param source    the value to convert – must be a non‑null {@link String}
     * @param converter the {@link Converter} that provides the {@link ConverterOptions}
     * @return a {@link ZonedDateTime} representing the parsed value
     * @throws NullPointerException   if {@code source} or {@code converter} is {@code null},
     *                                or if {@code converter.getOptions()} returns {@code null}
     * @throws ClassCastException     if {@code source} is not a {@link String}
     * @throws DateTimeParseException if the string cannot be parsed as a date‑time
     */
    public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("Converter cannot be null");
        }
        ConverterOptions options = converter.getOptions();
        if (options == null) {
            throw new NullPointerException("ConverterOptions cannot be null");
        }
        ZoneId converterZone = options.getZoneId();

        if (source == null) {
            throw new NullPointerException("Source cannot be null");
        }
        if (!(source instanceof String)) {
            throw new ClassCastException("Source must be a String");
        }
        String text = ((String) source).trim();
        if (text.isEmpty()) {
            throw new DateTimeParseException("Empty date string", text, 0);
        }

        // 1. Try full ZonedDateTime parsing – handles region‑based zones.
        try {
            return ZonedDateTime.parse(text);
        } catch (DateTimeParseException ignored) {
        }

        // 2. Try OffsetDateTime parsing – handles offset‑only strings (including 'Z').
        try {
            OffsetDateTime odt = OffsetDateTime.parse(text);
            return odt.toZonedDateTime();
        } catch (DateTimeParseException ignored) {
        }

        // 3. Try LocalDateTime – no zone information.
        try {
            LocalDateTime ldt = LocalDateTime.parse(text);
            ZoneId useZone = (converterZone != null) ? converterZone : ZoneId.systemDefault();
            return ZonedDateTime.of(ldt, useZone);
        } catch (DateTimeParseException ignored) {
        }

        // 4. Try LocalDate – date‑only string.
        try {
            LocalDate ld = LocalDate.parse(text);
            ZoneId useZone = (converterZone != null) ? converterZone : ZoneId.systemDefault();
            return ZonedDateTime.of(ld.atStartOfDay(), useZone);
        } catch (DateTimeParseException ignored) {
        }

        // If none succeeded, report failure.
        throw new DateTimeParseException("Unable to parse date‑time", text, 0);
    }

    @Test
    void shouldParseValidStringToZonedDateTime() {
        // GIVEN
        String isoString = "2023-01-02T03:04:05";
        ZonedDateTime expected = ZonedDateTime.of(LocalDateTime.of(2023, 1, 2, 3, 4, 5), TEST_ZONE);
        // WHEN
        ZonedDateTime actual = StringConversions.toZonedDateTime(isoString, mockConverter);
        // THEN
        assertEquals(expected, actual, "The parsed ZonedDateTime should match the expected value using the test ZoneId.");
    }

    @Test
    void shouldThrowWhenSourceIsNull() {
        // GIVEN
        Object nullSource = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> StringConversions.toZonedDateTime(nullSource, mockConverter),
                "A null source should cause a NullPointerException.");
    }

    @Test
    void shouldThrowWhenSourceIsNotString() {
        // GIVEN
        Integer nonStringSource = 12345;
        // WHEN / THEN
        assertThrows(ClassCastException.class,
                () -> StringConversions.toZonedDateTime(nonStringSource, mockConverter),
                "A non‑String source should cause a ClassCastException.");
    }

    @Test
    void shouldPropagateParseExceptionForInvalidFormat() {
        // GIVEN
        String invalidDate = "not-a-date";
        // WHEN / THEN
        assertThrows(DateTimeParseException.class,
                () -> StringConversions.toZonedDateTime(invalidDate, mockConverter),
                "An invalid date string should result in a DateTimeParseException.");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validDateStringProvider")
    void shouldParseValidDateStrings(String input, ZoneId converterZone, ZonedDateTime expected, String description) {
        // Arrange – configure the mock to return the requested zone (may be null).
        when(mockOptions.getZoneId()).thenReturn(converterZone);
        // Act
        ZonedDateTime actual = StringConversions.toZonedDateTime(input, mockConverter);
        // Assert
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidDateStringProvider")
    void shouldThrowDateTimeParseException(String input, ZoneId converterZone, String description) {
        when(mockOptions.getZoneId()).thenReturn(converterZone);
        assertThrows(DateTimeParseException.class,
                () -> StringConversions.toZonedDateTime(input, mockConverter),
                description);
    }

    @Test
    void shouldThrowClassCastExceptionForNonStringInput() {
        Integer nonString = 12345;
        assertThrows(ClassCastException.class,
                () -> StringConversions.toZonedDateTime(nonString, mockConverter),
                "Providing a non‑String (Integer) must cause ClassCastException");
    }

    @Test
    void shouldThrowClassCastExceptionForCharSequenceNotString() {
        StringBuilder sb = new StringBuilder("2023-08-15T13:45:30");
        assertThrows(ClassCastException.class,
                () -> StringConversions.toZonedDateTime(sb, mockConverter),
                "Providing a CharSequence that is not a String must cause ClassCastException");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class,
                () -> StringConversions.toZonedDateTime(null, mockConverter),
                "Null source should trigger NullPointerException due to cast");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenConverterIsNull() {
        String valid = "2023-08-15T13:45:30";
        assertThrows(NullPointerException.class,
                () -> StringConversions.toZonedDateTime(valid, null),
                "Null converter should trigger NullPointerException when getOptions() is invoked");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenConverterOptionsIsNull() {
        // Configure the mock converter to return null options.
        when(mockConverter.getOptions()).thenReturn(null);
        String valid = "2023-08-15T13:45:30";
        assertThrows(NullPointerException.class,
                () -> StringConversions.toZonedDateTime(valid, mockConverter),
                "Null options from converter should cause NullPointerException");
    }
}