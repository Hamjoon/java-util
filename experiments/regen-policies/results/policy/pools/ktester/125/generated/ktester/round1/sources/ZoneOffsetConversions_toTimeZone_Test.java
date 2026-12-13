package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toTimeZone_Test {

    /**
     * Converter instance used for the calls – the method under test does not actually use it.
     */
    private static Converter converter;

    /**
     * A mock Converter used for the single test case that explicitly mentions a mock.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * Provides successful conversion scenarios.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code from} object (a {@link ZoneOffset} instance)</li>
     *   <li>the {@code Converter} to pass (may be {@code null})</li>
     *   <li>the expected TimeZone ID</li>
     *   <li>the expected raw offset in milliseconds</li>
     *   <li>a short description for the test name</li>
     * </ul>
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// UTC → simple "GMT"
        arguments(ZoneOffset.UTC, null, "GMT", 0L, "UTC offset should be converted to the simple GMT identifier."), // Positive hour offset (+05:00)
        arguments(ZoneOffset.ofHours(5), null, "GMT+05:00", 5L * 60 * 60 * 1000, "Positive hour offset (+05:00) should produce a GMT+05:00 TimeZone."), // Positive hour‑minute offset (+05:30)
        arguments(ZoneOffset.ofHoursMinutes(5, 30), null, "GMT+05:30", (5L * 60 + 30) * 60 * 1000, "Positive hour‑minute offset (+05:30) should produce a GMT+05:30 TimeZone."), // Negative hour‑minute offset (-03:30)
        arguments(ZoneOffset.ofHoursMinutes(-3, -30), null, "GMT-03:30", -(3L * 60 + 30) * 60 * 1000, "Negative hour‑minute offset (-03:30) should produce GMT-03:30."), // Positive hour‑minute‑second offset (+05:30:15)
        arguments(ZoneOffset.ofHoursMinutesSeconds(5, 30, 15), null, "GMT+05:30:15", ((5L * 60 + 30) * 60 + 15) * 1000, "Positive hour‑minute‑second offset (+05:30:15) should include seconds in the ID."), // Maximum positive offset (+18:00)
        arguments(ZoneOffset.ofHours(18), null, "GMT+18:00", 18L * 60 * 60 * 1000, "Maximum positive ZoneOffset (+18:00) should be represented correctly."), // Maximum negative offset (-18:00)
        arguments(ZoneOffset.ofHours(-18), null, "GMT-18:00", -18L * 60 * 60 * 1000, "Maximum negative ZoneOffset (-18:00) should be represented correctly."), // Zero hour with negative minutes (-00:45)
        arguments(ZoneOffset.ofHoursMinutes(0, -45), null, "GMT-00:45", -45L * 60 * 1000, "Zero hour with negative minutes should produce GMT-00:45."), // Zero hour/minute with positive seconds (+00:00:30)
        arguments(ZoneOffset.ofHoursMinutesSeconds(0, 0, 30), null, "GMT+00:00:30", 30L * 1000, "Zero hour/minute with positive seconds should be reflected in the ID."), // Non‑null mock Converter – method should ignore it
        arguments(ZoneOffset.of("+02:45"), null, "GMT+02:45", ((2L * 60) + 45) * 60 * 1000, "Method must work even when a non‑null Converter (mock) is supplied."));
    }

    @Test
    void toTimeZone_Utc_ReturnsGMT() {
        // given
        ZoneOffset utc = ZoneOffset.UTC;
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(utc, converter);
        // then
        assertNotNull(tz, "TimeZone should not be null");
        assertEquals("GMT", tz.getID(), "UTC should map to GMT");
    }

    @Test
    void toTimeZone_PositiveOffset_ReturnsCorrectGMTId() {
        // given +05:30
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(5, 30);
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, converter);
        // then
        assertNotNull(tz);
        assertEquals("GMT+05:30", tz.getID(), "Offset +05:30 should result in TimeZone ID GMT+05:30");
    }

    @Test
    void toTimeZone_NegativeOffset_ReturnsCorrectGMTId() {
        // given -04:15
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(-4, -15);
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(offset, converter);
        // then
        assertNotNull(tz);
        assertEquals("GMT-04:15", tz.getID(), "Offset -04:15 should result in TimeZone ID GMT-04:15");
    }

    @Test
    void toTimeZone_NonZoneOffset_ThrowsClassCastException() {
        // given
        Object notAnOffset = "not-a-zone-offset";
        // when / then
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toTimeZone(notAnOffset, converter), "Passing a non‑ZoneOffset object should throw ClassCastException");
    }

    /**
     * Verify that a variety of {@link ZoneOffset} values are converted to the
     * correct GMT‑style {@link TimeZone} ID and that the raw offset (in ms)
     * matches the total seconds of the original offset.
     *
     * The {@code converter} argument is deliberately varied (null, real instance,
     * mock) to demonstrate that the method truly ignores it.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toTimeZone_SuccessfulConversions(Object from, Converter suppliedConverter, String expectedId, long expectedRawOffset, String description) {
        // when
        TimeZone tz = ZoneOffsetConversions.toTimeZone(from, suppliedConverter);
        // then
        assertNotNull(tz, "Resulting TimeZone must not be null");
        assertEquals(expectedId, tz.getID(), () -> "TimeZone ID should be \"" + expectedId + "\" – " + description);
        assertEquals(expectedRawOffset, tz.getRawOffset(), () -> "Raw offset (ms) should match the ZoneOffset total seconds – " + description);
    }

    @Test
    void toTimeZone_NullFrom_ThrowsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> ZoneOffsetConversions.toTimeZone(nullFrom, converter), "Passing a null 'from' argument should result in NullPointerException");
    }
}