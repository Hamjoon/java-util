package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class YearConversions_toInt_Test {

    /**
     * The Converter is not used by {@code YearConversions.toInt}, but it must be supplied.
     */
    @Mock
    private Converter converter;

    /**
     * The mock is not used by {@code YearConversions.toInt}, but it satisfies the method signature.
     */
    @Mock
    private Converter defaultConverter;

    private static Stream<Arguments> validYearProvider() {
        return Stream.of(// Standard conversion – a normal Year instance should return its numeric value.
        Arguments.of(Year.of(2023), null, 2023, "Standard conversion – a normal Year instance should return its numeric value."), // Minimum supported Year value should be returned correctly.
        Arguments.of(Year.of(-999_999_999), null, -999_999_999, "Minimum supported Year value should be returned correctly."), // Maximum supported Year value should be returned correctly.
        Arguments.of(Year.of(999_999_999), null, 999_999_999, "Maximum supported Year value should be returned correctly."), // Converter argument is ignored – any non‑null converter should not affect the result.
        Arguments.of(Year.of(0), Mockito.mock(Converter.class), 0, "Converter argument is ignored – any non‑null converter should not affect the result."), // Year just below zero should be converted correctly.
        Arguments.of(Year.of(-1), null, -1, "Year just below zero should be converted correctly."), // Year just above zero should be converted correctly.
        Arguments.of(Year.of(1), null, 1, "Year just above zero should be converted correctly."), // A typical epoch year should be converted correctly.
        Arguments.of(Year.of(1970), null, 1970, "A typical epoch year should be converted correctly."));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Passing a null 'from' argument results in a NPE when .getValue() is invoked.
        Arguments.of(null, null, NullPointerException.class, "Passing a null 'from' argument results in a NPE when .getValue() is invoked."), // A non‑Year object causes a ClassCastException during the cast.
        Arguments.of(Integer.valueOf(2023), null, ClassCastException.class, "A non‑Year object causes a ClassCastException during the cast."), // String input cannot be cast to Year, resulting in ClassCastException.
        Arguments.of("2023", null, ClassCastException.class, "String input cannot be cast to Year, resulting in ClassCastException."), // An arbitrary Object also triggers ClassCastException.
        Arguments.of(new Object(), null, ClassCastException.class, "An arbitrary Object also triggers ClassCastException."));
    }

    private static Stream<Arguments> converterSideEffectProvider() {
        // A mock that throws on any method call – the method under test must not invoke it.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // A mock that records interactions – we will verify that no interaction occurs.
        Converter recordingConverter = Mockito.mock(Converter.class);
        return Stream.of(// Even if the provided Converter throws an exception when invoked, toInt ignores it and returns the Year value.
        Arguments.of(Year.of(2023), throwingConverter, 2023, "Even if the provided Converter throws an exception when invoked, toInt ignores it and returns the Year value."), // A Converter that records calls should not be invoked; the method still returns the correct Year value.
        Arguments.of(Year.of(2023), recordingConverter, 2023, "A Converter that records calls should not be invoked; the method still returns the correct Year value."));
    }

    @Test
    void toInt_WithYear_ReturnsYearValue() {
        // given
        Year year = Year.of(2023);
        // the method expects Object
        Object from = year;
        // when
        int result = YearConversions.toInt(from, converter);
        // then
        assertEquals(2023, result, "YearConversions.toInt should return the numeric value of the Year");
    }

    @Test
    void toInt_WithNonYear_ThrowsClassCastException() {
        // given
        Object from = "not a year";
        // when / then
        assertThrows(ClassCastException.class, () -> YearConversions.toInt(from, converter), "YearConversions.toInt should throw ClassCastException when the source is not a Year");
    }

    /* -------------------------------------------------------------
     *  Valid Year conversions – parameterised tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validYearProvider")
    void toInt_ValidYear_ReturnsYearValue(Object from, Converter converter, int expected, String description) {
        // when
        int result = YearConversions.toInt(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /* -------------------------------------------------------------
     *  Invalid inputs / error handling – parameterised tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toInt_InvalidInput_ThrowsException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> YearConversions.toInt(from, converter), description);
    }

    /* -------------------------------------------------------------
     *  Converter side‑effects ignored – parameterised tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("converterSideEffectProvider")
    void toInt_ConverterIgnored_ReturnsYearValue(Object from, Converter converter, int expected, String description) {
        // when
        int result = YearConversions.toInt(from, converter);
        // then
        assertEquals(expected, result, description);
        // Verify that the method never interacts with the supplied converter.
        Mockito.verifyNoInteractions(converter);
    }
}
