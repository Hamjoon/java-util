package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.*;
import java.util.stream.Stream;
import java.util.Date;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toYear_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by the signature.
    mockConverter;

    static Stream<Arguments> validLocalDateProvider() {
        // a non‑null Converter that will be ignored by the method under test
        Converter nonNullConverter = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of("Leap‑year date should yield Year 2020", LocalDate.of(2020, 2, 29), null, Year.of(2020)), Arguments.of("Normal date with a non‑null Converter should yield Year 1999", LocalDate.of(1999, 12, 31), nonNullConverter, Year.of(1999)));
    }

    static Stream<Arguments> invalidNotLocalDateProvider() {
        return Stream.of(Arguments.of("String input should cause ClassCastException", "2021-01-01", null, ClassCastException.class), Arguments.of("java.util.Date input should cause ClassCastException", Date.from(Instant.now()), null, ClassCastException.class));
    }

    static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of("Null 'from' should trigger NullPointerException", null, null, NullPointerException.class), Arguments.of("Non‑null LocalDate with null converter should succeed", LocalDate.of(2005, 6, 15), null, Year.of(2005)));
    }

    static Stream<Arguments> boundaryYearProvider() {
        return Stream.of(Arguments.of("Minimum ISO year (-999,999,999) conversion", LocalDate.of(-999_999_999, 1, 1), null, Year.of(-999_999_999)), Arguments.of("Maximum ISO year (999,999,999) conversion", LocalDate.of(999_999_999, 12, 31), null, Year.of(999_999_999)), Arguments.of("Year zero (ISO‑8601 year 0) conversion", LocalDate.of(0, 6, 15), null, Year.of(0)));
    }

    @Test
    void toYear_withValidLocalDate_returnsCorrectYear() {
        LocalDate date = LocalDate.of(2023, 5, 10);
        Year result = LocalDateConversions.toYear(date, mockConverter);
        assertEquals(Year.of(2023), result);
    }

    @Test
    void toYear_withNullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toYear(null, mockConverter));
    }

    @Test
    void toYear_withInvalidType_throwsClassCastException() {
        String notADate = "2023-05-10";
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toYear(notADate, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Group: Valid conversion from LocalDate
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validLocalDateProvider")
    void toYear_validLocalDate(String description, LocalDate from, Converter converter, Year expected) {
        Year result = LocalDateConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Group: Invalid type – not a LocalDate
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidNotLocalDateProvider")
    void toYear_invalidNotLocalDate(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateConversions.toYear(from, converter), description);
    }

    /* --------------------------------------------------------------
     *  Group: Null input handling
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullInputProvider")
    void toYear_nullInputHandling(String description, Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> LocalDateConversions.toYear(from, converter), description);
        } else {
            Year result = LocalDateConversions.toYear(from, converter);
            assertEquals(expected, result, description);
        }
    }

    /* --------------------------------------------------------------
     *  Group: Boundary year values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("boundaryYearProvider")
    void toYear_boundaryYearValues(String description, LocalDate from, Converter converter, Year expected) {
        Year result = LocalDateConversions.toYear(from, converter);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------
     *  Group: Custom Converter ignored
     * -------------------------------------------------------------- */
    @Test
    void toYear_customConverterIgnored() {
        LocalDate from = LocalDate.of(2022, 3, 14);
        // Create a mock Converter that throws if its convert method is ever called.
        Converter throwingConverter = Mockito.mock(Converter.class);
        Mockito.doThrow(new RuntimeException("Should not be called")).when(throwingConverter).convert(Mockito.any(), Mockito.any());
        Year result = LocalDateConversions.toYear(from, throwingConverter);
        assertEquals(Year.of(2022), result, "Even when a Converter that throws is supplied, toYear must ignore it and return the correct Year.");
    }

    /* --------------------------------------------------------------
     *  Group: Invalid type – unrelated object
     * -------------------------------------------------------------- */
    @Test
    void toYear_invalidUnrelatedObject() {
        Integer notADate = Integer.valueOf(2021);
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toYear(notADate, mockConverter), "Passing an Integer should result in a ClassCastException.");
    }

    /* --------------------------------------------------------------
     *  Group: Null 'from' with non‑null Converter
     * -------------------------------------------------------------- */
    @Test
    void toYear_nullFromWithNonNullConverter() {
        // a non‑null dummy converter (mock)
        Converter dummyConverter = Mockito.mock(Converter.class);
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toYear(null, dummyConverter), "Null 'from' should still cause NullPointerException even when a non‑null Converter is supplied.");
    }
}
