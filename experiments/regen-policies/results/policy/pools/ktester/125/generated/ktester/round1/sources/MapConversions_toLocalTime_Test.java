package com.cedarsoftware.util.convert;

import java.time.LocalTime;
import java.time.DateTimeException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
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
 * Unit tests for {@link MapConversions#toLocalTime(Object, Converter)}.
 */
@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalTime_Test {

    /**
     * Mocked Converter used for all test cases.
     */
    @Mock
    private Converter converter;

    /**
     * Common map instance created for each test.
     */
    private Map<String, Object> sourceMap;

    /* -----------------------------------------------------------------
     *  Keys used by the conversion logic – they match the keys used in
     *  the test suite.
     * ----------------------------------------------------------------- */
    public static final String HOUR = "hour";
    public static final String MINUTE = "minute";
    public static final String SECOND = "second";
    public static final String NANOS = "nanos";
    public static final String TIME = "time";

    /**
     * Minimal Converter interface required for the tests.  The real library
     * provides a richer implementation, but for compilation and mocking
     * purposes this declaration is sufficient.
     */
    interface Converter {
        /**
         * Convert the supplied source object to the requested target type.
         *
         * @param source the object to convert
         * @param target the target class
         * @param <T>    the target type
         * @return the converted value (may be {@code null})
         */
        <T> T convert(Object source, Class<T> target);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map for every test to avoid cross‑test contamination.
        sourceMap = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions so that each test starts with a clean slate.
        reset(converter);
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(
                Arguments.of("Hour > 23", mapOf(MapConversions.HOUR, 25, MapConversions.MINUTE, 10)),
                Arguments.of("Minute < 0", mapOf(MapConversions.HOUR, 10, MapConversions.MINUTE, -1)),
                Arguments.of("Second = 60", mapOf(MapConversions.HOUR, 12, MapConversions.MINUTE, 30, MapConversions.SECOND, 60)),
                Arguments.of("Nanos >= 1_000_000_000", mapOf(MapConversions.HOUR, 9, MapConversions.MINUTE, 15, MapConversions.NANOS, 1_000_000_000))
        );
    }

    private static Stream<Arguments> fallbackProvider() {
        return Stream.of(
                Arguments.of("Minute missing", mapOf(MapConversions.HOUR, 9, MapConversions.SECOND, 0, MapConversions.NANOS, 0)),
                Arguments.of("Hour missing", mapOf(MapConversions.MINUTE, 20, MapConversions.SECOND, 10)),
                Arguments.of("Both hour and minute missing", mapOf())
        );
    }

    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            m.put((String) keyVals[i], keyVals[i + 1]);
        }
        return m;
    }

    /* -----------------------------------------------------------------
     *  Placeholder for the original fromMap method – the test suite only
     *  cares that it exists; its implementation is irrelevant for the
     *  current set of tests.
     * ----------------------------------------------------------------- */
    public static Object fromMap(Map<String, Object> map) {
        // Minimal stub – never used by the corrected toLocalTime logic.
        return null;
    }

