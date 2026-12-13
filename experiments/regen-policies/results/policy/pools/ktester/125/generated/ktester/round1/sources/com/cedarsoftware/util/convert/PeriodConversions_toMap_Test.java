package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Period;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class PeriodConversions_toMap_Test {

    /**
     * The Converter is not used by the implementation, but it is part of the signature.
     */
    @Mock
    private Converter converter;

    /**
     * The {@link Converter} is not used by the implementation, but it is part of the signature.
     */
    @Mock
    private Converter // injected by Mockito, may be {@code null} in some tests
    mockConverter;

    /**
     * Supplies the successful test cases (positive, zero, negative and custom converter).
     */
    private static Stream<Arguments> provideValidPeriods() {
        // 1. Standard positive values, null converter
        Map<String, Integer> map1 = Map.of(MapConversions.YEARS, 2, MapConversions.MONTHS, 5, MapConversions.DAYS, 10);
        List<String> order = List.of(MapConversions.YEARS, MapConversions.MONTHS, MapConversions.DAYS);
        // 2. Zero period, custom (mock) converter instance
        Converter customConverter = Mockito.mock(Converter.class);
        Map<String, Integer> map2 = Map.of(MapConversions.YEARS, 0, MapConversions.MONTHS, 0, MapConversions.DAYS, 0);
        // 3. Negative values, null converter
        Map<String, Integer> map3 = Map.of(MapConversions.YEARS, -3, MapConversions.MONTHS, -7, MapConversions.DAYS, -15);
        // 4. Positive values with a non‑null custom converter (behaviour identical to null)
        Map<String, Integer> map4 = Map.of(MapConversions.YEARS, 1, MapConversions.MONTHS, 2, MapConversions.DAYS, 3);
        return Stream.of(Arguments.of(Period.of(2, 5, 10), null, map1, order), Arguments.of(Period.of(0, 0, 0), customConverter, map2, order), Arguments.of(Period.of(-3, -7, -15), null, map3, order), Arguments.of(Period.of(1, 2, 3), customConverter, map4, order));
    }

    @Test
    void toMap_returnsMapWithCorrectValues_forTypicalPeriod() {
        // given
        Period period = Period.of(1, 2, 3);
        // when
        Map<String, Object> result = PeriodConversions.toMap(period, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        assertEquals(1, result.get(MapConversions.YEARS), "Years value mismatch");
        assertEquals(2, result.get(MapConversions.MONTHS), "Months value mismatch");
        assertEquals(3, result.get(MapConversions.DAYS), "Days value mismatch");
    }

    @Test
    void toMap_handlesZeroPeriodCorrectly() {
        // given
        Period zeroPeriod = Period.of(0, 0, 0);
        // when
        Map<String, Object> result = PeriodConversions.toMap(zeroPeriod, converter);
        // then
        assertNotNull(result);
        assertEquals(0, result.get(MapConversions.YEARS));
        assertEquals(0, result.get(MapConversions.MONTHS));
        assertEquals(0, result.get(MapConversions.DAYS));
    }

    @Test
    void toMap_handlesNegativeValues() {
        // given
        Period negativePeriod = Period.of(-5, -4, -3);
        // when
        Map<String, Object> result = PeriodConversions.toMap(negativePeriod, converter);
        // then
        assertNotNull(result);
        assertEquals(-5, result.get(MapConversions.YEARS));
        assertEquals(-4, result.get(MapConversions.MONTHS));
        assertEquals(-3, result.get(MapConversions.DAYS));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the successful conversion scenarios.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => period={0}, converter={1}")
    @MethodSource("provideValidPeriods")
    void toMap_returnsCorrectMap_andPreservesInsertionOrder(Period period, Converter converter, Map<String, Integer> expectedValues, List<String> expectedOrder) {
        // when
        Map<String, Object> result = PeriodConversions.toMap(period, converter);
        // then – map must not be null and contain exactly three entries
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(3, result.size(), "Map should contain exactly three entries");
        // verify each key/value pair
        expectedValues.forEach((key, expected) -> assertEquals(expected, result.get(key), "Incorrect value for key '" + key + "'"));
        // verify insertion order – CompactMap.builder().insertionOrder() creates a LinkedHashMap‑like map
        Iterator<String> keyIterator = result.keySet().iterator();
        for (String expectedKey : expectedOrder) {
            assertTrue(keyIterator.hasNext(), "Map has fewer entries than expected");
            assertEquals(expectedKey, keyIterator.next(), "Insertion order mismatch – expected key '" + expectedKey + "'");
        }
        assertFalse(keyIterator.hasNext(), "Map has more entries than expected");
    }

    /* --------------------------------------------------------------
     *  Tests for exceptional situations.
     * -------------------------------------------------------------- */
    @Test
    void toMap_throwsNullPointerException_whenFromIsNull() {
        // given
        Period nullPeriod = null;
        // when / then
        assertThrows(NullPointerException.class, () -> PeriodConversions.toMap(nullPeriod, null), "Expected NullPointerException when 'from' argument is null");
    }

    @Test
    void toMap_throwsClassCastException_whenFromIsNotAPeriod() {
        // given
        Object notAPeriod = "not a period";
        // when / then
        assertThrows(ClassCastException.class, () -> PeriodConversions.toMap(notAPeriod, null), "Expected ClassCastException when 'from' is not a Period");
    }
}
