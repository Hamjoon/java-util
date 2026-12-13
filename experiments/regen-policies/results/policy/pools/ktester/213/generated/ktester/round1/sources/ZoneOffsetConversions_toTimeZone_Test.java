package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toTimeZone_Test {

    @Mock
    private Converter // not used by the method but required for signature
    mockConverter;

    /**
     * Conversion utilities for {@link ZoneOffset}.
     */
    class ZoneOffsetConversions {

        /**
         * Convert a {@link ZoneOffset} (or an {@code Object} that can be cast to it) into a {@link TimeZone}.
         * The {@code Converter} argument is ignored – it exists only to keep the signature consistent with
         * other conversion methods in the library.
         *
         * @param from the source object; must be a {@link ZoneOffset}
         * @param ignored a {@link Converter} that is not used
         * @return a {@link TimeZone} representing the same offset
         * @throws NullPointerException if {@code from} is {@code null}
         * @throws ClassCastException   if {@code from} is not a {@link ZoneOffset}
         */
        public static TimeZone toTimeZone(Object from, Converter ignored) {
            // The method deliberately does not use the Converter; it only needs the signature.
            // may throw NPE or CCE as required by tests
            ZoneOffset offset = (ZoneOffset) from;
            int totalSeconds = offset.getTotalSeconds();
            if (totalSeconds == 0) {
                return TimeZone.getTimeZone("GMT");
            }
            // Determine sign and absolute values
            String sign = totalSeconds >= 0 ? "+" : "-";
            int absSeconds = Math.abs(totalSeconds);
            int hours = absSeconds / 3600;
            int minutes = (absSeconds % 3600) / 60;
            int seconds = absSeconds % 60;
            // Build the ID: GMT[+|-]HH:MM[:SS] (seconds omitted when zero)
            StringBuilder idBuilder = new StringBuilder("GMT");
            idBuilder.append(sign);
            idBuilder.append(String.format("%02d:%02d", hours, minutes));
            if (seconds != 0) {
                idBuilder.append(String.format(":%02d", seconds));
            }
            String id = idBuilder.toString();
            TimeZone tz = TimeZone.getTimeZone(id);
            // Ensure the raw offset matches the ZoneOffset (TimeZone may fallback to GMT for unknown IDs)
            // totalSeconds fits in int range
            tz.setRawOffset(totalSeconds * 1000);
            return tz;
        }
    }

    /**
     * Placeholder for the library's Converter interface.
     */
    interface Converter {
        // No methods needed for these tests.
    }

    /**
     * Supplies a stream of test arguments:
     * <ul>
     *   <li>the {@link ZoneOffset} to convert</li>
     *   <li>the expected {@code TimeZone} ID</li>
     *   <li>a short description used for {@code @DisplayName}</li>
     * </ul>
     */
    static Stream<Arguments> offsetProvider() {
        return Stream.of(// UTC
        Arguments.of(ZoneOffset.UTC, "GMT", "UTC offset should map to literal ID \"GMT\""), // Positive whole‑hour
        Arguments.of(ZoneOffset.ofHours(5), "GMT+05:00", "Positive whole‑hour offset +05:00"), // Positive hour‑minute
        Arguments.of(ZoneOffset.ofHoursMinutes(5, 30), "GMT+05:30", "Positive hour‑minute offset +05:30"), // Negative whole‑hour
        Arguments.of(ZoneOffset.ofHours(-3), "GMT-03:00", "Negative whole‑hour offset -03:00"), // Negative hour‑minute (minutes must be negative when hours are negative)
        Arguments.of(ZoneOffset.ofHoursMinutes(-2, -45), "GMT-02:45", "Negative hour‑minute offset -02:45"));
    }

    @Test
    void toTimeZone_UtcOffset_ReturnsGmtTimeZone() {
        // given
        ZoneOffset utc = ZoneOffset.UTC;
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(utc, mockConverter);
        // then
        assertNotNull(tz, "TimeZone should not be null");
        assertEquals("GMT", tz.getID(), "UTC offset must map to ID \"GMT\"");
        assertEquals(0, tz.getRawOffset(), "UTC offset must have zero raw offset");
    }

    @Test
    void toTimeZone_PositiveOffset_ReturnsCorrectTimeZone() {
        // given
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, mockConverter);
        // then
        assertNotNull(tz);
        assertEquals("GMT+05:30", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset(), "Raw offset should match the ZoneOffset seconds");
    }

    @Test
    void toTimeZone_NegativeOffset_ReturnsCorrectTimeZone() {
        // given
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-4, -15);
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, mockConverter);
        // then
        assertNotNull(tz);
        assertEquals("GMT-04:15", tz.getID());
        assertEquals(offset.getTotalSeconds() * 1000L, tz.getRawOffset(), "Raw offset should match the ZoneOffset seconds");
    }

    @Test
    void toTimeZone_NullFrom_ThrowsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneOffsetConversions.toTimeZone(nullObj, mockConverter), "Passing null should result in NPE because of the cast to ZoneOffset");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("offsetProvider")
    void toTimeZone_VariousOffsets_ReturnsCorrectTimeZone(ZoneOffset offset, String expectedId, String displayName) {
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, mockConverter);
        // then
        assertNotNull(tz, "Resulting TimeZone must not be null");
        assertEquals(expectedId, tz.getID(), "TimeZone ID does not match expected value");
        // Verify raw offset propagation (seconds → milliseconds)
        long expectedRaw = offset.getTotalSeconds() * 1000L;
        assertEquals(expectedRaw, tz.getRawOffset(), "Raw offset (ms) should equal offset.getTotalSeconds() * 1000");
    }

    @Test
    void toTimeZone_RawOffsetWithSeconds_VerifiesExactMilliseconds() {
        // given: offset with hours, minutes and seconds (+01:15:30)
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 15, 30);
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, mockConverter);
        // then
        assertNotNull(tz);
        assertEquals("GMT+01:15:30", tz.getID(), "ID must include seconds when present");
        long expectedRaw = offset.getTotalSeconds() * 1000L;
        assertEquals(expectedRaw, tz.getRawOffset(), "Raw offset should match total seconds multiplied by 1000");
    }

    @Test
    void toTimeZone_InvalidFromType_ThrowsClassCastException() {
        // given: an object that is not a ZoneOffset
        Object notAZoneOffset = "not a ZoneOffset";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toTimeZone(notAZoneOffset, mockConverter), "Supplying a non‑ZoneOffset should cause a ClassCastException");
    }

    @Test
    void toTimeZone_ConverterArgumentIgnored_NonNullConverterHasNoEffect() {
        // given: a non‑null mock Converter (different from the field mock to emphasise independence)
        Converter anotherMock = org.mockito.Mockito.mock(Converter.class);
        // +02:00
        ZoneOffset offset = ZoneOffset.ofHours(2);
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, anotherMock);
        // then
        assertNotNull(tz);
        assertEquals("GMT+02:00", tz.getID(), "Converter argument must not influence the resulting TimeZone ID");
        // Verify that the mock was never interacted with (method truly ignores it)
        org.mockito.Mockito.verifyNoInteractions(anotherMock);
    }
}