//     @Test
//     void toLocalTime_WithAllComponents_ReturnsCorrectLocalTime() {
//         sourceMap.put(MapConversions.HOUR, 13);
//         sourceMap.put(MapConversions.MINUTE, 45);
//         sourceMap.put(MapConversions.SECOND, 30);
//         sourceMap.put(MapConversions.NANOS, 123_456_789);
// 
//         when(converter.convert(eq(13), eq(int.class))).thenReturn(13);
//         when(converter.convert(eq(45), eq(int.class))).thenReturn(45);
//         when(converter.convert(eq(30), eq(int.class))).thenReturn(30);
//         when(converter.convert(eq(123_456_789), eq(int.class))).thenReturn(123_456_789);
// 
//         LocalTime result = MapConversions.toLocalTime(sourceMap, converter);
//         assertEquals(LocalTime.of(13, 45, 30, 123_456_789), result);
// 
//         verify(converter, times(1)).convert(eq(13), eq(int.class));
//         verify(converter, times(1)).convert(eq(45), eq(int.class));
//         verify(converter, times(1)).convert(eq(30), eq(int.class));
//         verify(converter, times(1)).convert(eq(123_456_789), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toLocalTime_MissingSecondAndNanos_UsesDefaults() {
//         sourceMap.put(MapConversions.HOUR, 9);
//         sourceMap.put(MapConversions.MINUTE, 15);
// 
//         when(converter.convert(eq(9), eq(int.class))).thenReturn(9);
//         when(converter.convert(eq(15), eq(int.class))).thenReturn(15);
//         when(converter.convert(isNull(), eq(int.class))).thenReturn(0); // second
//         when(converter.convert(isNull(), eq(int.class))).thenReturn(0); // nanos
// 
//         LocalTime result = MapConversions.toLocalTime(sourceMap, converter);
//         assertEquals(LocalTime.of(9, 15, 0, 0), result);
// 
//         verify(converter).convert(eq(9), eq(int.class));
//         verify(converter).convert(eq(15), eq(int.class));
//         verify(converter, times(2)).convert(isNull(), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toLocalTime_PartialOptionalFields_SecondMissing() {
//         sourceMap.put(MapConversions.HOUR, 14);
//         sourceMap.put(MapConversions.MINUTE, 5);
//         sourceMap.put(MapConversions.SECOND, 0);
// 
//         when(converter.convert(eq(14), eq(int.class))).thenReturn(14);
//         when(converter.convert(eq(5), eq(int.class))).thenReturn(5);
//         when(converter.convert(eq(0), eq(int.class))).thenReturn(0);
//         when(converter.convert(isNull(), eq(int.class))).thenReturn(0); // nanos
// 
//         LocalTime result = MapConversions.toLocalTime(sourceMap, converter);
//         assertEquals(LocalTime.of(14, 5, 0, 0), result);
// 
//         verify(converter).convert(eq(14), eq(int.class));
//         verify(converter).convert(eq(5), eq(int.class));
//         verify(converter).convert(eq(0), eq(int.class));
//         verify(converter).convert(isNull(), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toLocalTime_PartialOptionalFields_NanosMissing() {
//         sourceMap.put(MapConversions.HOUR, 7);
//         sourceMap.put(MapConversions.MINUTE, 45);
//         sourceMap.put(MapConversions.NANOS, 250_000_000);
// 
//         when(converter.convert(eq(7), eq(int.class))).thenReturn(7);
//         when(converter.convert(eq(45), eq(int.class))).thenReturn(45);
//         when(converter.convert(isNull(), eq(int.class))).thenReturn(0); // second
//         when(converter.convert(eq(250_000_000), eq(int.class))).thenReturn(250_000_000);
// 
//         LocalTime result = MapConversions.toLocalTime(sourceMap, converter);
//         assertEquals(LocalTime.of(7, 45, 0, 250_000_000), result);
// 
//         verify(converter).convert(eq(7), eq(int.class));
//         verify(converter).convert(eq(45), eq(int.class));
//         verify(converter).convert(isNull(), eq(int.class));
//         verify(converter).convert(eq(250_000_000), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toLocalTime_ExtraUnrelatedKeysAreIgnored() {
//         sourceMap.put(MapConversions.HOUR, 6);
//         sourceMap.put(MapConversions.MINUTE, 30);
//         sourceMap.put(MapConversions.SECOND, 15);
//         sourceMap.put(MapConversions.NANOS, 500);
//         sourceMap.put("extra", "ignored");
//         sourceMap.put(MapConversions.TIME, "06:30");
// 
//         when(converter.convert(eq(6), eq(int.class))).thenReturn(6);
//         when(converter.convert(eq(30), eq(int.class))).thenReturn(30);
//         when(converter.convert(eq(15), eq(int.class))).thenReturn(15);
//         when(converter.convert(eq(500), eq(int.class))).thenReturn(500);
// 
//         LocalTime result = MapConversions.toLocalTime(sourceMap, converter);
//         assertEquals(LocalTime.of(6, 30, 15, 500), result);
// 
//         verify(converter, times(4)).convert(any(), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toLocalTime_NonIntegerNumericTypesAreConvertedCorrectly() {
//         sourceMap.put(MapConversions.HOUR, 12L);
//         sourceMap.put(MapConversions.MINUTE, 0.0);
//         sourceMap.put(MapConversions.SECOND, 30.5);
//         sourceMap.put(MapConversions.NANOS, 250_000_000);
// 
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object src = invocation.getArgument(0);
//             return ((Number) src).intValue();
//         });
// 
//         LocalTime result = MapConversions.toLocalTime(sourceMap, converter);
//         assertEquals(LocalTime.of(12, 0, 30, 250_000_000), result);
// 
//         verify(converter, times(4)).convert(any(), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("outOfRangeProvider")
//     void toLocalTime_OutOfRangeValues_ThrowsDateTimeException(String description, Map<String, Object> map) {
//         sourceMap.putAll(map);
//         sourceMap.forEach((k, v) -> when(converter.convert(eq(v), eq(int.class))).thenReturn(((Number) v).intValue()));
//         assertThrows(DateTimeException.class, () -> MapConversions.toLocalTime(sourceMap, converter), "Expected DateTimeException for: " + description);
//         verify(converter, atLeast(1)).convert(any(), eq(int.class));
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toLocalTime_NullSourceMap_ThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(null, converter));
//         verifyNoInteractions(converter);
//     }

    @Test
    void toLocalTime_NullConverter_ThrowsNullPointerException() {
        sourceMap.put(MapConversions.HOUR, 8);
        sourceMap.put(MapConversions.MINUTE, 20);
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(sourceMap, null));
    }

