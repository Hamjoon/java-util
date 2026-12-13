package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toDouble_Test {

    /**
     * A mock Converter – the implementation of {@code toDouble} does not use it,
     *  but the method signature requires it.
     */
    @Mock
    private Converter mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(mockConverter);
    }

    /**
     * Supplies the various {@link LocalTime} instances together with the expected
     *  double value (seconds) and a human‑readable description.
     */
    private static Stream<Arguments> provideLocalTimes() {
        return Stream.of(// Midnight
        Arguments.of(LocalTime.MIDNIGHT, LocalTime.MIDNIGHT.toNanoOfDay() / 1e9, "Midnight should be converted to 0.0 seconds."), // Noon
        Arguments.of(LocalTime.NOON, LocalTime.NOON.toNanoOfDay() / 1e9, "Noon (12:00:00) should be converted to 43200.0 seconds."), // Specific time 01:23:45.123456789
        Arguments.of(LocalTime.of(1, 23, 45, 123_456_789), LocalTime.of(1, 23, 45, 123_456_789).toNanoOfDay() / 1e9, "Specific time 01:23:45.123456789 should be converted to its exact second representation."), // One nanosecond before midnight (max)
        Arguments.of(LocalTime.of(23, 59, 59, 999_999_999), LocalTime.of(23, 59, 59, 999_999_999).toNanoOfDay() / 1e9, "One nanosecond before midnight should be converted to 86399.999999999 seconds."), // One nanosecond after midnight
        Arguments.of(LocalTime.of(0, 0, 0, 1), LocalTime.of(0, 0, 0, 1).toNanoOfDay() / 1e9, "One nanosecond after midnight should be converted to 1e-9 seconds."), // Half‑second after midnight
        Arguments.of(LocalTime.of(0, 0, 0, 500_000_000), LocalTime.of(0, 0, 0, 500_000_000).toNanoOfDay() / 1e9, "Half‑second (500 ms) after midnight should be converted to 0.5 seconds."), // Random time 12:34:56.789
        Arguments.of(LocalTime.of(12, 34, 56, 789_000_000), LocalTime.of(12, 34, 56, 789_000_000).toNanoOfDay() / 1e9, "Random time 12:34:56.789 should be converted to its exact second representation."), // Two seconds before midnight
        Arguments.of(LocalTime.of(23, 59, 58, 0), LocalTime.of(23, 59, 58, 0).toNanoOfDay() / 1e9, "Two seconds before midnight (23:59:58) should be converted to 86398.0 seconds."), // Time with a throwing converter (method must ignore the converter)
        Arguments.of(LocalTime.of(6, 30, 15, 250_000_000), LocalTime.of(6, 30, 15, 250_000_000).toNanoOfDay() / 1e9, "Method should ignore the Converter argument; a mock that throws on any call is passed to verify no interaction."));
    }

    @Test
    void toDoubleMidnightReturnsZero() {
        // given
        LocalTime midnight = LocalTime.MIDNIGHT;
        // when
        double result = LocalTimeConversions.toDouble(midnight, mockConverter);
        // then
        assertEquals(0.0, result, 0.0, "Midnight should convert to 0.0 seconds");
    }

    @Test
    void toDoubleTypicalTimeIsAccurate() {
        // given
        // 01:02:03.456_789_123
        LocalTime time = LocalTime.of(1, 2, 3, 456_789_123);
        double expected = // hours
        1 * 3600.0 + // minutes
        2 * 60.0 + // seconds
        3.0 + // nanos as fraction
        456_789_123 / 1e9;
        // when
        double result = LocalTimeConversions.toDouble(time, mockConverter);
        // then
        assertEquals(expected, result, 1e-12, "Conversion should match the exact number of seconds represented by the LocalTime");
    }

    @Test
    void toDoubleMaximumTimeIsCorrect() {
        // given
        // 23:59:59.999999999
        LocalTime max = LocalTime.MAX;
        // toNanoOfDay = 86_399_999_999_999 ns
        // 86_399.999999999 seconds
        double expected = 86_399_999_999_999L / 1e9;
        // when
        double result = LocalTimeConversions.toDouble(max, mockConverter);
        // then
        assertEquals(expected, result, 1e-12, "Maximum LocalTime should convert to 86,399.999999999 seconds");
    }

    @Test
    void toDoubleWithNonLocalTimeThrowsClassCastException() {
        // given
        Object notALocalTime = "not a time";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toDouble(notALocalTime, mockConverter), "Passing a non‑LocalTime object should result in a ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideLocalTimes")
    void toDoubleConvertsLocalTimeCorrectly(LocalTime from, double expected, String description) {
        // when
        double result = LocalTimeConversions.toDouble(from, mockConverter);
        // then
        assertEquals(expected, result, 1e-12, description);
    }

    @Test
    void toDoubleNullFromThrowsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toDouble(null, mockConverter), "Passing a null 'from' should result in a NullPointerException.");
    }

    @Test
    void toDoubleIncompatibleFromThrowsClassCastException() {
        // when / then
        assertThrows(ClassCastException.class, () -> LocalTimeConversions.toDouble("12:00", mockConverter), "Providing an object of an incompatible type (String) should cause a ClassCastException.");
    }

    @Test
    void toDoubleIgnoresThrowingConverter() {
        // a Converter that throws on any method call – the method under test must not invoke it
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        LocalTime lt = LocalTime.of(6, 30, 15, 250_000_000);
        double expected = lt.toNanoOfDay() / 1e9;
        // when
        double result = LocalTimeConversions.toDouble(lt, throwingConverter);
        // then
        assertEquals(expected, result, 1e-12, "Method should ignore the Converter argument even if it throws on interaction.");
        verifyNoInteractions(throwingConverter);
    }
}
