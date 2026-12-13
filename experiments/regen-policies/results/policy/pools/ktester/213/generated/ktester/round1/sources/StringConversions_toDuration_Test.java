package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toDuration_Test {

    /**
     * The {@link Converter} is not used by {@code StringConversions.toDuration},
     * but a non‑null instance is required by the method signature.
     */
    @Mock
    Converter mockConverter;

    /**
     * Provides a stream of test arguments:
     * <ul>
     *   <li>first argument – the {@code from} object passed to {@code toDuration}.</li>
     *   <li>second argument – the expected {@link Duration} (null if an exception is expected).</li>
     *   <li>third argument – a fragment of the expected exception message (null if no exception).</li>
     * </ul>
     */
    static Stream<Arguments> durationTestCases() {
        return Stream.of(// 1. Non‑String input
        Arguments.of(123, null, "Expected a String"), // 2. Integer string – whole seconds
        Arguments.of("123", Duration.ofSeconds(123), null), // 3. Decimal seconds
        Arguments.of("123.456", Duration.ofSeconds(123, 456_000_000), null), // 4. Negative decimal seconds
        Arguments.of("-5.25", Duration.ofSeconds(-5, -250_000_000), null), // 5. Whitespace‑trimmed decimal
        Arguments.of("  42.5  ", Duration.ofSeconds(42, 500_000_000), null), // 6. Valid ISO‑8601 duration
        Arguments.of("PT1H2M3.456S", Duration.ofHours(1).plusMinutes(2).plusSeconds(3).plusNanos(456_000_000), null), // 7. Negative ISO‑8601 duration
        Arguments.of("-PT6H3M", Duration.parse("-PT6H3M"), null), // 8. Completely invalid string
        Arguments.of("not-a-duration", null, "Unable to parse"), // 9. Trailing dot – not a valid decimal
        Arguments.of("123.", null, "Unable to parse"), // 10. Null input
        Arguments.of(null, null, "Expected a String"), // 11. Empty string
        Arguments.of("", null, "Unable to parse"), // 12. Only whitespace
        Arguments.of("   ", null, "Unable to parse"), // 13. Leading plus sign – not allowed by pattern
        Arguments.of("+12.34", null, "Unable to parse"), // 14. Fraction without leading digit
        Arguments.of(".5", null, "Unable to parse"), // 15. More than 9 fraction digits – truncated to nanoseconds
        Arguments.of("1.1234567891", Duration.ofSeconds(1, 123_456_789), null), // 16. Decimal exceeding Long.MAX_VALUE – overflow
        Arguments.of("9223372036854775808", null, "Unable to parse"), // 17. ISO period of 3 days (converted to 72 hours)
        Arguments.of("P3D", Duration.ofHours(72), null), // 18. Weeks not supported by Duration.parse
        Arguments.of("P2W", null, "Unable to parse"), // 19. Years not supported by Duration.parse
        Arguments.of("P1Y", null, "Unable to parse"), // 20. Explicit zero duration
        Arguments.of("PT0S", Duration.ZERO, null), // 21. Negative zero decimal – results in zero duration
        Arguments.of("-0", Duration.ZERO, null), // 22. Decimal with trailing zeros
        Arguments.of("123.000", Duration.ofSeconds(123, 0), null), // 23. CharSequence that is not a String
        Arguments.of(new StringBuilder("123"), null, "Expected a String"), // 24. Decimal less than Long.MIN_VALUE – overflow
        Arguments.of("-9223372036854775809", null, "Unable to parse"), // 25. Lone minus sign
        Arguments.of("-", null, "Unable to parse"), // 26. Lone plus sign
        Arguments.of("+", null, "Unable to parse"), // 27. Non‑breaking space (U+00A0) – trim does not remove it
        Arguments.of("\u00A0 5", null, "Unable to parse"), // 28. Incomplete ISO‑8601 string
        Arguments.of("PT", null, "Unable to parse"), // 29. Decimal zero
        Arguments.of("0", Duration.ZERO, null));
    }

    @Test
    void toDuration_throwsWhenSourceIsNotString() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(123, mockConverter));
        assertTrue(ex.getMessage().contains("Expected a String"));
    }

    @Test
    void toDuration_parsesDecimalSeconds() {
        // "123.456" → 123 seconds + 456 000 000 nanos
        Duration result = StringConversions.toDuration("123.456", mockConverter);
        assertEquals(Duration.ofSeconds(123, 456_000_000), result);
    }

    @Test
    void toDuration_parsesNegativeDecimalSeconds() {
        Duration result = StringConversions.toDuration("-2.5", mockConverter);
        assertEquals(Duration.ofSeconds(-2, -500_000_000), result);
    }

    @Test
    void toDuration_trimsInputBeforeParsing() {
        Duration result = StringConversions.toDuration("   PT1H   ", mockConverter);
        assertEquals(Duration.ofHours(1), result);
    }

    @Test
    void toDuration_parsesIso8601Duration() {
        // PT1H2M3.456S = 1 hour, 2 minutes, 3.456 seconds
        Duration expected = Duration.ofHours(1).plusMinutes(2).plusSeconds(3).plusNanos(456_000_000);
        Duration result = StringConversions.toDuration("PT1H2M3.456S", mockConverter);
        assertEquals(expected, result);
    }

    @Test
    void toDuration_throwsWhenStringCannotBeParsed() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration("not-a-duration", mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"));
        assertNotNull(ex.getCause());
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("durationTestCases")
    void toDuration_parameterised(Object from, Duration expectedDuration, String expectedExceptionMessage) {
        if (expectedExceptionMessage != null) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toDuration(from, mockConverter));
            assertTrue(ex.getMessage().contains(expectedExceptionMessage), () -> "Exception message [" + ex.getMessage() + "] should contain [" + expectedExceptionMessage + "]");
        } else {
            Duration result = StringConversions.toDuration(from, mockConverter);
            assertEquals(expectedDuration, result, () -> "Expected Duration " + expectedDuration + " but got " + result);
        }
    }
}
