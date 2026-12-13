package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DateTimeException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toInstant_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Provider for all successful conversion cases.
     */
    static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Valid conversions – group “Valid conversions”
        Arguments.of(new BigDecimal("1622548800"), "2021-06-01T12:00:00Z", "Whole number of seconds without fractional part should produce an Instant with zero nanoseconds."), Arguments.of(new BigDecimal("1622548800.123456789"), "2021-06-01T12:00:00.123456789Z", "Positive fractional seconds with exactly 9 decimal places should be converted to the corresponding nanosecond component."), Arguments.of(new BigDecimal("1622548800.5"), "2021-06-01T12:00:00.500000000Z", "Positive fractional seconds with fewer than 9 decimal places should be scaled to nanoseconds (0.5 s → 500 000 000 ns)."), Arguments.of(new BigDecimal("-10"), "1969-12-31T23:59:50Z", "Negative whole seconds should produce an Instant before the epoch with zero nanoseconds."), Arguments.of(new BigDecimal("-10.75"), "1969-12-31T23:59:49.250000000Z", "Negative fractional seconds should be normalized: -10.75 s → -11 s + 250 000 000 ns."), Arguments.of(BigDecimal.ZERO, "1970-01-01T00:00:00Z", "Zero seconds should map to the epoch instant."), Arguments.of(new BigDecimal("1.9999999999"), "1970-01-01T00:00:01.999999999Z", "Fractional part with more than 9 decimal places is truncated after scaling to nanoseconds."), // Edge cases – group “Edge cases and overflow”
        Arguments.of(new BigDecimal("0.000000001"), "1970-01-01T00:00:00.000000001Z", "Minimum positive fractional second (1 ns) should be represented correctly."), Arguments.of(new BigDecimal("1.0000000009"), "1970-01-01T00:00:01Z", "Fractional part beyond 9 digits is truncated; 0.0000000009 s becomes 0 ns."), Arguments.of(new BigDecimal("0.9999999999"), "1970-01-01T00:00:00.999999999Z", "Fractional seconds that would overflow a second are truncated (no overflow occurs after truncation)."), Arguments.of(new BigDecimal("-0.000000001"), "1969-12-31T23:59:59.999999999Z", "Negative sub‑nanosecond value should borrow one second, leaving 999 999 999 ns of the previous second."), Arguments.of(new BigDecimal("-0.9999999999"), "1969-12-31T23:59:59.000000001Z", "Negative fractional seconds that cross a whole‑second boundary are normalized correctly."), // Large values – group “Large values”
        Arguments.of(new BigDecimal("9223372036854775807"), "2262-04-11T23:47:16.854775807Z", "Maximum positive long seconds should be converted without nanoseconds."), Arguments.of(new BigDecimal("9223372036854775807.999999999"), "2262-04-11T23:47:16.854775807Z", "Maximum long seconds with the maximum nanosecond fraction; nanoseconds are within range and should be preserved."));
    }

    /**
     * Provider for cases that must throw an exception.
     */
    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null and type safety – group “Null and type safety”
        Arguments.of(null, NullPointerException.class, "Passing a null `from` argument should result in a NullPointerException because the method casts it to BigDecimal."), Arguments.of("12345", ClassCastException.class, "A String is not a BigDecimal; the cast should throw ClassCastException."), Arguments.of(Integer.valueOf(123), ClassCastException.class, "An Integer is not a BigDecimal; the cast should throw ClassCastException."), // Overflow and range exceptions – group “Overflow and range exceptions”
        Arguments.of(new BigDecimal("31556889864403200"), DateTimeException.class, "Positive seconds larger than Instant.MAX (31556889864403199) should cause a DateTimeException."), Arguments.of(new BigDecimal("-31557014167219201"), DateTimeException.class, "Negative seconds smaller than Instant.MIN (-31557014167219200) should cause a DateTimeException."));
    }

    @Test
    void toInstant_withWholeSeconds_returnsExactInstant() {
        // given
        // an arbitrary epoch second
        BigDecimal input = BigDecimal.valueOf(1_617_283_945L);
        // when
        Instant result = BigDecimalConversions.toInstant(input, mockConverter);
        // then
        Instant expected = Instant.ofEpochSecond(1_617_283_945L, 0L);
        assertEquals(expected, result, "Instant should match the whole‑second value");
    }

    @Test
    void toInstant_withFractionalSeconds_convertsFractionToNanos() {
        // given
        // 12345.6789 seconds → 678,900,000 nanos
        BigDecimal input = new BigDecimal("12345.6789");
        // when
        Instant result = BigDecimalConversions.toInstant(input, mockConverter);
        // then
        Instant expected = Instant.ofEpochSecond(12_345L, 678_900_000L);
        assertEquals(expected, result, "Instant should contain the correct nanosecond part");
    }

    @Test
    void toInstant_withNegativeFractionalSeconds_handlesNegativeNanos() {
        // given
        // -12345.6789 seconds → -678,900,000 nanos (Instant normalises the value)
        BigDecimal input = new BigDecimal("-12345.6789");
        // when
        Instant result = BigDecimalConversions.toInstant(input, mockConverter);
        // then
        // Instant.ofEpochSecond normalises negative nanos, so we compute the expected value
        // -12345 seconds and -678,900,000 nanos = -(12345 * 1_000_000_000 + 678,900,000) nanoseconds
        long totalNanos = -(12_345L * 1_000_000_000L + 678_900_000L);
        Instant expected = Instant.ofEpochSecond(totalNanos / 1_000_000_000L, totalNanos % 1_000_000_000L);
        assertEquals(expected, result, "Instant should correctly represent negative fractional seconds");
    }

    @Test
    void toInstant_withZero_returnsEpoch() {
        // given
        BigDecimal input = BigDecimal.ZERO;
        // when
        Instant result = BigDecimalConversions.toInstant(input, mockConverter);
        // then
        assertEquals(Instant.EPOCH, result, "Zero should map to the epoch instant");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionsProvider")
    void toInstant_validConversions(BigDecimal from, String expectedIso, String description) {
        // when
        Instant result = BigDecimalConversions.toInstant(from, mockConverter);
        // then
        Instant expected = Instant.parse(expectedIso);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionProvider")
    void toInstant_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> BigDecimalConversions.toInstant(from, mockConverter), description);
    }
}
