package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.YEAR;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class YearConversions_toLong_Test {

    /**
     * Real converter used for integration‑style checks.
     */
    private Converter realConverter;

    /**
     * Mocked converter used to verify delegation behaviour.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Simple placeholder used to trigger custom converter handling.
     */
    private static class CustomObject {
        // No fields – just a distinct type.
    }

    /**
     * Represents a type that YearConversions does not know how to handle.
     */
    private static class UnsupportedType {
        // No fields – just a distinct type.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options.
        // The Converter class requires a ConverterOptions instance.
//         realConverter = new Converter(new ConverterOptions());
        // Initialise mocks (MockitoExtension already does this, but explicit init is safe).
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies all test cases defined in the JSON matrix.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>source object (may be null)</li>
     *   <li>a {@link Converter} supplier – {@code null} means use the realConverter</li>
     *   <li>expected outcome – either a {@link Long} value or an {@link Class} of the expected exception</li>
     *   <li>description – used only for readability in the test name</li>
     * </ul>
     */
    static Stream<Arguments> toLongTestCases() {
        // Helper lambdas for custom converters
        Converter mockReturning555 = mock(Converter.class);
        when(mockReturning555.convert(any(), eq(Integer.class))).thenReturn(555);
        Converter mockReturning777 = mock(Converter.class);
        when(mockReturning777.convert(any(), eq(Integer.class))).thenReturn(777);
        // This mock returns a non‑numeric String.  The cast is unchecked but compiles.
        @SuppressWarnings("unchecked")
        Converter mockReturningString = mock(Converter.class);
        when(mockReturningString.convert(any(), eq(Integer.class))).thenReturn((Integer) (Object) "notANumber");
        Converter mockThrowingRuntime = mock(Converter.class);
        when(mockThrowingRuntime.convert(any(), eq(Integer.class))).thenThrow(new RuntimeException("boom"));
        return Stream.of(// Integer
        Arguments.of(Integer.valueOf(42), null, 42L, "Convert a plain Integer"), // Long that fits in int
        Arguments.of(Long.valueOf(123L), null, 123L, "Convert a Long instance (fits in int)"), // Double truncation
        Arguments.of(Double.valueOf(45.9), null, 45L, "Convert a Double (truncates)"), // Numeric String
        Arguments.of("99", null, 99L, "Convert a numeric String"), // Non‑numeric String -> NumberFormatException
        Arguments.of("abc", null, NumberFormatException.class, "Non‑numeric String"), // Null source -> NullPointerException (as per JSON expectation)
        Arguments.of(null, null, NullPointerException.class, "Null source object"), // Year instance
        Arguments.of(Year.of(2023), null, 2023L, "Convert a java.time.Year instance"), // Map with YEAR key as Integer
        Arguments.of(Map.of(YEAR, Integer.valueOf(2000)), null, 2000L, "Map containing YEAR key with Integer"), // Boolean TRUE -> 1
        Arguments.of(Boolean.TRUE, null, 1L, "Boolean true maps to 1"), // AtomicInteger
        Arguments.of(new AtomicInteger(7), null, 7L, "AtomicInteger unwrapped"), // Custom object with custom converter returning 555
        Arguments.of(new CustomObject(), mockReturning555, 555L, "Custom object handled by supplied converter"), // Unsupported type without converter -> IllegalArgumentException
        Arguments.of(new UnsupportedType(), null, IllegalArgumentException.class, "Unsupported type without converter"), // Boolean FALSE -> 0
        Arguments.of(Boolean.FALSE, null, 0L, "Boolean false maps to 0"), // AtomicLong
        Arguments.of(new AtomicLong(12345L), null, 12345L, "AtomicLong unwrapped"), // AtomicBoolean TRUE -> 1
        Arguments.of(new AtomicBoolean(true), null, 1L, "AtomicBoolean true maps to 1"), // AtomicBoolean FALSE -> 0
        Arguments.of(new AtomicBoolean(false), null, 0L, "AtomicBoolean false maps to 0"), // BigDecimal truncation
        Arguments.of(new BigDecimal("9876.543"), null, 9876L, "BigDecimal truncated"), // BigInteger within long range
        Arguments.of(new BigInteger("5555555555555555555"), null, 5555555555555555555L, "BigInteger fits in long"), // Short
        Arguments.of(Short.valueOf((short) 12), null, 12L, "Short widened"), // Byte negative
        Arguments.of(Byte.valueOf((byte) -5), null, -5L, "Byte negative value"), // Float truncation
        Arguments.of(Float.valueOf(3.9f), null, 3L, "Float truncated"), // String with whitespace
        Arguments.of("  42 ", null, 42L, "String with surrounding whitespace"), // String with plus sign
        Arguments.of("+17", null, 17L, "String with explicit plus sign"), // String with minus sign
        Arguments.of("-8", null, -8L, "String with minus sign"), // Year negative (BCE)
        Arguments.of(Year.of(-44), null, -44L, "Year instance representing BCE"), // Map YEAR key with numeric String
        Arguments.of(Map.of(YEAR, "2020"), null, 2020L, "Map YEAR key with numeric String"), // Map without YEAR key, custom converter returns 777
        Arguments.of(Map.of("other", Integer.valueOf(99)), mockReturning777, 777L, "Map lacks YEAR key, custom converter used"), // Map YEAR key with null value -> NullPointerException
        Arguments.of(Map.of(YEAR, null), null, NullPointerException.class, "Map YEAR key with null value"), // Custom object, custom converter returns non‑numeric String -> NumberFormatException
        Arguments.of(new CustomObject(), mockReturningString, NumberFormatException.class, "Custom converter returns non‑numeric String"), // Long larger than Integer.MAX_VALUE -> ArithmeticException
        Arguments.of(Long.valueOf(3000000000L), null, ArithmeticException.class, "Long larger than int range"), // BigInteger exceeding int range -> ArithmeticException
        Arguments.of(new BigInteger("2147483648"), null, ArithmeticException.class, "BigInteger exceeds int range"), // Map YEAR key with non‑numeric String -> NumberFormatException
        Arguments.of(Map.of(YEAR, "notANumber"), null, NumberFormatException.class, "Map YEAR key non‑numeric String"), // Map YEAR key with Boolean -> IllegalArgumentException
        Arguments.of(Map.of(YEAR, Boolean.TRUE), null, IllegalArgumentException.class, "Map YEAR key with unsupported Boolean"), // Custom object, converter throws RuntimeException -> RuntimeException
        Arguments.of(new CustomObject(), mockThrowingRuntime, RuntimeException.class, "Converter throws RuntimeException"), // Double.NaN -> NumberFormatException
        Arguments.of(Double.NaN, null, NumberFormatException.class, "NaN cannot be converted"), // Float.POSITIVE_INFINITY -> NumberFormatException
        Arguments.of(Float.POSITIVE_INFINITY, null, NumberFormatException.class, "Infinite float cannot be converted"), // Empty map without YEAR key and no converter -> IllegalArgumentException
        Arguments.of(Map.of(), null, IllegalArgumentException.class, "Empty map with no converter"));
    }

    @Test
    void toLong_givenYear_returnsYearValue() {
        Year year = Year.of(2023);
        long result = YearConversions.toLong(year, realConverter);
        assertEquals(2023L, result, "Year should be converted to its numeric value");
    }

    @Test
    void toLong_givenInteger_returnsSameValue() {
        Integer value = 42;
        long result = YearConversions.toLong(value, realConverter);
        assertEquals(42L, result);
    }

    @Test
    void toLong_givenStringNumeric_returnsParsedLong() {
        String numeric = "12345";
        long result = YearConversions.toLong(numeric, realConverter);
        assertEquals(12345L, result);
    }

    @Test
    void toLong_givenNull_returnsZero() {
        long result = YearConversions.toLong(null, realConverter);
        assertEquals(0L, result, "Null should be converted to 0 for primitive long");
    }

    @Test
    void toLong_delegatesToConverter_whenMocked() {
        // Arrange: mock the converter to return a specific Integer when asked to convert.
        when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(99);
        // Act: invoke the method under test.
        long result = YearConversions.toLong("any input", mockConverter);
        // Assert: the result matches the mocked conversion and the converter was called correctly.
        assertEquals(99L, result);
        verify(mockConverter, times(1)).convert(any(), eq(Integer.class));
    }

    /**
     * Parameterised test that executes every case from {@link #toLongTestCases()}.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("toLongTestCases")
    void toLong_parameterised(Object from, Converter suppliedConverter, Object expected, String description) {
        Converter converterToUse = suppliedConverter != null ? suppliedConverter : realConverter;
        if (expected instanceof Class) {
            // Expected an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable thrown = assertThrows(exClass, () -> YearConversions.toLong(from, converterToUse), "Expected " + exClass.getSimpleName() + " for case: " + description);
            // For NumberFormatException and IllegalArgumentException we don't need further checks.
        } else {
            // Expected a long value
            long expectedLong = (Long) expected;
            long actual = YearConversions.toLong(from, converterToUse);
            assertEquals(expectedLong, actual, "Incorrect conversion result for case: " + description);
        }
    }
}