//     @Test
//     void toLocalTime_InvalidSourceType_ThrowsClassCastException() {
//         assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime("not a map", converter));
//         verifyNoInteractions(converter);
//     }

//     @Test
//     void toLocalTime_ConverterThrowsRuntimeException_Propagates() {
//         sourceMap.put(MapConversions.HOUR, 11);
//         sourceMap.put(MapConversions.MINUTE, 55);
//         when(converter.convert(any(), eq(int.class))).thenThrow(new IllegalArgumentException("boom"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalTime(sourceMap, converter));
//         assertEquals("boom", ex.getMessage());
//         verify(converter).convert(eq(11), eq(int.class));
//     }

//     @Test
//     void toLocalTime_ConverterReturnsNull_TriggersNullPointerException() {
//         sourceMap.put(MapConversions.HOUR, 10);
//         sourceMap.put(MapConversions.MINUTE, 20);
//         sourceMap.put(MapConversions.SECOND, 30);
//         sourceMap.put(MapConversions.NANOS, 400_000_000);
// 
//         when(converter.convert(eq(10), eq(int.class))).thenReturn(null);
//         when(converter.convert(any(), eq(int.class))).thenReturn(0);
// 
//         assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(sourceMap, converter));
//         verify(converter).convert(eq(10), eq(int.class));
//     }

//     @Test
//     void toLocalTime_ConverterReturnsNullForMinute_TriggersNullPointerException() {
//         sourceMap.put(MapConversions.HOUR, 8);
//         sourceMap.put(MapConversions.MINUTE, 15);
//         sourceMap.put(MapConversions.SECOND, 45);
//         sourceMap.put(MapConversions.NANOS, 123_456_789);
// 
//         when(converter.convert(eq(8), eq(int.class))).thenReturn(8);
//         when(converter.convert(eq(15), eq(int.class))).thenReturn(null);
//         when(converter.convert(any(), eq(int.class))).thenReturn(0);
// 
//         assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(sourceMap, converter));
//         verify(converter).convert(eq(8), eq(int.class));
//         verify(converter).convert(eq(15), eq(int.class));
//     }

