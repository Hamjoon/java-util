package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.ZoneOffset;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.HOURS;
import static com.cedarsoftware.util.convert.MapConversions.MINUTES;
import static com.cedarsoftware.util.convert.MapConversions.SECONDS;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toMap_Test {

    /**
     * Mocked Converter – not used by the current implementation but required by the signature.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked Converter – not used by the current implementation but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * A simple no‑op implementation of {@link Converter} used for the “non‑null converter” case.
     */
//     private static final Converter DUMMY_CONVERTER = new Converter() {
    };

    /**
     * Provides a stream of arguments representing the successful conversion cases.
     * Each argument consists of:
     * <ul>
     *   <li>the {@link ZoneOffset} to convert</li>
     *   <li>the {@link Converter} instance to pass (may be {@code null})</li>
     *   <li>expected hour value</li>
     *   <li>expected minute value</li>
     *   <li>expected second value (may be {@code null} when seconds are omitted)</li>
     *   <li>a short description used only for readability</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversionProvider() {
        return Stream.of(// Zero offset – seconds omitted
        arguments(ZoneOffset.UTC, null, 0, 0, null, "Zero offset – hours and minutes are 0 and seconds are omitted because they are 0."), // Positive offset with non‑zero seconds
        arguments(ZoneOffset.ofHoursMinutesSeconds(2, 30, 45), null, 2, 30, 45, "Positive offset with non‑zero seconds – map contains hours, minutes and seconds."), // Negative whole‑hour offset – seconds omitted
        arguments(ZoneOffset.ofHours(-3), null, -3, 0, null, "Negative whole‑hour offset – seconds are 0, so the SECONDS entry is omitted."), // Zero hour/minute offset with positive seconds
        arguments(ZoneOffset.ofHoursMinutesSeconds(0, 0, 30), null, 0, 0, 30, "Zero hour/minute offset with positive seconds – verifies that seconds are added even when hours/minutes are 0."), // Negative offset where only seconds are non‑zero
        arguments(ZoneOffset.ofTotalSeconds(-30), null, 0, 0, -30, "Negative offset where only seconds are non‑zero – tests Java's truncating division and modulo handling for negative totals."), // Positive whole‑hour offset – seconds omitted
        arguments(ZoneOffset.ofHours(5), null, 5, 0, null, "Positive whole‑hour offset – seconds are omitted because they are zero."), // Positive hour and minute offset with zero seconds
        arguments(ZoneOffset.ofHoursMinutes(2, 15), null, 2, 15, null, "Positive hour and minute offset with zero seconds – verifies that SECONDS entry is omitted."), // Positive hour with zero minutes but non‑zero seconds
        arguments(ZoneOffset.ofHoursMinutesSeconds(3, 0, 20), null, 3, 0, 20, "Positive hour with zero minutes but non‑zero seconds – map must contain HOURS, MINUTES and SECONDS."), // Negative hour and minute offset with zero seconds
        arguments(ZoneOffset.ofHoursMinutes(-2, -30), null, -2, -30, null, "Negative hour and minute offset with zero seconds – ensures negative values are handled correctly."), // Negative hour/minute offset where seconds are explicitly zero
        arguments(ZoneOffset.ofHoursMinutesSeconds(-4, -45, 0), null, -4, -45, null, "Negative hour/minute offset where seconds are explicitly zero – SECONDS entry must be omitted."), // Zero hour offset with positive minutes and zero seconds
        arguments(ZoneOffset.ofHoursMinutesSeconds(0, 45, 0), null, 0, 45, null, "Zero hour offset with positive minutes and zero seconds – validates minutes handling without hours."), // Maximum positive ZoneOffset (+18:00) – edge of allowed range
        arguments(ZoneOffset.ofHours(18), null, 18, 0, null, "Maximum positive ZoneOffset (+18:00) – edge of allowed range."), // Minimum negative ZoneOffset (‑18:00) – edge of allowed range
        arguments(ZoneOffset.ofHours(-18), null, -18, 0, null, "Minimum negative ZoneOffset (‑18:00) – edge of allowed range."), // Offset derived from total seconds (1 h 1 m 1 s)
        arguments(ZoneOffset.ofTotalSeconds(3661), null, 1, 1, 1, "Offset with non‑zero hours, minutes, and seconds derived from total seconds (1 h 1 m 1 s)."), // Same logical case as above but with a non‑null Converter
        arguments(ZoneOffset.ofHoursMinutesSeconds(2, 30, 45), DUMMY_CONVERTER, 2, 30, 45, "Same logical case as an existing test but with a non‑null Converter to confirm the method ignores the converter argument."));
    }

    @Test
    void toMap_ZeroOffset_ShouldContainHoursAndMinutesOnly() {
        // GIVEN
        ZoneOffset offset = ZoneOffset.UTC;
        // WHEN
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map should contain only HOURS and MINUTES for zero seconds");
        assertEquals(0, result.get(HOURS), "Hours should be 0");
        assertEquals(0, result.get(MINUTES), "Minutes should be 0");
        assertFalse(result.containsKey(SECONDS), "SECONDS key must be omitted when seconds are 0");
    }

    @Test
    void toMap_PositiveOffsetWithoutSeconds_ShouldContainHoursAndMinutesOnly() {
        // GIVEN
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);
        // WHEN
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // THEN
        assertNotNull(result);
        assertEquals(2, result.size(), "Map should contain only HOURS and MINUTES when seconds are 0");
        assertEquals(2, result.get(HOURS), "Hours should be 2");
        assertEquals(30, result.get(MINUTES), "Minutes should be 30");
        assertFalse(result.containsKey(SECONDS), "SECONDS key must be omitted when seconds are 0");
    }

    @Test
    void toMap_NegativeOffsetWithSeconds_ShouldContainAllThreeKeys() {
        // GIVEN
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(-5, -45, -30);
        // WHEN
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // THEN
        assertNotNull(result);
        assertEquals(3, result.size(), "Map should contain HOURS, MINUTES and SECONDS when seconds are non‑zero");
        assertEquals(-5, result.get(HOURS), "Hours should be -5");
        assertEquals(-45, result.get(MINUTES), "Minutes should be -45");
        assertEquals(-30, result.get(SECONDS), "Seconds should be -30");
    }

    @Test
    void toMap_NullConverter_ShouldStillWork() {
        // GIVEN
        ZoneOffset offset = ZoneOffset.ofHours(3);
        // WHEN
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, null);
        // THEN
        assertNotNull(result);
        assertEquals(2, result.size(), "Map should contain HOURS and MINUTES only");
        assertEquals(3, result.get(HOURS));
        assertEquals(0, result.get(MINUTES));
        assertFalse(result.containsKey(SECONDS));
    }

    @Test
    void toMap_InvalidObjectType_ShouldThrowClassCastException() {
        // GIVEN
        Object notAZoneOffset = "not a ZoneOffset";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toMap(notAZoneOffset, converter), "Passing a non‑ZoneOffset object should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("successfulConversionProvider")
    void toMap_successfulConversions(ZoneOffset offset, Converter converter, int expectedHours, int expectedMinutes, Integer expectedSeconds, String description) {
        // WHEN
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // THEN
        assertNotNull(result, "Resulting map must not be null");
        // Hours and minutes are always present
        assertEquals(expectedHours, result.get(HOURS), "Hours mismatch");
        assertEquals(expectedMinutes, result.get(MINUTES), "Minutes mismatch");
        if (expectedSeconds == null) {
            assertFalse(result.containsKey(SECONDS), "SECONDS key must be omitted when seconds are 0 or not present");
            assertEquals(2, result.size(), "Map should contain exactly HOURS and MINUTES when seconds are omitted");
        } else {
            assertEquals(expectedSeconds, result.get(SECONDS), "Seconds mismatch");
            assertEquals(3, result.size(), "Map should contain HOURS, MINUTES and SECONDS when seconds are non‑zero");
        }
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ZoneOffsetConversions.toMap(nullFrom, mockConverter), "Casting a null `from` argument should throw NullPointerException");
    }

    @Test
    void toMap_nonZoneOffsetString_throwsClassCastException() {
        // GIVEN
        Object notAZoneOffset = "some string";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toMap(notAZoneOffset, mockConverter), "Passing a non‑ZoneOffset object should result in ClassCastException");
    }

    @Test
    void toMap_nonZoneOffsetInteger_throwsClassCastException() {
        // GIVEN
        Object notAZoneOffset = Integer.valueOf(12345);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toMap(notAZoneOffset, mockConverter), "Passing an Integer instead of a ZoneOffset should result in ClassCastException");
    }

    @Test
    void toMap_withMockConverter_behavesIdenticallyToNullConverter() {
        // GIVEN
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(1, 2, 3);
        // WHEN
        Map<String, Object> resultWithMock = ZoneOffsetConversions.toMap(offset, mockConverter);
        Map<String, Object> resultWithNull = ZoneOffsetConversions.toMap(offset, null);
        // THEN
        assertEquals(resultWithNull, resultWithMock, "The method must ignore the Converter argument; results should be identical");
    }
}