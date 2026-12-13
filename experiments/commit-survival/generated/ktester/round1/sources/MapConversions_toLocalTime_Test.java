package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.DateTimeException;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalTime_Test {

    @Mock
    Converter // injected by Mockito
    mockConverter;

    /**
     * Helper that converts a CSV token into an appropriate Object (Integer, Long, or String).
     */
    private Object parseObject(String token) {
        if (token == null || token.isBlank())
            return null;
        // Try integer first, then long, otherwise keep as string.
        try {
            return Integer.valueOf(token);
        } catch (NumberFormatException ignored) {
        }
        try {
            return Long.valueOf(token);
        } catch (NumberFormatException ignored) {
        }
        return token;
    }

    /**
     * Helper that safely converts the stubbed return value to an int (used for the mock).
     */
    private int toInt(Object o) {
        if (o == null)
            return 0;
        if (o instanceof Number)
            return ((Number) o).intValue();
        return Integer.parseInt(o.toString());
    }

    @Test
    void toLocalTime_AllComponentsPresent_ReturnsCorrectLocalTime() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 400);
        // stub the converter – it must return the same int values it receives
        when(mockConverter.convert(eq(10), eq(int.class))).thenReturn(10);
        when(mockConverter.convert(eq(20), eq(int.class))).thenReturn(20);
        when(mockConverter.convert(eq(30), eq(int.class))).thenReturn(30);
        when(mockConverter.convert(eq(400), eq(int.class))).thenReturn(400);
        // WHEN
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        // THEN
        assertEquals(LocalTime.of(10, 20, 30, 400), result);
        // Verify that the converter was called exactly once for each key
        verify(mockConverter).convert(eq(10), eq(int.class));
        verify(mockConverter).convert(eq(20), eq(int.class));
        verify(mockConverter).convert(eq(30), eq(int.class));
        verify(mockConverter).convert(eq(400), eq(int.class));
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toLocalTime_MissingSecondAndNanos_UsesDefaultZeroValues() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 5);
        map.put(MapConversions.MINUTE, 15);
        // second and nanos are intentionally omitted (null)
        // stub the converter for present values
        when(mockConverter.convert(eq(5), eq(int.class))).thenReturn(5);
        when(mockConverter.convert(eq(15), eq(int.class))).thenReturn(15);
        // stub the converter for missing values (null) – Converter is expected to return 0
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        // WHEN
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        // THEN
        assertEquals(LocalTime.of(5, 15, 0, 0), result);
        verify(mockConverter).convert(eq(5), eq(int.class));
        verify(mockConverter).convert(eq(15), eq(int.class));
        // second
        verify(mockConverter).convert(isNull(), eq(int.class));
        // nanos
        verify(mockConverter).convert(isNull(), eq(int.class));
        verifyNoMoreInteractions(mockConverter);
    }

    /* -----------------------------------------------------------
     *  Direct conversion – optional fields present / omitted
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_SecondPresent_NanosMissing() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        map.put(MapConversions.SECOND, 30);
        // nanos omitted
        when(mockConverter.convert(eq(10), eq(int.class))).thenReturn(10);
        when(mockConverter.convert(eq(20), eq(int.class))).thenReturn(20);
        when(mockConverter.convert(eq(30), eq(int.class))).thenReturn(30);
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        // WHEN
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        // THEN
        assertEquals(LocalTime.of(10, 20, 30, 0), result);
    }

    @Test
    void toLocalTime_NanosPresent_SecondMissing() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 7);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.NANOS, 500_000_000);
        // second omitted
        when(mockConverter.convert(eq(7), eq(int.class))).thenReturn(7);
        when(mockConverter.convert(eq(45), eq(int.class))).thenReturn(45);
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        when(mockConverter.convert(eq(500_000_000), eq(int.class))).thenReturn(500_000_000);
        // WHEN
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        // THEN
        assertEquals(LocalTime.of(7, 45, 0, 500_000_000), result);
    }

    /* -----------------------------------------------------------
     *  Direct conversion – out‑of‑range values
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_HourOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 25);
        map.put(MapConversions.MINUTE, 0);
        when(mockConverter.convert(eq(25), eq(int.class))).thenReturn(25);
        when(mockConverter.convert(eq(0), eq(int.class))).thenReturn(0);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalTime(map, mockConverter));
    }

    @Test
    void toLocalTime_MinuteOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 12);
        map.put(MapConversions.MINUTE, 60);
        when(mockConverter.convert(eq(12), eq(int.class))).thenReturn(12);
        when(mockConverter.convert(eq(60), eq(int.class))).thenReturn(60);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalTime(map, mockConverter));
    }

    @Test
    void toLocalTime_InvalidSecond_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 12);
        map.put(MapConversions.MINUTE, 30);
        // invalid second
        map.put(MapConversions.SECOND, 60);
        when(mockConverter.convert(eq(12), eq(int.class))).thenReturn(12);
        when(mockConverter.convert(eq(30), eq(int.class))).thenReturn(30);
        when(mockConverter.convert(eq(60), eq(int.class))).thenReturn(60);
        // nanos
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalTime(map, mockConverter));
    }

    @Test
    void toLocalTime_InvalidNanos_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 8);
        map.put(MapConversions.MINUTE, 15);
        // too many nanos
        map.put(MapConversions.NANOS, 1_000_000_000);
        when(mockConverter.convert(eq(8), eq(int.class))).thenReturn(8);
        when(mockConverter.convert(eq(15), eq(int.class))).thenReturn(15);
        when(mockConverter.convert(eq(1_000_000_000), eq(int.class))).thenReturn(1_000_000_000);
        // second
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalTime(map, mockConverter));
    }

    /* -----------------------------------------------------------
     *  Direct conversion – converter misbehaviour
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_ConverterThrowsRuntimeException_Propagates() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 8);
        map.put(MapConversions.MINUTE, 15);
        when(mockConverter.convert(any(), eq(int.class))).thenThrow(new IllegalArgumentException("converter failure"));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalTime(map, mockConverter));
    }

    @Test
    void toLocalTime_ConverterReturnsNull_TriggersNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 9);
        map.put(MapConversions.MINUTE, 45);
        map.put(MapConversions.SECOND, 30);
        map.put(MapConversions.NANOS, 123);
        when(mockConverter.convert(any(), eq(int.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(map, mockConverter));
    }

    @Test
    void toLocalTime_NullConverter_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 10);
        map.put(MapConversions.MINUTE, 20);
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(map, null));
    }

    /* -----------------------------------------------------------
     *  Direct conversion – different input types
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_HourMinuteAsLongValues() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, Long.valueOf(22));
        map.put(MapConversions.MINUTE, Long.valueOf(5));
        when(mockConverter.convert(eq(Long.valueOf(22)), eq(int.class))).thenReturn(22);
        when(mockConverter.convert(eq(Long.valueOf(5)), eq(int.class))).thenReturn(5);
        // second & nanos
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        assertEquals(LocalTime.of(22, 5, 0, 0), result);
    }

    @Test
    void toLocalTime_HourMinuteAsStringValues() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, "13");
        map.put(MapConversions.MINUTE, "07");
        when(mockConverter.convert(eq("13"), eq(int.class))).thenReturn(13);
        when(mockConverter.convert(eq("07"), eq(int.class))).thenReturn(7);
        // second & nanos
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        assertEquals(LocalTime.of(13, 7, 0, 0), result);
    }

    /* -----------------------------------------------------------
     *  Direct conversion – extra unrelated keys are ignored
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_ExtraKeysAreIgnored() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, 14);
        map.put(MapConversions.MINUTE, 30);
        map.put("foo", "bar");
        map.put("baz", 123);
        when(mockConverter.convert(eq(14), eq(int.class))).thenReturn(14);
        when(mockConverter.convert(eq(30), eq(int.class))).thenReturn(30);
        // second & nanos
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        assertEquals(LocalTime.of(14, 30, 0, 0), result);
    }

    /* -----------------------------------------------------------
     *  Invalid input types
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_NullMap_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(null, mockConverter));
    }

    @Test
    void toLocalTime_NonMapInput_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime("not a map", mockConverter));
    }

    /* -----------------------------------------------------------
     *  Fallback to private fromMap – successful parsing of TIME key
     * ----------------------------------------------------------- */
    @Test
    void toLocalTime_FallbackWithTimeKey_ParsesIsoString() {
        // The map lacks hour/minute, so the method should delegate to fromMap.
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, "23:15:45.123456789");
        // No stubbing required – fromMap parses the string itself.
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        assertEquals(LocalTime.of(23, 15, 45, 123_456_789), result);
    }

    @Test
    void toLocalTime_FallbackWithNoRecognizableKeys_ThrowsIllegalArgumentException() {
        Map<String, Object> emptyMap = new HashMap<>();
        // fromMap is expected to throw IllegalArgumentException when it cannot locate any key set.
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalTime(emptyMap, mockConverter));
    }

    @Test
    void toLocalTime_FallbackWithNullConverter_ThrowsNullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.TIME, "12:34:56");
        // The fallback path will attempt to use the converter, which is null.
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(map, null));
    }

    /* -----------------------------------------------------------
     *  Parameterised test for a few simple direct‑conversion scenarios
     * ----------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] hour={0}, minute={1}, second={2}, nanos={3} => {4}")
    @CsvSource({ // hour, minute, second, nanos, expected string representation
    "13,45,30,123456789,13:45:30.123456789", "9,15,, ,09:15", "22,5,, ,22:05", "7,45,,500000000,07:45:00.500000000" })
    void toLocalTime_ParameterizedDirectConversion(String hourStr, String minuteStr, String secondStr, String nanosStr, String expected) {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.HOUR, parseObject(hourStr));
        map.put(MapConversions.MINUTE, parseObject(minuteStr));
        if (!secondStr.isBlank())
            map.put(MapConversions.SECOND, parseObject(secondStr));
        if (!nanosStr.isBlank())
            map.put(MapConversions.NANOS, parseObject(nanosStr));
        // Stub converter for every possible value (including nulls)
        map.forEach((k, v) -> when(mockConverter.convert(eq(v), eq(int.class))).thenReturn(toInt(v)));
        // For missing optional keys, the converter will receive null
        when(mockConverter.convert(isNull(), eq(int.class))).thenReturn(0);
        LocalTime result = MapConversions.toLocalTime(map, mockConverter);
        assertEquals(LocalTime.parse(expected), result);
    }
}
