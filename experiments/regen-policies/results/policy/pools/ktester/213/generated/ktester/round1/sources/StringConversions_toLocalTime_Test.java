package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.time.ZoneId;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocalTime_Test {

    private static ConverterOptions options;

    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate via an anonymous subclass.
        options = new ConverterOptions() {
        };
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Converter for each test to avoid cross‑test state
        converter = new Converter(options);
    }

    private static Stream<Arguments> validLocalTimeProvider() {
        return Stream.of(Arguments.of("13:45:30", LocalTime.of(13, 45, 30)), Arguments.of("00:00", LocalTime.of(0, 0)), Arguments.of("23:59:59.999999999", LocalTime.of(23, 59, 59, 999_999_999)));
    }

    private static Stream<Arguments> zonedDateTimeFallbackProvider() {
        return Stream.of(// offset + zone id
        Arguments.of("2023-08-15T13:45:30+02:00[Europe/Paris]", LocalTime.of(13, 45, 30)), // UTC (Z) without explicit zone id
        Arguments.of("2021-12-31T23:59:59Z", LocalTime.of(23, 59, 59)), // offset only (no zone id)
        Arguments.of("2023-08-15T13:45:30+02:00", LocalTime.of(13, 45, 30)), // zone id only (no offset)
        Arguments.of("2023-08-15T13:45:30[Europe/Paris]", LocalTime.of(13, 45, 30)));
    }

    private static Stream<Arguments> unparseableProvider() {
        return Stream.of(Arguments.of("not-a-date"), Arguments.of(""), // invalid seconds
        Arguments.of("13:45:60"), // invalid hour
        Arguments.of("24:00"), // leading/trailing whitespace
        Arguments.of(" 13:45:30 "), // date only
        Arguments.of("2023-08-15"), // date with trailing T
        Arguments.of("2023-08-15T"), // time with offset but no date
        Arguments.of("13:45+02:00"));
    }

    private static Stream<Arguments> nonStringInputProvider() {
        return Stream.of(// Integer
        Arguments.of(123), // Boolean
        Arguments.of(true), // Arbitrary Map
        Arguments.of(Map.of("some", "object")));
    }

    /**
     * When the supplied string is a valid {@link LocalTime} representation,
     * the method should return the parsed {@code LocalTime} directly.
     */
    @Test
    void parsesValidLocalTimeString() {
        String source = "10:15:30";
        LocalTime expected = LocalTime.of(10, 15, 30);
        LocalTime actual = StringConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "The LocalTime should be parsed directly from the string");
    }

    /**
     * When the string cannot be parsed as a {@code LocalTime} but can be parsed as a
     * {@link ZonedDateTime}, the method should return the time component of that
     * {@code ZonedDateTime}.
     */
    @Test
    void fallsBackToZonedDateTimeParsing() {
        // Example ISO‑8601 string that parses to a ZonedDateTime
        String source = "2023-08-15T13:45:30+02:00[Europe/Paris]";
        LocalTime expected = LocalTime.of(13, 45, 30);
        // Mock the static helper to return a proper ZonedDateTime for the given string.
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            ZonedDateTime zdt = ZonedDateTime.parse(source);
            mocked.when(() -> StringConversions.toZonedDateTime(eq(source), any())).thenReturn(zdt);
            LocalTime actual = StringConversions.toLocalTime(source, converter);
            assertEquals(expected, actual, () -> "Fallback should extract LocalTime " + expected + " from ZonedDateTime");
        }
    }

    /**
     * When both {@code LocalTime.parse} and {@code toZonedDateTime} fail,
     * the method must return {@code null}.  We mock the static {@code toZonedDateTime}
     * method to force a {@code null} return.
     */
    @Test
    void returnsNullWhenZonedDateTimeConversionFails() {
        String source = "not-a-time";
        // Mock only the static toZonedDateTime method; let the rest of StringConversions behave normally.
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            // Stub the helper to return null for any input.
            mocked.when(() -> StringConversions.toZonedDateTime(anyString(), any())).thenReturn(null);
            LocalTime result = StringConversions.toLocalTime(source, converter);
            assertNull(result, "If both parsing attempts fail, the method should return null");
        }
    }

    @ParameterizedTest(name = "[{index}] unparseable ''{0}'' → null")
    @MethodSource("unparseableProvider")
    void returnsNullWhenBothParsingAttemptsFail(String source) {
        // Force the fallback to return null regardless of input.
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toZonedDateTime(anyString(), any())).thenReturn(null);
            LocalTime result = StringConversions.toLocalTime(source, converter);
            assertNull(result, () -> "Both parsing attempts should fail for '" + source + "' resulting in null");
        }
    }

    @Test
    void nullInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toLocalTime(null, converter), "Passing null as the source should trigger NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] non‑String input {0} → ClassCastException")
    @MethodSource("nonStringInputProvider")
    void nonStringInputThrowsClassCastException(Object nonString) {
        assertThrows(ClassCastException.class, () -> StringConversions.toLocalTime(nonString, converter), () -> "Input of type " + nonString.getClass().getSimpleName() + " should cause ClassCastException");
    }

    @Test
    void converterExceptionPropagatesDuringFallback() {
        String source = "invalid-for-localtime-but-valid-for-zdt";
        // Create a dummy converter instance to identify the call.
        Converter throwingConverter = new Converter(options);
        // Mock the static fallback to throw a RuntimeException when invoked with this converter.
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class, Mockito.CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toZonedDateTime(eq(source), same(throwingConverter))).thenThrow(new RuntimeException("Converter failure"));
            RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toLocalTime(source, throwingConverter), "Exception from the converter should propagate out of toLocalTime");
            assertEquals("Converter failure", ex.getMessage(), "The propagated exception should retain the original message");
        }
    }

    /**
     * When the supplied string is a valid {@link LocalTime} representation,
     * the method should return the parsed {@code LocalTime} directly.
     */
    @Test
    void parsesValidLocalTimeString_legacy() {
        String source = "10:15:30";
        LocalTime expected = LocalTime.of(10, 15, 30);
        LocalTime actual = StringConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "The LocalTime should be parsed directly from the string");
    }

    /**
     * When the string cannot be parsed as a {@code LocalTime} but can be parsed as a
     * {@link ZonedDateTime}, the method should return the time component of that
     * {@code ZonedDateTime}.
     */
    @Test
    void fallsBackToZonedDateTimeParsing_legacy() {
        // ISO‑8601 offset date‑time – not a pure LocalTime
        String source = "2023-03-25T14:45:30+02:00";
        LocalTime expected = LocalTime.of(14, 45, 30);
        LocalTime actual = StringConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "When LocalTime parsing fails, the method should extract the time from ZonedDateTime");
    }
}
