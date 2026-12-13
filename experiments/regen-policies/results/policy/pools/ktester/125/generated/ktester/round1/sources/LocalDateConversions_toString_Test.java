package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toString_Test {

    // Dependency required by the method under test
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Provides valid {@link LocalDate} inputs together with various {@link Converter}
     * instances (including {@code null}) and the expected ISO‑8601 string.
     */
//     private static Stream<Arguments> provideValidLocalDateCases() {
//         // Default (null) converter – the method ignores it.
//         Converter nullConverter = null;
//         // A plain Converter instance – also ignored by the method.
//         Converter defaultConverter = new Converter(new ConverterOptions());
//         // A Converter that throws if any conversion is attempted – should never be called.
//         Converter throwingConverter = Mockito.mock(Converter.class);
//         Mockito.when(throwingConverter.convert(Mockito.any(), Mockito.any())).thenThrow(new RuntimeException("Converter should not be invoked"));
//         return Stream.of(// Simple date
//         Arguments.of(LocalDate.of(2023, 3, 15), nullConverter, "2023-03-15"), // Non‑null but unused converter
//         Arguments.of(LocalDate.of(1970, 1, 1), defaultConverter, "1970-01-01"), // Leap‑year date
//         Arguments.of(LocalDate.of(2020, 2, 29), nullConverter, "2020-02-29"), // Minimum representable LocalDate
//         Arguments.of(LocalDate.MIN, nullConverter, "-999999999-01-01"), // Maximum representable LocalDate
//         Arguments.of(LocalDate.MAX, nullConverter, "999999999-12-31"), // Single‑digit month/day (zero‑padded)
//         Arguments.of(LocalDate.of(2023, 1, 5), nullConverter, "2023-01-05"), // Converter that would throw if used – should be ignored
//         Arguments.of(LocalDate.of(1970, 1, 1), throwingConverter, "1970-01-01"));
//     }

    /**
     * Provides invalid inputs that should result in an exception.
     * The expected exception type is part of the argument tuple.
     */
    private static Stream<Arguments> provideInvalidLocalDateCases() {
        return Stream.of(// Null source object
        Arguments.of(null, null, NullPointerException.class), // Incompatible type (String instead of LocalDate)
        Arguments.of("2023-03-15", null, ClassCastException.class));
    }

    @Test
    void toString_WithValidLocalDate_ReturnsIsoString() {
        // GIVEN
        LocalDate date = LocalDate.of(2023, 5, 17);
        // WHEN
        String result = LocalDateConversions.toString(date, converter);
        // THEN
        assertEquals("2023-05-17", result, "The ISO_LOCAL_DATE format should be used for a valid LocalDate");
    }

    @Test
    void toString_WithNullArgument_ThrowsNullPointerException() {
        // GIVEN
        Object nullValue = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> LocalDateConversions.toString(nullValue, converter), "Passing null should result in a NullPointerException when format() is invoked");
    }

    @Test
    void toString_WithIncompatibleType_ThrowsClassCastException() {
        // GIVEN
        Object notALocalDate = "2023-05-17";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> LocalDateConversions.toString(notALocalDate, converter), "Supplying a non‑LocalDate object should cause a ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] toString({0}) with converter {1} => \"{2}\"")
    @MethodSource("provideValidLocalDateCases")
    void toString_ValidLocalDate_ReturnsExpectedString(LocalDate from, Converter converter, String expected) {
        // WHEN
        String result = LocalDateConversions.toString(from, converter);
        // THEN
        assertEquals(expected, result, () -> "Expected ISO‑8601 string \"" + expected + "\" for input " + from);
    }

    @ParameterizedTest(name = "[{index}] toString({0}) throws {2}")
    @MethodSource("provideInvalidLocalDateCases")
    void toString_InvalidInput_ThrowsException(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> LocalDateConversions.toString(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}