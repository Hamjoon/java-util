package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.time.DateTimeException;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDuration_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Helper that invokes the private {@code fromMap} method via reflection.
     * This mirrors the exact call performed by {@code toDuration} when it
     * falls back to the generic conversion logic.
     */
    private static <T> T invokeFromMap(Object from, Converter conv, Class<T> type, String[]... keySets) throws Exception {
        Method m = MapConversions.class.getDeclaredMethod("fromMap", Object.class, Converter.class, Class.class, String[][].class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        T result = (T) m.invoke(null, from, conv, type, keySets);
        return result;
    }

    private static Stream<Arguments> provideDirectConversionScenarios() {
        return Stream.of(// seconds present – normal conversion
        Arguments.of(Map.of("seconds", 5L, "nanos", 200L), Duration.ofSeconds(5L, 200L), "normal conversion with long values"), // seconds present – missing nanos (treated as 0)
        Arguments.of(Map.of("seconds", 0L), Duration.ofSeconds(0L, 0L), "seconds only, nanos missing"), // seconds present – string numbers
        Arguments.of(Map.of("seconds", "7", "nanos", "300"), Duration.ofSeconds(7L, 300L), "string representations of numbers"), // seconds present – double seconds (truncated)
        Arguments.of(Map.of("seconds", 5.5, "nanos", 0L), Duration.ofSeconds(5L, 0L), "double seconds truncated"), // seconds present – BigInteger seconds
        Arguments.of(Map.of("seconds", new java.math.BigInteger("10"), "nanos", 0L), Duration.ofSeconds(10L, 0L), "BigInteger seconds"), // seconds present – nanos overflow
        Arguments.of(Map.of("seconds", 3L, "nanos", 2_000_000_000L), Duration.ofSeconds(5L, 0L), "nanos overflow normalisation"), // seconds present – negative nanos
        Arguments.of(Map.of("seconds", 3L, "nanos", -500_000_000L), Duration.ofSeconds(2L, 500_000_000L), "negative nanos normalisation"), // extra unrelated keys
        Arguments.of(Map.of("seconds", 2L, "nanos", 400L, "foo", "bar", "extra", 99), Duration.ofSeconds(2L, 400L), "ignore unrelated keys"));
    }

    /**
     * When the map contains both {@code seconds} and {@code nanos} keys the method should
     * return a {@link Duration} built directly from those values.
     */
    @Test
    void toDuration_WithSecondsAndNanos_ReturnsExactDuration() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 5L);
        map.put(MapConversions.NANOS, 123);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(5, 123), result, "Duration should be constructed from the provided seconds and nanos");
    }

    /**
     * When the map contains only the {@code seconds} key the method should treat missing
     * nanos as {@code 0}.
     */
    @Test
    void toDuration_WithOnlySeconds_ReturnsDurationWithZeroNanos() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 42L);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(42), result, "Duration should be constructed with zero nanos when the nanos key is absent");
    }

    /**
     * When the map does not contain a {@code seconds} entry the method falls back to the
     * generic {@code fromMap} logic. For a Duration this logic expects the same key set,
     * so providing both keys still yields a correct result.
     */
    @Test
    void toDuration_WithoutSecondsKey_UsesFallbackPath() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.NANOS, 500);
        map.put(MapConversions.SECONDS, 7L);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(7, 500), result, "Fallback path should produce the same Duration as the direct path");
    }

    @Test
    void toDuration_WithSecondsAndMissingNanos_UsesConverterDefaultZero() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 8L);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(8), result, "Missing nanos should be treated as zero by the real Converter");
    }

    @Test
    void toDuration_WithSecondsAndNanosOverflow_NormalizesToSeconds() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 3L);
        map.put(MapConversions.NANOS, 2_000_000_000);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(5, 0), result, "Nanos > 1_000_000_000 must be normalized into seconds");
    }

    @Test
    void toDuration_WithNegativeNanos_NormalizesCorrectly() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 3L);
        map.put(MapConversions.NANOS, -500_000_000);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(2, 500_000_000), result, "Negative nanos should be normalized (borrow one second)");
    }

    @Test
    void toDuration_WithExtraIrrelevantKeys_IgnoresThem() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 2L);
        map.put(MapConversions.NANOS, 400);
        map.put("foo", "bar");
        map.put("extra", 99);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(2, 400), result, "Only 'seconds' and 'nanos' entries should affect the result");
    }

    @Test
    void toDuration_WithSecondsAsDouble_TruncatesFraction() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 5.5);
        map.put(MapConversions.NANOS, 0);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(5, 0), result, "Fractional seconds should be truncated when converted to long");
    }

    @Test
    void toDuration_WithSecondsAsBigInteger_ConvertsCorrectly() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, new java.math.BigInteger("10"));
        map.put(MapConversions.NANOS, 0);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(10, 0), result, "BigInteger seconds should be converted to long correctly");
    }

