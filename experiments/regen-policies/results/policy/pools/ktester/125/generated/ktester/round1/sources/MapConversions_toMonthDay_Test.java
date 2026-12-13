package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.MonthDay;
import org.mockito.*;
import java.time.DateTimeException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toMonthDay_Test {

    private static Converter converter;

    /**
     * A real Converter is used only for the “happy‑path” tests that do not need custom behaviour.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // a plain Converter with default options is sufficient for the tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
        // For tests that need a “real” converter (no mocking), reuse the same instance.
        realConverter = converter;
    }

    /**
     * Creates a mutable map with the given entries (null values are allowed).
     */
    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put((String) keyVals[i], keyVals[i + 1]);
        }
        return map;
    }

    /**
     * Builds a mock {@link Converter} that simply returns the supplied value as an {@code int}.
     */
    private static Converter mockIntReturningConverter() {
        Converter mock = mock(Converter.class);
        // Lenient stubbing – the stub may never be invoked in some test cases.
        lenient().when(mock.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof Number) {
                return ((Number) src).intValue();
            }
            throw new IllegalArgumentException("Unsupported type for int conversion");
        });
        return mock;
    }

    /**
     * Mock converter that parses numeric {@link String}s to {@code int}.
     */
    private static Converter mockStringToIntConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof String) {
                return Integer.parseInt((String) src);
            }
            if (src instanceof Number) {
                return ((Number) src).intValue();
            }
            throw new IllegalArgumentException("Cannot convert to int");
        });
        return mock;
    }

    /**
     * Mock converter that throws {@link NumberFormatException} for any conversion attempt.
     */
    private static Converter mockStringToIntThrowsNumberFormat() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(int.class))).thenThrow(NumberFormatException.class);
        return mock;
    }

    /**
     * Mock converter that converts {@link Long} to {@code int}.
     */
    private static Converter mockLongToIntConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            if (src instanceof Long) {
                return ((Long) src).intValue();
            }
            if (src instanceof Number) {
                return ((Number) src).intValue();
            }
            throw new IllegalArgumentException("Cannot convert to int");
        });
        return mock;
    }

    /**
     * Mock converter that throws a supplied exception when {@code convert} is called.
     */
    private static Converter mockConverterThrowing(RuntimeException ex) {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(int.class))).thenThrow(ex);
        return mock;
    }

    @Test
    void toMonthDay_WithIntegerMonthAndDay_ReturnsCorrectMonthDay() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MONTH, 5);
        map.put(MapConversions.DAY, 15);
        // WHEN
        MonthDay result = MapConversions.toMonthDay(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(MonthDay.of(5, 15), result);
    }

    @Test
    void toMonthDay_WithStringMonthAndDay_ConverterHandlesConversion() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MONTH, "12");
        map.put(MapConversions.DAY, "31");
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertNotNull(result);
        assertEquals(MonthDay.of(12, 31), result);
    }

    @Test
    void toMonthDay_MissingMonthOrDay_DelegatesToFromMapAndThrows() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MONTH, 3);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, converter));
    }

    @Test
    void toMonthDay_EmptyMap_DelegatesToFromMapAndThrows() {
        Map<String, Object> emptyMap = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(emptyMap, converter));
    }

    @Test
    void toMonthDay_WithMaximumValidMonthAndDay_ReturnsCorrectMonthDay() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 12, MapConversions.DAY, 31);
        MonthDay result = MapConversions.toMonthDay(map, realConverter);
        assertEquals(MonthDay.of(12, 31), result);
    }

    @Test
    void toMonthDay_WithStringMonthAndDay_ConverterParsesStrings() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, "3", MapConversions.DAY, "14");
        Converter converter = mockStringToIntConverter();
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(MonthDay.of(3, 14), result);
    }

    @Test
    void toMonthDay_WithLongMonthAndDay_ConverterHandlesLongs() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, Long.valueOf(9), MapConversions.DAY, Long.valueOf(21));
        Converter converter = mockLongToIntConverter();
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(MonthDay.of(9, 21), result);
    }

    @Test
    void toMonthDay_MissingMonth_ThrowsIllegalArgumentException() {
        Map<String, Object> map = mapOf(MapConversions.DAY, 15);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_MissingDay_ThrowsIllegalArgumentException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 7);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_BothMonthAndDayMissing_ThrowsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_UnrelatedKeysOnly_ThrowsIllegalArgumentException() {
        Map<String, Object> map = mapOf("year", 2023, "hour", 10);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_MonthKeyPresentWithNullValue_ThrowsIllegalArgumentException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, null, MapConversions.DAY, 10);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_DayKeyPresentWithNullValue_ThrowsIllegalArgumentException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 7, MapConversions.DAY, null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_MonthOutOfRange_ThrowsDateTimeException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 13, MapConversions.DAY, 5);
        assertThrows(DateTimeException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_DayInvalidForMonth_ThrowsDateTimeException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 2, MapConversions.DAY, 30);
        assertThrows(DateTimeException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_MonthZero_ThrowsDateTimeException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 0, MapConversions.DAY, 15);
        assertThrows(DateTimeException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_DayZero_ThrowsDateTimeException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 5, MapConversions.DAY, 0);
        assertThrows(DateTimeException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_NegativeMonth_ThrowsDateTimeException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, -3, MapConversions.DAY, 10);
        assertThrows(DateTimeException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_NegativeDay_ThrowsDateTimeException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 8, MapConversions.DAY, -5);
        assertThrows(DateTimeException.class, () -> MapConversions.toMonthDay(map, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_NonNumericMonthString_ConverterThrowsNumberFormatException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, "April", MapConversions.DAY, 10);
        Converter converter = mockStringToIntThrowsNumberFormat();
        assertThrows(NumberFormatException.class, () -> MapConversions.toMonthDay(map, converter));
    }

    @Test
    void toMonthDay_ConverterThrowsIllegalArgumentException_Propagates() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, "invalid", MapConversions.DAY, "data");
        Converter converter = mockConverterThrowing(new IllegalArgumentException("bad conversion"));
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toMonthDay(map, converter));
    }

    @Test
    void toMonthDay_ConverterThrowsRuntimeException_Propagates() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 3, MapConversions.DAY, 12);
        Converter converter = mockConverterThrowing(new RuntimeException("boom"));
        assertThrows(RuntimeException.class, () -> MapConversions.toMonthDay(map, converter));
    }

    @Test
    void toMonthDay_NullMapArgument_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toMonthDay(null, mockIntReturningConverter()));
    }

    @Test
    void toMonthDay_NullConverter_ThrowsNullPointerException() {
        Map<String, Object> map = mapOf(MapConversions.MONTH, 4, MapConversions.DAY, 15);
        assertThrows(NullPointerException.class, () -> MapConversions.toMonthDay(map, null));
    }

    @Test
    void toMonthDay_FromNotAMap_ThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> MapConversions.toMonthDay("just a string", mockIntReturningConverter()));
    }
}
