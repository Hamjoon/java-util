package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toString_Test {

    /**
     * Mocked dependency – the Converter is not used by the method under test,
     * but it must be supplied to match the signature. **
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple non‑null implementation used for the “Converter Ignored” cases.
     * The library's {@code Converter} is a class, so we extend it rather than
     * implement it.
     */
//     private static final class DummyConverter extends Converter {
        // No behaviour required for the tests.
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Standard OffsetTime with positive hour offset, no fractional seconds
        Arguments.of("Standard OffsetTime with positive hour offset, no fractional seconds", OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHours(2)), null, "13:45:30+02:00"), // OffsetTime with negative offset and nanosecond precision
        Arguments.of("OffsetTime with negative offset and nanosecond precision", OffsetTime.of(23, 59, 59, 123_456_789, ZoneOffset.ofHoursMinutes(-5, -30)), dummyConverter(), "23:59:59.123456789-05:30"), // Midnight UTC (zero offset) – uses 'Z'
        Arguments.of("Midnight UTC (zero offset) representation", OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC), null, "00:00:00Z"), // Explicit zero offset with hour/minute fields set to zero
        Arguments.of("Explicit zero offset with hour/minute fields set to zero", OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHoursMinutes(0, 0)), null, "12:00:00Z"));
    }

    private static Stream<Arguments> edgeOffsetProvider() {
        return Stream.of(Arguments.of("Maximum positive hour offset (+18:00)", OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHours(18)), "10:20:30+18:00"), Arguments.of("Maximum negative hour offset (‑18:00)", OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHours(-18)), "10:20:30-18:00"), Arguments.of("Offset with non‑zero minutes (+05:45)", OffsetTime.of(12, 30, 15, 0, ZoneOffset.ofHoursMinutes(5, 45)), "12:30:15+05:45"), Arguments.of("Offset containing seconds (+00:00:45)", OffsetTime.of(1, 2, 3, 0, ZoneOffset.ofTotalSeconds(45)), "01:02:03+00:00:45"));
    }

    private static Stream<Arguments> fractionalSecondsProvider() {
        return Stream.of(Arguments.of("Single nanosecond precision", OffsetTime.of(0, 0, 0, 1, ZoneOffset.UTC), "00:00:00.000000001Z"), Arguments.of("One microsecond (1,000 ns)", OffsetTime.of(0, 0, 0, 1_000, ZoneOffset.UTC), "00:00:00.000001Z"));
    }

    private static Stream<Arguments> converterIgnoredProvider() {
        return Stream.of(Arguments.of("Non‑null Converter supplied but ignored", OffsetTime.of(5, 6, 7, 0, ZoneOffset.UTC), dummyConverter(), "05:06:07Z"));
    }

    /**
     * Helper method to create a simple {@link Converter} instance that can be passed
     * to the method under test when a non‑null converter is required.
     */
    private static Converter dummyConverter() {
        // Create a Mockito mock of the final Converter class.
        return Mockito.mock(Converter.class);
    }

    @Test
    void toString_formatsOffsetTimeWithPositiveOffset() {
        // given
        OffsetTime offsetTime = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(2, 30));
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals(expected, result);
    }

    @Test
    void toString_formatsOffsetTimeWithZeroOffset() {
        // given
        OffsetTime offsetTime = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        // when
        String result = OffsetTimeConversions.toString(offsetTime, mockConverter);
        // then
        String expected = offsetTime.format(DateTimeFormatter.ISO_OFFSET_TIME);
        assertEquals(expected, result);
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // given
        Object nullObject = null;
        // when / then
        assertThrows(NullPointerException.class, () -> OffsetTimeConversions.toString(nullObject, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toString_validConversions(String description, OffsetTime from, Converter converter, String expected) {
        // when
        String result = OffsetTimeConversions.toString(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeOffsetProvider")
    void toString_edgeOffsets(String description, OffsetTime from, String expected) {
        String result = OffsetTimeConversions.toString(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("fractionalSecondsProvider")
    void toString_fractionalSeconds(String description, OffsetTime from, String expected) {
        String result = OffsetTimeConversions.toString(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("converterIgnoredProvider")
    void toString_converterIgnored(String description, OffsetTime from, Converter converter, String expected) {
        String result = OffsetTimeConversions.toString(from, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void toString_incompatibleType_throwsClassCastException() {
        Object notAnOffsetTime = "not an OffsetTime";
        assertThrows(ClassCastException.class, () -> OffsetTimeConversions.toString(notAnOffsetTime, mockConverter));
    }
}