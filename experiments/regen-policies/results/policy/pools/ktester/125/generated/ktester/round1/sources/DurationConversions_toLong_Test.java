package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

class DurationConversions_toLong_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options is sufficient for these tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference – helps garbage collection in long test suites.
        converter = null;
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Regular positive duration
        Arguments.of("A regular positive Duration should be converted to its exact millisecond value.", Duration.ofMillis(12_345), null, 12_345L), // Zero duration – converter is a mock to prove it is ignored
        Arguments.of("Zero‑length Duration must return 0 milliseconds; the converter argument is ignored.", Duration.ofSeconds(0), Mockito.mock(Converter.class), 0L), // Negative duration
        Arguments.of("Negative Duration should produce a negative millisecond count.", Duration.ofSeconds(-10), null, -10_000L), // Sub‑millisecond truncation – less than 1 ms becomes 0
        Arguments.of("A Duration whose nanosecond part is less than one millisecond should be truncated to 0 milliseconds.", Duration.ofNanos(1_500), null, 0L), // 1.5 ms truncates to 1 ms
        Arguments.of("A Duration with exactly 1.5 ms (1 500 000 ns) should be truncated to 1 millisecond.", Duration.ofNanos(1_500_000), null, 1L), // Large but in‑range duration (1 day)
        Arguments.of("A large but still safely representable Duration (1 day) must be converted to its exact millisecond count.", Duration.ofDays(1), Mockito.mock(Converter.class), 86_400_000L));
    }

    private static Stream<Arguments> invalidConversionsProvider() {
        return Stream.of(// Null source object – cast to Duration triggers NPE
        Arguments.of("Passing a null reference as the source object should cause a NullPointerException because the method casts the argument to Duration before any null‑check.", null, null, NullPointerException.class), // Wrong type – String instead of Duration
        Arguments.of("Supplying an object that is not a Duration (e.g., a String) must result in a ClassCastException when the cast to Duration is performed.", "not a duration", null, ClassCastException.class), // Overflow – Duration exceeds Long.MAX_VALUE milliseconds
        Arguments.of("When the Duration exceeds the range of a signed 64‑bit millisecond value, Duration.toMillis() throws an ArithmeticException due to overflow.", // Create a Duration that will overflow when converted to millis
        Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1, 0), null, ArithmeticException.class));
    }

    @Test
    void toLong_returnsMillis_forPositiveDuration() {
        // GIVEN
        // 123.456 seconds
        Duration duration = Duration.ofSeconds(123, 456_000_000);
        long expected = duration.toMillis();
        // WHEN
        long actual = DurationConversions.toLong(duration, converter);
        // THEN
        assertEquals(expected, actual, "toLong should return the exact millisecond value of the supplied Duration");
    }

    @Test
    void toLong_returnsZero_forZeroDuration() {
        // GIVEN
        Duration duration = Duration.ZERO;
        long expected = 0L;
        // WHEN
        long actual = DurationConversions.toLong(duration, converter);
        // THEN
        assertEquals(expected, actual, "Zero Duration must be converted to 0 milliseconds");
    }

    @Test
    void toLong_handlesNegativeDuration() {
        // GIVEN
        // -10.5 seconds
        Duration duration = Duration.ofSeconds(-10, -500_000_000);
        long expected = duration.toMillis();
        // WHEN
        long actual = DurationConversions.toLong(duration, converter);
        // THEN
        assertEquals(expected, actual, "Negative Duration should be converted to its negative millisecond representation");
    }

    @Test
    void toLong_throwsClassCastException_whenObjectIsNotDuration() {
        // GIVEN
        Object notADuration = "I am not a Duration";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DurationConversions.toLong(notADuration, converter), "Passing a non‑Duration object must result in a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionsProvider")
    void toLong_validDurations(String description, Duration input, Converter conv, long expected) {
        // WHEN
        long actual = DurationConversions.toLong(input, conv);
        // THEN
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidConversionsProvider")
    void toLong_invalidInputs(String description, Object input, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> DurationConversions.toLong(input, conv), description);
    }
}