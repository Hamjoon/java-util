package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.MonthDay;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class MapConversions_toMonthDay_Test {

    private static Converter converter;

    /* --------------------------------------------------------------------- *
     *  Scenario holder for the parameterised test.                           *
     * --------------------------------------------------------------------- */
    private static final class Scenario {

        private final String description;

        private final Object from;

        private final Converter converter;

        private final MonthDay expectedResult;

        private final Class<? extends Throwable> expectedException;

        Scenario(String description, Object from, Converter converter, MonthDay expectedResult, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.from = from;
            this.converter = converter;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
        }

        String description() {
            return description;
        }

        Object from() {
            return from;
        }

        Converter converter() {
            return converter;
        }

        MonthDay expectedResult() {
            return expectedResult;
        }

        Class<? extends Throwable> expectedException() {
            return expectedException;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter now requires a ConverterOptions instance.
        // Using the default options provides the same behaviour as the old no‑arg constructor.
//         converter = new Converter(new ConverterOptions());
    }

    private static Converter identityIntConverter() {
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.convert(any(), eq(int.class))).thenAnswer(invocation -> invocation.getArgument(0));
        return conv;
    }

    private static Converter stringToIntParser() {
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object value = invocation.getArgument(0);
            if (value instanceof String) {
                return Integer.parseInt((String) value);
            }
            return value;
        });
        return conv;
    }

    private static Converter numberToIntCoercer() {
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.convert(any(), eq(int.class))).thenAnswer(invocation -> {
            Object value = invocation.getArgument(0);
            if (value instanceof Number) {
                return ((Number) value).intValue();
            }
            return value;
        });
        return conv;
    }

    private static Converter failingConverter() {
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.convert(any(), any())).thenThrow(new AssertionError("convert should not be called"));
        return conv;
    }

    private static Converter exceptionThrowingConverter(RuntimeException ex) {
        Converter conv = Mockito.mock(Converter.class);
        Mockito.when(conv.convert(any(), any())).thenThrow(ex);
        return conv;
    }

    private static Stream<Scenario> scenarios() {
        // 1. Integer month/day – works with the real converter.
        Map<String, Object> intMap = new HashMap<>();
        intMap.put(MapConversions.MONTH, 5);
        intMap.put(MapConversions.DAY, 10);
        // 2. String month/day – works when the converter can turn strings into ints.
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put(MapConversions.MONTH, "7");
        stringMap.put(MapConversions.DAY, "20");
        // 3. Missing keys – should result in null (fallback path).
        Map<String, Object> missingMap = new HashMap<>();
        missingMap.put(MapConversions.VALUE, "01-01");
        // 4. Invalid month string – expect NumberFormatException.
        Map<String, Object> invalidMap = Map.of(MapConversions.MONTH, "not-a-number", MapConversions.DAY, "15");
        return Stream.of(new Scenario("Integer month/day with real converter", intMap, converter, MonthDay.of(5, 10), null), new Scenario("String month/day with string‑to‑int parser", stringMap, stringToIntParser(), MonthDay.of(7, 20), null), new Scenario("Missing month/day keys – expect null result", missingMap, converter, null, null), new Scenario("Invalid month string – expect NumberFormatException", invalidMap, stringToIntParser(), null, NumberFormatException.class));
    }

    @Test
    void toMonthDay_WithIntegerMonthAndDay_ReturnsCorrectMonthDay() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // December
        map.put(MapConversions.MONTH, 12);
        // 25th
        map.put(MapConversions.DAY, 25);
        // WHEN
        MonthDay result = MapConversions.toMonthDay(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(MonthDay.of(12, 25), result, "MonthDay should represent Dec 25");
    }

    @Test
    void toMonthDay_WithStringMonthAndDay_ReturnsCorrectMonthDay() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // March
        map.put(MapConversions.MONTH, "3");
        // 14th
        map.put(MapConversions.DAY, "14");
        // WHEN
        MonthDay result = MapConversions.toMonthDay(map, converter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(MonthDay.of(3, 14), result, "MonthDay should represent Mar 14");
    }

    @Test
    void toMonthDay_MissingMonthOrDay_DelegatesToFromMap_ReturnsNull() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        // No MONTH/DAY entries
        map.put(MapConversions.VALUE, "01-01");
        // WHEN
        MonthDay result = MapConversions.toMonthDay(map, converter);
        // THEN
        // The fallback path uses fromMap which, for an unsupported map, returns null.
        assertNull(result, "Result should be null when required keys are missing");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("scenarios")
    void testToMonthDay(Scenario scenario) {
        Object from = scenario.from();
        Converter conv = scenario.converter();
        if (scenario.expectedException() != null) {
            Class<? extends Throwable> exClass = scenario.expectedException();
            Throwable thrown = assertThrows(exClass, () -> MapConversions.toMonthDay(from, conv), scenario.description());
            if (exClass == NumberFormatException.class) {
                assertTrue(thrown.getMessage().contains("For input string"), "NumberFormatException should contain parsing details");
            }
        } else {
            MonthDay result = MapConversions.toMonthDay(from, conv);
            assertNotNull(result, "Result must not be null – " + scenario.description());
            assertEquals(scenario.expectedResult(), result, "MonthDay does not match expected value – " + scenario.description());
        }
    }
}