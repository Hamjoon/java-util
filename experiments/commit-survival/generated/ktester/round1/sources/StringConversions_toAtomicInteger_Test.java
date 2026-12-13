package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicInteger_Test {

    @Mock
    Converter // Mockito will create a mock instance for each test
    mockConverter;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock to avoid cross‑test interference
        reset(mockConverter);
    }

    /**
     * Supplies a {@link Stream} of {@link Arguments} representing every test case
     * from the JSON matrix.  The data is expressed directly in Java to avoid
     * external file dependencies.
     *
     * @return stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(/* ------------------- Valid conversions ------------------- */
        Arguments.of("Direct Integer input should be wrapped unchanged.", 42, 42, null), Arguments.of("String containing a valid integer should be parsed and wrapped.", "123", 123, null), Arguments.of("String with whitespace and a negative number should be trimmed, parsed and wrapped.", " -7 ", -7, null), Arguments.of("Floating‑point number should be converted by truncating the fractional part.", 5.9, 5, null), Arguments.of("Null source should be treated as zero.", null, null, null), /* ---------------- Edge numeric conversions --------------- */
        Arguments.of("Maximum int value should be wrapped without overflow.", Integer.MAX_VALUE, Integer.MAX_VALUE, null), Arguments.of("Minimum int value should be wrapped without underflow.", Integer.MIN_VALUE, Integer.MIN_VALUE, null), Arguments.of("Long value exceeding Integer.MAX_VALUE should overflow according to Java's int cast semantics.", 2147483648L, (int) 2147483648L, null), Arguments.of("Long value below Integer.MIN_VALUE should underflow according to Java's int cast semantics.", -2147483649L, (int) -2147483649L, null), Arguments.of("Very large long value should be truncated to the low 32 bits, matching Java's int conversion.", 1234567890123456789L, (int) 1234567890123456789L, null), Arguments.of("Floating‑point number should be truncated toward zero.", 3.999, 3, null), Arguments.of("Negative floating‑point number should be truncated toward zero.", -2.1, -2, null), /* ---------------- Special type conversions ---------------- */
        Arguments.of("Boolean true should be converted to integer 1.", true, 1, null), Arguments.of("Boolean false should be converted to integer 0.", false, 0, null), Arguments.of("Single‑character string should be interpreted as its Unicode code point.", "A", (int) 'A', null), Arguments.of("Zero as a double should result in AtomicInteger zero.", 0.0, 0, null), Arguments.of("Zero as a float should result in AtomicInteger zero.", 0.0f, 0, null), Arguments.of("BigInteger larger than int range should be reduced to low 32 bits, matching intValue() behavior.", new BigInteger("12345678901234567890"), new BigInteger("12345678901234567890").intValue(), null), Arguments.of("BigDecimal should be truncated toward zero when converting to int.", new BigDecimal("12345.67"), new BigDecimal("12345.67").intValue(), null), /* ------------------- Invalid conversions ----------------- */
        Arguments.of("Non‑numeric string should cause NumberFormatException.", "not-a-number", null, NumberFormatException.class), Arguments.of("Empty string should cause NumberFormatException.", "", null, NumberFormatException.class), Arguments.of("String containing only whitespace should cause NumberFormatException.", "   ", null, NumberFormatException.class), Arguments.of("Hexadecimal notation is not accepted by default parsing and should throw NumberFormatException.", "0xFF", null, NumberFormatException.class), Arguments.of("String representing a floating‑point number should not be parsed as int and should raise NumberFormatException.", "123.45", null, NumberFormatException.class), /* --------------- Unsupported type conversions ------------ */
        Arguments.of("Passing an arbitrary Object should trigger ClassCastException as no conversion rule exists.", new Object(), null, ClassCastException.class), Arguments.of("Passing a List (ArrayList) is not supported for integer conversion and should raise ClassCastException.", new ArrayList<>(), null, ClassCastException.class), /* ------- Invalid numeric values (NaN / Infinity) ------- */
        Arguments.of("Double.NaN cannot be represented as an integer; conversion should throw IllegalArgumentException.", Double.NaN, null, IllegalArgumentException.class), Arguments.of("Double.POSITIVE_INFINITY is not a finite number; conversion should throw IllegalArgumentException.", Double.POSITIVE_INFINITY, null, IllegalArgumentException.class), Arguments.of("Double.NEGATIVE_INFINITY is not a finite number; conversion should throw IllegalArgumentException.", Double.NEGATIVE_INFINITY, null, IllegalArgumentException.class), Arguments.of("Float.NaN cannot be represented as an integer; conversion should throw IllegalArgumentException.", Float.NaN, null, IllegalArgumentException.class), Arguments.of("Float.POSITIVE_INFINITY is not a finite number; conversion should throw IllegalArgumentException.", Float.POSITIVE_INFINITY, null, IllegalArgumentException.class), /* ----------- Malformed CharSequence conversions --------- */
        Arguments.of("CharBuffer containing non‑numeric characters should cause NumberFormatException.", CharBuffer.wrap("abc"), null, NumberFormatException.class), Arguments.of("Empty StringBuilder (as CharSequence) should be treated like an empty string and raise NumberFormatException.", new StringBuilder(), null, NumberFormatException.class));
    }

    /**
     * Verify that a numeric {@link String} is correctly converted to an {@link AtomicInteger}
     * when the {@link Converter} returns the expected {@code Integer} value.
     */
    @Test
    void toAtomicInteger_fromStringNumber_returnsCorrectAtomicInteger() {
        // GIVEN
        String source = "123";
        when(mockConverter.convert(eq(source), eq(Integer.class))).thenReturn(123);
        // WHEN
        AtomicInteger result = StringConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicInteger should not be null");
        assertEquals(123, result.get(), "AtomicInteger should contain the converted int value");
        verify(mockConverter, times(1)).convert(eq(source), eq(Integer.class));
    }

    /**
     * Verify that an {@link Integer} source value is passed through unchanged.
     */
    @Test
    void toAtomicInteger_fromInteger_returnsSameValue() {
        // GIVEN
        Integer source = 42;
        when(mockConverter.convert(eq(source), eq(Integer.class))).thenReturn(42);
        // WHEN
        AtomicInteger result = StringConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(42, result.get());
        verify(mockConverter, times(1)).convert(eq(source), eq(Integer.class));
    }

    /**
     * Verify the behaviour when the {@link Converter} returns {@code null}.
     * The {@code toInt} helper treats a {@code null} conversion result as {@code 0},
     * so the resulting {@link AtomicInteger} should contain {@code 0}.
     */
    @Test
    void toAtomicInteger_converterReturnsNull_resultsInZero() {
        // GIVEN
        String source = "not-a-number";
        when(mockConverter.convert(eq(source), eq(Integer.class))).thenReturn(null);
        // WHEN
        AtomicInteger result = StringConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.get(), "When conversion yields null, AtomicInteger should default to 0");
        verify(mockConverter, times(1)).convert(eq(source), eq(Integer.class));
    }

    /**
     * Parameterized test that drives the {@link StringConversions#toAtomicInteger(Object, Converter)}
     * method with every scenario described in the supplied JSON test matrix.
     *
     * @param description      Human‑readable description of the test case (used as test name)
     * @param from             Input value passed to {@code toAtomicInteger}
     * @param expectedInt      Expected integer value returned by the mocked {@code Converter}
     *                         (null means the mock returns {@code null} → wrapper should yield 0)
     * @param expectedException Expected exception type thrown by the mocked {@code Converter}
     *                         (null means no exception is expected)
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestCases")
    void toAtomicInteger_parameterized(String description, Object from, Integer expectedInt, Class<? extends Throwable> expectedException) {
        // -----------------------------------------------------------------
        // Arrange – configure the mock according to the expectation
        // -----------------------------------------------------------------
        if (expectedException != null) {
            // Mock the converter to throw the required exception
            when(mockConverter.convert(eq(from), eq(Integer.class))).thenThrow(expectedException);
        } else {
            // Normal path – mock returns the expected integer (or null)
            when(mockConverter.convert(eq(from), eq(Integer.class))).thenReturn(expectedInt);
        }
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expectedException != null) {
            // The wrapper should propagate the exception from the converter
            assertThrows(expectedException, () -> StringConversions.toAtomicInteger(from, mockConverter), description);
        } else {
            AtomicInteger result = StringConversions.toAtomicInteger(from, mockConverter);
            assertNotNull(result, description);
            int expectedValue = (expectedInt == null) ? 0 : expectedInt.intValue();
            assertEquals(expectedValue, result.get(), description);
        }
        // Verify that the converter was invoked exactly once
        verify(mockConverter, times(1)).convert(eq(from), eq(Integer.class));
        // Reset mock for the next iteration
        reset(mockConverter);
    }
}
