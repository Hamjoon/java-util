package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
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
import java.util.*;
import java.util.concurrent.atomic.*;
// import com.cedarsoftware.util.convert.ConversionException;

// exception thrown by the internal converter
@ExtendWith(MockitoExtension.class)
class Converter_convert2double_Test {

    /**
     * Holds the original singleton instance so we can restore it after the suite runs.
     */
    private static Converter originalInstance;

    /**
     * Mock that will replace the singleton during each test.
     */
    private Converter mockInstance;

    @BeforeAll
    static void setupBeforeAll() {
        // Save the real instance once for later restoration.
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
        // Clear any stubbing/interaction history on the mock to keep tests isolated.
        clearInvocations(mockInstance);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original singleton so other test suites are not affected.
//         Converter.instance = originalInstance;
    }

    private static List<Arguments> successfulConversionProvider() {
        return List.of(// primitive numbers
        Arguments.of("int primitive 42 → 42.0", 42, 42.0), Arguments.of("float primitive 3.14 → 3.14", 3.14f, 3.14), Arguments.of("short primitive 7 → 7.0", (short) 7, 7.0), Arguments.of("byte primitive 2 → 2.0", (byte) 2, 2.0), Arguments.of("long primitive 123456789 → 123456789.0", 123456789L, 123456789.0), // wrapper numbers
        Arguments.of("Integer wrapper 10 → 10.0", Integer.valueOf(10), 10.0), Arguments.of("Double wrapper -5.5 → -5.5", Double.valueOf(-5.5), -5.5), Arguments.of("Float wrapper 2.5 → 2.5", Float.valueOf(2.5f), 2.5), Arguments.of("Long wrapper 100 → 100.0", Long.valueOf(100L), 100.0), Arguments.of("Short wrapper 4 → 4.0", Short.valueOf((short) 4), 4.0), Arguments.of("Byte wrapper 1 → 1.0", Byte.valueOf((byte) 1), 1.0), // BigDecimal / BigInteger created from strings
        Arguments.of("BigDecimal \"123.456\" → 123.456", new BigDecimal("123.456"), 123.456), Arguments.of("BigInteger \"987654321\" → 987654321.0", new BigInteger("987654321"), 987654321.0), // string representations
        Arguments.of("String \"0\" → 0.0", "0", 0.0), Arguments.of("String \"123.45\" → 123.45", "123.45", 123.45), Arguments.of("String \"-99.99\" → -99.99", "-99.99", -99.99), Arguments.of("String \"1e3\" → 1000.0", "1e3", 1000.0), Arguments.of("String \"   42  \" → 42.0 (trimmed)", "   42  ", 42.0), // boolean handling
        Arguments.of("Boolean true → 1.0", Boolean.TRUE, 1.0), Arguments.of("Boolean false → 0.0", Boolean.FALSE, 0.0), // atomic types
        Arguments.of("AtomicInteger(7) → 7.0", new AtomicInteger(7), 7.0), Arguments.of("AtomicLong(123) → 123.0", new AtomicLong(123L), 123.0), Arguments.of("AtomicBoolean(true) → 1.0", new AtomicBoolean(true), 1.0));
    }

    private static List<Arguments> exceptionConversionProvider() {
        return List.of(// unsupported arbitrary object
        Arguments.of("Unsupported plain Object", new Object()), // malformed numeric strings
        Arguments.of("Non‑numeric string \"abc\"", "abc"), Arguments.of("Empty string \"\"", ""), Arguments.of("Whitespace only string \"   \"", "   "), Arguments.of("Incorrect scientific notation \"1e\"", "1e"), // unsupported collection / array types
        Arguments.of("List<Integer> [1,2,3]", List.of(1, 2, 3)), Arguments.of("int[] {4,5,6}", new int[] { 4, 5, 6 }), Arguments.of("Set<Integer> {7,8}", Set.of(7, 8)));
    }

    @Test
    void convert2double_NullInput_ReturnsZero() {
        // GIVEN – nothing to set up; the method should handle a null argument directly.
        // WHEN
        double result = Converter.convert2double(null);
        // THEN
        assertEquals(CommonValues.DOUBLE_ZERO, result, "convert2double(null) should return the logical zero for double");
        // No interaction with the mocked instance should have occurred.
        verifyNoInteractions(mockInstance);
    }

    @Test
    void convert2double_NonNullInput_DelegatesToInstance() {
        // GIVEN
        Object input = "123.45";
        double expected = 123.45;
        when(mockInstance.convert(input, double.class)).thenReturn(expected);
        // WHEN
        double result = Converter.convert2double(input);
        // THEN
        assertEquals(expected, result, "convert2double should return the value supplied by the Converter instance");
        verify(mockInstance, times(1)).convert(input, double.class);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulConversionProvider")
    void convert2double_SuccessfulConversions(String description, Object input, double expected) {
        // GIVEN
        when(mockInstance.convert(input, double.class)).thenReturn(expected);
        // WHEN
        double result = Converter.convert2double(input);
        // THEN
        assertEquals(expected, result, () -> "Failed for case: " + description);
        verify(mockInstance, times(1)).convert(input, double.class);
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionConversionProvider")
//     void convert2double_ConversionException(String description, Object input) {
//         // GIVEN – the mock will throw a ConversionException for this input.
//         when(mockInstance.convert(input, double.class)).thenThrow(new ConversionException("Unsupported conversion for test case"));
//         // WHEN / THEN
//         assertThrows(ConversionException.class, () -> Converter.convert2double(input), () -> "Expected ConversionException for case: " + description);
//         verify(mockInstance, times(1)).convert(input, double.class);
//     }
}