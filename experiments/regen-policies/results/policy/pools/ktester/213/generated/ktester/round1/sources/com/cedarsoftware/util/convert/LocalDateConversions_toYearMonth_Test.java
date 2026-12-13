package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toYearMonth_Test {

    /**
     * Shared {@link Converter} instance for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The method under test does not use the Converter, so a mock is sufficient.
        converter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    /**
     * Supplies a stream of inputs that are not {@link LocalDate} and therefore should
     * trigger a {@link ClassCastException} when the method attempts the cast.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// String representation
        Arguments.of("2023-05-15"), // java.util.Date (different type)
        Arguments.of(new Date()), // java.time.LocalDateTime (different temporal type)
        Arguments.of(LocalDateTime.of(2023, 5, 15, 10, 30)), // Unrelated Integer
        Arguments.of(Integer.valueOf(42)));
    }

    @Test
    void toYearMonth_givenValidLocalDate_returnsCorrespondingYearMonth() {
        // GIVEN
        // 17 May 2023
        LocalDate date = LocalDate.of(2023, 5, 17);
        // WHEN
        YearMonth result = LocalDateConversions.toYearMonth(date, converter);
        // THEN
        assertEquals(YearMonth.of(2023, 5), result, "YearMonth should reflect year and month of the supplied LocalDate");
    }

    @Test
    void toYearMonth_givenNull_throwsNullPointerException() {
        // GIVEN
        Object nullValue = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toYearMonth(nullValue, converter), "Passing null should result in NullPointerException because YearMonth.from(null) is invoked");
    }

    @Test
    void toYearMonth_givenIncompatibleType_throwsClassCastException() {
        // GIVEN
        String notADate = "2023-05-17";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toYearMonth(notADate, converter), "Passing an object that is not a LocalDate should cause a ClassCastException");
    }

    @Test
    void toYearMonth_givenMinLocalDate_returnsCorrespondingYearMonth() {
        // GIVEN
        // -999999999-01-01
        LocalDate min = LocalDate.MIN;
        // WHEN
        YearMonth result = LocalDateConversions.toYearMonth(min, converter);
        // THEN
        assertEquals(YearMonth.of(-999_999_999, 1), result, "YearMonth should correctly represent the earliest possible LocalDate");
    }

    @Test
    void toYearMonth_givenMaxLocalDate_returnsCorrespondingYearMonth() {
        // GIVEN
        // 999999999-12-31
        LocalDate max = LocalDate.MAX;
        // WHEN
        YearMonth result = LocalDateConversions.toYearMonth(max, converter);
        // THEN
        assertEquals(YearMonth.of(999_999_999, 12), result, "YearMonth should correctly represent the latest possible LocalDate");
    }

    @Test
    void toYearMonth_givenNonNullConverter_ignoresConverter() {
        // GIVEN
        LocalDate date = LocalDate.of(2022, 12, 31);
        // Create a Mockito mock to prove the method does not interact with it.
        Converter mockConverter = mock(Converter.class);
        // WHEN
        YearMonth result = LocalDateConversions.toYearMonth(date, mockConverter);
        // THEN
        assertEquals(YearMonth.of(2022, 12), result, "Method should return correct YearMonth regardless of the Converter implementation");
        // Verify that the mock was never used.
        verifyNoInteractions(mockConverter);
    }

    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("invalidInputProvider")
    void toYearMonth_givenInvalidInput_throwsClassCastException(Object invalidFrom) {
        // GIVEN
        // invalidFrom is supplied by the method source
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toYearMonth(invalidFrom, converter), () -> "Expected ClassCastException for input type: " + (invalidFrom == null ? "null" : invalidFrom.getClass()));
    }
}
