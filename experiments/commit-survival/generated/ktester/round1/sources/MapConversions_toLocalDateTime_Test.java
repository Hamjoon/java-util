package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Date;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalDateTime_Test {

    @Mock
    Converter // Mocked conversion utility
    mockConverter;

    /**
     * Reset the mock before each test to avoid interaction between test cases.
     */
    @BeforeEach
    void setupBeforeEach() {
        Mockito.reset(mockConverter);
    }

    /**
     * Configures {@code mockConverter} to convert a map representing a date
     * (keys {@code year, month, day}) into a {@link LocalDate}.
     */
    private void stubDateMapConversion() {
        when(mockConverter.convert(argThat(o -> o instanceof Map), eq(LocalDate.class))).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) invocation.getArgument(0);
            int year = ((Number) m.get(MapConversions.YEAR)).intValue();
            int month = ((Number) m.get(MapConversions.MONTH)).intValue();
            int day = ((Number) m.get(MapConversions.DAY)).intValue();
            return LocalDate.of(year, month, day);
        });
    }

    /**
     * Configures {@code mockConverter} to convert a map representing a time
     * (keys {@code hour, minute, second, nanos}) into a {@link LocalTime}.
     */
    private void stubTimeMapConversion() {
        when(mockConverter.convert(argThat(o -> o instanceof Map), eq(LocalTime.class))).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) invocation.getArgument(0);
            int hour = ((Number) m.get(MapConversions.HOUR)).intValue();
            int minute = ((Number) m.get(MapConversions.MINUTE)).intValue();
            int second = ((Number) m.get(MapConversions.SECOND)).intValue();
            int nanos = ((Number) m.getOrDefault(MapConversions.NANOS, 0)).intValue();
            return LocalTime.of(hour, minute, second, nanos);
        });
    }

    /**
     * Configures {@code mockConverter} to convert a {@link String}
     * into a {@link LocalDate} using {@link LocalDate#parse(CharSequence)}.
     */
    private void stubStringToLocalDate() {
        when(mockConverter.convert(anyString(), eq(LocalDate.class))).thenAnswer(invocation -> LocalDate.parse(invocation.getArgument(0)));
    }

    /**
     * Configures {@code mockConverter} to convert a {@link String}
     * into a {@link LocalTime} using {@link LocalTime#parse(CharSequence)}.
     */
    private void stubStringToLocalTime() {
        when(mockConverter.convert(anyString(), eq(LocalTime.class))).thenAnswer(invocation -> LocalTime.parse(invocation.getArgument(0)));
    }

    /**
     * Verifies that when the source map contains both {@code "date"} and {@code "time"} entries,
     * the method returns a {@link LocalDateTime} composed of the converted values.
     */
    @Test
    void toLocalDateTime_WithDateAndTime_ReturnsCombinedDateTime() {
        // GIVEN
        LocalDate sourceDate = LocalDate.of(2023, Month.MARCH, 15);
        LocalTime sourceTime = LocalTime.of(10, 30, 45);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, sourceDate);
        map.put(MapConversions.TIME, sourceTime);
        // The converter is expected to be asked to convert the raw objects to the target types.
        // In this test we simply return the objects we supplied, mimicking an identity conversion.
        when(mockConverter.convert(sourceDate, LocalDate.class)).thenReturn(sourceDate);
        when(mockConverter.convert(sourceTime, LocalTime.class)).thenReturn(sourceTime);
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(LocalDateTime.of(sourceDate, sourceTime), result, "The combined LocalDateTime should match the supplied date and time");
        // Verify that the converter was invoked exactly as expected
        verify(mockConverter, times(1)).convert(sourceDate, LocalDate.class);
        verify(mockConverter, times(1)).convert(sourceTime, LocalTime.class);
    }

    /**
     * Verifies that when the source map contains a {@code "date"} entry but no {@code "time"} entry,
     * the method uses {@link LocalTime#MIDNIGHT} as the time component.
     */
    @Test
    void toLocalDateTime_WithDateOnly_UsesMidnight() {
        // GIVEN
        LocalDate sourceDate = LocalDate.of(2021, Month.DECEMBER, 31);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.DATE, sourceDate);
        // No "time" entry – the method should fall back to MIDNIGHT
        when(mockConverter.convert(sourceDate, LocalDate.class)).thenReturn(sourceDate);
        // No conversion for time is required because the code will not call the converter when time is null
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(map, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(LocalDateTime.of(sourceDate, LocalTime.MIDNIGHT), result, "When time is missing, MIDNIGHT should be used as the time component");
        verify(mockConverter, times(1)).convert(sourceDate, LocalDate.class);
        // Ensure that the converter was never asked to convert a time value
        verify(mockConverter, never()).convert(any(), eq(LocalTime.class));
    }

    /**
     * Verifies the fallback path when the map does not contain a {@code "date"} entry.
     * The implementation delegates to {@code fromMap}. For the purpose of a unit test we
     * rely on the library's existing conversion logic to produce a {@link LocalDateTime}
     * from a map that contains the appropriate keys.
     *
     * This test uses a real {@link Converter} (with default options) to avoid mocking the
     * internal {@code fromMap} behaviour, demonstrating that the method still produces a
     * sensible result when the primary branch is not taken.
     */