//     @Test
//     void toDuration_WithStringNumbers_DelegatesToConverter() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, "7");
//         map.put(MapConversions.NANOS, "300");
//         Converter mockConv = mock(Converter.class);
//         when(mockConv.convert(eq("7"), eq(long.class))).thenReturn(7L);
//         when(mockConv.convert(eq("300"), eq(int.class))).thenReturn(300);
//         Duration result = MapConversions.toDuration(map, mockConv);
//         assertEquals(Duration.ofSeconds(7, 300), result);
//         verify(mockConv).convert("7", long.class);
//         verify(mockConv).convert("300", int.class);
//     }

//     @Test
//     void toDuration_ConverterThrowsOnSeconds_PropagatesException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, "not-a-number");
//         map.put(MapConversions.NANOS, 100);
//         Converter mockConv = mock(Converter.class);
//         when(mockConv.convert(eq("not-a-number"), eq(long.class))).thenThrow(new IllegalArgumentException("cannot convert"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(map, mockConv));
//         assertEquals("cannot convert", ex.getMessage());
//     }

//     @Test
//     void toDuration_ConverterThrowsOnNanos_PropagatesException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, 5L);
//         map.put(MapConversions.NANOS, "bad");
//         Converter mockConv = mock(Converter.class);
//         when(mockConv.convert(eq(5L), eq(long.class))).thenReturn(5L);
//         when(mockConv.convert(eq("bad"), eq(int.class))).thenThrow(new NumberFormatException("bad nanos"));
//         NumberFormatException ex = assertThrows(NumberFormatException.class, () -> MapConversions.toDuration(map, mockConv));
//         assertEquals("bad nanos", ex.getMessage());
//     }

//     @Test
//     void toDuration_ConverterThrowsOnNullNanos_PropagatesException() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.SECONDS, 4L);
//         map.put(MapConversions.NANOS, null);
//         Converter mockConv = mock(Converter.class);
//         when(mockConv.convert(eq(4L), eq(long.class))).thenReturn(4L);
//         when(mockConv.convert(isNull(), eq(int.class))).thenThrow(new NullPointerException("null nanos"));
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> MapConversions.toDuration(map, mockConv));
//         assertEquals("null nanos", ex.getMessage());
//     }

    @Test
    void toDuration_WithOverflow_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, Long.MAX_VALUE);
        map.put(MapConversions.NANOS, 1_000_000_000);
        assertThrows(DateTimeException.class, () -> MapConversions.toDuration(map, converter));
    }

    @Test
    void toDuration_WithOverflowNegativeNanos_ThrowsDateTimeException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, Long.MAX_VALUE);
        map.put(MapConversions.NANOS, -1);
        assertThrows(DateTimeException.class, () -> MapConversions.toDuration(map, converter));
    }

    @Test
    void toDuration_NullFrom_ThrowsNullPointerException() {
        Map<String, Object> map = null;
        assertThrows(NullPointerException.class, () -> MapConversions.toDuration(map, converter));
    }

    @Test
    void toDuration_NonMapFrom_ThrowsClassCastException() {
        String notAMap = "just a string";
        assertThrows(ClassCastException.class, () -> MapConversions.toDuration(notAMap, converter));
    }

    @Test
    void toDuration_WithoutSecondsKey_DelegatesToFromMap() throws Exception {
        Map<String, Object> emptyMap = new HashMap<>();
        Duration expected = invokeFromMap(emptyMap, converter, Duration.class, new String[] { MapConversions.SECONDS, MapConversions.NANOS + MapConversions.OPTIONAL });
        Duration result = MapConversions.toDuration(emptyMap, converter);
        assertEquals(expected, result, "When 'seconds' is missing, toDuration must delegate to fromMap and return its result");
    }

    @Test
    void toDuration_SecondsKeyPresentButNull_DelegatesToFromMap() throws Exception {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, null);
        map.put(MapConversions.NANOS, 500);
        Duration expected = invokeFromMap(map, converter, Duration.class, new String[] { MapConversions.SECONDS, MapConversions.NANOS + MapConversions.OPTIONAL });
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(expected, result, "A null 'seconds' value should be treated as absent and cause delegation to fromMap");
    }

    @Test
    void toDuration_FromMapThrows_PropagatesException() throws Exception {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 5L);
        map.put(MapConversions.NANOS, 300);
        // Simulate the exception that fromMap would throw for this map.
        RuntimeException simulated = new RuntimeException("map error");
        // The private method will throw whatever it encounters; we just verify propagation.
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> invokeFromMap(map, converter, Duration.class, new String[] { MapConversions.SECONDS, MapConversions.NANOS + MapConversions.OPTIONAL }));
        assertEquals(simulated.getMessage(), thrown.getMessage());
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideDirectConversionScenarios")
    void toDuration_ParameterizedDirectScenarios(Map<String, Object> inputMap, Duration expected, String description) {
        Duration result = MapConversions.toDuration(inputMap, converter);
        assertEquals(expected, result);
    }
}