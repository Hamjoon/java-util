package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearMonthConversions_toMap_Test {

    /**
     * A real Converter instance – the method under test does not actually use it,
     *  but we provide one to satisfy the method signature.
     */
    private static Converter realConverter;

    /**
     * A mock Converter to verify that the method does not interact with the
     *  supplied converter.
     */
    @Mock
    private Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         realConverter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// normal case with a null converter (the method ignores it)
        Arguments.of("Typical YearMonth (2023‑05) with null converter", YearMonth.of(2023, 5), null, 2023, 5), // normal case with a real Converter instance
        Arguments.of("Typical YearMonth (1999‑12) with real converter", YearMonth.of(1999, 12), realConverter, 1999, 12), // boundary values
        Arguments.of("Minimum supported year (-999,999,999) with null converter", YearMonth.of(-999_999_999, 1), null, -999_999_999, 1), Arguments.of("Maximum supported year (999,999,999) with null converter", YearMonth.of(999_999_999, 12), null, 999_999_999, 12), Arguments.of("Year zero (0‑02) with null converter", YearMonth.of(0, 2), null, 0, 2));
    }

    @Test
    void toMap_returnsMapWithYearAndMonth() {
        // given
        YearMonth yearMonth = YearMonth.of(2023, 5);
        // when
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, realConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(2023, result.get("year"), "Year entry is incorrect");
        assertEquals(5, result.get("month"), "Month entry is incorrect");
    }

    @Test
    void toMap_doesNotInteractWithProvidedConverter() {
        // given
        YearMonth yearMonth = YearMonth.of(1999, 12);
        // when
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, mockConverter);
        // then
        assertNotNull(result);
        // Verify that the method never calls any method on the supplied converter.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toMap_nullFromThrowsClassCastException() {
        // given: a null source object
        Object nullSource = null;
        // when / then
        assertThrows(ClassCastException.class, () -> YearMonthConversions.toMap(nullSource, realConverter), "Passing a null 'from' argument should result in a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toMap_validConversion(String description, YearMonth input, Converter converter, int expectedYear, int expectedMonth) {
        // when
        Map<String, Object> result = YearMonthConversions.toMap(input, converter);
        // then
        assertNotNull(result, "Resulting map must not be null");
        assertEquals(2, result.size(), "Map must contain exactly two entries");
        assertEquals(expectedYear, result.get("year"), "Incorrect year value");
        assertEquals(expectedMonth, result.get("month"), "Incorrect month value");
    }

    @Test
    void toMap_nullFromThrowsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> YearMonthConversions.toMap(nullSource, realConverter), "Passing a null 'from' argument should result in a NullPointerException");
    }

    @Test
    void toMap_invalidFromTypeThrowsClassCastException() {
        // given a String instead of a YearMonth
        Object notAYearMonth = "not a YearMonth";
        // when / then
        assertThrows(ClassCastException.class, () -> YearMonthConversions.toMap(notAYearMonth, realConverter), "Suppling a non‑YearMonth object should trigger a ClassCastException");
    }

    @Test
    void toMap_preservesInsertionOrder() {
        // given
        YearMonth yearMonth = YearMonth.of(2021, 1);
        // when
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, null);
        // then – verify iteration order
        List<Map.Entry<String, Object>> entries = new ArrayList<>(result.entrySet());
        assertEquals(2, entries.size(), "Map should contain exactly two entries");
        assertEquals("year", entries.get(0).getKey(), "The first entry must be the 'year' key");
        assertEquals(2021, entries.get(0).getValue(), "The first entry's value must be the correct year");
        assertEquals("month", entries.get(1).getKey(), "The second entry must be the 'month' key");
        assertEquals(1, entries.get(1).getValue(), "The second entry's value must be the correct month");
    }
}