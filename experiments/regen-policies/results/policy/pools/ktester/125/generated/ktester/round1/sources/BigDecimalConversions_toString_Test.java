package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Objects;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_toString_Test {

    /**
     * Shared {@link Converter} instance used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract, so we instantiate an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> provideValidBigDecimalCases() {
        return Stream.of(arguments(new BigDecimal("123.4500"), "123.45"), arguments(new BigDecimal("0.0000"), "0"), arguments(new BigDecimal("-0.00"), "0"), arguments(new BigDecimal("1000"), "1000"), arguments(new BigDecimal("1E+10"), "10000000000"), arguments(new BigDecimal("1E-10"), "0.0000000001"), arguments(new BigDecimal("-123456789.9876543210"), "-123456789.987654321"), arguments(new BigDecimal("0"), "0"), arguments(new BigDecimal("0.0"), "0"), arguments(new BigDecimal("9999999999999999999999999999"), "9999999999999999999999999999"));
    }

    private static Stream<Arguments> provideInvalidInputCases() {
        return Stream.of(arguments(null, NullPointerException.class), arguments("123.45", ClassCastException.class), arguments(new Object(), ClassCastException.class));
    }

    @Test
    void toString_stripsTrailingZeros() {
        BigDecimal input = new BigDecimal("123.4500");
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals("123.45", result);
    }

    @Test
    void toString_handlesWholeNumberWithDecimalPoint() {
        BigDecimal input = new BigDecimal("1000.0");
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals("1000", result);
    }

    @Test
    void toString_handlesZeroWithScale() {
        BigDecimal input = new BigDecimal("0.0000");
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals("0", result);
    }

    @Test
    void toString_handlesNegativeNumbers() {
        BigDecimal input = new BigDecimal("-0.0100");
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals("-0.01", result);
    }

    @Test
    void toString_handlesLargeNumbers() {
        BigDecimal input = new BigDecimal("12345678901234567890.0000");
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals("12345678901234567890", result);
    }

    @Test
    void toString_preservesScaleWhenNoTrailingZeros() {
        BigDecimal input = new BigDecimal("3.14159");
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals("3.14159", result);
    }

    @Test
    void toString_acceptsConverterMock() {
        // Demonstrate that the method works even if a mock Converter is supplied.
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal input = new BigDecimal("42.000");
        String result = BigDecimalConversions.toString(input, mockConverter);
        assertEquals("42", result);
    }

    /**
     * Parameterised test that checks the string representation for a range
     * of valid {@link BigDecimal} values, including trailing zeros,
     * scientific notation, negative numbers and very large integers.
     */
    @ParameterizedTest(name = "[{index}] {0} → \"{1}\"")
    @MethodSource("provideValidBigDecimalCases")
    void toString_validBigDecimal(BigDecimal input, String expected) {
        String result = BigDecimalConversions.toString(input, converter);
        assertEquals(expected, result, () -> "Unexpected string for input " + input);
    }

    /**
     * Parameterised test that verifies the method throws the correct
     * exception when the {@code from} argument is {@code null} or not a
     * {@link BigDecimal}.
     */
    @ParameterizedTest(name = "[{index}] from={0} → throws {1}")
    @MethodSource("provideInvalidInputCases")
    void toString_nullAndInvalid(Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> BigDecimalConversions.toString(input, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + input);
    }

    /**
     * Demonstrates that the supplied {@link Converter} is never consulted.
     * The custom converter throws an {@link AssertionError} if its
     * {@code convert} method is invoked; the test passes only if the
     * method under test returns the expected string without touching the
     * converter.
     */
    @Test
    void toString_converterIgnored() {
        // Create a mock Converter that throws if any method is called.
        Answer<Object> hostileAnswer = invocation -> {
            throw new AssertionError("Converter should not be used");
        };
        Converter hostileConverter = Mockito.mock(Converter.class, hostileAnswer);
        BigDecimal input = new BigDecimal("10.00");
        String result = BigDecimalConversions.toString(input, hostileConverter);
        assertEquals("10", result, () -> "Converter should be ignored and result should be stripped string");
    }
}
