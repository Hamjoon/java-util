package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toOffsetTime_Test {

    /**
     * A mock {@link Converter}.  It is not used by the current implementation of {@code toOffsetTime},
     *  but it must be supplied because the method signature requires it.
     */
    @Mock
    Converter mockConverter;

    private static Stream<Arguments> directParsingProvider() {
        return Stream.of(Arguments.of("Valid ISO‑OFFSET‑TIME without seconds", "10:15:30+01:00", OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(1))), Arguments.of("Valid ISO‑OFFSET‑TIME with nanoseconds and negative offset", "23:59:59.999999999-05:00", OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHours(-5))));
    }

    private static Stream<Arguments> minimalParsingProvider() {
        return Stream.of(Arguments.of("ISO‑OFFSET‑TIME without seconds (seconds default to 0)", "10:15+01:00", OffsetTime.of(10, 15, 0, 0, ZoneOffset.ofHours(1))), Arguments.of("UTC designator 'Z' is accepted", "23:59Z", OffsetTime.of(23, 59, 0, 0, ZoneOffset.UTC)));
    }

    private static Stream<Arguments> fallbackParsingProvider() {
        return Stream.of(Arguments.of("Full ISO‑OFFSET‑DATE‑TIME; direct parse fails, fallback succeeds", "2021-12-03T10:15:30+02:00", OffsetDateTime.parse("2021-12-03T10:15:30+02:00"), OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2))), Arguments.of("Leap‑year date‑time with nanoseconds; fallback succeeds", "2020-02-29T23:59:59.123456789-03:00", OffsetDateTime.parse("2020-02-29T23:59:59.123456789-03:00"), OffsetTime.of(23, 59, 59, 123_456_789, ZoneOffset.ofHours(-3))));
    }

    private static Stream<Arguments> invalidFormatProvider() {
        return Stream.of(Arguments.of("Completely unparseable string", "not-a-time"), Arguments.of("Invalid month value (13)", "2021-13-01T10:00:00+01:00"));
    }

    /**
     * When the supplied string conforms to {@code ISO_OFFSET_TIME} the method should return the
     * parsed {@link OffsetTime} without invoking the fallback conversion.
     */
    @Test
    void parsesValidOffsetTimeString() {
        // given
        String isoOffsetTime = "12:34:56+02:00";
        OffsetTime expected = OffsetTime.parse(isoOffsetTime);
        // when
        OffsetTime actual = StringConversions.toOffsetTime(isoOffsetTime, mockConverter);
        // then
        assertEquals(expected, actual, "The parsed OffsetTime should match the expected value");
    }

    /**
     * When the string cannot be parsed as an {@code OffsetTime} but can be parsed as an
     * {@code OffsetDateTime}, the method should fall back to {@code toOffsetDateTime}
     * and return the time component.
     */
    @Test
    void fallsBackToOffsetDateTimeWhenParsingFails() {
        // given
        // not a pure time, so OffsetTime.parse will fail
        String isoOffsetDateTime = "2023-01-02T12:34:56+02:00";
        OffsetDateTime fallbackDateTime = OffsetDateTime.parse(isoOffsetDateTime);
        OffsetTime expected = fallbackDateTime.toOffsetTime();
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Preserve the real implementation for all static methods except the one we stub.
            mocked.when(() -> StringConversions.toOffsetDateTime(any(), any())).thenReturn(fallbackDateTime);
            // when
            OffsetTime actual = StringConversions.toOffsetTime(isoOffsetDateTime, mockConverter);
            // then
            assertEquals(expected, actual, "The result should be the OffsetTime part of the fallback OffsetDateTime");
        }
    }

    /**
     * If the fallback conversion returns {@code null}, the method should also return {@code null}.
     */
    @Test
    void returnsNullWhenFallbackConversionReturnsNull() {
        // given
        String notAnOffsetTime = "not-a-time";
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toOffsetDateTime(any(), any())).thenReturn(null);
            // when
            OffsetTime actual = StringConversions.toOffsetTime(notAnOffsetTime, mockConverter);
            // then
            assertNull(actual, "When the fallback conversion returns null, the method should return null");
        }
    }

    /**
     * If both the direct parsing and the fallback conversion throw exceptions,
     * the method must wrap the original parsing exception in an {@link IllegalArgumentException}.
     */
    @Test
    void throwsIllegalArgumentExceptionWhenBothParsingAndFallbackFail() {
        // given
        String badInput = "completely-bad";
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toOffsetDateTime(any(), any())).thenThrow(new RuntimeException("fallback failure"));
            // when / then
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(badInput, mockConverter), "An IllegalArgumentException should be thrown when both parsing strategies fail");
            assertTrue(thrown.getMessage().contains(badInput), "Exception message should contain the original input string");
        }
    }

    /* --------------------------------------------------------------
     *  Direct ISO_OFFSET_TIME parsing
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("directParsingProvider")
    void parsesDirectOffsetTime(String description, String input, OffsetTime expected) {
        // when
        OffsetTime actual = StringConversions.toOffsetTime(input, mockConverter);
        // then
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Minimal ISO_OFFSET_TIME (seconds omitted, UTC designator)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("minimalParsingProvider")
    void parsesMinimalOffsetTime(String description, String input, OffsetTime expected) {
        OffsetTime actual = StringConversions.toOffsetTime(input, mockConverter);
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Fallback to OffsetDateTime parsing
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fallbackParsingProvider")
    void fallsBackToOffsetDateTime(String description, String input, OffsetDateTime fallbackDateTime, OffsetTime expected) {
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Stub only the fallback conversion.
            mocked.when(() -> StringConversions.toOffsetDateTime(any(), any())).thenReturn(fallbackDateTime);
            OffsetTime actual = StringConversions.toOffsetTime(input, mockConverter);
            assertEquals(expected, actual, description);
        }
    }

    /* --------------------------------------------------------------
     *  Null input handling
     * -------------------------------------------------------------- */
    @Test
    void throwsNullPointerExceptionWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> StringConversions.toOffsetTime(null, mockConverter), "Casting null to String should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Non‑String input handling
     * -------------------------------------------------------------- */
    @Test
    void throwsClassCastExceptionWhenInputIsNotString() {
        Integer notAString = 123;
        assertThrows(ClassCastException.class, () -> StringConversions.toOffsetTime(notAString, mockConverter), "Passing a non‑String should cause a ClassCastException");
    }

    /* --------------------------------------------------------------
     *  Invalid format handling (both parsing attempts fail)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidFormatProvider")
    void throwsIllegalArgumentExceptionForInvalidFormats(String description, String input) {
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            // Force the fallback to also fail.
            mocked.when(() -> StringConversions.toOffsetDateTime(any(), any())).thenThrow(new RuntimeException("fallback failure"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(input, mockConverter), description);
            assertTrue(ex.getMessage().contains(input), "Exception message should contain the original input");
        }
    }

    /* --------------------------------------------------------------
     *  Whitespace handling (parsing fails, fallback also fails)
     * -------------------------------------------------------------- */
    @Test
    void throwsIllegalArgumentExceptionWhenWhitespacePreventsParsing() {
        String input = " 10:15:30+01:00 ";
        try (MockedStatic<StringConversions> mocked = mockStatic(StringConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> StringConversions.toOffsetDateTime(any(), any())).thenThrow(new RuntimeException("fallback failure"));
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toOffsetTime(input, mockConverter));
            assertTrue(ex.getMessage().contains(input), "Exception message should contain the original input with whitespace");
        }
    }
}