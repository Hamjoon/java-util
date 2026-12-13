package com.cedarsoftware.util.convert;

import java.time.ZoneOffset;
import java.util.TimeZone;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toZoneOffset_Test {

    @Mock
    private Converter // not used by the method under test
    mockConverter;

    /**
     * Provides test data for {@link #toZoneOffset_StandardOffsets_ReturnsExpected}.
     */
    private static Stream<Arguments> standardOffsetProvider() {
        return Stream.of(arguments(TimeZone.getTimeZone("UTC"), ZoneOffset.UTC, "UTC (raw offset 0) must be converted to ZoneOffset.UTC"), arguments(TimeZone.getTimeZone("GMT+01:00"), ZoneOffset.ofHours(1), "Positive whole‑hour offset (+01:00) should produce a ZoneOffset of +01:00"), arguments(TimeZone.getTimeZone("GMT-05:00"), ZoneOffset.ofHours(-5), "Negative whole‑hour offset (‑05:00) should produce a ZoneOffset of -05:00"));
    }

    @Test
    void toZoneOffset_ZeroOffset_ReturnsUTC() {
        // GMT has a raw offset of 0 milliseconds
        TimeZone tz = TimeZone.getTimeZone("GMT");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        assertEquals(ZoneOffset.UTC, result, "GMT should map to UTC (zero offset)");
    }

    @Test
    void toZoneOffset_PositiveWholeHour_ReturnsCorrectOffset() {
        // GMT+02:00 → 2 hours → 7200 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        assertEquals(ZoneOffset.ofHours(2), result, "GMT+02:00 should map to a ZoneOffset of +02:00");
    }

    @Test
    void toZoneOffset_NegativeWholeHour_ReturnsCorrectOffset() {
        // GMT-05:00 → -5 hours → -18000 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        assertEquals(ZoneOffset.ofHours(-5), result, "GMT-05:00 should map to a ZoneOffset of -05:00");
    }

    @Test
    void toZoneOffset_PositiveHalfHour_ReturnsCorrectOffset() {
        // GMT+05:30 → 5 hours 30 minutes → 19800 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        assertEquals(ZoneOffset.ofHoursMinutes(5, 30), result, "GMT+05:30 should map to a ZoneOffset of +05:30");
    }

    @Test
    void toZoneOffset_NegativeHalfHour_ReturnsCorrectOffset() {
        // GMT-03:30 → -3 hours 30 minutes → -12600 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT-03:30");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        assertEquals(ZoneOffset.ofHoursMinutes(-3, -30), result, "GMT-03:30 should map to a ZoneOffset of -03:30");
    }

    @Test
    void toZoneOffset_IgnoresConverterArgument() {
        // Verify that the method does not interact with the Converter at all.
        TimeZone tz = TimeZone.getTimeZone("GMT+01:00");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        assertEquals(ZoneOffset.ofHours(1), result);
        // No verification needed; the absence of interactions is acceptable.
    }

    /**
     * Parameterized test covering the "Zero and standard offsets" group.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a {@link TimeZone} instance constructed from the string representation,
     *   <li>the expected {@link ZoneOffset},
     *   <li>a description used as the test display name.
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("standardOffsetProvider")
    void toZoneOffset_StandardOffsets_ReturnsExpected(TimeZone tz, ZoneOffset expected, String description) {
        // Act
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
        // Assert
        assertEquals(expected, result, description);
        // Verify that the Converter mock is never touched
        verifyNoInteractions(mockConverter);
    }

    /**
     * Verifies that a {@code null} source object results in a {@link NullPointerException},
     * as the implementation casts the argument to {@link TimeZone} and dereferences it.
     */
    @Test
    void toZoneOffset_NullInput_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toZoneOffset(null, mockConverter), "When the source object is null, a NullPointerException should be thrown");
        // No interaction with the converter is expected either
        verifyNoInteractions(mockConverter);
    }
}
