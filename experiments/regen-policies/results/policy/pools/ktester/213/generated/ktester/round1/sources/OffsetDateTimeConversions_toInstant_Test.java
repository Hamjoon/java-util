package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OffsetDateTimeConversions_toInstant_Test {

    /**
     * The {@link Converter} instance required by the static conversion methods.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // No special configuration needed – the conversion does not depend on the Converter.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Provider for all successful conversions.
     */
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Simple positive offset
        arguments(OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.ofHours(2)), null, OffsetDateTime.of(2023, 5, 15, 10, 30, 45, 123_000_000, ZoneOffset.ofHours(2)).toInstant()), // UTC – no offset
        arguments(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant()), // Negative offset with nanoseconds
        arguments(OffsetDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)), null, OffsetDateTime.of(2000, 2, 29, 23, 59, 59, 999_999_999, ZoneOffset.ofHoursMinutes(-5, -30)).toInstant()), // Maximum positive offset (+18:00)
        arguments(OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(18)), null, OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(18)).toInstant()), // Maximum negative offset (‑18:00)
        arguments(OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-18)), null, OffsetDateTime.of(2023, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-18)).toInstant()), // Pre‑epoch UTC with nanoseconds
        arguments(OffsetDateTime.of(1969, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC), null, OffsetDateTime.of(1969, 12, 31, 23, 59, 59, 999_999_999, ZoneOffset.UTC).toInstant()), // Offset with non‑hour minutes and nanoseconds (+05:45)
        arguments(OffsetDateTime.of(2023, 3, 10, 12, 34, 56, 123_456_789, ZoneOffset.ofHoursMinutes(5, 45)), null, OffsetDateTime.of(2023, 3, 10, 12, 34, 56, 123_456_789, ZoneOffset.ofHoursMinutes(5, 45)).toInstant()), // Arbitrary date – converter argument ignored (null)
        arguments(OffsetDateTime.of(1965, 7, 20, 12, 0, 0, 0, ZoneOffset.UTC), null, OffsetDateTime.of(1965, 7, 20, 12, 0, 0, 0, ZoneOffset.UTC).toInstant()), // Another arbitrary date – converter argument ignored (null)
        arguments(OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), null, OffsetDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant()), // Simple UTC conversion
        arguments(OffsetDateTime.of(2022, 6, 30, 15, 0, 0, 0, ZoneOffset.UTC), null, OffsetDateTime.of(2022, 6, 30, 15, 0, 0, 0, ZoneOffset.UTC).toInstant()));
    }

    /**
     * Provider for cases that must result in an exception.
     */
    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null source
        arguments(null, null, NullPointerException.class, "null source"), // Incompatible type – String
        arguments("2023-05-15T10:30:45+02:00", null, ClassCastException.class, "String cannot be cast to OffsetDateTime"), // Incompatible type – LocalDateTime
        arguments(LocalDateTime.of(2023, 5, 15, 10, 30, 45), null, ClassCastException.class, "LocalDateTime cannot be cast to OffsetDateTime"), // Year far beyond Instant range – positive
        arguments(OffsetDateTime.of(999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, DateTimeException.class, "Year far beyond Instant range should throw DateTimeException"), // Year far beyond Instant range – negative
        arguments(OffsetDateTime.of(-999_999_999, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC), null, DateTimeException.class, "Year far before Instant range should throw DateTimeException"));
    }

//     @Test
//     @DisplayName("toInstant returns the correct Instant for a valid OffsetDateTime")
//     void testToInstantWithValidOffsetDateTime() {
//         // given
//         OffsetDateTime odt = OffsetDateTime.of(// year
//         2023, // month
//         5, // day
//         15, // hour
//         10, // minute
//         12, // second
//         34, // nanosecond (note: this exceeds the valid range, so we split)
//         56_123_456_789, ZoneOffset.UTC);
//         // The nanosecond part must be < 1_000_000_000; the above value is split into seconds + nanos.
//         odt = odt.withNano(56_123_456_789 % 1_000_000_000);
//         Instant expected = odt.toInstant();
//         // when
//         Instant actual = OffsetDateTimeConversions.toInstant(odt, converter);
//         // then
//         assertEquals(expected, actual, "The Instant produced by toInstant should match the OffsetDateTime's Instant");
//     }

    @Test
    @DisplayName("toInstant throws ClassCastException for an incompatible source type")
    void testToInstantWithIncompatibleType() {
        // given
        String notAnOffsetDateTime = "2023-05-10T12:34:56Z";
        // when / then
        assertThrows(ClassCastException.class, () -> OffsetDateTimeConversions.toInstant(notAnOffsetDateTime, converter), "A ClassCastException should be thrown when the source object is not an OffsetDateTime");
    }

    @Test
    @DisplayName("toInstant throws NullPointerException when the source is null")
    void testToInstantWithNullSource() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetDateTimeConversions.toInstant(nullSource, converter), "A NullPointerException should be thrown when the source object is null");
    }

    @ParameterizedTest(name = "[{index}] {2} – converter {1}")
    @MethodSource("validConversionProvider")
    @DisplayName("toInstant correctly converts various valid OffsetDateTime instances")
    void testToInstantValidConversions(OffsetDateTime from, Converter customConverter, Instant expected) {
        // Use the supplied custom converter if present; otherwise fall back to the default one.
        Converter usedConverter = (customConverter != null) ? customConverter : converter;
        Instant actual = OffsetDateTimeConversions.toInstant(from, usedConverter);
        assertEquals(expected, actual, () -> "Conversion of " + from + " should yield " + expected);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionProvider")
    @DisplayName("toInstant propagates expected exceptions for invalid inputs")
    void testToInstantExceptionScenarios(Object from, Converter customConverter, Class<? extends Throwable> expectedException, String description) {
        Converter usedConverter = (customConverter != null) ? customConverter : converter;
        assertThrows(expectedException, () -> OffsetDateTimeConversions.toInstant(from, usedConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}