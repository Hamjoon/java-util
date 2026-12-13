package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class YearConversions_toMap_Test {

    @Mock
    Converter // Converter is not used by the method, but we provide a mock
    mockConverter;

    private static Stream<Arguments> validYearProvider() {
        return Stream.of(// typical positive year
        arguments(Year.of(2023), 2023), // negative year
        arguments(Year.of(-5), -5), // maximum supported year
        arguments(Year.of(999_999_999), 999_999_999));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// null source
        arguments(null, NullPointerException.class), // wrong type – String
        arguments("2023", ClassCastException.class), // wrong type – Integer
        arguments(Integer.valueOf(2023), ClassCastException.class));
    }

    @Test
    void toMap_WithValidYear_ReturnsMapContainingYearValue() {
        // given
        Year year = Year.of(2023);
        // when
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map should contain the YEAR key");
        assertEquals(year.getValue(), result.get(YEAR), "Map value should match Year.getValue()");
    }

    @Test
    void toMap_WithInvalidSource_ThrowsClassCastException() {
        // given
        Object notAYear = "2023";
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toMap(notAYear, mockConverter), "Providing a non‑Year source should result in ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0} → expect {1}")
    @MethodSource("exceptionProvider")
    void toMap_WithInvalidSource_ThrowsExpectedException(Object from, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> YearConversions.toMap(from, mockConverter), "Providing " + (from == null ? "null" : from.getClass().getSimpleName()) + " as source should result in " + expectedException.getSimpleName());
    }

    @Test
    void toMap_WithNullConverter_ReturnsCorrectMap() {
        // given
        Year year = Year.of(2024);
        // explicitly passing null
        Converter nullConverter = null;
        // when
        Map<?, ?> result = YearConversions.toMap(year, nullConverter);
        // then
        assertNotNull(result, "Resulting map should not be null even when converter is null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map should contain the YEAR key");
        assertEquals(year.getValue(), result.get(YEAR), "Map value should match Year.getValue()");
    }

    @Test
    void toMap_WithValidYear_ReturnsMapContainingYearValue_Existing() {
        // given
        Year year = Year.of(2023);
        // when
        Map<?, ?> result = YearConversions.toMap(year, mockConverter);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(1, result.size(), "Map should contain exactly one entry");
        assertTrue(result.containsKey(YEAR), "Map should contain the YEAR key");
        assertEquals(year.getValue(), result.get(YEAR), "Map value should match Year.getValue()");
    }

    @Test
    void toMap_WithInvalidSource_ThrowsClassCastException_Existing() {
        // given
        Object notAYear = "2023";
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toMap(notAYear, mockConverter), "Providing a non‑Year source should result in ClassCastException");
    }
}
