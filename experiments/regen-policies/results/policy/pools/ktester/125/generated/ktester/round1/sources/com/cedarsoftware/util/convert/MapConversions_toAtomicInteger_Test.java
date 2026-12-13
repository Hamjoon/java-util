package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import com.cedarsoftware.util.CompactMap;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toAtomicInteger_Test {

    /**
     * Converter used for all tests – created once for the whole test suite.
     */
    private static Converter converter;

    /**
     * Converter used for the majority of tests – created once for the whole suite.
     */
    private static Converter defaultConverter;

    /**
     * Converter used for all tests – created once for the whole test suite.
     */
//     private static final Converter DEFAULT_CONVERTER = new Converter();

    /**
     * A Converter that simply delegates to the normal conversion logic (identity).
     */
//     private static class IdentityConverter extends Converter {

        IdentityConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * Multiplies any numeric input by {@code factor} before conversion.
     */
//     private static class ScalingConverter extends Converter {

        private final int factor;

        ScalingConverter(int factor) {
//             super(new ConverterOptions());
            this.factor = factor;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            if (from instanceof Number) {
                Number n = (Number) from;
                long scaled = n.longValue() * factor;
                return super.convert(scaled, to);
            }
            return super.convert(from, to);
        }
    }

    /**
     * Removes a leading {@code prefix} from String inputs before conversion.
     */
//     private static class PrefixRemovingConverter extends Converter {

        private final String prefix;

        PrefixRemovingConverter(String prefix) {
//             super(new ConverterOptions());
            this.prefix = prefix;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> to) {
            if (from instanceof String) {
                String s = (String) from;
                if (s.startsWith(prefix)) {
                    s = s.substring(prefix.length());
                }
                return super.convert(s, to);
            }
            return super.convert(from, to);
        }
    }

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Direct AtomicInteger (should be returned unchanged or equal)
        Arguments.of("AtomicInteger instance is returned as‑is", new AtomicInteger(42), DEFAULT_CONVERTER, 42), // Plain numeric wrappers
        Arguments.of("Integer value", Integer.valueOf(7), DEFAULT_CONVERTER, 7), Arguments.of("Long value (truncated to int)", Long.valueOf(15L), DEFAULT_CONVERTER, 15), // Numeric strings
        Arguments.of("String containing an integer", "23", DEFAULT_CONVERTER, 23), // Map based – key “value”
        Arguments.of("Map with key \"value\" holding Integer", Map.of("value", 9), DEFAULT_CONVERTER, 9), // Map based – internal key “_v”
        Arguments.of("Map with internal key \"_v\" holding numeric String", Map.of("_v", "11"), DEFAULT_CONVERTER, 11), // Any Map implementation (CompactMap)
        Arguments.of("CompactMap implementation works", new CompactMap<>(Map.of("value", 14)), DEFAULT_CONVERTER, 14), // Numeric edge cases
        Arguments.of("Double value – fractional part truncated", Double.valueOf(12.9), DEFAULT_CONVERTER, 12), Arguments.of("Float negative – fractional part truncated toward zero", Float.valueOf(-3.7f), DEFAULT_CONVERTER, -3), Arguments.of("Short value", Short.valueOf((short) 8), DEFAULT_CONVERTER, 8), Arguments.of("Byte negative value", Byte.valueOf((byte) -4), DEFAULT_CONVERTER, -4), Arguments.of("BigInteger – low‑order 32 bits taken", new BigInteger("12345678901234567890"), DEFAULT_CONVERTER, new BigInteger("12345678901234567890").intValue()), Arguments.of("BigDecimal – decimal part truncated", new BigDecimal("42.99"), DEFAULT_CONVERTER, 42), // String variations
        Arguments.of("StringBuilder containing numeric string", new StringBuilder("57"), DEFAULT_CONVERTER, 57), Arguments.of("String with surrounding whitespace", "   34   ", DEFAULT_CONVERTER, 34), Arguments.of("Negative numeric string", "-12", DEFAULT_CONVERTER, -12), // Map with alternative key/value forms
        Arguments.of("Map \"value\" entry is a numeric string", Map.of("value", "22"), DEFAULT_CONVERTER, 22), Arguments.of("Map internal \"_v\" entry is a Long", Map.of("_v", 33L), DEFAULT_CONVERTER, 33), Arguments.of("Map \"value\" entry is a BigDecimal", Map.of("value", new BigDecimal("44.5")), DEFAULT_CONVERTER, 44));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("Non‑numeric string should cause exception", Map.of(MapConversions.V, "not-a-number"), DEFAULT_CONVERTER, RuntimeException.class), // Map missing both supported keys
        Arguments.of("Map without \"value\" or \"_v\" keys", Map.of("other", 5), DEFAULT_CONVERTER, IllegalArgumentException.class), // Map with non‑numeric “value”
        Arguments.of("Map \"value\" contains non‑numeric string", Map.of("value", "notANumber"), DEFAULT_CONVERTER, IllegalArgumentException.class), // Empty map
        Arguments.of("Empty map provides no convertible key", Collections.emptyMap(), DEFAULT_CONVERTER, IllegalArgumentException.class), // Arbitrary object not convertible
        Arguments.of("Unsupported source type (plain Object)", new Object(), DEFAULT_CONVERTER, IllegalArgumentException.class), // Date object (not directly convertible)
        Arguments.of("Date object is not convertible to AtomicInteger", new Date(), DEFAULT_CONVERTER, IllegalArgumentException.class), // Null converter argument
        Arguments.of("Null converter should cause NPE", Integer.valueOf(5), null, NullPointerException.class));
    }

    @Test
    void shouldConvertMapWithDefaultKeyToAtomicInteger() {
        // given: a map containing the default key "_v" with a numeric string value
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "42");
        // when: the conversion is performed
        AtomicInteger result = MapConversions.toAtomicInteger(source, DEFAULT_CONVERTER);
        // then: the result is a non‑null AtomicInteger with the expected int value
        assertNotNull(result, "Resulting AtomicInteger should not be null");
        assertEquals(42, result.get(), "AtomicInteger should contain the converted value");
    }

    @Test
    void shouldConvertMapWithValueKeyToAtomicInteger() {
        // given: a map containing the key "value" with an Integer value
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.VALUE, 7);
        // when
        AtomicInteger result = MapConversions.toAtomicInteger(source, DEFAULT_CONVERTER);
        // then
        assertNotNull(result);
        assertEquals(7, result.get());
    }

    @Test
    void shouldConvertPlainNumberToAtomicInteger() {
        // given: a plain Number (no map wrapper)
        Integer source = 123;
        // when
        AtomicInteger result = MapConversions.toAtomicInteger(source, DEFAULT_CONVERTER);
        // then
        assertNotNull(result);
        assertEquals(123, result.get());
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        AtomicInteger result = MapConversions.toAtomicInteger(source, DEFAULT_CONVERTER);
        // then
        assertNull(result, "Conversion of null should produce null");
    }

    @Test
    void shouldHandleNonNumericStringGracefully() {
        // given: a map with a non‑numeric string – the Converter will throw an exception,
        // but we verify that the exception type is consistent with the library's behaviour.
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "not-a-number");
        // when / then
        assertThrows(RuntimeException.class, () -> MapConversions.toAtomicInteger(source, DEFAULT_CONVERTER));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionsProvider")
    void shouldConvertValidInputs(String description, Object source, Converter converter, int expected) {
        AtomicInteger result = MapConversions.toAtomicInteger(source, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCasesProvider")
    void shouldThrowForInvalidInputs(String description, Object source, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toAtomicInteger(source, converter), description);
    }
}