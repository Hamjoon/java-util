package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalDate_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter with default options – no custom overrides needed for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> nullHandlingProvider() {
        return Stream.of(// Case: source is null → result must be null
        of(null, null, "When the source object is null, conversion should return null."), // Case: source is a ZonedDateTime instance → extract its LocalDate
        of(ZonedDateTime.of(LocalDate.of(2022, 2, 28), LocalTime.MIDNIGHT, ZoneId.of("UTC")), LocalDate.of(2022, 2, 28), "A ZonedDateTime instance is passed directly; conversion should extract the correct LocalDate."));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> validConversionsProvider() {
        // Helper values
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        Date date = Date.from(Instant.parse("2021-12-31T23:59:59Z"));
        String isoDate = "2024-01-10";
        return Stream.of(// LocalDateTime → interpreted in the system default zone
        of(ldt, LocalDate.of(2023, 5, 15), "A LocalDateTime is supplied; conversion should interpret it in the system default zone and the resulting LocalDate should match the date part of the input."), // java.util.Date → converted via Instant → ZonedDateTime
        of(date, LocalDate.of(2021, 12, 31), "A java.util.Date representing an instant in UTC is provided; conversion should convert it to a ZonedDateTime in the default zone and the extracted LocalDate must be 2021‑12‑31."), // ISO‑8601 date string → parsed as a date
        of(isoDate, LocalDate.of(2024, 1, 10), "An ISO‑8601 date string is supplied; conversion should parse it and return the corresponding LocalDate."));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> localDateProvider() {
        return Stream.of(of(LocalDate.of(2020, 2, 29), LocalDate.of(2020, 2, 29), "A LocalDate instance should be converted to a ZonedDateTime at start of day in the default zone and the same LocalDate should be returned."));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> unsupportedProvider() {
        return Stream.of(of(123, "Passing an Integer, which cannot be converted, should cause an IllegalArgumentException."), of(new ArrayList<>(), "Passing a collection type that has no conversion rule should result in IllegalArgumentException."));
    }

    @Test
    void toLocalDate_fromIsoString() {
        // GIVEN
        String isoDateTime = "2023-05-10T15:30:00Z";
        LocalDate expected = LocalDate.of(2023, 5, 10);
        // WHEN
        LocalDate actual = converter.convert(isoDateTime, LocalDate.class);
        // THEN
        assertEquals(expected, actual, "String in ISO‑8601 format should be converted to the correct LocalDate");
    }

    @Test
    void toLocalDate_fromUtilDate() {
        // GIVEN
        Instant instant = Instant.parse("2023-05-10T12:34:56Z");
        Date date = Date.from(instant);
        LocalDate expected = LocalDate.of(2023, 5, 10);
        // WHEN
        LocalDate actual = converter.convert(date, LocalDate.class);
        // THEN
        assertEquals(expected, actual, "java.util.Date should be converted to the correct LocalDate");
    }

    @Test
    void toLocalDate_nullInputReturnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        LocalDate actual = converter.convert(source, LocalDate.class);
        // THEN
        assertNull(actual, "Null source must result in null LocalDate");
    }

    @Test
    void toLocalDate_unsupportedTypeReturnsNull() {
        // GIVEN
        // Integer cannot be sensibly turned into a date
        Integer unsupported = 42;
        // WHEN
        LocalDate actual = StringConversions.toLocalDate(unsupported, converter);
        // THEN
        assertNull(actual, "Unsupported source type should result in null");
    }

    /**
     * Verifies handling of {@code null} inputs and direct {@link ZonedDateTime} values.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullHandlingProvider")
    void toLocalDate_nullHandling(Object from, LocalDate expected, String description) {
        // WHEN
        LocalDate actual = converter.convert(from, LocalDate.class);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Tests conversion from {@link LocalDateTime}, {@link Date} and ISO‑8601 {@link String}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionsProvider")
    void toLocalDate_validConversions(Object from, LocalDate expected, String description) {
        // WHEN
        LocalDate actual = converter.convert(from, LocalDate.class);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * A {@link LocalDate} should be returned unchanged (the conversion creates a
     * {@link ZonedDateTime} at start‑of‑day in the default zone and extracts the same date).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("localDateProvider")
    void toLocalDate_fromLocalDate(Object from, LocalDate expected, String description) {
        // WHEN
        LocalDate actual = converter.convert(from, LocalDate.class);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Passing a type that cannot be converted to {@link ZonedDateTime} must result in
     * an {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("unsupportedProvider")
    void toLocalDate_unsupportedTypes(Object from, String description) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> converter.convert(from, LocalDate.class), description);
    }

    @Test
    void toLocalDate_unsupportedTypeReturnsException() {
        // GIVEN
        Integer unsupported = 42;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> converter.convert(unsupported, LocalDate.class), "Unsupported source type should result in IllegalArgumentException");
    }
}