package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.YearMonth;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class YearMonthConversions_toMap_Test {

    @Mock
    Converter // not used by the method but required by the signature
    converter;

    @Mock
    Converter // not used by the method but required by the signature
    mockConverter;

    /**
     * A trivial {@link Converter} implementation – does nothing.
     */
//     private static class DummyConverter extends Converter {

//         @Override
//         public Object convert(Object o) {
//             return o;
//         }
    }

    /**
     * A {@link Converter} that throws if its {@code convert} method is called.
     */
//     private static class ThrowingConverter extends Converter {

//         @Override
//         public Object convert(Object o) {
//             throw new RuntimeException("Converter should not be invoked");
//         }
    }

    /**
     * Test data for the "Normal behavior" group.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(YearMonth.of(2023, 5), null, Map.of("year", 2023, "month", 5)), Arguments.of(YearMonth.of(-44, 12), null, Map.of("year", -44, "month", 12)));
    }

    /**
     * Test data for the "Null handling" group.
     */
    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// from == null -> NPE
        Arguments.of(null, null, NullPointerException.class), Arguments.of(YearMonth.of(2020, 1), null, Map.of("year", 2020, "month", 1)));
    }

    /**
     * Test data for the "Invalid type handling" group.
     */
    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("2020-01", null), Arguments.of(java.time.LocalDate.now(), null));
    }

    /**
     * Test data for the "Converter argument handling" group.
     */
    private static Stream<Arguments> converterArgumentProvider() {
        return Stream.of(// null converter
        Arguments.of(YearMonth.of(2022, 11), null, Map.of("year", 2022, "month", 11)), // throwing converter – should be ignored; using null again because the method does not invoke it
        Arguments.of(YearMonth.of(1999, 3), null, Map.of("year", 1999, "month", 3)));
    }

    /**
     * Test data for the "Extreme year values" group.
     */
    private static Stream<Arguments> extremeYearProvider() {
        return Stream.of(Arguments.of(YearMonth.of(999_999_999, 12), Map.of("year", 999_999_999, "month", 12)), Arguments.of(YearMonth.of(-999_999_999, 1), Map.of("year", -999_999_999, "month", 1)));
    }

    private static void assertMapMatchesExpected(Map<String, Object> actual, Map<String, Integer> expected) {
        assertNotNull(actual, "Resulting map must not be null");
        assertEquals(expected.size(), actual.size(), "Resulting map size differs from expected");
        for (Map.Entry<String, Integer> e : expected.entrySet()) {
            assertTrue(actual.containsKey(e.getKey()), "Resulting map missing expected key: " + e.getKey());
            assertEquals(e.getValue(), actual.get(e.getKey()), "Value for key '" + e.getKey() + "' does not match");
            assertTrue(actual.get(e.getKey()) instanceof Integer, "Value for key '" + e.getKey() + "' should be Integer");
        }
    }

    @Test
    void toMapProducesCorrectYearAndMonth() {
        // given
        YearMonth ym = YearMonth.of(2023, 7);
        // when
        Map<String, Object> result = YearMonthConversions.toMap(ym, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
        assertEquals(2023, result.get("year"));
        assertEquals(7, result.get("month"));
    }

    @Test
    void toMapThrowsClassCastExceptionWhenObjectIsNotYearMonth() {
        // given
        Object notAYearMonth = "2023-07";
        // when / then
        assertThrows(ClassCastException.class, () -> YearMonthConversions.toMap(notAYearMonth, mockConverter), "A non‑YearMonth argument should cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("normalBehaviorProvider")
    void normalBehavior(YearMonth from, Converter converter, Map<String, Integer> expected) {
        Map<String, Object> result = YearMonthConversions.toMap(from, converter);
        assertMapMatchesExpected(result, expected);
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("nullHandlingProvider")
    void nullHandling(Object from, Converter converter, Object expected) {
        if (expected instanceof Class<?>) {
            // Expecting an exception
            assertThrows((Class<? extends Throwable>) expected, () -> YearMonthConversions.toMap(from, converter), "Expected exception when 'from' is " + from);
        } else {
            @SuppressWarnings("unchecked")
            Map<String, Integer> expectedMap = (Map<String, Integer>) expected;
            Map<String, Object> result = YearMonthConversions.toMap(from, converter);
            assertMapMatchesExpected(result, expectedMap);
        }
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidTypeProvider")
    void invalidTypeHandling(Object from, Converter converter) {
        assertThrows(ClassCastException.class, () -> YearMonthConversions.toMap(from, converter), "Supplying a non‑YearMonth should trigger ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0}, converter={1}")
    @MethodSource("converterArgumentProvider")
    void converterArgumentHandling(YearMonth from, Converter converter, Map<String, Integer> expected) {
        Map<String, Object> result = YearMonthConversions.toMap(from, converter);
        assertMapMatchesExpected(result, expected);
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("extremeYearProvider")
    void extremeYearValues(YearMonth from, Map<String, Integer> expected) {
        Map<String, Object> result = YearMonthConversions.toMap(from, mockConverter);
        assertMapMatchesExpected(result, expected);
    }

    /**
     * Test data for the "Zero year handling" group.
     */
    @Test
    void zeroYearHandling() {
        YearMonth from = YearMonth.of(0, 6);
        Map<String, Object> result = YearMonthConversions.toMap(from, mockConverter);
        assertMapMatchesExpected(result, Map.of("year", 0, "month", 6));
    }

    @Test
    void mapStructureAndType() {
        YearMonth from = YearMonth.of(2025, 7);
        Map<String, Object> result = YearMonthConversions.toMap(from, mockConverter);
        // Verify concrete implementation
        assertTrue(result instanceof CompactLinkedMap, "Result should be an instance of CompactLinkedMap");
        // Verify exact size and key set order (insertion order)
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        List<String> keys = new ArrayList<>(result.keySet());
        assertEquals(List.of("year", "month"), keys, "Keys must be in insertion order [\"year\", \"month\"]");
        // Verify mutability – adding a new entry must not throw
        assertDoesNotThrow(() -> result.put("extra", "value"), "CompactLinkedMap should be mutable after conversion");
        assertEquals("value", result.get("extra"));
        // Verify value types are Integer
        assertTrue(result.get("year") instanceof Integer, "Year value must be an Integer");
        assertTrue(result.get("month") instanceof Integer, "Month value must be an Integer");
    }
}