package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class StringConversions_toBigInteger_Test {

    /**
     * Shared Converter instance – the method under test does not actually use it,
     *  but the signature requires a non‑null argument.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(
                // Empty / null strings → ZERO
                arguments("", BigInteger.ZERO),
                arguments(null, BigInteger.ZERO),
                // Simple integer strings
                arguments("123456789012345678901234567890", new BigInteger("123456789012345678901234567890")),
                arguments("-98765", new BigInteger("-98765")),
                // Decimal strings – fractional part is truncated toward zero
                arguments("123.456", new BigInteger("123")),
                arguments("-123.456", new BigInteger("-123")),
                // Scientific notation – positive exponent
                arguments("1e3", new BigInteger("1000")),
                // Scientific notation – negative exponent (fractional → truncates to zero)
                arguments("1e-3", BigInteger.ZERO),
                // Explicit sign
                arguments("+42", new BigInteger("42")),
                arguments("-0", BigInteger.ZERO),
                arguments("+0", BigInteger.ZERO),
                // Whitespace handling (BigDecimal trims automatically)
                arguments("  42  ", new BigInteger("42")),
                arguments(" -1E5 ", new BigInteger("-100000")),
                // Leading zeros
                arguments("0000123", new BigInteger("123"))
        );
    }

    private static Stream<Arguments> provideIllegalArgumentCases() {
        return Stream.of(
                arguments("abc"),
                arguments("123,456"),
                arguments("0xFF"),
                arguments("1_000"),
                // Arabic‑Indic digits
                arguments("٠١٢"),
                arguments("+"),
                arguments("-"),
                arguments("."),
                arguments("1..2"),
                arguments("123abc"),
                arguments("e10"),
                arguments("--123"),
                arguments("\n42"),
                arguments("42\t"),
                arguments("NaN"),
                arguments("Infinity")
        );
    }

    @Test
    void emptyStringReturnsZero() {
        String input = "";
        BigInteger result = StringConversions.toBigInteger(input, converter);
        assertEquals(BigInteger.ZERO, result, "Empty string should be converted to BigInteger.ZERO");
    }

    @Test
    void nullStringIsTreatedAsEmptyAndReturnsZero() {
        String input = null;
        BigInteger result = StringConversions.toBigInteger(input, converter);
        assertEquals(BigInteger.ZERO, result, "Null input should be treated as empty and return BigInteger.ZERO");
    }

    @Test
    void validNumericStringIsConvertedCorrectly() {
        String input = "123456789012345678901234567890";
        BigInteger expected = new BigInteger(input);
        BigInteger result = StringConversions.toBigInteger(input, converter);
        assertEquals(expected, result, "String representing a big integer should be converted accurately");
    }

    @Test
    void invalidStringThrowsIllegalArgumentException() {
        String input = "not-a-number";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toBigInteger(input, converter),
                "Non‑numeric string should cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("not parseable as a BigInteger"),
                "Exception message should indicate parsing failure");
        assertNotNull(ex.getCause(), "Cause of the exception should be the original parsing exception");
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("provideValidConversions")
    void testValidConversions(Object input, BigInteger expected) {
        BigInteger result = StringConversions.toBigInteger(input, converter);
        assertEquals(expected, result, () -> "Input '" + input + "' should convert to " + expected);
    }

    @ParameterizedTest(name = "[{index}] ''{0}'' → IllegalArgumentException")
    @MethodSource("provideIllegalArgumentCases")
    void testIllegalArgumentExceptions(Object input) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringConversions.toBigInteger(input, converter),
                () -> "Input '" + input + "' should cause IllegalArgumentException");
        assertNotNull(ex.getCause(), "IllegalArgumentException should wrap the original parsing exception");
    }

    @Test
    void testClassCastExceptionWhenInputIsNotString() {
        Integer nonString = Integer.valueOf(123);
        assertThrows(ClassCastException.class,
                () -> StringConversions.toBigInteger(nonString, converter),
                "Passing a non‑String object should result in ClassCastException");
    }
}