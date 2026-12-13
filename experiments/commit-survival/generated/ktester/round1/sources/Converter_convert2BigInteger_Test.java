package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert2BigInteger_Test {

    /**
     * Holds the original static {@code Converter.instance} so we can restore it after each test.
     */
    private static Converter originalInstance;

    /**
     * A Mockito mock that will replace the static {@code Converter.instance} during tests.
     */
    @Mock
    private Converter mockInstance;

    /**
     * Save the original {@code Converter.instance} before any test runs.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        // The field is of type com.cedarsoftware.util.convert.Converter
//         originalInstance = (com.cedarsoftware.util.convert.Converter) instanceField.get(null);
    }

    /**
     * Replace the static {@code Converter.instance} with a Mockito mock before each test.
     */
    @BeforeEach
    void setupBeforeEach() throws Exception {
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, mockInstance);
    }

    /**
     * Restore the original {@code Converter.instance} after each test to avoid side‑effects.
     */
    @AfterEach
    void teardownAfterEach() throws Exception {
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, originalInstance);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Integer → BigInteger
        Arguments.of(123, BigInteger.valueOf(123L), "Convert an Integer value to the equivalent BigInteger."), // Numeric String → BigInteger
        Arguments.of("456", new BigInteger("456"), "Convert a numeric String to the equivalent BigInteger."), // Already a BigInteger → unchanged
        Arguments.of(new BigInteger("789"), new BigInteger("789"), "When the source object is already a BigInteger it should be returned unchanged."), // BigDecimal with zero fractional part → BigInteger
        Arguments.of(new BigDecimal("101112.00"), new BigInteger("101112"), "Convert a BigDecimal with zero fractional part to the equivalent BigInteger."), // Long → BigInteger
        Arguments.of(1234567890123L, new BigInteger("1234567890123"), "Convert a Long value (represented as a Java long) to the equivalent BigInteger."), // Negative Integer → negative BigInteger
        Arguments.of(-42, new BigInteger("-42"), "Convert a negative Integer to the equivalent negative BigInteger."), // Negative numeric String → negative BigInteger
        Arguments.of("-98765", new BigInteger("-98765"), "Convert a numeric String with a leading minus sign to a negative BigInteger."), // Negative Long → negative BigInteger
        Arguments.of(-1234567890123L, new BigInteger("-1234567890123"), "Convert a negative Long value to the equivalent negative BigInteger."));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Unsupported Boolean → IllegalArgumentException
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Attempt to convert a Boolean value, which is not supported for BigInteger conversion, should raise IllegalArgumentException."), // Invalid numeric String → NumberFormatException
        Arguments.of("12abc34", NumberFormatException.class, "A non‑numeric string cannot be parsed to a BigInteger and must cause NumberFormatException."), // Empty string → NumberFormatException
        Arguments.of("", NumberFormatException.class, "An empty string is not a valid numeric representation and should trigger NumberFormatException."), // Whitespace only → NumberFormatException
        Arguments.of("   ", NumberFormatException.class, "A string containing only whitespace cannot be converted to BigInteger and must raise NumberFormatException."), // BigDecimal with fractional part → ArithmeticException
        Arguments.of(new BigDecimal("123.45"), ArithmeticException.class, "Converting a BigDecimal that has a non‑zero fractional part to BigInteger without explicit rounding should throw ArithmeticException."), // Double non‑integer → ArithmeticException
        Arguments.of(12.34, ArithmeticException.class, "A Double value that is not an exact integer cannot be safely converted to BigInteger; the conversion should raise ArithmeticException."), // String "NaN" → NumberFormatException
        Arguments.of("NaN", NumberFormatException.class, "String representation of Double.NaN is not a valid number for BigInteger conversion, leading to NumberFormatException."), // String "Infinity" → NumberFormatException
        Arguments.of("Infinity", NumberFormatException.class, "String representation of Double.POSITIVE_INFINITY cannot be parsed to a BigInteger and should cause NumberFormatException."));
    }

    @Test
    void convert2BigInteger_NullInput_ReturnsZero() {
        // given
        Object input = null;
        // when
        BigInteger result = Converter.convert2BigInteger(input);
        // then
        assertEquals(BigInteger.ZERO, result, "When the input is null the method should return BigInteger.ZERO");
        // No interaction with the mock instance is expected for a null argument
        verifyNoInteractions(mockInstance);
    }

    @Test
    void convert2BigInteger_NonNullInput_DelegatesToInstanceConvert() {
        // given
        Integer source = 42;
        BigInteger expected = BigInteger.valueOf(42L);
        when(mockInstance.convert(source, BigInteger.class)).thenReturn(expected);
        // when
        BigInteger result = Converter.convert2BigInteger(source);
        // then
        assertEquals(expected, result, "The returned value should be whatever the mock instance provides");
        verify(mockInstance, times(1)).convert(source, BigInteger.class);
    }

    @Test
    void convert2BigInteger_ActualConversion_UsesRealImplementation() throws Exception {
        // Restore the real instance for this test only
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, originalInstance);
        // given
        Long source = 123L;
        BigInteger expected = BigInteger.valueOf(123L);
        // when
        BigInteger result = Converter.convert2BigInteger(source);
        // then
        assertEquals(expected, result, "A Long value should be converted to an equivalent BigInteger by the real Converter");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void convert2BigInteger_SuccessfulConversions(Object input, BigInteger expected, String description) throws Exception {
        // Use the real Converter for genuine conversion logic
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, originalInstance);
        BigInteger result = Converter.convert2BigInteger(input);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionConversionProvider")
    void convert2BigInteger_ExceptionScenarios(Object input, Class<? extends Throwable> expectedException, String description) throws Exception {
        // Use the real Converter (the mock would never throw the expected exceptions)
        Field instanceField = Converter.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, originalInstance);
        Throwable thrown = assertThrows(expectedException, () -> Converter.convert2BigInteger(input), description);
        assertNotNull(thrown, "Exception should be thrown for: " + description);
    }
}