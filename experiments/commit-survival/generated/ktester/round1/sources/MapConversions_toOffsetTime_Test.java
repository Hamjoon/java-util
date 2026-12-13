package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetTime_Test {

    @Mock
    Converter // mocked Converter used by the method under test
    converter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test to avoid interaction bleed‑through
        Mockito.reset(converter);
    }

    private static Stream<Arguments> provideHourMinuteWithOffset() {
        return Stream.of(Arguments.of("Full map with all fields", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 14);
                put(MapConversions.MINUTE, 30);
                put(MapConversions.SECOND, 45);
                put(MapConversions.NANOS, 123456789);
                put(MapConversions.OFFSET_HOUR, -5);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }, OffsetTime.of(14, 30, 45, 123456789, ZoneOffset.ofHoursMinutes(-5, 0))), // Edge offset at +18:00 (minutes must be 0 when hour is +18)
        Arguments.of("Edge offset at +18:00", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 0);
                put(MapConversions.MINUTE, 0);
                put(MapConversions.SECOND, 0);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 18);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }, OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHoursMinutes(18, 0))));
    }

    private static Stream<Arguments> provideHourMinuteOnlyWithOffset() {
        return Stream.of(Arguments.of("Missing SECOND/NANOS, valid offset", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 12);
                put(MapConversions.MINUTE, 30);
                put(MapConversions.OFFSET_HOUR, 2);
                put(MapConversions.OFFSET_MINUTE, 15);
            }
        }, OffsetTime.of(12, 30, 0, 0, ZoneOffset.ofHoursMinutes(2, 15))), Arguments.of("Negative hour offset, max minute offset", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 23);
                put(MapConversions.MINUTE, 59);
                put(MapConversions.OFFSET_HOUR, -12);
                put(MapConversions.OFFSET_MINUTE, -45);
            }
        }, OffsetTime.of(23, 59, 0, 0, ZoneOffset.ofHoursMinutes(-12, -45))));
    }

    private static Stream<Arguments> provideInvalidOffsetValues() {
        return Stream.of(Arguments.of("Offset hour exceeds +18", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 10);
                put(MapConversions.MINUTE, 20);
                put(MapConversions.SECOND, 30);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 19);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }), Arguments.of("Offset minute out of range (>59)", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 5);
                put(MapConversions.MINUTE, 15);
                put(MapConversions.SECOND, 0);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, -5);
                put(MapConversions.OFFSET_MINUTE, 75);
            }
        }));
    }

    private static Stream<Arguments> provideNullHourOrMinute() {
        return Stream.of(Arguments.of("Null hour", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, null);
                put(MapConversions.MINUTE, 10);
                put(MapConversions.SECOND, 0);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 0);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }), Arguments.of("Null minute", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 12);
                put(MapConversions.MINUTE, null);
                put(MapConversions.SECOND, 0);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 0);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }));
    }

    private static Stream<Arguments> provideNullSecondOrNanos() {
        return Stream.of(Arguments.of("Null SECOND", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 12);
                put(MapConversions.MINUTE, 30);
                put(MapConversions.SECOND, null);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 1);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }), Arguments.of("Null NANOS", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 8);
                put(MapConversions.MINUTE, 15);
                put(MapConversions.SECOND, 45);
                put(MapConversions.NANOS, null);
                put(MapConversions.OFFSET_HOUR, -3);
                put(MapConversions.OFFSET_MINUTE, 30);
            }
        }));
    }

    private static Stream<Arguments> provideConverterThrowsOnNumericConversion() {
        return Stream.of(Arguments.of("Non‑numeric hour string", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, "not-a-number");
                put(MapConversions.MINUTE, 10);
                put(MapConversions.SECOND, 0);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 0);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }, NumberFormatException.class), Arguments.of("Non‑numeric minute string", new HashMap<String, Object>() {

            {
                put(MapConversions.HOUR, 14);
                put(MapConversions.MINUTE, "invalid");
                put(MapConversions.SECOND, 0);
                put(MapConversions.NANOS, 0);
                put(MapConversions.OFFSET_HOUR, 0);
                put(MapConversions.OFFSET_MINUTE, 0);
            }
        }, NumberFormatException.class));
    }

    /**
     * When the map contains hour, minute, second, nanos and a valid offset (hour/minute),
     * the method should build an {@link OffsetTime} directly.
     */
    @Test
    void testToOffsetTime_WithHourMinuteAndOffset_ReturnsOffsetTime() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, 2);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        // Simple numeric conversion – null never occurs here
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        OffsetTime expected = OffsetTime.of(10, 20, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        assertEquals(expected, result);
        // Verify each required conversion happened at least once (exact count may vary)
        verify(converter, atLeastOnce()).convert(10, int.class);
        verify(converter, atLeastOnce()).convert(20, int.class);
        verify(converter, atLeastOnce()).convert(30, int.class);
        verify(converter, atLeastOnce()).convert(0, int.class);
        verify(converter, atLeastOnce()).convert(2, int.class);
        verifyNoMoreInteractions(converter);
    }

    /**
     * When hour/minute are present but no offset is supplied, the method should fall back
     * to the {@code time} entry (if present) and delegate conversion to the {@link Converter}.
     */
    @Test
    void testToOffsetTime_WithHourMinute_NoOffset_UsesTimeKey() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 12);
        map.put(MapConversions.MINUTE, 45);
        // No offset entries – SECOND/NANOS are missing, so they will be null
        map.put(MapConversions.TIME, "12:45Z");
        OffsetTime expected = OffsetTime.of(12, 45, 0, 0, ZoneOffset.UTC);
        // Convert hour/minute (null values for second/nanos are treated as 0)
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? 0 : ((Number) arg).intValue();
        });
        when(converter.convert(eq("12:45Z"), eq(OffsetTime.class))).thenReturn(expected);
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
        verify(converter, atLeastOnce()).convert(12, int.class);
        verify(converter, atLeastOnce()).convert(45, int.class);
        verify(converter, times(1)).convert("12:45Z", OffsetTime.class);
        verifyNoMoreInteractions(converter);
    }

    /**
     * When the map only contains a {@code time} entry, the method should delegate directly
     * to {@link Converter#convert(Object, Class)}.
     */
    @Test
    void testToOffsetTime_WithOnlyTimeKey_DelegatesConversion() {
        Map<String, Object> map = new HashMap<>();
        OffsetTime expected = OffsetTime.of(5, 15, 0, 0, ZoneOffset.ofHours(3));
        map.put(MapConversions.TIME, "05:15+03:00");
        when(converter.convert(eq("05:15+03:00"), eq(OffsetTime.class))).thenReturn(expected);
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
        verify(converter, times(1)).convert("05:15+03:00", OffsetTime.class);
        verifyNoMoreInteractions(converter);
    }

    /**
     * When an invalid offset hour/minute pair is supplied, the method should wrap the
     * {@link java.time.DateTimeException} in an {@link IllegalArgumentException}.
     */
    @Test
    void testToOffsetTime_WithInvalidOffset_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 0);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        // invalid hour
        map.put(MapConversions.OFFSET_HOUR, 25);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertTrue(ex.getMessage().contains("Offset 'hour' and 'minute' are not correct"));
        // At least one conversion for each numeric entry should have happened
        verify(converter, atLeastOnce()).convert(9, int.class);
        verify(converter, atLeastOnce()).convert(0, int.class);
        verify(converter, atLeastOnce()).convert(25, int.class);
        verifyNoMoreInteractions(converter);
    }

    /* ---------- HourMinuteWithOffset ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideHourMinuteWithOffset")
    void testHourMinuteWithOffset(String description, Map<String, Object> map, OffsetTime expected) {
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
        verify(converter, atLeast(1)).convert(any(), eq(int.class));
        verifyNoMoreInteractions(converter);
    }

    /* ---------- HourMinuteOnlyWithOffset ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideHourMinuteOnlyWithOffset")
    void testHourMinuteOnlyWithOffset(String description, Map<String, Object> map, OffsetTime expected) {
        // Handle possible null SECOND/NANOS by returning 0
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg == null ? 0 : ((Number) arg).intValue();
        });
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
        verify(converter, atLeast(1)).convert(any(), eq(int.class));
        verifyNoMoreInteractions(converter);
    }

    /* ---------- InvalidOffsetValues ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideInvalidOffsetValues")
    void testInvalidOffsetValues(String description, Map<String, Object> map) {
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertTrue(ex.getMessage().contains("Offset 'hour' and 'minute' are not correct"));
    }

    /* ---------- HourMinuteWithoutOffset (fallback to fromMap) ---------- */
    @Test
    void testHourMinuteWithoutOffset_FallbackToFromMap_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 15);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        // No OFFSET_* and no TIME key
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertNotNull(ex.getMessage());
    }

    /* ---------- FallbackFromMap (empty map) ---------- */
    @Test
    void testEmptyMap_FallbackFromMap_ThrowsIllegalArgumentException() {
        Map<String, Object> map = Collections.emptyMap();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertNotNull(ex.getMessage());
    }

    /* ---------- PartialOffsetMissingMinute ---------- */
    @Test
    void testPartialOffsetMissingMinute_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 7);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.SECOND, 10);
        map.put(MapConversions.NANOS, 500);
        map.put(MapConversions.OFFSET_HOUR, 3);
        // OFFSET_MINUTE missing
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertNotNull(ex.getMessage());
    }

    /* ---------- NullHourOrMinute ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNullHourOrMinute")
    void testNullHourOrMinute(String description, Map<String, Object> map) {
        // No stubbing needed – the method should fail before any conversion attempt
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertNotNull(ex.getMessage());
    }

    /* ---------- TimeKeyInvalidFormat ---------- */
    @Test
    void testTimeKeyInvalidFormat_ConverterThrowsDateTimeParseException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, "not-a-valid-time");
        when(converter.convert(eq("not-a-valid-time"), eq(OffsetTime.class))).thenThrow(new DateTimeParseException("Invalid format", "not-a-valid-time", 0));
        DateTimeParseException ex = assertThrows(DateTimeParseException.class, () -> MapConversions.toOffsetTime(map, converter));
        assertEquals("Invalid format", ex.getMessage());
    }

    /* ---------- NonIntegerValuesConverted ---------- */
    @Test
    void testNonIntegerValuesConverted_FromStringValues() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, "8");
        map.put(MapConversions.MINUTE, "45");
        map.put(MapConversions.SECOND, "5");
        map.put(MapConversions.NANOS, "1000");
        map.put(MapConversions.OFFSET_HOUR, "-3");
        // minutes must match sign of hour
        map.put(MapConversions.OFFSET_MINUTE, "-30");
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof String) {
                return Integer.parseInt((String) arg);
            }
            return ((Number) arg).intValue();
        });
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        OffsetTime expected = OffsetTime.of(8, 45, 5, 1000, ZoneOffset.ofHoursMinutes(-3, -30));
        assertEquals(expected, result);
        verify(converter, atLeast(1)).convert(any(), eq(int.class));
        verifyNoMoreInteractions(converter);
    }

    /* ---------- MapWithAdditionalIrrelevantKeys ---------- */
    @Test
    void testMapWithAdditionalIrrelevantKeys_IgnoresExtraEntries() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 14);
        map.put(MapConversions.MINUTE, 22);
        map.put(MapConversions.SECOND, 33);
        map.put(MapConversions.NANOS, 777777777);
        map.put(MapConversions.OFFSET_HOUR, 1);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        map.put("foo", "bar");
        map.put("extra", 12345);
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        OffsetTime expected = OffsetTime.of(14, 22, 33, 777777777, ZoneOffset.ofHoursMinutes(1, 0));
        assertEquals(expected, result);
        verify(converter, atLeast(1)).convert(any(), eq(int.class));
        verifyNoMoreInteractions(converter);
    }

    /* ---------- NonMapInput ---------- */
    @Test
    void testNonMapInput_ThrowsClassCastException() {
        String notAMap = "just a string, not a map";
        assertThrows(ClassCastException.class, () -> MapConversions.toOffsetTime(notAMap, converter));
    }

    /* ---------- NullFromObject ---------- */
    @Test
    void testNullFromObject_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetTime(null, converter));
    }

    /* ---------- NullConverter ---------- */
    @Test
    void testNullConverter_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, 2);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetTime(map, null));
    }

    /* ---------- NullSecondValue & NullNanosValue ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNullSecondOrNanos")
    void testNullSecondOrNanos_ConverterThrowsNullPointerException(String description, Map<String, Object> map) {
        // Converter throws NPE when asked to convert a null value to int
        when(converter.convert(isNull(), eq(int.class))).thenThrow(new NullPointerException());
        // Other numeric conversions succeed
        when(converter.convert(anyInt(), eq(int.class))).thenAnswer(invocation -> ((Number) invocation.getArgument(0)).intValue());
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetTime(map, converter));
    }

    /* ---------- ConverterThrowsOnHourConversion & MinuteConversion ---------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideConverterThrowsOnNumericConversion")
    void testConverterThrowsOnNumericConversion(String description, Map<String, Object> map, Class<? extends RuntimeException> expectedException) {
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            if (arg instanceof String) {
                throw new NumberFormatException("Not a number: " + arg);
            }
            return ((Number) arg).intValue();
        });
        assertThrows(expectedException, () -> MapConversions.toOffsetTime(map, converter));
    }
}
