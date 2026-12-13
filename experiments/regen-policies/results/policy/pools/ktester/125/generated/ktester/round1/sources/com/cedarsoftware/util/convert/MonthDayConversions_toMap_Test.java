package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.MonthDay;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MonthDayConversions_toMap_Test {

    /**
     * Mockito mock – the Converter is not used by the method under test,
     * but a non‑null instance is required by the signature. **
     */
    @Mock
    private Converter converter;

    /**
     * The {@code Converter} is not used by the method, but we provide a mock
     *  to satisfy the method signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Verifies that the map contains exactly the expected day/month values
     *  and that the iteration order matches {@code expectedOrder}.
     */
    private static void assertMapContentAndOrder(Map<String, Object> map, int expectedDay, int expectedMonth, List<String> expectedOrder) {
        assertNotNull(map, "Resulting map should not be null");
        assertEquals(2, map.size(), "Map should contain exactly two entries");
        assertEquals(expectedDay, map.get("day"), "Day value should match the MonthDay");
        assertEquals(expectedMonth, map.get("month"), "Month value should match the MonthDay");
        // Verify insertion order
        Iterator<Map.Entry<String, Object>> it = map.entrySet().iterator();
        for (String expectedKey : expectedOrder) {
            assertTrue(it.hasNext(), "Map should have next entry for key '" + expectedKey + "'");
            Map.Entry<String, Object> entry = it.next();
            assertEquals(expectedKey, entry.getKey(), "Expected key '" + expectedKey + "' in insertion order");
        }
        assertFalse(it.hasNext(), "Map should contain only the expected entries");
    }

    private static Stream<Arguments> normalBehaviorProvider() {
        // converter argument is supplied as null (method tolerates it)
        return Stream.of(Arguments.of(MonthDay.of(1, 15), 15, 1, List.of("day", "month")), Arguments.of(MonthDay.of(12, 31), 31, 12, List.of("day", "month")));
    }

    private static Stream<Arguments> boundaryDatesProvider() {
        return Stream.of(// leap day
        Arguments.of(MonthDay.of(2, 29), 29, 2, List.of("day", "month")), // 30‑day month
        Arguments.of(MonthDay.of(4, 30), 30, 4, List.of("day", "month")), // lower bound
        Arguments.of(MonthDay.of(1, 1), 1, 1, List.of("day", "month")));
    }

    @Test
    void toMap_returnsMapWithCorrectDayAndMonth_andPreservesInsertionOrder() {
        // GIVEN – a MonthDay instance representing 5th December
        MonthDay monthDay = MonthDay.of(12, 5);
        // WHEN – the static conversion method is invoked
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);
        // THEN – the map contains exactly the expected entries
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals(5, result.get("day"), "Day value should match the MonthDay");
        assertEquals(12, result.get("month"), "Month value should match the MonthDay");
        // AND – the insertion order is day → month (as built by CompactMap.insertionOrder())
        Iterator<Map.Entry<String, Object>> iterator = result.entrySet().iterator();
        assertTrue(iterator.hasNext(), "Map should have a first entry");
        Map.Entry<String, Object> first = iterator.next();
        assertEquals("day", first.getKey(), "First key should be 'day'");
        assertEquals(5, first.getValue(), "First value should be the day");
        assertTrue(iterator.hasNext(), "Map should have a second entry");
        Map.Entry<String, Object> second = iterator.next();
        assertEquals("month", second.getKey(), "Second key should be 'month'");
        assertEquals(12, second.getValue(), "Second value should be the month");
        assertFalse(iterator.hasNext(), "Map should contain only two entries");
    }

    @Test
    void toMap_nullMonthDay_throwsClassCastException() {
        // GIVEN – a null reference (the method casts without null‑check)
        Object nullObj = null;
        // WHEN / THEN – a ClassCastException (actually NullPointerException) is thrown
        assertThrows(NullPointerException.class, () -> MonthDayConversions.toMap(nullObj, converter), "Calling toMap with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] MonthDay {0} → day={1}, month={2}")
    @MethodSource("normalBehaviorProvider")
    void toMap_normalBehavior(Object from, int expectedDay, int expectedMonth, List<String> expectedOrder) {
        // WHEN
        Map<String, Object> result = MonthDayConversions.toMap(from, null);
        // THEN
        assertMapContentAndOrder(result, expectedDay, expectedMonth, expectedOrder);
    }

    @ParameterizedTest(name = "[{index}] Boundary MonthDay {0}")
    @MethodSource("boundaryDatesProvider")
    void toMap_boundaryDates(Object from, int expectedDay, int expectedMonth, List<String> expectedOrder) {
        // Use the injected mockConverter to verify that a non‑null converter does not affect the result
        Map<String, Object> result = MonthDayConversions.toMap(from, mockConverter);
        assertMapContentAndOrder(result, expectedDay, expectedMonth, expectedOrder);
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN a null source object
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MonthDayConversions.toMap(nullObj, null), "Calling toMap with null should throw NullPointerException");
    }

    @Test
    void toMap_incompatibleType_throwsClassCastException() {
        // GIVEN an object that is not a MonthDay
        Object notMonthDay = "I am not a MonthDay";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> MonthDayConversions.toMap(notMonthDay, null), "Calling toMap with an incompatible type should throw ClassCastException");
    }
}
