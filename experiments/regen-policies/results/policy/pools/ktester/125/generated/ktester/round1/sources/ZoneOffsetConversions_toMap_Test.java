package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ZoneOffsetConversions_toMap_Test {

    /**
     * The Converter is not used by {@code ZoneOffsetConversions.toMap},
     *  but the method signature requires it, so we provide a mock.
     */
    @Mock
    private Converter converter;

    /**
     * Provides a stream of valid {@link ZoneOffset} instances together with the
     * expected map contents.  Each argument consists of:
     * <ul>
     *   <li>the {@code ZoneOffset} to convert</li>
     *   <li>expected hours value</li>
     *   <li>expected minutes value</li>
     *   <li>expected seconds value (may be {@code null} when seconds are omitted)</li>
     * </ul>
     */
    private static Stream<Arguments> validOffsetProvider() {
        return Stream.of(// zeroOffset
        arguments(ZoneOffset.UTC, 0, 0, null), // positiveWholeHours
        arguments(ZoneOffset.ofHours(5), 5, 0, null), // negativeWholeHours
        arguments(ZoneOffset.ofHours(-3), -3, 0, null), // positiveWithMinutes
        arguments(ZoneOffset.ofHoursMinutes(2, 30), 2, 30, null), // negativeWithMinutes
        arguments(ZoneOffset.ofHoursMinutes(-4, -45), -4, -45, null), // withSeconds
        arguments(ZoneOffset.ofHoursMinutesSeconds(1, 2, 30), 1, 2, 30), // negativeWithSeconds
        arguments(ZoneOffset.ofHoursMinutesSeconds(-1, 0, -45), -1, 0, -45), // maxPositiveOffset
        arguments(ZoneOffset.ofHours(18), 18, 0, null), // minNegativeOffset
        arguments(ZoneOffset.ofHours(-18), -18, 0, null));
    }

    @Test
    void testToMap_WithZeroSeconds_OmitsSeconds() {
        // given: a ZoneOffset of +02:30 (seconds = 0)
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30);
        // when: converting to a map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // then: hours and minutes are present, seconds are omitted
        assertEquals(2, result.get(HOURS), "Hours should be 2");
        assertEquals(30, result.get(MINUTES), "Minutes should be 30");
        assertFalse(result.containsKey(SECONDS), "Seconds entry must not be present when value is 0");
    }

    @Test
    void testToMap_WithNonZeroSeconds_IncludesSeconds() {
        // given: a ZoneOffset of +05:15:45
        ZoneOffset offset = ZoneOffset.ofHoursMinutesSeconds(5, 15, 45);
        // when: converting to a map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // then: all three components are present with correct values
        assertEquals(5, result.get(HOURS), "Hours should be 5");
        assertEquals(15, result.get(MINUTES), "Minutes should be 15");
        assertEquals(45, result.get(SECONDS), "Seconds should be 45");
    }

    @Test
    void testToMap_NegativeOffset() {
        // given: a negative ZoneOffset of -03:00 (seconds = 0)
        ZoneOffset offset = ZoneOffset.ofHours(-3);
        // when: converting to a map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // then: negative hours are correctly represented, minutes = 0, seconds omitted
        assertEquals(-3, result.get(HOURS), "Hours should be -3");
        assertEquals(0, result.get(MINUTES), "Minutes should be 0");
        assertFalse(result.containsKey(SECONDS), "Seconds entry must not be present when value is 0");
    }

    @Test
    void testToMap_ZeroOffset() {
        // given: UTC offset (zero)
        ZoneOffset offset = ZoneOffset.UTC;
        // when: converting to a map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // then: all components are zero and seconds are omitted
        assertEquals(0, result.get(HOURS), "Hours should be 0");
        assertEquals(0, result.get(MINUTES), "Minutes should be 0");
        assertFalse(result.containsKey(SECONDS), "Seconds entry must not be present when value is 0");
    }

    @ParameterizedTest(name = "[{index}] {0} → hours={1}, minutes={2}, seconds={3}")
    @MethodSource("validOffsetProvider")
    void testToMap_ValidOffsets(ZoneOffset offset, int expectedHours, int expectedMinutes, Integer expectedSeconds) {
        // when: converting the ZoneOffset to a map
        Map<String, Object> result = ZoneOffsetConversions.toMap(offset, converter);
        // then: map contains the expected hour and minute entries
        assertEquals(expectedHours, result.get(HOURS), "Hours entry should match expected value");
        assertEquals(expectedMinutes, result.get(MINUTES), "Minutes entry should match expected value");
        // and: seconds are present only when a non‑zero value is expected
        if (expectedSeconds != null) {
            assertEquals(expectedSeconds, result.get(SECONDS), "Seconds entry should match expected value");
        } else {
            assertFalse(result.containsKey(SECONDS), "Seconds entry must be omitted when value is 0");
        }
    }

    @Test
    void testToMap_InvalidInput_ThrowsClassCastException() {
        // given: an object that is NOT a ZoneOffset
        Object notAZone = "not a zone";
        // when / then: method should throw ClassCastException
        assertThrows(ClassCastException.class, () -> ZoneOffsetConversions.toMap(notAZone, converter), "Passing a non‑ZoneOffset should result in ClassCastException");
    }

    @Test
    void testToMap_NullFrom_ThrowsNullPointerException() {
        // given: a null 'from' argument
        Object nullFrom = null;
        // when / then: method should throw NullPointerException
        assertThrows(NullPointerException.class, () -> ZoneOffsetConversions.toMap(nullFrom, converter), "Passing null as 'from' should cause NullPointerException");
    }
}
