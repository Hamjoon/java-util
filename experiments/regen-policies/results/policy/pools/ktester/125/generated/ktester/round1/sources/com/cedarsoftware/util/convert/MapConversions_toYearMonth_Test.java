package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.time.DateTimeException;
import java.util.*;
import static org.mockito.ArgumentMatchers.*;

class MapConversions_toYearMonth_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // No real Converter needed; each test will configure the mock as required.
//         converter = mock(Converter.class);
    }

    @BeforeEach
    void setUp() {
        // a fresh mock for every test method (overridden by the configure* helpers when needed)
//         converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No static resources to clean up, but the method is kept for symmetry with the template.
        converter = null;
    }

    /**
     * Creates a {@link Map} from the given var‑args of key/value pairs.
     */
    private static Map<String, Object> map(Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }

    /**
     * Configures the {@code converter} mock to behave like an “identity” int converter:
     * it returns the supplied {@link Integer} unchanged, and throws {@link ClassCastException}
     * for any other type.
     */
//     private void configureIdentityIntConverter() {
//         converter = mock(Converter.class);
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof Integer) {
//                 return arg;
//             }
//             throw new ClassCastException("IdentityIntConverter only accepts Integer");
//         });
//     }

    /**
     * Configures the mock to parse numeric {@link String}s to {@code int}.
     */
//     private void configureStringToIntConverter() {
//         converter = mock(Converter.class);
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof String) {
//                 return Integer.parseInt((String) arg);
//             }
//             throw new ClassCastException("StringToIntConverter expects String");
//         });
//     }

    /**
     * Configures the mock to convert {@link Long} values to {@code int}.
     */
//     private void configureLongToIntConverter() {
//         converter = mock(Converter.class);
//         when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg instanceof Long) {
//                 return ((Long) arg).intValue();
//             }
//             throw new ClassCastException("LongToIntConverter expects Long");
//         });
//     }

    /**
     * Configures the mock to throw the supplied {@link RuntimeException}
     * whenever a conversion to {@code int} is requested.
     */
//     private void configureExceptionThrowingConverter(RuntimeException ex) {
//         converter = mock(Converter.class);
//         when(converter.convert(any(), eq(int.class))).thenThrow(ex);
//     }

    /**
     * Configures the mock to return {@code null} for any conversion request.
     */
//     private void configureNullReturningConverter() {
//         converter = mock(Converter.class);
//         when(converter.convert(any(), eq(int.class))).thenReturn(null);
//     }

    @Test
    void toYearMonth_WithYearAndMonth_ReturnsCorrectYearMonth() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        map.put("month", 5);
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null when both year and month are present");
        assertEquals(YearMonth.of(2023, 5), result, "YearMonth should be constructed from the supplied year and month values");
    }

    @Test
    void toYearMonth_MissingMonth_ReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result, "Result should be null when required keys are missing");
    }

    @Test
    void toYearMonth_MissingYear_ReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("month", 7);
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result, "Result should be null when required keys are missing");
    }

    @Test
    void toYearMonth_BothYearAndMonthPresent_IntegerValues() {
        // GIVEN
        Map<String, Object> map = map("year", 2023, "month", 5);
        configureIdentityIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(YearMonth.of(2023, 5), result);
    }

    @Test
    void toYearMonth_BothYearAndMonthPresent_StringValues() {
        // GIVEN
        Map<String, Object> map = map("year", "2022", "month", "12");
        configureStringToIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(YearMonth.of(2022, 12), result);
    }

    @Test
    void toYearMonth_MissingYearKey() {
        // GIVEN
        Map<String, Object> map = map("month", 7);
        configureIdentityIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result);
    }

    @Test
    void toYearMonth_MissingMonthKey() {
        // GIVEN
        Map<String, Object> map = map("year", 2021);
        configureIdentityIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result);
    }

    @Test
    void toYearMonth_BothYearAndMonthMissing() {
        // GIVEN
        Map<String, Object> map = map("day", 15, "hour", 10);
        configureIdentityIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNull(result);
    }

    @Test
    void toYearMonth_NullFromArgument() {
        // GIVEN
        Object from = null;
        configureIdentityIntConverter();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth(from, converter));
    }

    @Test
    void toYearMonth_MonthOutOfRange_ThrowsDateTimeException() {
        // GIVEN
        Map<String, Object> map = map("year", 2022, "month", 13);
        configureIdentityIntConverter();
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> MapConversions.toYearMonth(map, converter));
    }

    @Test
    void toYearMonth_NonNumericYear_ThrowsNumberFormatException() {
        // GIVEN
        Map<String, Object> map = map("year", "twenty-twenty", "month", 4);
        configureStringToIntConverter();
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> MapConversions.toYearMonth(map, converter));
    }

    @Test
    void toYearMonth_YearAndMonthAsLongValues() {
        // GIVEN
        Map<String, Object> map = map("year", 2020L, "month", 9L);
        configureLongToIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(YearMonth.of(2020, 9), result);
    }

    @Test
    void toYearMonth_ExtraUnrelatedKeysAreIgnored() {
        // GIVEN
        Map<String, Object> map = map("year", 1999, "month", 12, "day", 31, "extra", "ignore me");
        configureIdentityIntConverter();
        // WHEN
        YearMonth result = MapConversions.toYearMonth(map, converter);
        // THEN
        assertNotNull(result);
        assertEquals(YearMonth.of(1999, 12), result);
    }

    @Test
    void toYearMonth_FromArgumentNotAMap_ThrowsClassCastException() {
        // GIVEN
        List<String> notAMap = Arrays.asList("not", "a", "map");
        configureIdentityIntConverter();
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toYearMonth(notAMap, converter));
    }

    @Test
    void toYearMonth_ConverterThrowsException_Propagates() {
        // GIVEN
        Map<String, Object> map = map("year", 2023, "month", 5);
        configureExceptionThrowingConverter(new IllegalArgumentException("forced"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter));
    }

    @Test
    void toYearMonth_ConverterReturnsNull_TriggersNullPointerException() {
        // GIVEN
        Map<String, Object> map = map("year", 2022, "month", 8);
        configureNullReturningConverter();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth(map, converter));
    }

    @Test
    void toYearMonth_YearOutOfRange_ThrowsDateTimeException() {
        // GIVEN
        Map<String, Object> map = map("year", 1_000_000_000, "month", 1);
        configureIdentityIntConverter();
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> MapConversions.toYearMonth(map, converter));
    }

    @Test
    void toYearMonth_MonthZero_ThrowsDateTimeException() {
        // GIVEN
        Map<String, Object> map = map("year", 2021, "month", 0);
        configureIdentityIntConverter();
        // WHEN / THEN
        assertThrows(DateTimeException.class, () -> MapConversions.toYearMonth(map, converter));
    }

    @Test
    void toYearMonth_NonNumericMonth_ThrowsNumberFormatException() {
        // GIVEN
        Map<String, Object> map = map("year", 2020, "month", "June");
        configureStringToIntConverter();
        // WHEN / THEN
        assertThrows(NumberFormatException.class, () -> MapConversions.toYearMonth(map, converter));
    }
}