package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDuration_Test {

    /**
     * The Converter is not used by {@code toDuration}, but we provide a mock to satisfy the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(// Group: Valid duration parsing
        Arguments.of("PT20.345S", "PT20.345S"), // 2 days = 48h + 3h + 4m = 51h4m
        Arguments.of("P2DT3H4M", "PT51H4M"), Arguments.of("PT0S", "PT0S"), // Group: Valid duration parsing - additional
        Arguments.of("PT5M30.123S", "PT5M30.123S"), // 1 week = 7 days = 168 hours
        Arguments.of("P1W", "PT168H"), Arguments.of("-PT6H3M", "-PT6H3M"), Arguments.of("P10675199DT2H48M5.4775808S", "P10675199DT2H48M5.4775808S"));
    }

    private static Stream<Arguments> invalidDurationProvider() {
        return Stream.of(// Group: Invalid duration parsing
        Arguments.of("invalid-format"), Arguments.of(""), Arguments.of(null), // non‑String input
        Arguments.of(12345), // Group: Invalid duration parsing - additional
        // leading/trailing whitespace
        Arguments.of(" PT20S "), // unsupported plus sign
        Arguments.of("+PT5M"), // years/months not supported by Duration
        Arguments.of("P3Y6M4D"), // non‑String object
        Arguments.of(new StringBuilder("PT10S")), // only whitespace
        Arguments.of("   "));
    }

    private static Stream<Arguments> overflowDurationProvider() {
        return Stream.of(// Group: Overflow duration parsing
        // Long.MAX_VALUE seconds + 1
        Arguments.of("PT9223372036854775808S"), // Long.MIN_VALUE seconds - 1
        Arguments.of("-PT9223372036854775809S"));
    }

    @Test
    void toDuration_ValidIsoString_ReturnsCorrectDuration() {
        // given
        // 15 minutes, 30.5 seconds
        String iso = "PT15M30.5S";
        Duration expected = Duration.parse(iso);
        // when
        Duration actual = StringConversions.toDuration(iso, mockConverter);
        // then
        assertEquals(expected, actual, () -> "Duration parsed from '" + iso + "' should match expected value");
    }

    @Test
    void toDuration_ValidSimpleString_ReturnsCorrectDuration() {
        // given
        // 20.345 seconds
        String iso = "PT20.345S";
        Duration expected = Duration.parse(iso);
        // when
        Duration actual = StringConversions.toDuration(iso, mockConverter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toDuration_InvalidString_ThrowsIllegalArgumentException() {
        // given
        String bad = "not-a-duration";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(bad, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception message should indicate parsing failure");
    }

    @Test
    void toDuration_NullInput_ThrowsIllegalArgumentException() {
        // given
        Object nullObj = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(nullObj, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception message should indicate parsing failure for null input");
    }

    /**
     * Valid ISO‑8601 duration strings – the expected value is expressed as a string
     * that can be parsed again with {@link Duration#parse(CharSequence)}.
     */
    @ParameterizedTest(name = "[valid] from={0}")
    @MethodSource("validDurationProvider")
    void toDuration_ValidInputs_ReturnsExpectedDuration(Object from, String expectedString) {
        Duration expected = Duration.parse(expectedString);
        Duration actual = StringConversions.toDuration(from, mockConverter);
        assertEquals(expected, actual, () -> "Parsed duration does not match expected for input: " + from);
    }

    /**
     * Inputs that should cause an {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "[invalid] from={0}")
    @MethodSource("invalidDurationProvider")
    void toDuration_InvalidInputs_ThrowsIllegalArgumentException(Object from) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(from, mockConverter), () -> "Expected IllegalArgumentException for input: " + from);
    }

    /**
     * Inputs that overflow the range of {@link Duration} – also expected to be wrapped
     * in {@link IllegalArgumentException}.
     */
    @ParameterizedTest(name = "[overflow] from={0}")
    @MethodSource("overflowDurationProvider")
    void toDuration_OverflowInputs_ThrowsIllegalArgumentException(Object from) {
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(from, mockConverter), () -> "Expected IllegalArgumentException for overflow input: " + from);
    }
}
