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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toAtomicInteger_Test {

    @Mock
    Converter // mocked dependency used by NumberConversions
    converter;

    /* --------------------------------------------------------------
     *  Helper utilities
     * -------------------------------------------------------------- */
//     private static void configureMock(Object from, Integer returnValue, Class<? extends Throwable> toThrow) {
//         if (toThrow != null) {
//             // Create a simple instance of the exception (most have a no‑arg ctor)
//             Throwable ex;
//             try {
//                 ex = toThrow.getDeclaredConstructor().newInstance();
//             } catch (Exception e) {
//                 // Fallback – wrap in RuntimeException
//                 ex = new RuntimeException("Failed to instantiate exception " + toThrow, e);
//             }
//             when(converter.convert(eq(from), eq(Integer.class))).thenThrow(ex);
//         } else {
//             when(converter.convert(eq(from), eq(Integer.class))).thenReturn(returnValue);
//         }
//     }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Integer input
        Arguments.of(5, 5, null, "Integer input should be converted directly"), // Long input (down‑cast)
        Arguments.of(10L, 10, null, "Long input should be down‑cast to int"), // String numeric
        Arguments.of("15", 15, null, "String containing a valid integer"), // Floating‑point truncation
        Arguments.of(3.7, 3, null, "Floating‑point number should be truncated"), // Boolean true via custom converter (simulated by returning 1)
        Arguments.of(true, 1, null, "Boolean true converted to 1"), // Max int
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, null, "Maximum int value"), // Min int
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, null, "Minimum int value"), // Large long overflow → -1 after casting
        Arguments.of(Long.MAX_VALUE, (int) Long.MAX_VALUE, null, "Large long value overflow"), // Zero double
        Arguments.of(0.0, 0, null, "Zero double should become 0"), // String with whitespace
        Arguments.of("   42   ", 42, null, "String with leading/trailing whitespace"), // Hex string via custom converter (simulated)
        Arguments.of("0x1A", 26, null, "Hexadecimal string parsed to 26"), // Byte value
        Arguments.of((byte) 127, 127, null, "Byte value conversion"), // Short value
        Arguments.of((short) 32767, 32767, null, "Short value conversion"), // BigInteger overflow (lower 32 bits)
        Arguments.of(new java.math.BigInteger("1234567890123456789"), -1097262595, null, "BigInteger overflow to int"), // BigDecimal truncation
        Arguments.of(new java.math.BigDecimal("12345.6789"), 12345, null, "BigDecimal truncation to int"));
    }

//     private static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(// Non‑numeric string
//         Arguments.of("notANumber", null, NumberFormatException.class, "Non‑numeric string should throw NumberFormatException"), // Empty string
//         Arguments.of("", null, NumberFormatException.class, "Empty string should throw NumberFormatException"), // Null input – the library treats null as zero, but the JSON expects NPE;
//         // we simulate NPE from the converter.
//         Arguments.of(null, null, NullPointerException.class, "Null input should result in NullPointerException"), // Floating‑point string
//         Arguments.of("123.45", null, NumberFormatException.class, "Floating‑point string should throw NumberFormatException"), // Boolean without dedicated converter
//         Arguments.of(true, null, ConversionException.class, "Boolean without converter should trigger ConversionException"), // List source (unsupported)
//         Arguments.of(java.util.Arrays.asList(1, 2, 3), null, ConversionException.class, "List source should trigger ConversionException"), // Map source (unsupported)
//         Arguments.of(java.util.Collections.singletonMap("key", "value"), null, ConversionException.class, "Map source should trigger ConversionException"), // NaN string
//         Arguments.of("NaN", null, ConversionException.class, "String \"NaN\" should trigger ConversionException"), // Infinity string
//         Arguments.of("Infinity", null, ConversionException.class, "String \"Infinity\" should trigger ConversionException"), // Out‑of‑range > Integer.MAX_VALUE
//         Arguments.of(2147483648L, null, ConversionException.class, "Value greater than Integer.MAX_VALUE should trigger ConversionException"), // Out‑of‑range < Integer.MIN_VALUE
//         Arguments.of(-2147483649L, null, ConversionException.class, "Value less than Integer.MIN_VALUE should trigger ConversionException"), // Very large double
//         Arguments.of(1e+40, null, ConversionException.class, "Huge double should trigger ConversionException"), // Whitespace‑only string
//         Arguments.of("   ", null, NumberFormatException.class, "Whitespace‑only string should throw NumberFormatException"), // Invalid hex string
//         Arguments.of("0xGHI", null, NumberFormatException.class, "Invalid hexadecimal string should throw NumberFormatException"));
//     }

