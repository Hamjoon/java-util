package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.MonthDay;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.LocalDate;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MonthDayConversions_toMap_Test {

    /**
     * The mock Converter is required only because the method signature demands it.
     *  The implementation of {@code toMap} does not actually use the Converter,
     *  so a simple mock is sufficient.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Shared resources that can be reused across all tests.
     */
    private static MonthDay sampleMonthDay;

    @BeforeAll
    static void setupBeforeAll() {
        // Create a deterministic MonthDay instance for reuse.
        // December 25th
        sampleMonthDay = MonthDay.of(12, 25);
    }

    /**
     * Supplies all successful conversion scenarios defined in the JSON test cases.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        // Normal conversion cases
        Arguments case1 = Arguments.of(MonthDay.of(2, 28), null, 28, 2);
        Arguments case2 = Arguments.of(MonthDay.of(12, 31), null, 31, 12);
        // Leap day conversion
        Arguments case3 = Arguments.of(MonthDay.of(2, 29), null, 29, 2);
        // Minimum valid MonthDay
        Arguments case4 = Arguments.of(MonthDay.of(1, 1), null, 1, 1);
        // Non‑null converter argument – using a simple concrete instance
        // Converter is final; it has a constructor that takes ConverterOptions
        Converter dummyConverter = new Converter(null);
        Arguments case5 = Arguments.of(MonthDay.of(7, 4), dummyConverter, 4, 7);
        return Stream.of(case1, case2, case3, case4, case5);
    }

    @Test
    void toMap_returnsMapWithCorrectDayAndMonth() {
        // GIVEN: a MonthDay instance and a (mocked) Converter
        Object input = sampleMonthDay;
        // WHEN: the static conversion method is invoked
        Map<String, Object> result = MonthDayConversions.toMap(input, mockConverter);
        // THEN: the result is a map containing the expected entries
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
        assertEquals(25, result.get("day"), "Day value should match the MonthDay's day");
        assertEquals(12, result.get("month"), "Month value should match the MonthDay's month");
    }

    @Test
    void toMap_nullFrom_throwsNullPointerException() {
        // GIVEN: a null source object
        Object input = null;
        // WHEN / THEN: invoking the method should throw NPE because the casted value is null
        assertThrows(NullPointerException.class, () -> MonthDayConversions.toMap(input, mockConverter), "Calling toMap with a null 'from' argument should throw NullPointerException");
    }

    @Test
    void toMap_invalidType_throwsClassCastException() {
        // GIVEN: an object that is not a MonthDay (LocalDate in this case)
        Object input = LocalDate.of(2022, 5, 15);
        // WHEN / THEN: a ClassCastException is expected
        assertThrows(ClassCastException.class, () -> MonthDayConversions.toMap(input, mockConverter), "Calling toMap with an incompatible type should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Successful conversion cases – parameterised to cover all normal,
     *  edge‑case and custom‑converter scenarios.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => from={0}, converter={1}, expectedDay={2}, expectedMonth={3}")
    @MethodSource("provideSuccessfulConversions")
    void toMap_successfulConversion(Object from, Converter converter, int expectedDay, int expectedMonth) {
        // WHEN: invoke the static conversion method
        Map<String, Object> result = MonthDayConversions.toMap(from, converter);
        // THEN: verify map content and implementation type
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertTrue(result instanceof CompactLinkedMap, "Implementation should be CompactLinkedMap");
        assertEquals(expectedDay, result.get("day"), "Day value should match the MonthDay's day");
        assertEquals(expectedMonth, result.get("month"), "Month value should match the MonthDay's month");
    }
}
