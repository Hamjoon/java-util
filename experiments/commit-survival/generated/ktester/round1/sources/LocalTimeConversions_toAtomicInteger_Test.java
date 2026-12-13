package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalTimeConversions_toAtomicInteger_Test {

    private static Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Converter for each test to avoid cross‑test contamination.
        // Use an anonymous subclass because ConverterOptions is abstract.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    private static Stream<Arguments> numericInputProvider() {
        return Stream.of(// Integer input – direct conversion
        Arguments.of(42, 42, "Integer input should be converted directly to the same int value."), // Long larger than Integer.MAX_VALUE – overflow according to Java narrowing conversion
        Arguments.of(12345678901L, (int) 12345678901L, "Long value larger than Integer.MAX_VALUE is cast to int, resulting in overflow."), // Double input – truncates fractional part via conversion to long then int
        Arguments.of(123.45, 123, "Floating‑point number is converted to long (truncating) then to int."), // String representing an integer – parsed correctly
        Arguments.of("100", 100, "String that represents a valid integer should be parsed and returned as that integer."));
    }

    private static Stream<Arguments> exceptionInputProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("abc", NumberFormatException.class, "String that cannot be parsed as a number should cause a NumberFormatException."), // Null source – underlying toLong throws NullPointerException
        Arguments.of(null, NullPointerException.class, "Null input should propagate a NullPointerException from the underlying conversion."), // Boolean input – not a supported numeric type
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean value is not a supported numeric type and should trigger IllegalArgumentException."));
    }

    private static Stream<Arguments> unsupportedTypeProvider() {
        return Stream.of(// Array type
        Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class, "Array type is not supported for numeric conversion and should trigger IllegalArgumentException."), // Map type
        Arguments.of(java.util.Collections.emptyMap(), IllegalArgumentException.class, "Map type is not a numeric source and should cause IllegalArgumentException."));
    }

    @Test
    void toAtomicInteger_fromInteger_returnsSameValue() {
        // given
        Integer source = 123;
        // when
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals(123, result.get(), "AtomicInteger should contain the original int value");
    }

    @Test
    void toAtomicInteger_fromLong_returnsCastedValue() {
        // given
        Long source = 456L;
        // when
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(456, result.get(), "Long value should be cast to int without loss for this range");
    }

    @Test
    void toAtomicInteger_fromString_returnsParsedValue() {
        // given
        String source = "789";
        // when
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(789, result.get(), "String numeric value should be parsed to int");
    }

    @Test
    void toAtomicInteger_fromNull_returnsZero() {
        // given
        Object source = null;
        // when
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should be a non‑null AtomicInteger even when source is null");
        assertEquals(0, result.get(), "Null source should be converted to zero");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("numericInputProvider")
    void toAtomicInteger_successfulConversions(Object source, int expected, String description) {
        // when
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result, "Result should never be null for successful conversion");
        assertEquals(expected, result.get(), () -> "AtomicInteger should contain expected value for source: " + source);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionInputProvider")
    void toAtomicInteger_expectedExceptions(Object source, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> LocalTimeConversions.toAtomicInteger(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
    }

    @Test
    void toAtomicInteger_nullConverter_throwsNullPointerException() {
        // given
        Object source = 42;
        // when / then
        assertThrows(NullPointerException.class, () -> LocalTimeConversions.toAtomicInteger(source, null), "Passing a null Converter should cause a NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedTypeProvider")
    void toAtomicInteger_unsupportedTypes(Object source, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocalTimeConversions.toAtomicInteger(source, converter), () -> "Expected " + expectedException.getSimpleName() + " for source type: " + source.getClass());
    }

    @Test
    void toAtomicInteger_decimalStringFraction_throwsNumberFormatException() {
        // given
        String source = "12.34";
        // when / then
        assertThrows(NumberFormatException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter), "String representing a non‑integer numeric value should cause NumberFormatException.");
    }

    @Test
    void toAtomicInteger_bigDecimalOverflow_throwsArithmeticException() {
        // given – value just beyond Long.MAX_VALUE
        String source = "9223372036854775808";
        // when / then
        assertThrows(ArithmeticException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter), "BigDecimal value larger than Long.MAX_VALUE should cause ArithmeticException.");
    }

    @Test
    void toAtomicInteger_bigIntegerOverflow_throwsArithmeticException() {
        // given – value just beyond Long.MAX_VALUE
        String source = "9223372036854775808";
        // when / then
        assertThrows(ArithmeticException.class, () -> LocalTimeConversions.toAtomicInteger(source, converter), "BigInteger value exceeding the range of long should cause ArithmeticException.");
    }
}
