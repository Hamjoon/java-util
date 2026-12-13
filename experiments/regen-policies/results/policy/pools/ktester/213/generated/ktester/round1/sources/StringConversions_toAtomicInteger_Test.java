package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicInteger_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used for the default conversion tests.
     */
    private static Converter defaultConverter;

    /**
     * Simple holder for the arguments of the parameterized test.
     */
    private static final class ArgumentsHolder {

        final Object from;

        final int expected;

        final String description;

        ArgumentsHolder(Object from, int expected, String description) {
            this.from = from;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        // Since ConverterOptions is abstract, we instantiate an anonymous subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        defaultConverter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references.
        converter = null;
        defaultConverter = null;
    }

    private static Stream<ArgumentsHolder> successfulConversionProvider() {
        return Stream.of(// Integer directly
        new ArgumentsHolder(42, 42, "Converts an Integer directly to an AtomicInteger."), // Numeric String
        new ArgumentsHolder("123", 123, "Converts a numeric String to an AtomicInteger."), // Negative numeric String
        new ArgumentsHolder("-7", -7, "Converts a negative numeric String to an AtomicInteger."), // Boolean true → 1
        new ArgumentsHolder(Boolean.TRUE, 1, "Converts a Boolean true to an AtomicInteger (true → 1)."), // Boolean false → 0
        new ArgumentsHolder(Boolean.FALSE, 0, "Converts a Boolean false to an AtomicInteger (false → 0)."), // Double truncates fractional part
        new ArgumentsHolder(5.9, 5, "Converts a Double to an AtomicInteger by truncating the fractional part."), // String with surrounding whitespace
        new ArgumentsHolder("   42   ", 42, "Converts a String containing leading/trailing whitespace to an AtomicInteger."), // Hexadecimal String
        new ArgumentsHolder("0x2A", 42, "Converts a hexadecimal String to an AtomicInteger (0x2A → 42)."), // Long that exceeds Integer.MAX_VALUE – narrowing conversion
        new ArgumentsHolder(1234567890123L, (int) 1234567890123L, "Converts a Long that exceeds Integer.MAX_VALUE; the value wraps according to Java's narrowing conversion."), // Double that is an exact integer value
        new ArgumentsHolder(123.0, 123, "Converts a Double that represents an exact integer value."), // BigDecimal truncates fractional part
        new ArgumentsHolder(new BigDecimal("987.65"), 987, "Converts a BigDecimal to an AtomicInteger by truncating the fractional part."), // BigInteger narrowing conversion
        new ArgumentsHolder(new BigInteger("12345678901234567890"), (int) new BigInteger("12345678901234567890").longValue(), "Converts a BigInteger that exceeds int range; result follows Java's narrowing conversion."));
    }

    @Test
    void toAtomicInteger_fromString() {
        AtomicInteger ai = StringConversions.toAtomicInteger("123", converter);
        assertNotNull(ai, "Result should never be null");
        assertEquals(123, ai.get(), "String \"123\" should be converted to 123");
    }

    @Test
    void toAtomicInteger_fromInteger() {
        AtomicInteger ai = StringConversions.toAtomicInteger(42, converter);
        assertNotNull(ai);
        assertEquals(42, ai.get(), "Integer 42 should be converted to 42");
    }

    @Test
    void toAtomicInteger_fromLong() {
        AtomicInteger ai = StringConversions.toAtomicInteger(7L, converter);
        assertNotNull(ai);
        assertEquals(7, ai.get(), "Long 7 should be converted to 7");
    }

    @Test
    void toAtomicInteger_fromNull() {
        AtomicInteger ai = StringConversions.toAtomicInteger(null, converter);
        assertNotNull(ai);
        assertEquals(0, ai.get(), "Null should be converted to 0 (default for primitives)");
    }

    @Test
    void toAtomicInteger_fromNegativeNumberString() {
        AtomicInteger ai = StringConversions.toAtomicInteger("-15", converter);
        assertNotNull(ai);
        assertEquals(-15, ai.get(), "Negative numeric string should be converted correctly");
    }

    @Test
    void toAtomicInteger_returnsNewInstanceEachCall() {
        AtomicInteger first = StringConversions.toAtomicInteger(1, defaultConverter);
        AtomicInteger second = StringConversions.toAtomicInteger(1, defaultConverter);
        assertNotSame(first, second, "Each call should return a new AtomicInteger instance");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toAtomicInteger_successfulConversions(Object from, int expectedValue, String description) {
        AtomicInteger result = StringConversions.toAtomicInteger(from, defaultConverter);
        assertNotNull(result, "Result must never be null");
        assertEquals(expectedValue, result.get(), () -> "Conversion failed for input: " + from + " – " + description);
    }

    @Test
    void toAtomicInteger_customConverterReturnsFixedValue() {
        // Mock a Converter that always returns 99 when asked to convert to Integer
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(any(), eq(Integer.class))).thenReturn(99);
        // The actual source object does not matter – we use a dummy String
        AtomicInteger result = StringConversions.toAtomicInteger("ignored", mockConverter);
        assertNotNull(result);
        assertEquals(99, result.get(), "Custom converter should force the result to be 99 regardless of input.");
    }

    @Test
    void toAtomicInteger_converterThrowsException_isPropagated() {
        // Mock a Converter that throws a RuntimeException (simulating a ConversionException)
        Converter throwingConverter = Mockito.mock(Converter.class);
        RuntimeException conversionException = new RuntimeException("Conversion failed");
        Mockito.when(throwingConverter.convert(any(), eq(Integer.class))).thenThrow(conversionException);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicInteger("any", throwingConverter), "The exception thrown by the Converter should be propagated.");
        assertSame(conversionException, ex, "The propagated exception must be the original one.");
    }

    @Test
    void toAtomicInteger_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toAtomicInteger(null, defaultConverter), "Passing a null source object should result in a NullPointerException.");
    }

    @Test
    void toAtomicInteger_nonNumericString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicInteger("abc", defaultConverter), "A non‑numeric String cannot be parsed to an int and should cause a NumberFormatException.");
    }

    @Test
    void toAtomicInteger_decimalString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicInteger("123.45", defaultConverter), "A decimal String that is not an integer should trigger a NumberFormatException.");
    }

    @Test
    void toAtomicInteger_invalidHexString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicInteger("0xGHI", defaultConverter), "Invalid hexadecimal format should result in a NumberFormatException.");
    }

    @Test
    void toAtomicInteger_stringExceedingIntRange_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> StringConversions.toAtomicInteger("9999999999999999999999999", defaultConverter), "A numeric String that exceeds the range of int should cause a NumberFormatException.");
    }

    @Test
    void toAtomicInteger_unsupportedType_throwsClassCastException() {
        // LocalDateTime is not a supported source type for toInt()
        java.time.LocalDateTime ldt = java.time.LocalDateTime.of(2023, 1, 1, 12, 0);
        assertThrows(ClassCastException.class, () -> StringConversions.toAtomicInteger(ldt, defaultConverter), "Attempting to convert an unsupported type (e.g., LocalDateTime) should result in a ClassCastException.");
    }

    @Test
    void toAtomicInteger_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toAtomicInteger(42, null), "Passing a null Converter should cause a NullPointerException because the conversion logic requires a non‑null Converter.");
    }
}
