package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert2char_Test {

    /**
     * Holds the original {@code Converter.instance} so it can be restored after each test.
     */
    private static Converter originalInstance;

    /**
     * Mock that will replace {@code Converter.instance} during a test.
     */
    private Converter mockInstance;

    /**
     * Simple user‑defined type used for the “unsupported type” test case.
     */
    private static class CustomType {

        @Override
        public String toString() {
            return "CustomType";
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original singleton instance for later restoration.
//         originalInstance = Converter.instance;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for every test and inject it into the static field.
//         mockInstance = mock(com.cedarsoftware.util.convert.Converter.class);
//         Converter.instance = mockInstance;
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original instance after each test to avoid side‑effects on other tests.
//         Converter.instance = originalInstance;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// String inputs
        Arguments.of("A", 'A'), Arguments.of("Z", 'Z'), // Numeric inputs
        // int 65 -> 'A'
        // int 97 -> 'a'
        // zero -> null char
        Arguments.of(65, 'A'), // max char value
        Arguments.of(97, 'a'), // -1 cast to char yields 0xFFFF
        Arguments.of(0, '\0'), // double without fraction
        Arguments.of(65535, '\uffff'), // double with fraction (truncated)
        Arguments.of(-1, '\uffff'), // large int reduced modulo 65536
        Arguments.of(66.0, 'B'), // Character inputs (wrapped as Character objects)
        Arguments.of(66.9, 'B'), Arguments.of(1234567890, '\u2d2c'), Arguments.of(Character.valueOf('Z'), 'Z'), // Boundary char values (already Character objects)
        Arguments.of(Character.valueOf('☃'), '☃'), Arguments.of(Character.valueOf('\0'), '\0'), Arguments.of(Character.valueOf('\uffff'), '\uffff'));
    }

    private static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Empty / multi‑character strings
        Arguments.of("", null), Arguments.of("AB", null), // Unsupported primitive wrapper types
        Arguments.of(Boolean.TRUE, null), Arguments.of(new HashMap<>(), null), Arguments.of(List.of(1, 2, 3), null), // Date / time types
        Arguments.of(new Date(), null), Arguments.of(Timestamp.valueOf("2023-01-01 00:00:00"), null), // Big numbers
        Arguments.of(new BigDecimal("12345.6789"), null), Arguments.of(new BigInteger("9876543210"), null), // Atomic wrappers
        Arguments.of(new AtomicBoolean(true), null), Arguments.of(new AtomicInteger(65), null), Arguments.of(new AtomicLong(66L), null), // Arrays and miscellaneous types
        Arguments.of(new char[] { 'A', 'B' }, null), Arguments.of(new StringBuilder("C"), null), Arguments.of(new CustomType(), null), // Special floating‑point values
        Arguments.of(Double.NaN, null), Arguments.of(Double.POSITIVE_INFINITY, null), Arguments.of(Double.NEGATIVE_INFINITY, null));
    }

    /**
     * Helper to produce a readable description of a test input.
     */
    private static String describe(Object obj) {
        if (obj == null)
            return "null";
        if (obj instanceof char[]) {
            return "char[]{" + Arrays.toString((char[]) obj) + "}";
        }
        return obj.toString();
    }

    @Test
    void convert2char_NullInput_ReturnsLogicalZero() {
        // GIVEN a null argument
        Object input = null;
        // WHEN the static conversion method is invoked
        char result = Converter.convert2char(input);
        // THEN the logical zero character (Unicode code point 0) is returned
        assertEquals('\0', result, "convert2char(null) should return the logical zero character");
        // No interaction with the mock should have occurred because the method returns early.
        verifyNoInteractions(mockInstance);
    }

    @Test
    void convert2char_DelegatesToInstanceConvert() {
        // GIVEN a non‑null argument and a mock that returns a known character
        String input = "example";
        char expected = 'Z';
        when(mockInstance.convert(input, char.class)).thenReturn(expected);
        // WHEN the static conversion method is called
        char actual = Converter.convert2char(input);
        // THEN the result matches the mock's return value
        assertEquals(expected, actual, "convert2char should return the value provided by instance.convert");
        // AND the instance.convert method was invoked exactly once with the correct parameters
        verify(mockInstance, times(1)).convert(input, char.class);
    }

//     @ParameterizedTest(name = "[{index}] convert2char({0}) => ''{1}''")
//     @MethodSource("successfulConversionProvider")
//     void convert2char_SuccessfulConversions(Object input, char expected) {
//         // Use the real Converter instance for actual conversion logic.
//         Converter.instance = originalInstance;
//         char actual = Converter.convert2char(input);
//         assertEquals(expected, actual, () -> String.format("Expected convert2char(%s) to be '%c' but was '%c'", describe(input), expected, actual));
//     }

//     @ParameterizedTest(name = "[{index}] convert2char({0}) throws ConversionException")
//     @MethodSource("exceptionConversionProvider")
//     void convert2char_ConversionExceptions(Object input) {
//         // Use the real Converter instance to trigger the real conversion logic.
//         Converter.instance = originalInstance;
//         // the concrete type is ConversionException, which extends RuntimeException
//         assertThrows(RuntimeException.class, () -> Converter.convert2char(input), () -> "Expected convert2char(" + describe(input) + ") to throw a conversion exception");
//     }
}