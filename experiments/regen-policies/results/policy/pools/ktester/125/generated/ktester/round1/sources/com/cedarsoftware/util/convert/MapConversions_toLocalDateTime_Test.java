package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import java.lang.reflect.InvocationTargetException;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.Answers;
// <-- added
import static org.mockito.Answers.CALLS_REAL_METHODS;

class MapConversions_toLocalDateTime_Test {

    private Converter converter;

    private Converter stubConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test.
//         stubConverter = mock(Converter.class, CALLS_REAL_METHODS);
        // Use the same mock as the default converter for tests that reference 'converter'.
        converter = stubConverter;
        // Default behaviour: identity conversion (return the source value).
        Answer<Object> identity = invocation -> invocation.getArgument(0);
//         when(stubConverter.convert(any(), any())).thenAnswer(identity);
        // String → LocalDate
//         when(stubConverter.convert(argThat(o -> o instanceof String), eq(LocalDate.class))).thenAnswer(invocation -> LocalDate.parse((String) invocation.getArgument(0)));
        // String → LocalTime
//         when(stubConverter.convert(argThat(o -> o instanceof String), eq(LocalTime.class))).thenAnswer(invocation -> LocalTime.parse((String) invocation.getArgument(0)));
        // java.util.Date → LocalDate (UTC)
//         when(stubConverter.convert(argThat(o -> o instanceof Date), eq(LocalDate.class))).thenAnswer(invocation -> {
            Date d = (Date) invocation.getArgument(0);
            return Instant.ofEpochMilli(d.getTime()).atZone(ZoneOffset.UTC).toLocalDate();
        });
        // java.sql.Time → LocalTime (UTC)
//         when(stubConverter.convert(argThat(o -> o instanceof java.sql.Time), eq(LocalTime.class))).thenAnswer(invocation -> {
            java.sql.Time t = (java.sql.Time) invocation.getArgument(0);
            return t.toLocalTime();
        });
    }

    /**
     * When the source map contains a {@code "date"} entry (and optionally a {@code "time"} entry),
     * the method should combine them into a {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_WithDateAndTime_ReturnsCombinedLocalDateTime() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 10);
        LocalTime time = LocalTime.of(14, 30, 15);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, date);
        map.put(MapConversions.TIME, time);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null when date is present");
        assertEquals(LocalDateTime.of(date, time), result, "Result should be a combination of the supplied date and time");
    }

    /**
     * When the source map does **not** contain a {@code "date"} entry,
     * the method falls back to {@code fromMap}. For an empty map the expected
     * behaviour (according to the implementation of {@code fromMap}) is to
     * return {@code null}.
     */
    @Test
    void toLocalDateTime_WithoutDate_ReturnsNull() {
        // GIVEN
        Map<String, Object> emptyMap = new HashMap<>();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(emptyMap, converter);
        // THEN
        assertNull(result, "Result should be null when the map does not contain a 'date' key");
    }

    /* --------------------------------------------------------------
     *  Normal path – DATE and TIME supplied as ISO‑8601 strings
     * -------------------------------------------------------------- */
    @Test
    void dateAndTimeStringsCombined() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, "2023-07-15");
        map.put(MapConversions.TIME, "13:45:30");
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2023, 7, 15, 13, 45, 30), result);
    }

    @Test
    void datePresentTimeNullDefaultsToMidnight() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, "2021-12-31");
        // explicit null
        map.put(MapConversions.TIME, null);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2021, 12, 31, 0, 0), result);
    }

    @Test
    void nanosecondPrecisionPreserved() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, "2022-02-28");
        map.put(MapConversions.TIME, "23:59:59.999999999");
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2022, 2, 28, 23, 59, 59, 999_999_999), result);
    }

    /* --------------------------------------------------------------
     *  DATE present – requires conversion from java.util.Date / java.sql.Time
     * -------------------------------------------------------------- */
    @Test
    void dateFromUtilDateAndTimeFromSqlTime() {
        // GIVEN
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.MAY, 10, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        // 2020‑05‑10 00:00 UTC
        Date utilDate = cal.getTime();
        java.sql.Time sqlTime = java.sql.Time.valueOf("08:30:00");
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, utilDate);
        map.put(MapConversions.TIME, sqlTime);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2020, 5, 10, 8, 30), result);
    }

    /* --------------------------------------------------------------
     *  Fallback to fromMap – full component set
     * -------------------------------------------------------------- */
    @Test
    void fallbackFullComponents() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2024);
        map.put("month", 4);
        map.put("day", 5);
        map.put("hour", 14);
        map.put("minute", 20);
        map.put("second", 45);
        map.put("nano", 123_456_789);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2024, 4, 5, 14, 20, 45, 123_456_789), result);
    }

    @Test
    void fallbackDateOnlyDefaultsToMidnight() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("year", 1999);
        map.put("month", 12);
        map.put("day", 31);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(1999, 12, 31, 0, 0), result);
    }

    @Test
    void fallbackEmptyMapThrowsException() {
        // GIVEN
        Map<String, Object> empty = new HashMap<>();
        // WHEN / THEN
        // the exact type depends on fromMap implementation
        assertThrows(RuntimeException.class, () -> MapConversions.toLocalDateTime(empty, stubConverter));
    }

    /* --------------------------------------------------------------
     *  DATE present – missing TIME key altogether
     * -------------------------------------------------------------- */
    @Test
    void datePresentMissingTimeKeyDefaultsToMidnight() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, "2023-01-01");
        // TIME key omitted
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2023, 1, 1, 0, 0), result);
    }

    /* --------------------------------------------------------------
     *  DATE present – null DATE triggers fallback to fromMap
     * -------------------------------------------------------------- */
    @Test
    void nullDateFallsBackToFromMap() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, null);
        map.put("year", 2022);
        map.put("month", 6);
        map.put("day", 15);
        map.put("hour", 9);
        map.put("minute", 30);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2022, 6, 15, 9, 30), result);
    }

    /* --------------------------------------------------------------
     *  DATE present – TIME of unsupported type (Integer)
     * -------------------------------------------------------------- */