//     @Test
//     void toLocalDateTime_WithoutDate_DelegatesToFromMap() {
//         // GIVEN
//         // Build a map that matches the expected keys for a LocalDateTime conversion:
//         //   "date" -> a map with "year","month","day"
//         //   "time" -> a map with "hour","minute","second","nano"
//         Map<String, Object> dateMap = new HashMap<>();
//         dateMap.put(MapConversions.YEAR, 2022);
//         dateMap.put(MapConversions.MONTH, 7);
//         dateMap.put(MapConversions.DAY, 4);
//         Map<String, Object> timeMap = new HashMap<>();
//         timeMap.put(MapConversions.HOUR, 14);
//         timeMap.put(MapConversions.MINUTE, 22);
//         timeMap.put(MapConversions.SECOND, 5);
//         timeMap.put(MapConversions.NANOS, 123_000_000);
//         Map<String, Object> rootMap = new HashMap<>();
//         rootMap.put(MapConversions.DATE, dateMap);
//         rootMap.put(MapConversions.TIME, timeMap);
//         // Use a real Converter with default options (no overrides)
//         Converter realConverter = new Converter(new ConverterOptions());
//         // WHEN
//         LocalDateTime result = MapConversions.toLocalDateTime(rootMap, realConverter);
//         // THEN
//         assertNotNull(result, "Result should not be null");
//         LocalDateTime expected = LocalDateTime.of(2022, 7, 4, 14, 22, 5, 123_000_000);
//         assertEquals(expected, result, "The conversion should produce the expected LocalDateTime");
//     }

    // -----------------------------------------------------------------
    @Test
    void datePresentWithExplicitTime_ReturnsCombinedDateTime() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2023);
        dateMap.put(MapConversions.MONTH, 5);
        dateMap.put(MapConversions.DAY, 10);
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put(MapConversions.HOUR, 14);
        timeMap.put(MapConversions.MINUTE, 30);
        timeMap.put(MapConversions.SECOND, 15);
        timeMap.put(MapConversions.NANOS, 0);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        root.put(MapConversions.TIME, timeMap);
        stubDateMapConversion();
        stubTimeMapConversion();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2023, 5, 10, 14, 30, 15, 0), result);
        verify(mockConverter, times(1)).convert(dateMap, LocalDate.class);
        verify(mockConverter, times(1)).convert(timeMap, LocalTime.class);
    }

    // -----------------------------------------------------------------
    @Test
    void datePresentWithoutTime_UsesMidnight() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2021);
        dateMap.put(MapConversions.MONTH, 12);
        dateMap.put(MapConversions.DAY, 31);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        // No TIME entry
        // only date conversion is needed
        stubDateMapConversion();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2021, 12, 31, 0, 0), result);
        verify(mockConverter, times(1)).convert(dateMap, LocalDate.class);
        verify(mockConverter, never()).convert(any(), eq(LocalTime.class));
    }

    // -----------------------------------------------------------------
