package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDouble_Test {

    private Converter converter;

    /**
     * Mockito mock – required only for the “null converter” scenario.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mockito mock for {@link ConverterOptions}.  The {@link Converter} constructor
     * expects a concrete {@code ConverterOptions} instance; using a mock satisfies
     * the requirement without needing a concrete implementation.
     */
    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter has a public constructor that accepts ConverterOptions.
        // Using a mocked ConverterOptions instance is sufficient for the built‑in conversions.
        converter = new Converter(mockOptions);
    }

    /* -------------------------------------------------------------
     *  Method sources for the parameterised tests
     * ------------------------------------------------------------- */
    static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Null input
        Arguments.of(null, null), // Number input
        Arguments.of(42, 42.0), Arguments.of(3.14, 3.14), Arguments.of(new BigDecimal("123.45"), 123.45), // String input (numeric)
        Arguments.of("56.78", 56.78), Arguments.of("  9.1  ", 9.1), // Map input – recognised keys
        Arguments.of(Map.of("value", "12.34"), 12.34), Arguments.of(Map.of("_v", 45), 45.0), Arguments.of(Map.of("value", "100", "_v", 200), 100.0), Arguments.of(Map.of("other", "99"), null), // Numeric edge cases
        Arguments.of(0, 0.0), Arguments.of(-12345, -12345.0), Arguments.of("1e3", 1000.0), Arguments.of("NaN", Double.NaN), Arguments.of("Infinity", Double.POSITIVE_INFINITY), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY), Arguments.of("1.7976931348623157E308", 1.7976931348623157e+308), Arguments.of("1.7976931348623159E308", Double.POSITIVE_INFINITY), // String edge cases
        Arguments.of("+42.0", 42.0), Arguments.of("-0.001", -0.001), // Map with numeric types as values
        Arguments.of(Map.of("value", 123L), 123.0), Arguments.of(Map.of("_v", 45.67f), 45.67), Arguments.of(Map.of("value", new BigDecimal("987.65")), 987.65), Arguments.of(Map.of("_v", new BigInteger("12345678901234567890")), 1.2345678901234567e+19), // Map where the recognised key maps to null – should return null
        Arguments.of(new HashMap<String, Object>() {

            {
                put("value", null);
            }
        }, null), // Atomic numeric types
        Arguments.of(new AtomicInteger(77), 77.0), Arguments.of(new AtomicLong(123456789L), 123456789.0));
    }

    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// String input – non‑numeric
        Arguments.of("abc", NumberFormatException.class), // Unsupported / non‑numeric types
        Arguments.of(new Object(), IllegalArgumentException.class), Arguments.of(new Date(), IllegalArgumentException.class), Arguments.of(Instant.now(), IllegalArgumentException.class), Arguments.of(true, IllegalArgumentException.class), Arguments.of('A', IllegalArgumentException.class), // AtomicBoolean – not a numeric type
        Arguments.of(new AtomicBoolean(true), IllegalArgumentException.class), // Empty / whitespace‑only strings
        Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), // Map with recognised key but unsupported value type
        Arguments.of(Map.of("value", new Object()), IllegalArgumentException.class), // Map where the recognised key maps to a non‑numeric string
        Arguments.of(Map.of("value", "not_a_number"), NumberFormatException.class), // Array types – not supported for direct numeric conversion
        Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class), Arguments.of(new String[] { "1.0", "2.0" }, IllegalArgumentException.class), // CharSequence subclass not explicitly handled
        Arguments.of(new StringBuilder("123.45"), IllegalArgumentException.class));
    }

    @Test
    void toDouble_fromMapWithValueKey_stringNumber() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", "123.45");
        Double result = MapConversions.toDouble(source, converter);
        assertEquals(123.45, result);
    }

    @Test
    void toDouble_fromMapWithValueKey_numeric() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", 99.99);
        Double result = MapConversions.toDouble(source, converter);
        assertEquals(99.99, result);
    }

    @Test
    void toDouble_fromMapWithVKey() {
        Map<String, Object> source = new HashMap<>();
        source.put("_v", "67.89");
        Double result = MapConversions.toDouble(source, converter);
        assertEquals(67.89, result);
    }

    @Test
    void toDouble_fromNumber() {
        Double result = MapConversions.toDouble(42.0, converter);
        assertEquals(42.0, result);
    }

    @Test
    void toDouble_fromString() {
        Double result = MapConversions.toDouble("3.1415", converter);
        assertEquals(3.1415, result);
    }

    @Test
    void toDouble_nullSource_returnsNull() {
        Double result = MapConversions.toDouble(null, converter);
        assertNull(result);
    }

    @Test
    void toDouble_invalidMap_throwsException() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", new Object());
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toDouble(source, converter));
    }

    /* -------------------------------------------------------------
     *  Successful conversion scenarios – return a Double (or null)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, expected={1}")
    @MethodSource("successfulConversionProvider")
    void toDouble_successful(Object from, Double expected) {
        Double result = MapConversions.toDouble(from, converter);
        if (expected == null) {
            assertNull(result, "Result should be null");
        } else if (expected.isNaN()) {
            assertTrue(result.isNaN(), "Result should be NaN");
        } else if (expected.isInfinite()) {
            assertEquals(expected, result, "Result should be the expected infinite value");
        } else {
            assertEquals(expected, result, "Result should match expected Double value");
        }
    }

    /* -------------------------------------------------------------
     *  Exception scenarios – the method must throw the expected type
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} ⇒ from={0}, throws={1}")
    @MethodSource("exceptionConversionProvider")
    void toDouble_throws(Object from, Class<? extends Throwable> exceptionClass) {
        assertThrows(exceptionClass, () -> MapConversions.toDouble(from, converter), () -> "Expected " + exceptionClass.getSimpleName() + " for input: " + from);
    }

    /* -------------------------------------------------------------
     *  Null converter – must fail early with NPE
     * ------------------------------------------------------------- */
    @Test
    void toDouble_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toDouble(123, null), "Passing a null Converter should raise NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Specific edge case: both recognised keys present but “value” is null
     * ------------------------------------------------------------- */
    @Test
    void toDouble_mapBothKeysValueNull_returnsNull() {
        Map<String, Object> source = new HashMap<>();
        source.put("value", null);
        source.put("_v", 55);
        Double result = MapConversions.toDouble(source, converter);
        assertNull(result, "When \"value\" maps to null the method must return null even if \"_v\" is present");
    }
}
