package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.YearMonth;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.YEAR_MONTH;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearMonthConversions_toMap_Test {

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// normal case, converter null
        Arguments.of(YearMonth.of(2023, 5), true), // normal case, non‑null converter (mock)
        Arguments.of(YearMonth.of(2023, 5), false), // earliest supported YearMonth
        Arguments.of(YearMonth.of(-999_999_999, 1), true), // latest supported YearMonth
        Arguments.of(YearMonth.of(999_999_999, 12), false));
    }

    @Test
    void toMap_convertsYearMonthToMap() {
        // given
        YearMonth yearMonth = YearMonth.of(2023, 5);
        Converter converter = mock(Converter.class);
        // when
        Map<String, Object> result = YearMonthConversions.toMap(yearMonth, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(yearMonth.toString(), result.get(YEAR_MONTH), "Map entry should contain the string representation of the YearMonth");
        verifyNoInteractions(converter);
    }

    @Test
    void toMap_nullYearMonth_throwsNullPointerException() {
        // given
        Converter converter = mock(Converter.class);
        // when / then
        assertThrows(NullPointerException.class, () -> YearMonthConversions.toMap(null, converter), "Calling toMap with a null YearMonth should throw NullPointerException");
        verifyNoInteractions(converter);
    }

    /**
     * Parameterized test that verifies a proper {@link YearMonth} instance is
     * converted into a {@link LinkedHashMap} containing a single entry with
     * key {@link MapConversions#YEAR_MONTH} and the ISO‑8601 string value.
     *
     * The {@code converter} argument is deliberately varied (null and a mock)
     * to ensure the method truly ignores it.
     */
    @ParameterizedTest(name = "[{index}] from={0}, converterIsNull={1}")
    @MethodSource("validConversionProvider")
    void toMap_validConversion_returnsCorrectMap(YearMonth from, boolean converterIsNull) {
        // given
        Converter converter = converterIsNull ? null : mock(Converter.class);
        // when
        Map<String, Object> result = YearMonthConversions.toMap(from, converter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertEquals(from.toString(), result.get(YEAR_MONTH), "Map entry should contain the string representation of the YearMonth");
        // The method never uses the converter, so there should be no interactions.
        if (!converterIsNull) {
            verifyNoInteractions(converter);
        }
    }

    @Test
    void toMap_nonYearMonthFrom_throwsClassCastException() {
        // given
        // a String, not a YearMonth
        Object notAYearMonth = "2023-05";
        Converter converter = mock(Converter.class);
        // when / then
        assertThrows(ClassCastException.class, () -> YearMonthConversions.toMap(notAYearMonth, converter), "Passing a non‑YearMonth object should trigger a ClassCastException");
        verifyNoInteractions(converter);
    }
}
