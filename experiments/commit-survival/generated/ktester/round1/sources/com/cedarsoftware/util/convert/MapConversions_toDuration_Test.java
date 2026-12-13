package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import com.cedarsoftware.util.CompactLinkedMap;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDuration_Test {

    @Mock
    private Converter // Mocked dependency used by MapConversions
    converter;

    // ---------- 1. Fallback when SECONDS key is absent ----------
    static Stream<Map<String, Object>> missingSecondsMaps() {
        Map<String, Object> map1 = new HashMap<>();
        map1.put("minutes", 5);
        map1.put("nanos", 1000);
        Map<String, Object> map2 = new HashMap<>();
        return Stream.of(map1, map2);
    }

    /**
     * Verify that when the source map contains both {@code seconds} and {@code nanos},
     * {@code MapConversions.toDuration} returns a {@link Duration} built from those values
     * and that the {@link Converter} is asked to convert the map entries to the correct
     * primitive types.
     */
    @Test
    void toDuration_WithSecondsAndNanos_ReturnsCorrectDuration() {
        // GIVEN
        long expectedSeconds = 12345L;
        int expectedNanos = 678_901_234;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, expectedSeconds);
        map.put(MapConversions.NANOS, expectedNanos);
        // Mock the Converter behavior
        when(converter.convert(expectedSeconds, long.class)).thenReturn(expectedSeconds);
        when(converter.convert(expectedNanos, int.class)).thenReturn(expectedNanos);
        // WHEN
        Duration result = MapConversions.toDuration(map, converter);
        // THEN
        assertNotNull(result, "Resulting Duration should not be null");
        assertEquals(Duration.ofSeconds(expectedSeconds, expectedNanos), result, "Duration should be built from the provided seconds and nanos");
        verify(converter).convert(expectedSeconds, long.class);
        verify(converter).convert(expectedNanos, int.class);
        verifyNoMoreInteractions(converter);
    }

    /**
     * Verify that when the source map contains only {@code seconds} (no {@code nanos}),
     * {@code MapConversions.toDuration} still returns a correct {@link Duration}
     * with a nanos value of {@code 0}. The {@link Converter} should be called with
     * {@code null} for the nanos entry.
     */
    @Test
    void toDuration_WithOnlySeconds_ReturnsDurationWithZeroNanos() {
        // GIVEN
        long expectedSeconds = 42L;
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, expectedSeconds);
        // No NANOS entry – map.get(NANOS) will be null
        // Mock the Converter behavior
        when(converter.convert(expectedSeconds, long.class)).thenReturn(expectedSeconds);
        // Expected fallback for missing nanos
        when(converter.convert(null, int.class)).thenReturn(0);
        // WHEN
        Duration result = MapConversions.toDuration(map, converter);
        // THEN
        assertNotNull(result, "Resulting Duration should not be null");
        assertEquals(Duration.ofSeconds(expectedSeconds, 0), result, "Duration should have zero nanos when the map lacks a nanos entry");
        verify(converter).convert(expectedSeconds, long.class);
        verify(converter).convert(null, int.class);
        verifyNoMoreInteractions(converter);
    }

    @ParameterizedTest
    @MethodSource("missingSecondsMaps")
    void toDuration_SecondsMissing_ThrowsIllegalArgumentException(Map<String, Object> source) {
        // No special converter behaviour required – the method should fail before any conversion.
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(source, converter), "Expected IllegalArgumentException when SECONDS key is missing");
    }

    // ---------- 2. Conversion of numeric types other than long ----------
    @Test
    void toDuration_NumericTypes_IntegerValues() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, Integer.valueOf(7));
        map.put(MapConversions.NANOS, Integer.valueOf(250_000_000));
        when(converter.convert(Integer.valueOf(7), long.class)).thenReturn(7L);
        when(converter.convert(Integer.valueOf(250_000_000), int.class)).thenReturn(250_000_000);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(7, 250_000_000), result);
    }

    @Test
    void toDuration_NumericTypes_DoubleValues() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, Double.valueOf(12.0));
        map.put(MapConversions.NANOS, Double.valueOf(0.0));
        when(converter.convert(Double.valueOf(12.0), long.class)).thenReturn(12L);
        when(converter.convert(Double.valueOf(0.0), int.class)).thenReturn(0);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(12, 0), result);
    }

    // ---------- 3. Conversion of string representations ----------
    @Test
    void toDuration_StringValues_BothPresent() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, "15");
        map.put(MapConversions.NANOS, "300000000");
        when(converter.convert("15", long.class)).thenReturn(15L);
        when(converter.convert("300000000", int.class)).thenReturn(300_000_000);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(15, 300_000_000), result);
    }

    @Test
    void toDuration_StringValues_OnlySeconds() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, "9");
        when(converter.convert("9", long.class)).thenReturn(9L);
        when(converter.convert(null, int.class)).thenReturn(0);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(9, 0), result);
    }

    // ---------- 4. Invalid NANOS value causing conversion error ----------
    @Test
    void toDuration_InvalidNanos_NonNumericString_ThrowsNumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 3);
        map.put(MapConversions.NANOS, "notANumber");
        when(converter.convert(3, long.class)).thenReturn(3L);
        when(converter.convert("notANumber", int.class)).thenThrow(NumberFormatException.class);
        assertThrows(NumberFormatException.class, () -> MapConversions.toDuration(map, converter));
    }

    @Test
    void toDuration_InvalidNanos_Overflow_ThrowsArithmeticException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 4);
        // > Integer.MAX_VALUE
        map.put(MapConversions.NANOS, 2_147_483_648L);
        when(converter.convert(4, long.class)).thenReturn(4L);
        when(converter.convert(2_147_483_648L, int.class)).thenThrow(ArithmeticException.class);
        assertThrows(ArithmeticException.class, () -> MapConversions.toDuration(map, converter));
    }

    // ---------- 5. Handling of null and non‑map inputs ----------
    @Test
    void toDuration_NullFrom_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toDuration(null, converter));
    }

    @Test
    void toDuration_NonMapFrom_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toDuration("not a map", converter));
    }

    // ---------- 6. Negative NANOS handling ----------
    @Test
    void toDuration_NegativeNanos_NormalizedByDuration() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 2L);
        map.put(MapConversions.NANOS, -500_000_000);
        when(converter.convert(2L, long.class)).thenReturn(2L);
        when(converter.convert(-500_000_000, int.class)).thenReturn(-500_000_000);
        Duration result = MapConversions.toDuration(map, converter);
        // Duration.ofSeconds(2, -500_000_000) normalises to 1 second + 500_000_000 nanos
        assertEquals(Duration.ofSeconds(1, 500_000_000), result);
    }

    // ---------- 7. Using a CompactLinkedMap implementation ----------
    @Test
    void toDuration_CompactLinkedMapWorks() {
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put(MapConversions.SECONDS, 20L);
        map.put(MapConversions.NANOS, 0);
        when(converter.convert(20L, long.class)).thenReturn(20L);
        when(converter.convert(0, int.class)).thenReturn(0);
        Duration result = MapConversions.toDuration(map, converter);
        assertEquals(Duration.ofSeconds(20, 0), result);
    }

    // ---------- 8. Conversion error on SECONDS key ----------
    @Test
    void toDuration_SecondsConversion_NumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, "notANumber");
        map.put(MapConversions.NANOS, 0);
        when(converter.convert("notANumber", long.class)).thenThrow(NumberFormatException.class);
        assertThrows(NumberFormatException.class, () -> MapConversions.toDuration(map, converter));
    }

    @Test
    void toDuration_SecondsConversion_ClassCastException() {
        Map<String, Object> map = new HashMap<>();
        // Boolean
        map.put(MapConversions.SECONDS, true);
        map.put(MapConversions.NANOS, 0);
        when(converter.convert(true, long.class)).thenThrow(ClassCastException.class);
        assertThrows(ClassCastException.class, () -> MapConversions.toDuration(map, converter));
    }

    // ---------- 9. Conversion error on NANOS key when present ----------
    @Test
    void toDuration_NanosConversion_NumberFormatException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 5);
        map.put(MapConversions.NANOS, "invalidNanos");
        when(converter.convert(5, long.class)).thenReturn(5L);
        when(converter.convert("invalidNanos", int.class)).thenThrow(NumberFormatException.class);
        assertThrows(NumberFormatException.class, () -> MapConversions.toDuration(map, converter));
    }

    @Test
    void toDuration_NanosConversion_NullPointerException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 7);
        map.put(MapConversions.NANOS, null);
        when(converter.convert(7, long.class)).thenReturn(7L);
        when(converter.convert(null, int.class)).thenThrow(NullPointerException.class);
        assertThrows(NullPointerException.class, () -> MapConversions.toDuration(map, converter));
    }

    // ---------- 10. Converter throws unchecked exception for seconds ----------
    @Test
    void toDuration_ConverterThrowsRuntimeExceptionOnSeconds() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 12);
        map.put(MapConversions.NANOS, 0);
        when(converter.convert(12, long.class)).thenThrow(new RuntimeException("conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toDuration(map, converter));
        assertEquals("conversion failed", ex.getMessage());
    }

    // ---------- 11. Strict handling of missing NANOS with converter that does not default ----------
    @Test
    void toDuration_StrictMissingNanos_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.SECONDS, 3);
        // No NANOS entry
        when(converter.convert(3, long.class)).thenReturn(3L);
        when(converter.convert(null, int.class)).thenThrow(IllegalArgumentException.class);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDuration(map, converter));
    }
}