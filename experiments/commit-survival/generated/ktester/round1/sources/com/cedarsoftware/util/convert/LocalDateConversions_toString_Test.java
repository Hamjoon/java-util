package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method, but required by signature
    mockConverter;

    /**
     * Supplies several valid {@link LocalDate} instances and their expected string forms.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversionProvider() {
        return Stream.of(arguments(LocalDate.of(2023, 5, 17), "2023-05-17"), arguments(LocalDate.of(1999, 12, 31), "1999-12-31"), arguments(LocalDate.of(2000, 1, 1), "2000-01-01"), // leap year
        arguments(LocalDate.of(2020, 2, 29), "2020-02-29"));
    }

    @Test
    void toString_returnsIsoLocalDateString() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 8, 15);
        // WHEN
        String result = LocalDateConversions.toString(date, mockConverter);
        // THEN
        assertEquals("2023-08-15", result, "The ISO_LOCAL_DATE format should be used");
    }

    @Test
    void toString_nullInput_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toString(nullObj, mockConverter), "Passing null should result in a NullPointerException");
    }

    @Test
    void toString_nonLocalDateInput_throwsClassCastException() {
        // GIVEN
        Object notALocalDate = "2023-08-15";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toString(notALocalDate, mockConverter), "Passing a non‑LocalDate object should cause a ClassCastException");
    }

    /**
     * Successful conversion cases.
     *
     * <p>Each argument is a {@link LocalDate} that should be formatted to its ISO‑8601
     * representation (yyyy‑MM‑dd).</p>
     */
    @ParameterizedTest(name = "[{index}] toString({0}) => \"{1}\"")
    @MethodSource("successfulConversionProvider")
    void toString_successfulConversion(LocalDate input, String expected) {
        // WHEN
        String result = LocalDateConversions.toString(input, mockConverter);
        // THEN
        assertEquals(expected, result, () -> "Expected ISO_LOCAL_DATE formatting of " + input);
    }

    /**
     * Null source object should result in a {@link NullPointerException}
     * because the method attempts to cast and then call {@code format} on a null reference.
     */
    @Test
    void toString_nullSource_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toString(nullObj, mockConverter), "Passing null should result in a NullPointerException");
    }

    /**
     * Passing an object that is not a {@link LocalDate} should cause a
     * {@link ClassCastException} during the explicit cast inside the method.
     */
    @Test
    void toString_invalidSourceType_throwsClassCastException() {
        // GIVEN
        Object notALocalDate = java.time.LocalDateTime.of(2023, 5, 17, 12, 30);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toString(notALocalDate, mockConverter), "Passing a non‑LocalDate object should cause a ClassCastException");
    }
}
