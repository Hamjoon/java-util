package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.stubbing.Answer;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toString_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> provideSuccessfulConversions() {
        // Helper to create a dummy Converter (a Mockito mock) – the method never uses it.
        Converter dummyConverter = mock(Converter.class);
        // Converter that throws on any interaction – used to verify the method truly ignores it.
        Converter throwingConverter = mock(Converter.class, (Answer<Object>) invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        return Stream.of(// Normal conversion
        Arguments.of(LocalDate.of(2023, 5, 17), dummyConverter, "2023-05-17", "A valid LocalDate is provided; the method should return the ISO‑8601 formatted date string."), Arguments.of(LocalDate.of(1999, 12, 31), null, "1999-12-31", "Converter argument is null; it is not used by the method, so conversion should still succeed."), // Boundary dates
        Arguments.of(LocalDate.MIN, null, "-999999999-01-01", "Conversion of the minimum representable LocalDate; verifies that negative years are formatted correctly."), Arguments.of(LocalDate.MAX, dummyConverter, "+999999999-12-31", "Conversion of the maximum representable LocalDate; checks handling of large positive years."), // Leap day conversion
        Arguments.of(LocalDate.of(2020, 2, 29), null, "2020-02-29", "A valid leap‑day date; ensures that February 29 is formatted without error."), Arguments.of(LocalDate.of(1900, 2, 28), dummyConverter, "1900-02-28", "Non‑leap year February end; serves as a control for the leap‑day test."), // Converter ignored – throwing converter should not affect the outcome
        Arguments.of(LocalDate.of(2021, 12, 31), throwingConverter, "2021-12-31", "A Converter implementation that throws if any of its methods are invoked; the method should not use the converter, so conversion succeeds."));
    }

    private static Stream<Arguments> provideExceptionalConversions() {
        // Simple dummy converter for the null‑source case (the converter is irrelevant)
        Converter dummyConverter = mock(Converter.class);
        return Stream.of(// Null source
        Arguments.of(null, dummyConverter, NullPointerException.class, "The source object is null; casting to LocalDate yields null and invoking format() throws NullPointerException."), // Invalid source type
        Arguments.of("2023-05-17", null, ClassCastException.class, "A non‑LocalDate object (String) is supplied; the explicit cast triggers a ClassCastException."), Arguments.of(java.time.LocalDateTime.of(2023, 5, 17, 12, 30), dummyConverter, ClassCastException.class, "An object of a related type (LocalDateTime) is passed; the method still casts to LocalDate and fails."), Arguments.of(new java.util.Date(), dummyConverter, ClassCastException.class, "A java.util.Date object is supplied; casting to LocalDate fails, triggering ClassCastException."), Arguments.of(java.sql.Date.valueOf("2023-05-17"), dummyConverter, ClassCastException.class, "A java.sql.Date instance is passed; the explicit cast to LocalDate throws ClassCastException."));
    }

    @Test
    void toString_givenValidLocalDate_returnsIsoString() {
        // given
        LocalDate date = LocalDate.of(2023, 5, 17);
        // when
        String result = LocalDateConversions.toString(date, mockConverter);
        // then
        assertEquals("2023-05-17", result);
    }

    @Test
    void toString_givenNull_throwsNullPointerException() {
        // given: null input
        // when / then
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toString(null, mockConverter));
    }

    @Test
    void toString_givenNonLocalDate_throwsClassCastException() {
        // given
        Object notALocalDate = "2023-05-17";
        // when / then
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toString(notALocalDate, mockConverter));
    }

    /**
     * Successful conversion cases – the method should return the ISO‑8601
     * representation of the supplied {@link LocalDate}.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideSuccessfulConversions")
    void toString_successfulConversion(Object from, Converter converter, String expected, String description) {
        // when
        String result = LocalDateConversions.toString(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Exceptional conversion cases – the method is expected to throw either
     * {@link NullPointerException} (when {@code from} is {@code null}) or
     * {@link ClassCastException} (when {@code from} is not a {@link LocalDate}).
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideExceptionalConversions")
    void toString_exceptionalConversion(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> LocalDateConversions.toString(from, converter), description);
    }
}
