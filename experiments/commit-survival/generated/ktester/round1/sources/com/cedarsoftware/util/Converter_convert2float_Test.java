package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converter_convert2float_Test {

    /**
     * Holds the original {@code Converter.instance} so we can restore it later.
     */
    private static Converter originalInstance;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the real singleton instance.
//         originalInstance = Converter.instance;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Replace the singleton with a Mockito mock for each test.
        Converter.instance = mock(com.cedarsoftware.util.convert.Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to a clean state (optional, Mockito does it automatically on next mock creation).
        Mockito.reset(Converter.instance);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the real singleton instance for the rest of the test suite.
//         Converter.instance = originalInstance;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Integer → float
        Arguments.of(42, 42.0f, "Convert Integer 42 to float 42.0f"), // String numeric → float
        Arguments.of("3.14", 3.14f, "Convert numeric String \"3.14\" to float"), // Double → float (loss of precision possible)
        Arguments.of(2.718, 2.718f, "Convert Double 2.718 to float"), // BigDecimal → float
        Arguments.of(new BigDecimal("123.456"), 123.456f, "Convert BigDecimal \"123.456\" to float"), // Boolean true → 1.0f
        Arguments.of(Boolean.TRUE, 1.0f, "Convert Boolean true to float 1.0f"), // Boolean false → 0.0f
        Arguments.of(Boolean.FALSE, 0.0f, "Convert Boolean false to float 0.0f"), // Float instance → same value
        Arguments.of(3.14f, 3.14f, "Convert Float instance 3.14f to primitive float"), // Byte → float
        Arguments.of((byte) 7, 7.0f, "Convert Byte 7 to float 7.0f"), // Short (negative) → float
        Arguments.of((short) -5, -5.0f, "Convert Short -5 to float -5.0f"), // Long exceeding float precision
        Arguments.of(1234567890123L, 1.2345679E12f, "Convert large Long to float (precision loss)"), // BigInteger large value
        Arguments.of(new BigInteger("12345678901234567890"), 1.2345679E19f, "Convert large BigInteger to float approximation"), // AtomicInteger → float
        Arguments.of(new AtomicInteger(10), 10.0f, "Convert AtomicInteger 10 to float"), // AtomicLong → float
        Arguments.of(new AtomicLong(123L), 123.0f, "Convert AtomicLong 123 to float"), // String with whitespace
        Arguments.of("  42.5  ", 42.5f, "Convert String with leading/trailing whitespace to float"), // Scientific notation string
        Arguments.of("1e3", 1000.0f, "Convert scientific‑notation String \"1e3\" to float"), // Negative numeric string
        Arguments.of("-12.34", -12.34f, "Convert negative numeric String \"-12.34\" to float"), // String with explicit plus sign
        Arguments.of("+5.0", 5.0f, "Convert String \"+5.0\" to float"), // Float.MAX_VALUE
        Arguments.of(Float.MAX_VALUE, Float.MAX_VALUE, "Convert Float.MAX_VALUE to float"), // Float.MIN_VALUE (smallest positive non‑zero)
        Arguments.of(Float.MIN_VALUE, Float.MIN_VALUE, "Convert Float.MIN_VALUE to float"), // Float.NaN
        Arguments.of(Float.NaN, Float.NaN, "Convert Float.NaN to float (should be NaN)"), // Float.POSITIVE_INFINITY
        Arguments.of(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, "Convert Float.POSITIVE_INFINITY to float (Infinity)"), // Float.NEGATIVE_INFINITY
        Arguments.of(Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, "Convert Float.NEGATIVE_INFINITY to float (-Infinity)"));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Empty string
        Arguments.of("", "Convert empty String – should throw IllegalArgumentException"), // Non‑numeric string
        Arguments.of("abc", "Convert non‑numeric String \"abc\" – should throw IllegalArgumentException"), // Arbitrary Object
        Arguments.of(new Object(), "Convert generic Object – should throw IllegalArgumentException"), // java.util.Date
        Arguments.of(new java.util.Date(), "Convert java.util.Date – unsupported, expect IllegalArgumentException"), // java.util.Calendar
        Arguments.of(java.util.Calendar.getInstance(), "Convert java.util.Calendar – unsupported, expect IllegalArgumentException"), // java.time.LocalDate
        Arguments.of(java.time.LocalDate.now(), "Convert java.time.LocalDate – unsupported, expect IllegalArgumentException"), // java.time.LocalDateTime
        Arguments.of(java.time.LocalDateTime.now(), "Convert java.time.LocalDateTime – unsupported, expect IllegalArgumentException"), // java.time.ZonedDateTime
        Arguments.of(java.time.ZonedDateTime.now(), "Convert java.time.ZonedDateTime – unsupported, expect IllegalArgumentException"), // java.sql.Timestamp
        Arguments.of(new java.sql.Timestamp(System.currentTimeMillis()), "Convert java.sql.Timestamp – unsupported, expect IllegalArgumentException"), // Map instance
        Arguments.of(java.util.Collections.emptyMap(), "Convert empty Map – unsupported, expect IllegalArgumentException"), // List instance
        Arguments.of(java.util.Collections.emptyList(), "Convert empty List – unsupported, expect IllegalArgumentException"));
    }

    @Test
    void convert2float_nullInput_returnsZero() {
        // GIVEN – a null argument (no mocking needed because the method returns early)
        // WHEN
        float result = Converter.convert2float(null);
        // THEN
        assertEquals(CommonValues.FLOAT_ZERO, result, "convert2float(null) should return the logical zero for float");
        // No interaction with the mock should have occurred.
        verifyNoInteractions(Converter.instance);
    }

    @Test
    void convert2float_nonNullInput_delegatesToInstance() {
        // GIVEN
        String source = "123.45";
        float expected = 123.45f;
        when(Converter.instance.convert(eq(source), eq(float.class))).thenReturn(expected);
        // WHEN
        float result = Converter.convert2float(source);
        // THEN
        assertEquals(expected, result, "convert2float should delegate to the instance.convert method and return its result");
        verify(Converter.instance, times(1)).convert(eq(source), eq(float.class));
    }

    @Test
    void convert2float_otherObjectType_delegatesCorrectly() {
        // GIVEN
        Integer source = 42;
        float expected = 42.0f;
        when(Converter.instance.convert(eq(source), eq(float.class))).thenReturn(expected);
        // WHEN
        float result = Converter.convert2float(source);
        // THEN
        assertEquals(expected, result, "convert2float should correctly forward non‑String objects to the instance");
        verify(Converter.instance, times(1)).convert(eq(source), eq(float.class));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void convert2float_validConversions(Object input, float expected, String description) {
        // GIVEN – mock the singleton to return the expected float
        when(Converter.instance.convert(eq(input), eq(float.class))).thenReturn(expected);
        // WHEN
        float result = Converter.convert2float(input);
        // THEN – compare with tolerance for values that may lose precision
        if (Float.isNaN(expected)) {
            assertTrue(Float.isNaN(result), description);
        } else if (Float.isInfinite(expected)) {
            assertEquals(expected, result, description);
        } else {
            // use a small delta to tolerate rounding errors
            assertEquals(expected, result, 0.000001f, description);
        }
        verify(Converter.instance, times(1)).convert(eq(input), eq(float.class));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidConversionProvider")
    void convert2float_invalidConversions(Object input, String description) {
        // GIVEN – mock the singleton to throw IllegalArgumentException for this input
        when(Converter.instance.convert(eq(input), eq(float.class))).thenThrow(new IllegalArgumentException("Cannot convert"));
        // WHEN / THEN – the static wrapper should propagate the exception
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2float(input), description);
        verify(Converter.instance, times(1)).convert(eq(input), eq(float.class));
    }
}