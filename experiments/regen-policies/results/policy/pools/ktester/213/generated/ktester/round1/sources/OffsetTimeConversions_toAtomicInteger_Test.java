package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDate;
import java.time.OffsetTime;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class OffsetTimeConversions_toAtomicInteger_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by most tests.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
        // initialise the second reference as well
        defaultConverter = converter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the pattern tidy.
        converter = null;
        defaultConverter = null;
    }

    static Stream<Arguments> conversionCases() {
        return Stream.of(// simple numeric Integer
        Arguments.of(42, defaultConverter, 42), // Long larger than Integer.MAX_VALUE – overflow according to Java narrowing conversion
        Arguments.of(1234567890123L, defaultConverter, (int) 1234567890123L), // String numeric
        Arguments.of("100", defaultConverter, 100), // Double – fractional part truncated
        Arguments.of(12.34, defaultConverter, 12), // Maximum int value
        Arguments.of(Integer.MAX_VALUE, defaultConverter, Integer.MAX_VALUE), // Minimum int value
        Arguments.of(Integer.MIN_VALUE, defaultConverter, Integer.MIN_VALUE), // Long.MAX_VALUE overflows to -1
        Arguments.of(Long.MAX_VALUE, defaultConverter, (int) Long.MAX_VALUE), // Long.MIN_VALUE overflows to Integer.MIN_VALUE
        Arguments.of(Long.MIN_VALUE, defaultConverter, (int) Long.MIN_VALUE), // String with surrounding whitespace
        Arguments.of("   42   ", defaultConverter, 42), // String with explicit plus sign
        Arguments.of("+58", defaultConverter, 58), // String with minus sign
        Arguments.of("-7", defaultConverter, -7), // BigDecimal with fractional part – truncated
        Arguments.of(new BigDecimal("123.99"), defaultConverter, 123), // AtomicInteger source
        Arguments.of(new AtomicInteger(77), defaultConverter, 77), // AtomicLong source – overflow handling
        Arguments.of(new AtomicLong(1234567890123L), defaultConverter, (int) 1234567890123L), // LocalDate → epoch day count (2023‑01‑01 = 19358)
        Arguments.of(LocalDate.of(2023, 1, 1), defaultConverter, 19358), // Custom converter that always returns 999L
        Arguments.of("anyObject", customConverterReturning999(), 999));
    }

    static Stream<Arguments> exceptionCases() {
        return Stream.of(// Null source – toLong throws NullPointerException
        Arguments.of(null, defaultConverter, NullPointerException.class), // Non‑numeric String
        Arguments.of("not-a-number", defaultConverter, NumberFormatException.class), // Empty string
        Arguments.of("", defaultConverter, NumberFormatException.class), // Hexadecimal string (unsupported)
        Arguments.of("0x10", defaultConverter, NumberFormatException.class), // String containing only whitespace
        Arguments.of("   ", defaultConverter, NumberFormatException.class), // BigInteger outside long range
        Arguments.of(new BigInteger("12345678901234567890"), defaultConverter, ArithmeticException.class), // OffsetTime – not convertible to long
        Arguments.of(OffsetTime.now(), defaultConverter, IllegalArgumentException.class), // Arbitrary object with null converter
        Arguments.of(new Object(), null, IllegalArgumentException.class), // Boolean value with null converter
        Arguments.of(Boolean.TRUE, null, IllegalArgumentException.class), // Double.NaN with null converter
        Arguments.of(Double.NaN, null, IllegalArgumentException.class), // Double.POSITIVE_INFINITY with null converter
        Arguments.of(Double.POSITIVE_INFINITY, null, IllegalArgumentException.class), // Array type
        Arguments.of(new int[] { 1, 2, 3 }, null, IllegalArgumentException.class), // Custom converter that throws RuntimeException
        Arguments.of(new Object(), exceptionThrowingConverter(), RuntimeException.class));
    }

    /**
     * Returns a mock {@link Converter} that always returns {@code 999L} for any conversion request.
     */
    private static Converter customConverterReturning999() {
        Converter mock = Mockito.mock(Converter.class);
        // The real Converter API is {@code <T> T convert(Object from, Class<T> toClass)}.
        // Stub any call that asks for a {@code Long} (or the primitive {@code long}) to return 999L.
        Mockito.when(mock.convert(any(), eq(Long.class))).thenReturn(999L);
        Mockito.when(mock.convert(any(), eq(long.class))).thenReturn(999L);
        // Any other conversion request returns null (won’t be used by the test).
        Mockito.when(mock.convert(any(), any())).thenReturn(null);
        return mock;
    }

    /**
     * Returns a mock {@link Converter} that throws a {@link RuntimeException} for any conversion request.
     */
    private static Converter exceptionThrowingConverter() {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), any())).thenThrow(new RuntimeException("forced exception"));
        return mock;
    }

    @Test
    void toAtomicInteger_givenInteger_returnsSameValue() {
        // GIVEN
        Integer source = 42;
        // WHEN
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(source, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the same int value as the source");
    }

    @Test
    void toAtomicInteger_givenStringNumber_returnsParsedValue() {
        // GIVEN
        String source = "123";
        // WHEN
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(123, result.get(), "String numeric value should be parsed to the corresponding int");
    }

    @Test
    void toAtomicInteger_givenNull_returnsZero() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(0, result.get(), "Null input should be converted to an AtomicInteger with value 0");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests – conversion (successful) cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → expected={2}")
    @MethodSource("conversionCases")
    void toAtomicInteger_successfulConversions(Object from, Converter converter, Object expected) {
        // WHEN
        AtomicInteger result = OffsetTimeConversions.toAtomicInteger(from, converter);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertEquals(expected, result.get(), () -> "Unexpected AtomicInteger value for input: " + from);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests – exception (error) cases
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0} → throws {2}")
    @MethodSource("exceptionCases")
    void toAtomicInteger_expectedExceptions(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> OffsetTimeConversions.toAtomicInteger(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + from);
    }
}