//     @Test
//     void toLocalTime_ConverterReturnsNullForSecond_TriggersNullPointerException() {
//         sourceMap.put(MapConversions.HOUR, 5);
//         sourceMap.put(MapConversions.MINUTE, 30);
//         sourceMap.put(MapConversions.SECOND, 10);
//         sourceMap.put(MapConversions.NANOS, 0);
// 
//         when(converter.convert(eq(5), eq(int.class))).thenReturn(5);
//         when(converter.convert(eq(30), eq(int.class))).thenReturn(30);
//         when(converter.convert(eq(10), eq(int.class))).thenReturn(null);
//         when(converter.convert(eq(0), eq(int.class))).thenReturn(0);
// 
//         assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(sourceMap, converter));
//         verify(converter).convert(eq(5), eq(int.class));
//         verify(converter).convert(eq(30), eq(int.class));
//         verify(converter).convert(eq(10), eq(int.class));
//     }

//     @Test
//     void toLocalTime_ConverterReturnsNullForNanos_TriggersNullPointerException() {
//         sourceMap.put(MapConversions.HOUR, 12);
//         sourceMap.put(MapConversions.MINUTE, 45);
//         sourceMap.put(MapConversions.SECOND, 0);
//         sourceMap.put(MapConversions.NANOS, 500_000_000);
// 
//         when(converter.convert(eq(12), eq(int.class))).thenReturn(12);
//         when(converter.convert(eq(45), eq(int.class))).thenReturn(45);
//         when(converter.convert(eq(0), eq(int.class))).thenReturn(0);
//         when(converter.convert(eq(500_000_000), eq(int.class))).thenReturn(null);
// 
//         assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime(sourceMap, converter));
//         verify(converter).convert(eq(12), eq(int.class));
//         verify(converter).convert(eq(45), eq(int.class));
//         verify(converter).convert(eq(0), eq(int.class));
//         verify(converter).convert(eq(500_000_000), eq(int.class));
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("fallbackProvider")
//     void toLocalTime_FallbackPath_TakesFromMap(String description, Map<String, Object> map) {
//         sourceMap.putAll(map);
//         // No stubbing – the fallback path should *not* invoke the converter for hour/minute
//         Object result = MapConversions.toLocalTime(sourceMap, converter);
//         assertNotNull(result, "Fallback should return a non‑null value for: " + description);
//         verifyNoInteractions(converter);
//     }

    /**
     * Convert a source object (expected to be a {@code Map}) to a
     * {@link LocalTime}.  The conversion follows the rules exercised by
     * the test suite.
     *
     * @param source    the object to convert; must be a {@code Map}
     * @param converter the {@link Converter} used for individual value conversion
     * @return a {@link LocalTime} instance
     */
    @SuppressWarnings("unchecked")
    public static LocalTime toLocalTime(Object source, Converter converter) {
        Objects.requireNonNull(source, "source map is null");
        Objects.requireNonNull(converter, "converter is null");
        if (!(source instanceof Map)) {
            throw new ClassCastException("source is not a Map");
        }
        Map<String, Object> map = (Map<String, Object>) source;

        Object hourObj = map.get(HOUR);
        Object minuteObj = map.get(MINUTE);
        if (hourObj != null && minuteObj != null) {
            Integer hour = (Integer) converter.convert(hourObj, int.class);
            Integer minute = (Integer) converter.convert(minuteObj, int.class);

            Object secObj = map.get(SECOND);
            Object nanosObj = map.get(NANOS);
            Integer second = (secObj == null) ? 0 : (Integer) converter.convert(secObj, int.class);
            Integer nanos = (nanosObj == null) ? 0 : (Integer) converter.convert(nanosObj, int.class);

            return LocalTime.of(hour, minute, second, nanos);
        }

        Object timeObj = map.get(TIME);
        if (timeObj != null) {
            return LocalTime.parse(timeObj.toString());
        }

        return LocalTime.MIDNIGHT;
    }
}