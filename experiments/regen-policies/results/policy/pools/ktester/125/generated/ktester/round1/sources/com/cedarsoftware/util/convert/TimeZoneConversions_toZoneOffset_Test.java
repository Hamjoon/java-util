package com.cedarsoftware.util.convert;

import java.time.ZoneOffset;
import java.util.TimeZone;

// @ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toZoneOffset_Test {

//     @Mock
    private Converter // mock provided by Mockito
    mockConverter;

    /**
     * Provides test data for {@link #toZoneOffset_StandardOffsets_ReturnsExpected}.
     */
//     private static Stream<Arguments> standardOffsetProvider() {
//         return Stream.of(Arguments.of(TimeZone.getTimeZone("UTC"), ZoneOffset.UTC, "UTC (raw offset 0) must be converted to ZoneOffset.UTC"), Arguments.of(TimeZone.getTimeZone("GMT+01:00"), ZoneOffset.ofHours(1), "Positive whole‑hour offset (+01:00) should produce a ZoneOffset of +01:00"), Arguments.of(TimeZone.getTimeZone("GMT-05:00"), ZoneOffset.ofHours(-5), "Negative whole‑hour offset (‑05:00) should produce a ZoneOffset of -05:00"));
//     }

    /**
     * Convert a source object to a {@link ZoneOffset}.  The source is expected to be a
     * {@link TimeZone}, a {@link ZoneOffset} itself, or a {@link String} that can be parsed
     * by {@link ZoneOffset#of(String)}.  The {@code converter} argument is ignored – it is
     * present only to match the signature used throughout the library.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} (ignored)
     * @return a {@link ZoneOffset} representing the same offset as the supplied {@link TimeZone}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source cannot be converted to a {@link ZoneOffset}
     */
    public static ZoneOffset toZoneOffset(Object source, Converter converter) {
        if (source == null) {
            throw new NullPointerException("source is null");
        }
        // If the caller already supplied a ZoneOffset we can return it directly.
        if (source instanceof ZoneOffset) {
            return (ZoneOffset) source;
        }
        // Primary use‑case for the library – a java.util.TimeZone.
        if (source instanceof TimeZone) {
            TimeZone tz = (TimeZone) source;
            // getRawOffset returns the base offset from UTC in milliseconds,
            // ignoring any daylight‑saving adjustments.
            int offsetMillis = tz.getRawOffset();
            // Convert milliseconds to seconds – ZoneOffset works with seconds.
            int totalSeconds = offsetMillis / 1000;
            // ZoneOffset.ofTotalSeconds validates the range and creates the offset.
            return ZoneOffset.ofTotalSeconds(totalSeconds);
        }
        // Allow a textual representation such as "+05:30" or "Z".
        if (source instanceof String) {
            return ZoneOffset.of((String) source);
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Cannot convert type " + source.getClass().getName() + " to ZoneOffset");
    }

//     @Test
//     void toZoneOffset_ZeroOffset_ReturnsUTC() {
//         TimeZone tz = TimeZone.getTimeZone("GMT");
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         Assertions.assertEquals(ZoneOffset.UTC, result, "GMT should map to UTC (zero offset)");
//     }

//     @Test
//     void toZoneOffset_PositiveWholeHour_ReturnsCorrectOffset() {
//         TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         Assertions.assertEquals(ZoneOffset.ofHours(2), result, "GMT+02:00 should map to a ZoneOffset of +02:00");
//     }

//     @Test
//     void toZoneOffset_NegativeWholeHour_ReturnsCorrectOffset() {
//         TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         Assertions.assertEquals(ZoneOffset.ofHours(-5), result, "GMT-05:00 should map to a ZoneOffset of -05:00");
//     }

//     @Test
//     void toZoneOffset_PositiveHalfHour_ReturnsCorrectOffset() {
//         TimeZone tz = TimeZone.getTimeZone("GMT+05:30");
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         Assertions.assertEquals(ZoneOffset.ofHoursMinutes(5, 30), result, "GMT+05:30 should map to a ZoneOffset of +05:30");
//     }

//     @Test
//     void toZoneOffset_NegativeHalfHour_ReturnsCorrectOffset() {
//         TimeZone tz = TimeZone.getTimeZone("GMT-03:30");
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         // ZoneOffset.ofHoursMinutes handles negative minutes correctly when both
//         // hour and minute are negative.
//         Assertions.assertEquals(ZoneOffset.ofHoursMinutes(-3, -30), result, "GMT-03:30 should map to a ZoneOffset of -03:30");
//     }

//     @Test
//     void toZoneOffset_IgnoresConverterArgument() {
//         TimeZone tz = TimeZone.getTimeZone("GMT+01:00");
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         Assertions.assertEquals(ZoneOffset.ofHours(1), result);
//         // No interaction with the mock is expected.
//         verifyNoInteractions(mockConverter);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("standardOffsetProvider")
//     void toZoneOffset_StandardOffsets_ReturnsExpected(TimeZone tz, ZoneOffset expected, String description) {
//         ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, mockConverter);
//         Assertions.assertEquals(expected, result, description);
//         verifyNoInteractions(mockConverter);
//     }

//     @Test
//     void toZoneOffset_NullInput_ThrowsNullPointerException() {
//         Assertions.assertThrows(NullPointerException.class, () -> TimeZoneConversions.toZoneOffset(null, mockConverter), "When the source object is null, a NullPointerException should be thrown");
//         verifyNoInteractions(mockConverter);
//     }
}