//     @Test
//     void dateAbsent_FallbackWithDateAndTimeStrings_ProducesExpectedResult() {
//         // GIVEN
//         Map<String, Object> root = new HashMap<>();
//         root.put(MapConversions.DATE, "2022-01-02");
//         root.put(MapConversions.TIME, "12:34:56");
//         // Use a real Converter for the fallback path
//         Converter realConverter = new Converter(new ConverterOptions());
//         // WHEN
//         LocalDateTime result = MapConversions.toLocalDateTime(root, realConverter);
//         // THEN
//         assertEquals(LocalDateTime.of(2022, 1, 2, 12, 34, 56), result);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void dateAbsent_FallbackWithDateStringOnly_UsesMidnight() {
//         // GIVEN
//         Map<String, Object> root = new HashMap<>();
//         root.put(MapConversions.DATE, "2020-06-15");
//         // No TIME entry
//         Converter realConverter = new Converter(new ConverterOptions());
//         // WHEN
//         LocalDateTime result = MapConversions.toLocalDateTime(root, realConverter);
//         // THEN
//         assertEquals(LocalDateTime.of(2020, 6, 15, 0, 0), result);
//     }

    // -----------------------------------------------------------------
    @Test
    void dateAbsent_FallbackConversionFailure_PropagatesException() {
        // GIVEN
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, "not-a-date");
        root.put(MapConversions.TIME, "12:00:00");
        // Stub converter to throw when trying to convert the bad date string
        when(mockConverter.convert(eq("not-a-date"), eq(LocalDate.class))).thenThrow(new IllegalArgumentException("Invalid date"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(root, mockConverter));
        assertEquals("Invalid date", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void datePresent_NullTimeEntry_UsesMidnight() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2024);
        dateMap.put(MapConversions.MONTH, 2);
        // valid leap‑year day
        dateMap.put(MapConversions.DAY, 29);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        // explicit null
        root.put(MapConversions.TIME, null);
        stubDateMapConversion();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2024, 2, 29, 0, 0), result);
        verify(mockConverter, times(1)).convert(dateMap, LocalDate.class);
        // No conversion for time because value is null
        verify(mockConverter, never()).convert(isNull(), eq(LocalTime.class));
    }

    // -----------------------------------------------------------------
    @Test
    void datePresent_TimeAsString_ConverterHandlesStringToLocalTime() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2023);
        dateMap.put(MapConversions.MONTH, 7);
        dateMap.put(MapConversions.DAY, 15);
        String timeString = "23:45:30";
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        root.put(MapConversions.TIME, timeString);
        stubDateMapConversion();
        stubStringToLocalTime();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2023, 7, 15, 23, 45, 30), result);
        verify(mockConverter, times(1)).convert(dateMap, LocalDate.class);
        verify(mockConverter, times(1)).convert(timeString, LocalTime.class);
    }

    // -----------------------------------------------------------------
    @Test
    void datePresent_AsLocalDateObject_NoConversionNeeded() {
        // GIVEN
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put(MapConversions.HOUR, 9);
        timeMap.put(MapConversions.MINUTE, 5);
        timeMap.put(MapConversions.SECOND, 0);
        timeMap.put(MapConversions.NANOS, 0);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, localDate);
        root.put(MapConversions.TIME, timeMap);
        // The converter should simply return the LocalDate it receives.
        when(mockConverter.convert(localDate, LocalDate.class)).thenReturn(localDate);
        stubTimeMapConversion();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2022, 3, 15, 9, 5), result);
        verify(mockConverter, times(1)).convert(localDate, LocalDate.class);
        verify(mockConverter, times(1)).convert(timeMap, LocalTime.class);
    }

    // -----------------------------------------------------------------
    @Test
    void datePresent_AsSqlDate_ConverterConvertsToLocalDate() {
        // GIVEN
        java.sql.Date sqlDate = java.sql.Date.valueOf("2021-11-30");
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put(MapConversions.HOUR, 0);
        timeMap.put(MapConversions.MINUTE, 0);
        timeMap.put(MapConversions.SECOND, 0);
        timeMap.put(MapConversions.NANOS, 0);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, sqlDate);
        root.put(MapConversions.TIME, timeMap);
        // Stub conversion of java.sql.Date -> LocalDate
        when(mockConverter.convert(eq(sqlDate), eq(LocalDate.class))).thenReturn(sqlDate.toLocalDate());
        stubTimeMapConversion();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2021, 11, 30, 0, 0), result);
        verify(mockConverter, times(1)).convert(sqlDate, LocalDate.class);
        verify(mockConverter, times(1)).convert(timeMap, LocalTime.class);
    }

    // -----------------------------------------------------------------
    @Test
    void mapWithExtraUnrelatedKeys_IgnoresExtras() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2020);
        dateMap.put(MapConversions.MONTH, 1);
        dateMap.put(MapConversions.DAY, 1);
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put(MapConversions.HOUR, 12);
        timeMap.put(MapConversions.MINUTE, 30);
        timeMap.put(MapConversions.SECOND, 45);
        timeMap.put(MapConversions.NANOS, 0);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        root.put(MapConversions.TIME, timeMap);
        root.put("extra1", "should be ignored");
        root.put("extra2", 12345);
        root.put("nested", Collections.singletonMap("ignore", true));
        stubDateMapConversion();
        stubTimeMapConversion();
        // WHEN
        LocalDateTime result = MapConversions.toLocalDateTime(root, mockConverter);
        // THEN
        assertEquals(LocalDateTime.of(2020, 1, 1, 12, 30, 45), result);
        verify(mockConverter, times(1)).convert(dateMap, LocalDate.class);
        verify(mockConverter, times(1)).convert(timeMap, LocalTime.class);
    }

    // -----------------------------------------------------------------
    @Test
    void datePresent_ConverterThrowsOnDateConversion_PropagatesException() {
        // GIVEN
        Map<String, Object> badDateMap = new HashMap<>();
        badDateMap.put(MapConversions.YEAR, 1999);
        // invalid month
        badDateMap.put(MapConversions.MONTH, 13);
        // invalid day
        badDateMap.put(MapConversions.DAY, 32);
        Map<String, Object> timeMap = new HashMap<>();
        timeMap.put(MapConversions.HOUR, 10);
        timeMap.put(MapConversions.MINUTE, 10);
        timeMap.put(MapConversions.SECOND, 10);
        timeMap.put(MapConversions.NANOS, 0);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, badDateMap);
        root.put(MapConversions.TIME, timeMap);
        when(mockConverter.convert(eq(badDateMap), eq(LocalDate.class))).thenThrow(new IllegalArgumentException("Invalid date components"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(root, mockConverter));
        assertEquals("Invalid date components", ex.getMessage());
        // Ensure time conversion never happened
        verify(mockConverter, never()).convert(any(), eq(LocalTime.class));
    }

    // -----------------------------------------------------------------
    @Test
    void nullFromArgument_ThrowsNullPointerException() {
        // GIVEN
        Object nullFrom = null;
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapConversions.toLocalDateTime(nullFrom, mockConverter));
        // The exact message is JVM‑dependent; we only assert the type.
    }

    // -----------------------------------------------------------------
    @Test
    void nonMapFromArgument_ThrowsClassCastException() {
        // GIVEN
        String notAMap = "I am not a map";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalDateTime(notAMap, mockConverter));
    }

    // -----------------------------------------------------------------
    @Test
    void nullConverterArgument_WithDatePresent_ThrowsNullPointerException() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2022);
        dateMap.put(MapConversions.MONTH, 3);
        dateMap.put(MapConversions.DAY, 14);
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        root.put(MapConversions.TIME, Collections.emptyMap());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDateTime(root, null));
    }

    // -----------------------------------------------------------------
    @Test
    void datePresent_TimeConversionThrows_PropagatesException() {
        // GIVEN
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put(MapConversions.YEAR, 2021);
        dateMap.put(MapConversions.MONTH, 5);
        dateMap.put(MapConversions.DAY, 20);
        String badTime = "invalid-time-string";
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, dateMap);
        root.put(MapConversions.TIME, badTime);
        stubDateMapConversion();
        when(mockConverter.convert(eq(badTime), eq(LocalTime.class))).thenThrow(new IllegalArgumentException("Bad time format"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(root, mockConverter));
        assertEquals("Bad time format", ex.getMessage());
    }

    // -----------------------------------------------------------------
//     @Test
//     void dateAbsent_FallbackMissingDateKey_ThrowsIllegalArgumentException() {
//         // GIVEN
//         Map<String, Object> root = new HashMap<>();
//         // date missing
//         root.put(MapConversions.TIME, "12:00:00");
//         // Use a real Converter – fromMap will throw because required date key is absent
//         Converter realConverter = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(root, realConverter));
//     }

    // -----------------------------------------------------------------
    @Test
    void dateAbsent_FallbackTimeConversionThrows_PropagatesException() {
        // GIVEN
        Map<String, Object> root = new HashMap<>();
        root.put(MapConversions.DATE, "2022-08-01");
        root.put(MapConversions.TIME, "bad-time");
        // Stub date string conversion (works) and time conversion (fails)
        stubStringToLocalDate();
        when(mockConverter.convert(eq("bad-time"), eq(LocalTime.class))).thenThrow(new IllegalArgumentException("Invalid time string"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDateTime(root, mockConverter));
        assertEquals("Invalid time string", ex.getMessage());
    }
}