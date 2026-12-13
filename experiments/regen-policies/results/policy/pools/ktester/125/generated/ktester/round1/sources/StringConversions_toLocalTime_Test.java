package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.time.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalTime_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // Using a fresh, default‑configured options object provides the same behaviour
        // as the old no‑arg constructor.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> directParseProvider() {
        return Stream.of(Arguments.of("13:45:30", LocalTime.of(13, 45, 30)), Arguments.of("23:59:59.123456789", LocalTime.of(23, 59, 59, 123_456_789)), // hour‑minute format
        Arguments.of("13:45", LocalTime.of(13, 45)));
    }

    private static Stream<Arguments> fallbackSuccessProvider() {
        return Stream.of(Arguments.of("2023-08-01T13:45:30+02:00[Europe/Paris]", ZonedDateTime.parse("2023-08-01T13:45:30+02:00[Europe/Paris]"), LocalTime.of(13, 45, 30)), Arguments.of("2023-12-31T23:59:59-05:00", ZonedDateTime.parse("2023-12-31T23:59:59-05:00"), LocalTime.of(23, 59, 59)), Arguments.of("13:45:30+02:00", ZonedDateTime.parse("1970-01-01T13:45:30+02:00"), LocalTime.of(13, 45, 30)));
    }

    private static Stream<Arguments> fallbackNullProvider() {
        return Stream.of(// leading/trailing whitespace
        Arguments.of("invalid-date-string"), // empty string
        Arguments.of(" 13:45:30 "), // hour‑only format – parsing fails & fallback null
        Arguments.of(""), Arguments.of("13"));
    }

    private static Stream<Arguments> fallbackExceptionProvider() {
        return Stream.of(Arguments.of("2023-08-01T13:45:30+02:00[Europe/Paris]", new IllegalArgumentException("stubbed illegal argument")), Arguments.of(null, new NullPointerException("stubbed NPE")));
    }

    @Test
    @DisplayName("Direct LocalTime parsing succeeds")
    void testDirectParse() {
        // given
        String timeString = "12:34:56";
        // when
        LocalTime result = StringConversions.toLocalTime(timeString, converter);
        // then
        assertEquals(LocalTime.of(12, 34, 56), result);
    }

    @Test
    @DisplayName("Fallback to ZonedDateTime parsing returns the correct LocalTime")
    void testFallbackParse() {
        // given – a string that is not a plain LocalTime but is a valid ISO‑ZonedDateTime
        String zonedString = "2023-01-01T12:34:56+02:00[Europe/Paris]";
        // when
        LocalTime result = StringConversions.toLocalTime(zonedString, converter);
        // then
        assertEquals(LocalTime.of(12, 34, 56), result);
    }

    @Test
    @DisplayName("Invalid string returns null")
    void testInvalidStringReturnsNull() {
        // given
        String badString = "not-a-time";
        // when
        LocalTime result = StringConversions.toLocalTime(badString, converter);
        // then
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] fallback \"{0}\" → {1}")
    @MethodSource("fallbackSuccessProvider")
    @DisplayName("Fallback to ZonedDateTime returns correct LocalTime")
    void testFallbackSuccess(String input, ZonedDateTime zonedDateTime, LocalTime expected) {
        // Stub the static method toZonedDateTime to return the supplied ZonedDateTime.
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toZonedDateTime(eq(input), any(Converter.class))).thenReturn(zonedDateTime);
            LocalTime result = StringConversions.toLocalTime(input, converter);
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "[{index}] fallback null for \"{0}\"")
    @MethodSource("fallbackNullProvider")
    @DisplayName("Fallback returns null when toZonedDateTime yields null")
    void testFallbackReturnsNull(String input) {
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toZonedDateTime(eq(input), any(Converter.class))).thenReturn(null);
            assertNull(StringConversions.toLocalTime(input, converter));
        }
    }

    @Test
    @DisplayName("Null input results in null")
    void testNullInputReturnsNull() {
        // toZonedDateTime(null, …) is expected to return null (real implementation does)
        assertNull(StringConversions.toLocalTime(null, converter));
    }

    @Test
    @DisplayName("Non‑String argument causes ClassCastException")
    void testInvalidTypeThrowsClassCastException() {
        Integer notAString = 12345;
        assertThrows(ClassCastException.class, () -> StringConversions.toLocalTime(notAString, converter));
    }

    @ParameterizedTest(name = "[{index}] toZonedDateTime throws {1}")
    @MethodSource("fallbackExceptionProvider")
    @DisplayName("Unchecked exception from toZonedDateTime propagates")
    void testFallbackExceptionPropagation(String input, RuntimeException toThrow) {
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toZonedDateTime(eq(input), any(Converter.class))).thenThrow(toThrow);
            RuntimeException ex = assertThrows(toThrow.getClass(), () -> StringConversions.toLocalTime(input, converter));
            assertSame(toThrow.getClass(), ex.getClass());
        }
    }

    @Test
    @DisplayName("Existing sanity checks remain functional")
    void existingTestsStayGreen() {
        // Direct parse
        assertEquals(LocalTime.of(12, 34, 56), StringConversions.toLocalTime("12:34:56", converter));
        // Fallback with real toZonedDateTime (no mocking)
        assertEquals(LocalTime.of(12, 34, 56), StringConversions.toLocalTime("2023-01-01T12:34:56+02:00[Europe/Paris]", converter));
        // Completely invalid string returns null
        assertNull(StringConversions.toLocalTime("not-a-time", converter));
    }
}