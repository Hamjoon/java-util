package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Period;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toPeriod_Test {

    private static Converter converter;

    /**
     * A mock {@link Converter} that mimics the real conversion of simple numeric values to {@code int}.
     */
    private static Converter mockConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a Mockito mock for Converter.
        mockConverter = Mockito.mock(Converter.class);
        // Generic answer for convert(..., int.class):
        // - Numbers are converted via intValue()
        // - Strings are parsed as integers
        // - Anything else (including null) yields 0
        Mockito.when(mockConverter.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object value = invocation.getArgument(0);
            if (value == null) {
                return 0;
            }
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            if (value instanceof String) {
                return Integer.parseInt((String) value);
            }
            // Fallback – should not happen for our test data
            return 0;
        });
        // Use the mock for the tests that reference the 'converter' field.
        converter = mockConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter reference.
        converter = null;
    }

    /**
     * Provides a variety of maps that do **not** contain the {@code "value"} or {@code "_v"} keys.
     * Each argument consists of:
     * <ul>
     *   <li>The input map</li>
     *   <li>The expected {@link Period}</li>
     *   <li>A short description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideMapsWithoutValueKey() {
        return Stream.of(// Simple positive integers
        Arguments.of(new HashMap<String, Object>() {

            {
                put(MapConversions.YEARS, 1);
                put(MapConversions.MONTHS, 2);
                put(MapConversions.DAYS, 3);
            }
        }, Period.of(1, 2, 3), "Map does not contain 'value' or '_v'; numeric fields are read directly"), // Mixed numeric representations (String, Long, Double)
        Arguments.of(new HashMap<String, Object>() {

            {
                // String
                put(MapConversions.YEARS, "4");
                // Long
                put(MapConversions.MONTHS, 5L);
                // String again
                put(MapConversions.DAYS, "6");
            }
        }, Period.of(4, 5, 6), "String and Long values are converted to int via the Converter"), // Empty map – defaults to zero
        Arguments.of(new HashMap<String, Object>(), Period.of(0, 0, 0), "Empty map – missing fields default to 0"), // Negative values are accepted
        Arguments.of(new HashMap<String, Object>() {

            {
                put(MapConversions.YEARS, -2);
                put(MapConversions.MONTHS, -3);
                put(MapConversions.DAYS, -4);
            }
        }, Period.of(-2, -3, -4), "Negative values are accepted and passed to Period.of"), // Extra keys are ignored – only YEARS, MONTHS, DAYS matter
        Arguments.of(new HashMap<String, Object>() {

            {
                put(MapConversions.YEARS, 10);
                put(MapConversions.MONTHS, 0);
                put(MapConversions.DAYS, 0);
                put("extra", "ignore");
            }
        }, Period.of(10, 0, 0), "Extra keys are ignored; only YEARS, MONTHS, DAYS are considered"));
    }

    @Test
    void toPeriod_WithExplicitYearsMonthsDays_ReturnsCorrectPeriod() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.YEARS, 2);
        map.put(MapConversions.MONTHS, 3);
        map.put(MapConversions.DAYS, 4);
        // WHEN
        Period result = MapConversions.toPeriod(map, converter);
        // THEN
        assertNotNull(result, "Resulting Period should not be null");
        assertEquals(Period.of(2, 3, 4), result, "Period should be constructed from the supplied map values");
    }

    @Test
    void toPeriod_WithMissingKeys_UsesDefaultsZero() {
        // GIVEN
        Map<String, Object> emptyMap = new HashMap<>();
        // WHEN
        Period result = MapConversions.toPeriod(emptyMap, converter);
        // THEN
        assertNotNull(result, "Resulting Period should not be null");
        assertEquals(Period.of(0, 0, 0), result, "When no keys are present the method should default to a zero Period");
    }

    @Test
    void toPeriod_WithMixedNumericTypes_ReturnsCorrectPeriod() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // Long
        map.put(MapConversions.YEARS, 5L);
        // Double (will be truncated)
        map.put(MapConversions.MONTHS, 6.0);
        // String
        map.put(MapConversions.DAYS, "7");
        // WHEN
        Period result = MapConversions.toPeriod(map, converter);
        // THEN
        assertEquals(Period.of(5, 6, 7), result, "Converter should correctly handle different numeric representations");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideMapsWithoutValueKey")
    void toPeriod_withoutValueKey(Map<String, Object> map, Period expected, String description) {
        // WHEN
        Period result = MapConversions.toPeriod(map, mockConverter);
        // THEN
        assertNotNull(result, "Resulting Period should never be null");
        assertEquals(expected, result, description);
    }

    @Test
    void toPeriod_nullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullMap = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toPeriod(nullMap, mockConverter), "Passing a null 'from' argument should result in NullPointerException");
    }
}