//     @Test
//     void unsupportedTimeTypePropagatesConversionException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.DATE, "2024-04-01");
//         // Integer – cannot be converted
//         map.put(MapConversions.TIME, 12345);
//         // Configure the mock to throw when trying to convert this Integer to LocalTime
//         when(stubConverter.convert(eq(12345), eq(LocalTime.class))).thenThrow(new IllegalArgumentException("Cannot convert Integer to LocalTime"));
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(map, stubConverter));
//     }

    /* --------------------------------------------------------------
     *  Map with extra irrelevant keys
     * -------------------------------------------------------------- */
    @Test
    void extraIrrelevantKeysAreIgnored() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, "2025-12-31");
        map.put(MapConversions.TIME, "23:59");
        map.put("foo", "bar");
        map.put("random", 42);
        map.put("zone", "UTC");
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2025, 12, 31, 23, 59), result);
    }

    /* --------------------------------------------------------------
     *  Non‑Map input causes ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void nonMapInputThrowsClassCastException() {
        // GIVEN
        List<String> notAMap = Arrays.asList("2023-01-01", "12:00");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalDateTime(notAMap, stubConverter));
    }

    /* --------------------------------------------------------------
     *  Null converter causes NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void nullConverterThrowsNullPointerException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, "2022-08-15");
        map.put(MapConversions.TIME, "10:20:30");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDateTime(map, null));
    }

    /* --------------------------------------------------------------
     *  Custom Map implementation (TreeMap)
     * -------------------------------------------------------------- */
    @Test
    void treeMapImplementationWorks() {
        // GIVEN
        Map<String, Object> treeMap = new TreeMap<>();
        treeMap.put(MapConversions.DATE, "2021-11-11");
        treeMap.put(MapConversions.TIME, "11:11:11");
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(treeMap, stubConverter);
        // THEN
        assertEquals(LocalDateTime.of(2021, 11, 11, 11, 11, 11), result);
    }

    /* --------------------------------------------------------------
     *  Null 'from' argument
     * -------------------------------------------------------------- */
    @Test
    void nullFromArgumentThrowsNullPointerException() {
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDateTime(null, stubConverter));
    }

    /* --------------------------------------------------------------
     *  DATE conversion fails (converter throws)
     * -------------------------------------------------------------- */
//     @Test
//     void dateConversionFailurePropagatesException() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // Integer – unsupported
//         map.put(MapConversions.DATE, 12345);
//         map.put(MapConversions.TIME, "12:34:56");
//         when(stubConverter.convert(eq(12345), eq(LocalDate.class))).thenThrow(new IllegalArgumentException("Cannot convert Integer to LocalDate"));
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(map, stubConverter));
//     }

    /* --------------------------------------------------------------
     *  DATE conversion returns null → NullPointerException from LocalDateTime.of
     * -------------------------------------------------------------- */
//     @Test
//     void dateConversionReturnsNullLeadsToNPE() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.DATE, "2023-05-01");
//         map.put(MapConversions.TIME, "08:00");
//         // Force the converter to return null for the DATE conversion
//         when(stubConverter.convert(eq("2023-05-01"), eq(LocalDate.class))).thenReturn(null);
//         // TIME conversion works normally
//         when(stubConverter.convert(eq("08:00"), eq(LocalTime.class))).thenReturn(LocalTime.of(8, 0));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toLocalDateTime(map, stubConverter));
//     }

    /* --------------------------------------------------------------
     *  DATE null and insufficient fallback data (missing day)
     * -------------------------------------------------------------- */
    @Test
    void nullDateWithInsufficientFallbackDataThrowsException() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, null);
        map.put("year", 2021);
        map.put("month", 7);
        // missing day
        map.put("day", null);
        // WHEN / THEN
        // exact type depends on fromMap implementation
        assertThrows(RuntimeException.class, () -> MapConversions.toLocalDateTime(map, stubConverter));
    }
}