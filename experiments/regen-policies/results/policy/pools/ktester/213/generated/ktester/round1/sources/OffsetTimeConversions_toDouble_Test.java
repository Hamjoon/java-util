package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toDouble_Test {

    /**
     * The mock Converter is supplied to the method under test. The implementation of
     *  {@code toDouble} does not use the Converter, so we verify that no interactions
     *  occur.
     */
    @Mock
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us via the @Mock annotation.
        // Ensure the mock has no previous interactions.
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the method under test never calls any method on the Converter.
        verifyNoInteractions(mockConverter);
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// OffsetTime representing the exact epoch (1970‑01‑01T00:00:00Z)
        arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), 0.0, "Exact epoch UTC"), // Positive +02:00 offset with nanosecond fraction
        arguments(OffsetTime.of(12, 30, 15, 123_456_789, ZoneOffset.ofHours(2)), 39_615.123456789, "Positive +02:00 offset with nanoseconds"), // Negative -05:00 offset with maximum nanosecond value
        arguments(OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.ofHours(-5)), 17_999.999999999, "Negative -05:00 offset with max nanos"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Maximum positive offset (+14:00) at midnight → negative epoch seconds
        arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(14)), -50_400.0, "Maximum positive offset (+14:00) at midnight"), // Maximum negative offset (‑12:00) with half‑second fraction
        arguments(OffsetTime.of(23, 59, 59, 500_000_000, ZoneOffset.ofHours(-12)), 43_199.5, "Maximum negative offset (‑12:00) with 0.5s fraction"), // Simple noon time at UTC offset zero
        arguments(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC), 43_200.0, "Noon UTC"), // Midnight UTC (epoch) – already covered but retained for completeness
        arguments(OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), 0.0, "Midnight UTC (epoch) – edge case group"));
    }

    /**
     * Verify that a standard UTC OffsetTime is converted to the expected double value:
     * epoch seconds + nanos/1_000_000_000.
     */
    @Test
    void toDouble_UtcOffsetTime_ReturnsCorrectDouble() {
        // given
        OffsetTime ot = OffsetTime.of(12, 34, 56, 123_000_000, ZoneOffset.UTC);
        // Expected epoch instant = 1970‑01‑01T12:34:56.123Z
        // 45296.123
        double expected = 12 * 3600 + 34 * 60 + 56 + 0.123;
        // when
        double result = OffsetTimeConversions.toDouble(ot, mockConverter);
        // then
        assertEquals(expected, result, 1e-12, "Double conversion did not match expected epoch value");
    }

    /**
     * Verify conversion when the OffsetTime has a negative offset (e.g., -05:00).
     * The UTC instant should be shifted forward accordingly.
     */
    @Test
    void toDouble_NegativeOffset_ReturnsCorrectDouble() {
        // given
        OffsetTime ot = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(-5));
        // Local 12:00-05:00 corresponds to UTC 17:00 on the epoch date.
        // 61200.0
        double expected = 17 * 3600;
        // when
        double result = OffsetTimeConversions.toDouble(ot, mockConverter);
        // then
        assertEquals(expected, result, 1e-12);
    }

    /**
     * Verify that passing {@code null} as the source object results in a
     * {@link NullPointerException} (the method casts directly to {@code OffsetTime}).
     */
    @Test
    void toDouble_NullSource_ThrowsNPE() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toDouble(nullSource, mockConverter));
    }

    /**
     * Verify that passing an object that is not an {@code OffsetTime} results in a
     * {@link ClassCastException}.
     */
    @Test
    void toDouble_WrongType_ThrowsClassCastException() {
        // given
        Object notAnOffsetTime = "not an offset time";
        // when / then
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toDouble(notAnOffsetTime, mockConverter));
    }

    /**
     * Valid conversion scenarios (both typical and with positive/negative offsets).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toDouble_ValidConversions(OffsetTime from, double expected, String description) {
        // The method does not use the Converter, so we can safely pass {@code null}.
        double result = OffsetTimeConversions.toDouble(from, null);
        assertEquals(expected, result, 1e-12, () -> "Failed for case: " + description);
    }

    /**
     * Edge‑case conversion scenarios (maximum offsets, midnight, etc.).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("edgeCaseProvider")
    void toDouble_EdgeCases(OffsetTime from, double expected, String description) {
        double result = OffsetTimeConversions.toDouble(from, null);
        assertEquals(expected, result, 1e-12, () -> "Failed for edge case: " + description);
    }
}
