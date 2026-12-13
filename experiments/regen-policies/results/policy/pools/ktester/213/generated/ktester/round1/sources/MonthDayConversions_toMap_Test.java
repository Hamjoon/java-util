package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.MonthDay;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MonthDayConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validInputProvider() {
        // --12-25
        MonthDay md1 = MonthDay.of(12, 25);
        // --02-29 (leap day)
        MonthDay md2 = MonthDay.of(2, 29);
        // Both cases pass {@code null} for the Converter – the conversion logic only needs the MonthDay value.
        return Stream.of(arguments(md1, null), arguments(md2, null));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(arguments("some string"), arguments(Integer.valueOf(123)));
    }

    @Test
    void toMap_WithValidMonthDay_ReturnsCorrectMap() {
        // given
        // example value
        MonthDay monthDay = MonthDay.of(12, 25);
        // when
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(MapConversions.MONTH_DAY), "Map should contain the key defined in MapConversions.MONTH_DAY");
        assertEquals(monthDay.toString(), result.get(MapConversions.MONTH_DAY), "Map value must be the MonthDay's string representation");
    }

    @Test
    void toMap_WithNullInput_ThrowsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> MonthDayConversions.toMap(nullInput, converter), "Calling toMap with null should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Null 'from' argument – expects NullPointerException.
     * -------------------------------------------------------------- */
    @Test
    void toMap_WithNullFrom_ThrowsNullPointerException() {
        // given
        Object nullFrom = null;
        // when / then
        assertThrows(NullPointerException.class, () -> MonthDayConversions.toMap(nullFrom, mockConverter), "Calling toMap with a null 'from' argument should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid 'from' type – parameterized tests expecting ClassCastException.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("invalidTypeProvider")
    void toMap_WithInvalidFromType_ThrowsClassCastException(Object invalidFrom) {
        // when / then
        assertThrows(ClassCastException.class, () -> MonthDayConversions.toMap(invalidFrom, mockConverter), "Providing a non‑MonthDay 'from' argument should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] monthDay={0}")
    @MethodSource("validInputProvider")
    void toMap_WithValidMonthDay_ParameterizedTest(MonthDay monthDay, Converter conv) {
        // when
        Map<String, Object> result = MonthDayConversions.toMap(monthDay, conv);
        // then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(monthDay.toString(), result.get(MapConversions.MONTH_DAY));
    }
}
