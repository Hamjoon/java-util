package com.cedarsoftware.util.convert;

import java.time.ZoneOffset;
import java.time.DateTimeException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link MapConversions#toZoneOffset(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class MapConversions_toZoneOffset_Test {

    @Mock
    Converter converter;   // Mockito will initialise this mock for us

    static final String HOURS = "hours";
    static final String MINUTES = "minutes";
    static final String SECONDS = "seconds";

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid cross‑test interference
        reset(converter);
    }

    /**
     * Converter that simply returns the supplied numeric value unchanged.
     */
    private void stubIdentityIntConverter() {
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            // The test data only supplies Numbers for the identity case.
            return ((Number) arg).intValue();
        });
    }

    /**
     * Converter that parses numeric strings to int, otherwise behaves like identity.
     */
    private void stubStringParsingIntConverter() {
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof String) {
                return Integer.parseInt((String) arg);
            }
            if (arg instanceof Number) {
                return ((Number) arg).intValue();
            }
            // For null values we return 0 – this matches the expectation for optional keys.
            if (arg == null) {
                return 0;
            }
            throw new ClassCastException("Unsupported type: " + arg);
        });
    }

    private static Stream<Arguments> directHoursProvider() {
        return Stream.of(
                Arguments.of(mapOf("hours", 5), "+05:00"),
                Arguments.of(mapOf("hours", -3, "minutes", 15, "seconds", 30), "-03:15:30"),
                Arguments.of(mapOf("hours", 2, "minutes", 45), "+02:45"),
                Arguments.of(mapOf("hours", 0, "seconds", 20), "+00:00:20")
        );
    }

    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put((String) keyVals[i], keyVals[i + 1]);
        }
        return map;
    }

    @Test
    void toZoneOffset_WithHoursMinutesSeconds_ReturnsExpectedOffset() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 5);
        map.put("minutes", 30);
        map.put("seconds", 15);

        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return ((Number) arg).intValue();
        });

        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        ZoneOffset expected = ZoneOffset.ofHoursMinutesSeconds(5, 30, 15);
        assertEquals(expected, result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    @Test
    void toZoneOffset_WithOnlyHours_ReturnsOffsetWithZeroMinutesAndSeconds() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 2);

        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return ((Number) arg).intValue();
        });

        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        ZoneOffset expected = ZoneOffset.ofHours(2);
        assertEquals(expected, result);
        verify(converter, times(1)).convert(any(), eq(int.class));
    }

    @ParameterizedTest(name = "[{index}] map={0} => expected={1}")
    @MethodSource("directHoursProvider")
    void toZoneOffset_DirectHoursBranch_ReturnsExpectedOffset(Map<String, Object> map, String expectedOffset) {
        stubIdentityIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        ZoneOffset expected = ZoneOffset.of(expectedOffset);
        assertEquals(expected, result);
        int expectedCalls = map.size();
        verify(converter, times(expectedCalls)).convert(any(), eq(int.class));
    }

    @Test
    void toZoneOffset_MaxPositiveHour_ReturnsOffset() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 18);
        stubIdentityIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHours(18), result);
    }

    @Test
    void toZoneOffset_MaxNegativeHour_ReturnsOffset() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", -18);
        map.put("minutes", 0);
        map.put("seconds", 0);
        stubIdentityIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHours(-18), result);
    }

    @Test
    void toZoneOffset_MaxMinuteSecond_PositiveHour() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 0);
        map.put("minutes", 59);
        map.put("seconds", 59);
        stubIdentityIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(0, 59, 59), result);
    }

    @Test
    void toZoneOffset_MaxMinuteSecond_NegativeHour() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", -5);
        map.put("minutes", 59);
        map.put("seconds", 59);
        stubIdentityIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(-5, 59, 59), result);
    }

    @Test
    void toZoneOffset_NullMap_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset(null, converter));
    }

    @Test
    void toZoneOffset_NonMapInput_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toZoneOffset("not a map", converter));
    }

    @Test
    void toZoneOffset_MissingHoursKey_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("minutes", 30);
        map.put("seconds", 15);
        stubIdentityIntConverter();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_HourBeyondPositiveLimit_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 20);
        map.put("minutes", 0);
        stubIdentityIntConverter();
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_HourBeyondNegativeLimit_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", -19);
        map.put("minutes", 0);
        stubIdentityIntConverter();
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_MinuteOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 5);
        map.put("minutes", 60);
        stubIdentityIntConverter();
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_SecondOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 5);
        map.put("minutes", 30);
        map.put("seconds", 60);
        stubIdentityIntConverter();
        assertThrows(DateTimeException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_StringValues_ParsedSuccessfully() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", "7");
        map.put("minutes", "15");
        map.put("seconds", "30");
        stubStringParsingIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHoursMinutesSeconds(7, 15, 30), result);
    }

    @Test
    void toZoneOffset_InvalidStringForHours_ThrowsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", "invalid");
        map.put("minutes", 0);
        stubStringParsingIntConverter();
        assertThrows(NumberFormatException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_FloatingPointHours_ThrowsClassCastException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 3.7);
        map.put("minutes", 0);
        // identity converter would normally convert Double to int, but we want a ClassCastException
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> invocation.getArgument(0));
        assertThrows(ClassCastException.class, () -> MapConversions.toZoneOffset(map, converter));
    }

    @Test
    void toZoneOffset_NullOptionalValues_TreatedAsZero() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 4);
        map.put("minutes", null);
        map.put("seconds", null);
        stubStringParsingIntConverter();
        ZoneOffset result = MapConversions.toZoneOffset(map, converter);
        assertEquals(ZoneOffset.ofHours(4), result);
    }

    @Test
    void toZoneOffset_NullConverter_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put("hours", 3);
        assertThrows(NullPointerException.class, () -> MapConversions.toZoneOffset(map, null));
    }
}