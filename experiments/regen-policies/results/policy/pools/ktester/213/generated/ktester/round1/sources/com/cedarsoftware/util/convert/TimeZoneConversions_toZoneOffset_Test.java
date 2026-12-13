package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DateTimeException;
import java.util.stream.Stream;
import java.util.SimpleTimeZone;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toZoneOffset_Test {

    /**
     * The Converter instance required by the method under test.
     */
    private Converter converter;

    /**
     * Options used to construct the Converter – default options are sufficient for these tests.
     */
    private ConverterOptions options;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter – the method does not actually use it,
        // but the signature requires a non‑null instance.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        converter = null;
        options = null;
    }

    /**
     * Supplies the arguments for {@link #toZoneOffset_validOffsets}.
     */
    private static Stream<Arguments> validOffsetsProvider() {
        return Stream.of(Arguments.of(TimeZone.getTimeZone("GMT+00:00"), ZoneOffset.UTC, "Zero offset should return ZoneOffset.UTC (offset 0 seconds)."), Arguments.of(TimeZone.getTimeZone("GMT+02:00"), ZoneOffset.ofHours(2), "Positive whole‑hour offset (+02:00) should be converted to a ZoneOffset of +02:00."), Arguments.of(TimeZone.getTimeZone("GMT-05:00"), ZoneOffset.ofHours(-5), "Negative whole‑hour offset (‑05:00) should be converted to a ZoneOffset of -05:00."), Arguments.of(TimeZone.getTimeZone("GMT+05:30"), ZoneOffset.ofHoursMinutes(5, 30), "Offset with minutes (+05:30) should be converted correctly to a ZoneOffset of +05:30."), Arguments.of(TimeZone.getTimeZone("GMT-09:45"), ZoneOffset.ofHoursMinutes(-9, -45), "Negative offset with minutes (‑09:45) should be converted to a ZoneOffset of -09:45."), Arguments.of(TimeZone.getTimeZone("GMT+18:00"), ZoneOffset.ofHours(18), "Maximum allowed offset (+18:00) should be accepted and produce ZoneOffset +18:00."), Arguments.of(TimeZone.getTimeZone("GMT-18:00"), ZoneOffset.ofHours(-18), "Minimum allowed offset (‑18:00) should be accepted and produce ZoneOffset -18:00."));
    }

    /**
     * Supplies custom {@link TimeZone} instances whose raw offsets are out
     * of the allowed range for {@link ZoneOffset}.
     */
    private static Stream<Arguments> invalidRawOffsetProvider() {
        // Use SimpleTimeZone to avoid having to implement abstract methods of TimeZone.
        // +20 hours
        TimeZone tooLarge = new SimpleTimeZone(20 * 3600 * 1000, "Custom+20");
        // -19 hours
        TimeZone tooSmall = new SimpleTimeZone(-19 * 3600 * 1000, "Custom-19");
        return Stream.of(Arguments.of(tooLarge, "TimeZone with a raw offset of +20:00 exceeds ZoneOffset's maximum (+18:00) and should throw DateTimeException."), Arguments.of(tooSmall, "TimeZone with a raw offset of -19:00 is below ZoneOffset's minimum (-18:00) and should throw DateTimeException."));
    }

    @Test
    void testPositiveOffset() {
        // GMT+02:00 → raw offset = 2 hours = 7200 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.ofHours(2), result, "ZoneOffset should represent +02:00 for GMT+02:00");
    }

    @Test
    void testNegativeOffset() {
        // GMT-05:00 → raw offset = -5 hours = -18000 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT-05:00");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.ofHours(-5), result, "ZoneOffset should represent -05:00 for GMT-05:00");
    }

    @Test
    void testZeroOffset() {
        // GMT (UTC) → raw offset = 0 seconds
        TimeZone tz = TimeZone.getTimeZone("GMT");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.UTC, result, "ZoneOffset should be UTC for GMT");
    }

    @Test
    void testNonStandardIdFallsBackToGMT() {
        // An unknown ID defaults to GMT (offset 0) according to TimeZone#getTimeZone.
        TimeZone tz = TimeZone.getTimeZone("UNKNOWN_ZONE");
        ZoneOffset result = TimeZoneConversions.toZoneOffset(tz, converter);
        assertEquals(ZoneOffset.UTC, result, "Unknown zone IDs should resolve to UTC (offset 0)");
    }

    /**
     * Verifies that a variety of valid {@link TimeZone} instances are
     * correctly transformed into the expected {@link ZoneOffset}.
     *
     * The test data is supplied by {@link #validOffsetsProvider()} and
     * covers zero, positive/negative whole‑hour offsets, offsets with
     * minutes, and the maximum/minimum allowed offsets (+‑18:00).
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("validOffsetsProvider")
    void toZoneOffset_validOffsets(TimeZone from, ZoneOffset expected, String description) {
        // The method does not use the Converter, so we can safely pass null
        // (mirroring the JSON test cases).  Passing the real instance would work as well.
        ZoneOffset result = TimeZoneConversions.toZoneOffset(from, null);
        assertEquals(expected, result, description);
    }

    /**
     * Passing {@code null} as the {@code from} argument should result in a
     * {@link NullPointerException} because the implementation attempts to
     * cast the argument to {@link TimeZone} and invoke {@code getRawOffset()}.
     */
    @Test
    void toZoneOffset_nullInput() {
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toZoneOffset(null, null), "Passing null as the 'from' argument should throw NullPointerException.");
    }

    /**
     * Providing an object that is not a {@link TimeZone} should cause a
     * {@link ClassCastException} during the cast in the method under test.
     */
    @Test
    void toZoneOffset_invalidType() {
        Object notATimeZone = "not a timezone";
        assertThrows(ClassCastException.class, () -> TimeZoneConversions.toZoneOffset(notATimeZone, null), "Providing a non‑TimeZone object should throw ClassCastException.");
    }

    /**
     * Offsets beyond the range supported by {@link ZoneOffset} (+‑18:00)
     * must cause a {@link DateTimeException}.  Two custom {@link TimeZone}
     * instances are created with raw offsets of +20 hours and –19 hours.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidRawOffsetProvider")
    void toZoneOffset_invalidRawOffset(TimeZone from, String description) {
        assertThrows(DateTimeException.class, () -> TimeZoneConversions.toZoneOffset(from, null), description);
    }
}
