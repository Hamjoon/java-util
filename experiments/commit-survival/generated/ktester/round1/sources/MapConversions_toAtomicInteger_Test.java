package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicInteger_Test {

    @Mock
    Converter // injected by Mockito
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock Converter to behave like an identity conversion for the
        // values we care about.  The real Converter performs many complex conversions,
        // but for the purpose of these unit‑tests we only need the value that is
        // passed through unchanged.
        when(mockConverter.convert(any(), any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Already an AtomicInteger – should preserve value (instance identity is not required)
        Arguments.of(new AtomicInteger(42), 42), // Primitive wrapper numbers
        Arguments.of(Integer.valueOf(7), 7), Arguments.of(Long.valueOf(123L), 123), // Numeric strings (including whitespace and signs)
        Arguments.of("256", 256), Arguments.of("  77 ", 77), Arguments.of("+88", 88), Arguments.of("-99", -99), // Maps with primary and alternative keys
        Arguments.of(Map.of("value", 55), 55), Arguments.of(Map.of("_v", "99"), 99), Arguments.of(Map.of("value", 10, "_v", 20), 10), // Smaller numeric types
        Arguments.of(Byte.valueOf((byte) 5), 5), Arguments.of(Short.valueOf((short) -3), -3), // Floating point numbers (truncated)
        Arguments.of(Double.valueOf(4.9), 4), Arguments.of(Float.valueOf(-2.1f), -2), // Big numbers
        Arguments.of(new BigInteger("12345"), 12345), Arguments.of(new BigDecimal("42.7"), 42), // Map values that are floating‑point numbers
        Arguments.of(Map.of("value", 12.3d), 12), // Alternative key with numeric value
        Arguments.of(Map.of("_v", 33), 33), // AtomicLong (a Number)
        Arguments.of(new AtomicLong(55L), 55));
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("notANumber", NumberFormatException.class), // Map without recognised keys
        Arguments.of(Map.of("unknownKey", 5), IllegalArgumentException.class), // Unsupported object type
        Arguments.of(new Object(), ClassCastException.class), // Map with recognised key but null value
        Arguments.of(Map.of("value", null), IllegalArgumentException.class), // Boolean value (unsupported)
        Arguments.of(Boolean.TRUE, ClassCastException.class), // Map containing Boolean as the value
        Arguments.of(Map.of("value", Boolean.TRUE), ClassCastException.class), // Numeric overflow: Long.MAX_VALUE cannot fit into int
        Arguments.of(Long.MAX_VALUE, IllegalArgumentException.class), // BigDecimal overflow
        Arguments.of(new BigDecimal("2147483648"), ArithmeticException.class), // Special double values
        Arguments.of(Double.NaN, IllegalArgumentException.class), Arguments.of(Double.POSITIVE_INFINITY, IllegalArgumentException.class), // Empty / whitespace‑only string
        Arguments.of("   ", NumberFormatException.class), // Empty map
        Arguments.of(Map.of(), IllegalArgumentException.class));
    }

    @Test
    void shouldConvertIntegerDirectlyToAtomicInteger() {
        // GIVEN
        Integer source = 42;
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the original integer value");
    }

    @Test
    void shouldConvertMapWithValueKeyToAtomicInteger() {
        // GIVEN
        Map<String, Object> sourceMap = new HashMap<>();
        // the standard key used by MapConversions
        sourceMap.put("value", 13);
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(sourceMap, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(13, result.get(), "AtomicInteger should contain the value from the map");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNull(result, "Conversion of a null source should yield null");
    }

    @Test
    void shouldConvertMapUsingAlternativeKey_V() {
        // GIVEN
        Map<String, Object> sourceMap = new HashMap<>();
        // alternative key defined in MapConversions (static final V = "_v")
        sourceMap.put("_v", 7);
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(sourceMap, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals(7, result.get(), "AtomicInteger should contain the value from the alternative key");
    }

    @ParameterizedTest(name = "[{index}] convert {0} → {1}")
    @MethodSource("validConversionProvider")
    void shouldConvertVariousSourcesToAtomicInteger(Object source, int expected) {
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "Expected AtomicInteger value " + expected + " for source: " + source);
    }

    @Test
    void shouldUseCustomConverterForHexString() {
        // GIVEN
        Map<String, Object> source = Map.of("value", "FF");
        // The custom converter parses a hex string into an Integer.
        when(mockConverter.convert(eq("FF"), any())).thenReturn(Integer.valueOf(255));
        // WHEN
        AtomicInteger result = MapConversions.toAtomicInteger(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(255, result.get(), "Hex string should be converted to 255");
    }

    @Test
    void shouldPropagateExceptionFromConverter() {
        // GIVEN
        String source = "123";
        when(mockConverter.convert(eq("123"), any())).thenThrow(new IllegalStateException("converter failure"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MapConversions.toAtomicInteger(source, mockConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] source {0} throws {1}")
    @MethodSource("invalidConversionProvider")
    void shouldThrowForInvalidConversions(Object source, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> MapConversions.toAtomicInteger(source, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for source: " + source);
    }
}