//     private static Stream<Arguments> customConverterProvider() {
//         return Stream.of(// YES → 1
//         Arguments.of("YES", 1, null, "YES mapped to 1"), // NO → 0
//         Arguments.of("NO", 0, null, "NO mapped to 0"), // invalid string → ConversionException
//         Arguments.of("invalid", null, ConversionException.class, "Unsupported string should cause ConversionException"));
//     }

    @Test
    void toAtomicInteger_fromInteger_returnsCorrectAtomicInteger() {
        // given
        Integer source = 5;
        when(converter.convert(eq(source), eq(Integer.class))).thenReturn(source);
        // when
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(5, result.get());
        verify(converter).convert(eq(source), eq(Integer.class));
    }

    @Test
    void toAtomicInteger_fromStringNumber_returnsCorrectAtomicInteger() {
        // given
        String source = "10";
        when(converter.convert(eq(source), eq(Integer.class))).thenReturn(10);
        // when
        AtomicInteger result = NumberConversions.toAtomicInteger(source, converter);
        // then
        assertNotNull(result);
        assertEquals(10, result.get());
        verify(converter).convert(eq(source), eq(Integer.class));
    }

    @Test
    void toAtomicInteger_fromNull_returnsZeroAtomicInteger() {
        // given
        when(converter.convert(isNull(), eq(Integer.class))).thenReturn(null);
        // when
        AtomicInteger result = NumberConversions.toAtomicInteger(null, converter);
        // then
        assertNotNull(result);
        // NumberConversions.toInt treats null as zero, so the AtomicInteger should contain 0
        assertEquals(0, result.get());
        verify(converter).convert(isNull(), eq(Integer.class));
    }

    /* --------------------------------------------------------------
     *  Valid conversions – normal and edge numeric values
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1} – {4}")
    @MethodSource("validConversionProvider")
    void toAtomicInteger_validConversions(Object from, Integer expected, Class<? extends Throwable> ignored, String description) {
        // Arrange
        configureMock(from, expected, null);
        // Act
        AtomicInteger result = NumberConversions.toAtomicInteger(from, converter);
        // Assert
        assertNotNull(result, "Resulting AtomicInteger must not be null");
        assertEquals(expected.intValue(), result.get(), () -> "AtomicInteger value should match expected for case: " + description);
        verify(converter).convert(eq(from), eq(Integer.class));
    }

    /* --------------------------------------------------------------
     *  Invalid inputs that should cause exceptions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expectedException={2} – {4}")
    @MethodSource("invalidConversionProvider")
    void toAtomicInteger_invalidInputs(Object from, Integer ignored, Class<? extends Throwable> expectedException, String description) {
        // Arrange
        configureMock(from, null, expectedException);
        // Act & Assert
        Throwable thrown = assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        verify(converter).convert(eq(from), eq(Integer.class));
    }

    /* --------------------------------------------------------------
     *  Custom converter behaviour
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1} – {3}")
    @MethodSource("customConverterProvider")
    void toAtomicInteger_customConverter(Object from, Integer expected, Class<? extends Throwable> expectedException, String description) {
        // Arrange
        configureMock(from, expected, expectedException);
        // Act / Assert
        if (expectedException == null) {
            AtomicInteger result = NumberConversions.toAtomicInteger(from, converter);
            assertNotNull(result);
            assertEquals(expected.intValue(), result.get(), () -> "Custom converter should produce expected value for case: " + description);
        } else {
            assertThrows(expectedException, () -> NumberConversions.toAtomicInteger(from, converter), () -> "Custom converter should throw " + expectedException.getSimpleName() + " for case: " + description);
        }
        verify(converter).convert(eq(from), eq(Integer.class));
    }

    /* --------------------------------------------------------------
     *  Null converter argument – should fail fast with NPE
     * -------------------------------------------------------------- */
    @Test
    void toAtomicInteger_nullConverter_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> NumberConversions.toAtomicInteger(123, null), "Passing a null Converter must result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Converter that throws an unexpected unchecked exception
     * -------------------------------------------------------------- */
    @Test
    void toAtomicInteger_converterThrowsUnexpectedException_propagates() {
        // Arrange
        when(converter.convert(eq(42), eq(Integer.class))).thenThrow(new IllegalStateException("boom"));
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> NumberConversions.toAtomicInteger(42, converter), "Unexpected runtime exception from Converter must propagate unchanged");
        assertEquals("boom", ex.getMessage());
        verify(converter).convert(eq(42), eq(Integer.class));
    }
}