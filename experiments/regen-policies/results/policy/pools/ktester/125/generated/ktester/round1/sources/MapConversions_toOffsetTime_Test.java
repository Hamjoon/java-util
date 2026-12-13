package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetTime_Test {

    /**
     * Converter used for all test cases – created once for the whole test suite.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern complete.
        converter = null;
    }

    /**
     * When the map contains hour/minute (and optionally second, nanos, offsetHour, offsetMinute)
     * the method should construct an {@link OffsetTime} directly via {@code OffsetTime.of(...)}.
     */
    @Test
    void testToOffsetTime_WithFullComponents_ReturnsExpectedOffsetTime() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 13);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 123_456_789);
        map.put(MapConversions.OFFSET_HOUR, -5);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        OffsetTime expected = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHours(-5));
        OffsetTime actual = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, actual, "OffsetTime created from map components does not match expected value");
    }

    /**
     * When the map contains a {@code "time"} entry, the method should delegate to the {@link Converter}
     * to convert that value to {@link OffsetTime}. Supplying an {@link OffsetTime} instance should therefore
     * result in the same instance being returned (or an equal one).
     */
    @Test
    void testToOffsetTime_WithTimeKey_DelegatesToConverter() {
        OffsetTime source = OffsetTime.of(9, 15, 0, 0, ZoneOffset.UTC);
        Map<String, Object> map = new HashMap<>();
        // the converter will just return the same instance
        map.put(MapConversions.TIME, source);
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(source, result, "Conversion via 'time' key should return the original OffsetTime");
    }

    /**
     * If the map does not contain the required hour/minute keys nor a {@code "time"} entry,
     * the fallback {@code fromMap} logic is expected to reject the input.
     * The exact behaviour of {@code fromMap} for this class is to throw an {@link IllegalArgumentException}
     * when required keys are missing.
     */
    @Test
    void testToOffsetTime_MissingRequiredKeys_ThrowsException() {
        Map<String, Object> emptyMap = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(emptyMap, converter), "When required keys are missing, an IllegalArgumentException should be thrown");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_HourMinuteWithoutOffset_UsesTimeString() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.SECOND, 12);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.TIME, "09:45:12+02:00");
        OffsetTime expected = OffsetTime.parse("09:45:12+02:00");
        OffsetTime actual = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, actual, "When TIME entry is present, conversion should use it and ignore map components");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_InvalidOffsetValues_ThrowsWrappedIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 6);
        map.put(MapConversions.MINUTE, 30);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        // invalid hour
        map.put(MapConversions.OFFSET_HOUR, 25);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter), "Invalid offset hour should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("Offset 'hour' and 'minute' are not correct"), "Exception message should indicate invalid offset");
        assertNotNull(ex.getCause(), "Cause should be the original exception from ZoneOffset");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_StringNumbers_WithValidOffset() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, "7");
        map.put(MapConversions.MINUTE, "15");
        map.put(MapConversions.SECOND, "45");
        map.put(MapConversions.NANOS, "0");
        map.put(MapConversions.OFFSET_HOUR, "-3");
        map.put(MapConversions.OFFSET_MINUTE, "30");
        OffsetTime expected = OffsetTime.of(7, 15, 45, 0, ZoneOffset.ofHoursMinutes(-3, 30));
        OffsetTime actual = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, actual, "String representations of numeric fields should be parsed and produce correct OffsetTime");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_MissingSecondAndNanos_DefaultToZero(@Mock Converter mockConverter) {
        // Stub conversion: any non‑null integer conversion returns the integer,
        // but null values for int.class should return 0.
        when(mockConverter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object source = invocation.getArgument(0);
            if (source == null) {
                // SimpleConverter behaviour for missing values
                return 0;
            }
            // delegate to real conversion for numbers or numeric strings
            return Integer.parseInt(source.toString());
        });
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 12);
        map.put(MapConversions.MINUTE, 0);
        map.put(MapConversions.OFFSET_HOUR, 1);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        // second and nanos are omitted
        OffsetTime expected = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHoursMinutes(1, 0));
        OffsetTime actual = MapConversions.toOffsetTime(map, mockConverter);
        assertEquals(expected, actual, "Missing second/nanos should be treated as zero by the converter");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_TimeKeyWithString_ReturnsParsedOffsetTime() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, "10:20:30+01:00");
        OffsetTime expected = OffsetTime.parse("10:20:30+01:00");
        OffsetTime actual = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, actual, "TIME string should be parsed to OffsetTime using the converter");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_OffsetMinuteMissing_UsesTimeConversion() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 8);
        map.put(MapConversions.MINUTE, 30);
        // offsetMinute missing
        map.put(MapConversions.OFFSET_HOUR, 2);
        map.put(MapConversions.TIME, "08:30:00+02:00");
        OffsetTime expected = OffsetTime.parse("08:30:00+02:00");
        OffsetTime actual = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, actual, "When offsetMinute is missing, the method should fall back to TIME conversion");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_NullMap_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toOffsetTime(null, converter), "Passing null as the 'from' argument should cause a ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_NonMapArgument_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toOffsetTime("just a string", converter), "Passing a non‑Map object should cause a ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_NonNumericHour_ThrowsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        // invalid numeric string
        map.put(MapConversions.HOUR, "abc");
        map.put(MapConversions.MINUTE, 15);
        map.put(MapConversions.SECOND, 0);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, 2);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        assertThrows(NumberFormatException.class, () -> MapConversions.toOffsetTime(map, converter), "Non‑numeric hour string should cause NumberFormatException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_NonNumericOffsetMinute_ThrowsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 0);
        map.put(MapConversions.OFFSET_HOUR, 1);
        // invalid
        map.put(MapConversions.OFFSET_MINUTE, "xx");
        assertThrows(NumberFormatException.class, () -> MapConversions.toOffsetTime(map, converter), "Non‑numeric offsetMinute string should cause NumberFormatException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_InvalidTimeValueType_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        // not a String nor OffsetTime
        map.put(MapConversions.TIME, 12345);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toOffsetTime(map, converter), "Converter should reject non‑String TIME values");
        assertTrue(ex.getMessage().contains("Cannot convert"), "Exception message should indicate conversion failure");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testToOffsetTime_ConverterThrowsNPEOnNullValues(@Mock Converter npeConverter) {
        // Simulate a converter that throws NPE when source is null and target is int.class
        when(npeConverter.convert(isNull(), eq(int.class))).thenThrow(new NullPointerException("null not allowed"));
        // hour/minute present, but second and nanos are omitted -> null passed to converter
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 14);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.OFFSET_HOUR, 0);
        map.put(MapConversions.OFFSET_MINUTE, 0);
        // second and nanos keys are missing
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapConversions.toOffsetTime(map, npeConverter), "Converter NPE on null second/nano should propagate");
        assertEquals("null not allowed", ex.getMessage(), "Exception message should match the one thrown by the mock converter");
    }
}