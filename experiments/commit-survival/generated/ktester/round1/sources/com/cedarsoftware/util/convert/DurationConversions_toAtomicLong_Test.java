package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.Instant;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
// <-- added
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toAtomicLong_Test {

    @Mock
    private Converter // not used by the method but required for the signature
    mockConverter;

    private static Stream<org.junit.jupiter.params.provider.Arguments> normalConversionProvider() {
        return Stream.of(// 5 000 ms
        arguments(// 5 000 ms
        "Standard positive duration", Duration.ofSeconds(5), 5_000L), // 0 ms
        arguments(// 0 ms
        "Zero duration", Duration.ZERO, 0L), // -123 ms
        arguments(// -123 ms
        "Negative duration is allowed", Duration.ofMillis(-123), -123L));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> subMillisecondProvider() {
        return Stream.of(arguments("1.5 seconds → 1500 ms (500 000 000 ns are truncated to 500 ms)", Duration.ofSeconds(1, 500_000_000L), 1_500L), arguments("Duration less than a millisecond → 0 ms", Duration.ofNanos(999), 0L));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> nonDurationProvider() {
        return Stream.of(arguments("String value", "not a duration"), arguments("Instant value", Instant.now()));
    }

    @Test
    void toAtomicLong_withPositiveDuration_returnsCorrectAtomicLong() {
        // given
        // 123.456 seconds
        Duration duration = Duration.ofSeconds(123, 456_000_000);
        long expectedMillis = duration.toMillis();
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, mockConverter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(expectedMillis, result.get(), "AtomicLong should contain the duration in milliseconds");
    }

    @Test
    void toAtomicLong_withZeroDuration_returnsZeroAtomicLong() {
        // given
        Duration zero = Duration.ZERO;
        // when
        AtomicLong result = DurationConversions.toAtomicLong(zero, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_withNullFrom_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DurationConversions.toAtomicLong(nullObj, mockConverter));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void toAtomicLong_normalConversions(String description, Duration input, long expectedMillis) {
        // when
        AtomicLong result = DurationConversions.toAtomicLong(input, mockConverter);
        // then
        assertNotNull(result, "Result must never be null");
        assertEquals(expectedMillis, result.get(), "AtomicLong should contain the exact millisecond representation");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("subMillisecondProvider")
    void toAtomicLong_subMillisecondTruncation(String description, Duration input, long expectedMillis) {
        AtomicLong result = DurationConversions.toAtomicLong(input, mockConverter);
        assertNotNull(result);
        assertEquals(expectedMillis, result.get(), "Duration.toMillis() truncates nanoseconds, so the result must match the truncated value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toAtomicLong_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DurationConversions.toAtomicLong(null, mockConverter), "Casting a null reference to Duration must raise NPE");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonDurationProvider")
    void toAtomicLong_nonDurationInput_throwsClassCastException(String description, Object input) {
        assertThrows(ClassCastException.class, () -> DurationConversions.toAtomicLong(input, mockConverter), "A non‑Duration argument must cause a ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toAtomicLong_overflowDuration_throwsArithmeticException() {
        // Compute a duration whose total milliseconds exceed Long.MAX_VALUE.
        // Long.MAX_VALUE / (24*60*60*1000) gives the maximum whole days that fit.
        long maxWholeDays = Long.MAX_VALUE / (24L * 60L * 60L * 1000L);
        // one day too many
        Duration overflow = Duration.ofDays(maxWholeDays + 1);
        assertThrows(ArithmeticException.class, () -> DurationConversions.toAtomicLong(overflow, mockConverter), "toMillis() should overflow and throw ArithmeticException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toAtomicLong_nonNullConverter_ignoresConverterAndReturnsCorrectValue() {
        // given
        // 2000 ms
        Duration duration = Duration.ofSeconds(2);
        // a distinct mock
        // <-- corrected
        Converter anotherMock = Mockito.mock(Converter.class);
        // when
        AtomicLong result = DurationConversions.toAtomicLong(duration, anotherMock);
        // then
        assertNotNull(result);
        assertEquals(2_000L, result.get(), "Result must be based solely on the Duration, regardless of the Converter instance");
    }
}
