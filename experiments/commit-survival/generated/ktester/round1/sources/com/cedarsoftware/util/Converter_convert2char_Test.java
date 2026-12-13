package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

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
//         originalInstance = com.cedarsoftware.util.Converter.instance;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for every test and inject it into the static field.
//         mockInstance = mock(com.cedarsoftware.util.convert.Converter.class);
//         com.cedarsoftware.util.Converter.instance = mockInstance;
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original instance after each test to avoid side‑effects on other tests.
//         com.cedarsoftware.util.Converter.instance = originalInstance;
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return // String inputs
//         Stream.// String inputs
//         of(// Numeric inputs
//         Arguments.of("A", 'A'), // Numeric inputs
//         Arguments.of("Z", 'Z'), // int 65 -> 'A'
//         // int 97 -> 'a'
//         // zero -> null char
//         // max char value
//         Arguments.of(65, 'A'), // -1 cast to char yields 0xFFFF
//         Arguments.of(97, 'a'), // double without fraction
//         Arguments.of(0, '\0'), // double with fraction (truncated)
//         Arguments.of(65535, '\uffff'), // large int reduced modulo 65536
//         Arguments.of(-1, '\uffff'), // Character inputs (wrapped as Character objects)
//         Arguments.of(66.0, 'B'), // Boundary char values (already Character objects)
//         Arguments.of(66.9, 'B'), // Boundary char values (already Character objects)
//         Arguments.of(1234567890, '\u2d2c'), // Boundary char values (already Character objects)
//         Arguments.of(Character.valueOf('Z'), 'Z'), Arguments.of(Character.valueOf('☃'), '☃'), Arguments.of(Character.valueOf('\0'), '\0'), Arguments.of(Character.valueOf('\uffff'), '\uffff'));
//     }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         return // Empty / multi‑character strings
//         Stream.// Empty / multi‑character strings
//         of(// Unsupported primitive wrapper types
//         Arguments.of("", null), // Unsupported primitive wrapper types
//         Arguments.of("AB", null), // Date / time types
//         Arguments.of(Boolean.TRUE, null), // Date / time types
//         Arguments.of(new HashMap<>(), null), // Date / time types
//         Arguments.of(List.of(1, 2, 3), null), // Big numbers
//         Arguments.of(new Date(), null), // Big numbers
//         Arguments.of(Timestamp.valueOf("2023-01-01 00:00:00"), null), // Atomic wrappers
//         Arguments.of(new BigDecimal("12345.6789"), null), // Atomic wrappers
//         Arguments.of(new BigInteger("9876543210"), null), // Arrays and miscellaneous types
//         Arguments.of(new AtomicBoolean(true), null), // Arrays and miscellaneous types
//         Arguments.of(new AtomicInteger(65), null), // Arrays and miscellaneous types
//         Arguments.of(new AtomicLong(66L), null), // Special floating‑point values
//         Arguments.of(new char[] { 'A', 'B' }, null), // Special floating‑point values
//         Arguments.of(new StringBuilder("C"), null), // Special floating‑point values
//         Arguments.of(new CustomType(), null), Arguments.of(Double.NaN, null), Arguments.of(Double.POSITIVE_INFINITY, null), Arguments.of(Double.NEGATIVE_INFINITY, null));
//     }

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
        // GIVEN a non‑null argument of a type that is not directly handled by convert2char
        CustomType input = new CustomType();
        char expected = 'Z';
        when(mockInstance.convert(eq(input), eq(char.class))).thenReturn(expected);
        // WHEN the static conversion method is called
        char actual = Converter.convert2char(input);
        // THEN the result matches the mock's return value
        assertEquals(expected, actual, "convert2char should return the value provided by instance.convert");
        // AND the instance.convert method was invoked exactly once with the correct parameters
        verify(mockInstance, times(1)).convert(eq(input), eq(char.class));
    }
}