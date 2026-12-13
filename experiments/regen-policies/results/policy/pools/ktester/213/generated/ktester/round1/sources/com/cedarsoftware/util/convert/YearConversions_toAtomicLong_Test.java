package com.cedarsoftware.util.convert;

import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.*;

@ExtendWith(MockitoExtension.class)
class YearConversions_toAtomicLong_Test {

    /**
     * Converter used for all tests – real implementation, not a mock.
     */
    private static Converter converter;

    /**
     * Converter used for the majority of tests – real implementation, not a mock.
     */
    private static Converter defaultConverter;

    /**
     * Mock converters for exceptional scenarios.
     */
    @Mock
    private Converter // throws ConversionException
    exceptionThrowingConverter;

    @Mock
    private Converter // returns null for int conversion
    nullReturningConverter;

    @Mock
    private Converter // throws IllegalStateException
    runtimeExceptionThrowingConverter;

    /**
     * Simple concrete subclass of the abstract {@code ConverterOptions}.
     */
//     private static class DummyConverterOptions extends ConverterOptions {
        // No additional behaviour required for the tests.
    }

    /**
     * Minimal {@code ConversionException} used only for the test suite.
     */
    @SuppressWarnings("serial")
    private static class ConversionException extends RuntimeException {

        ConversionException(String message) {
            super(message);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The library’s {@code Converter} can be constructed with a concrete
        // {@code ConverterOptions} implementation.
//         defaultConverter = new Converter(new DummyConverterOptions());
        converter = defaultConverter;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Configure mock behaviours that are common across tests.
        when(exceptionThrowingConverter.convert(any(), eq(Integer.class))).thenThrow(new ConversionException("forced conversion exception"));
        when(nullReturningConverter.convert(any(), eq(Integer.class))).thenReturn(null);
        when(runtimeExceptionThrowingConverter.convert(any(), eq(Integer.class))).thenThrow(new IllegalStateException("runtime failure"));
    }

    @AfterAll
    static void teardownAfterAll() {
        defaultConverter = null;
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                Arguments.of(null, 0L),
                Arguments.of(42, 42L),
                Arguments.of(Long.valueOf(123L), 123L),
                Arguments.of(Year.of(1999), 1999L),
                Arguments.of("2025", 2025L),
                Arguments.of(mapOf("year", 2010), 2010L),
                Arguments.of(mapOf("year", "1995"), 1995L),
                Arguments.of(new BigDecimal("777"), 777L),
                Arguments.of(new BigInteger("555"), 555L),
                Arguments.of(Boolean.TRUE, 1L),
                Arguments.of(Boolean.FALSE, 0L),
                Arguments.of(new AtomicInteger(567), 567L),
                Arguments.of(new AtomicLong(890L), 890L),
                Arguments.of(new AtomicBoolean(true), 1L),
                Arguments.of("   2023  ", 2023L),
                Arguments.of("+2024", 2024L),
                Arguments.of("-2024", -2024L),
                Arguments.of(Integer.MAX_VALUE, (long) Integer.MAX_VALUE),
                Arguments.of(Integer.MIN_VALUE, (long) Integer.MIN_VALUE)
        );
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(
                Arguments.of("2023abc", NumberFormatException.class),
                Arguments.of("", NumberFormatException.class),
                Arguments.of("   ", NumberFormatException.class),
                Arguments.of(new Object(), NumberFormatException.class),
                Arguments.of(Double.valueOf(12.34), NumberFormatException.class),
                Arguments.of(Float.valueOf(5.0f), NumberFormatException.class),
                Arguments.of(new BigDecimal("123.456"), ArithmeticException.class),
                Arguments.of(mapOf("year", "abc"), NumberFormatException.class),
                Arguments.of(mapOf("year", null), NullPointerException.class),
                Arguments.of(Character.valueOf('7'), NumberFormatException.class)
        );
    }

    /**
     * Convenience factory for small maps used in tests.
     */
    private static Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    @Test
    void toAtomicLong_fromYear_returnsAtomicLongWithYearValue() {
        Year year = Year.of(1999);
        AtomicLong result = YearConversions.toAtomicLong(year, converter);
        assertNotNull(result, "Result should not be null");
        assertEquals(1999L, result.get(), "AtomicLong should contain the year value");
    }

    @Test
    void toAtomicLong_fromNull_returnsAtomicLongWithZero() {
        Object from = null;
        AtomicLong result = YearConversions.toAtomicLong(from, converter);
        assertNotNull(result, "Result should not be null even for null input");
        assertEquals(0L, result.get(), "AtomicLong should be zero when source is null");
    }

    @Test
    void toAtomicLong_fromInteger_returnsAtomicLongWithSameValue() {
        Integer number = 42;
        AtomicLong result = YearConversions.toAtomicLong(number, converter);
        assertNotNull(result);
        assertEquals(42L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber_returnsAtomicLongWithParsedValue() {
        String numberStr = "12345";
        AtomicLong result = YearConversions.toAtomicLong(numberStr, converter);
        assertNotNull(result);
        assertEquals(12345L, result.get());
    }

    @ParameterizedTest(name = "{index} => from={0}, expected={1}")
    @MethodSource("validConversionProvider")
    void toAtomicLong_validConversions(Object from, long expected) {
        AtomicLong result = YearConversions.toAtomicLong(from, defaultConverter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicLong value mismatch for input: " + from);
    }

    @ParameterizedTest(name = "{index} => from={0}, expectedException={1}")
    @MethodSource("invalidConversionProvider")
    void toAtomicLong_invalidConversions(Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> YearConversions.toAtomicLong(from, defaultConverter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }

    @Test
    void toAtomicLong_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicLong("123", null), "Passing a null Converter should result in NullPointerException");
    }

    @Test
    void toAtomicLong_converterThrowsConversionException_propagates() {
        assertThrows(ConversionException.class, () -> YearConversions.toAtomicLong("custom", exceptionThrowingConverter), "ConversionException from custom converter must propagate");
    }

    @Test
    void toAtomicLong_converterReturnsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> YearConversions.toAtomicLong("123", nullReturningConverter), "Converter returning null for int conversion should cause NPE when constructing AtomicLong");
    }

    @Test
    void toAtomicLong_converterThrowsRuntimeException_propagatesAsIllegalStateException() {
        assertThrows(IllegalStateException.class, () -> YearConversions.toAtomicLong("any", runtimeExceptionThrowingConverter), "Runtime exception from converter must propagate unchanged");
    }
}