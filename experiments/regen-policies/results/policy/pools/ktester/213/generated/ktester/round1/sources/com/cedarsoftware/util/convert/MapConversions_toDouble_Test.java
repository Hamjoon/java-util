package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toDouble_Test {

    private Converter converter;

    //     @Mock
    private Converter mockConverter;

    //     @Mock
    private ConverterOptions mockOptions;

    /**
     * Keys that are examined when the source is a {@link Map}.
     */
    public static final String[] VALUE_KEYS = { "value", "_v" };

    //     @BeforeEach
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
        Arguments.of(null, null), // Numbers
        Arguments.of(42, 42.0), Arguments.of(3.14, 3.14), // BigDecimal / BigInteger
        Arguments.of(new BigDecimal("123.45"), 123.45), Arguments.of(new BigInteger("12345678901234567890"), 1.2345678901234567e+19), // String representations
        Arguments.of("56.78", 56.78), Arguments.of("  9.1  ", 9.1), Arguments.of("+42.0", 42.0), Arguments.of("-0.001", -0.001), // Special double values
        Arguments.of("NaN", Double.NaN), Arguments.of("Infinity", Double.POSITIVE_INFINITY), Arguments.of("-Infinity", Double.NEGATIVE_INFINITY), Arguments.of("1.7976931348623157E308", 1.7976931348623157e+308), Arguments.of("1.7976931348623159E308", Double.POSITIVE_INFINITY), // Atomic numeric types
        Arguments.of(new AtomicInteger(77), 77.0), Arguments.of(new AtomicLong(123456789L), 123456789.0), // Map with recognised keys – value as String
        Arguments.of(Map.of("value", "12.34"), 12.34), // Map with recognised keys – value as Number
        Arguments.of(Map.of("_v", 45), 45.0), // Both keys present – “value” wins
        Arguments.of(Map.of("value", "100", "_v", 200), 100.0), // Map where recognised key maps to null → null result
        Arguments.of(Map.of("value", null), null), // Empty map → null
        Arguments.of(Collections.emptyMap(), null));
    }

    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Non‑numeric strings
        Arguments.of("abc", NumberFormatException.class), Arguments.of("", NumberFormatException.class), Arguments.of("   ", NumberFormatException.class), // Unsupported types
        Arguments.of(new Object(), IllegalArgumentException.class), Arguments.of(new Date(), IllegalArgumentException.class), Arguments.of(Instant.now(), IllegalArgumentException.class), Arguments.of(true, IllegalArgumentException.class), Arguments.of('A', IllegalArgumentException.class), // AtomicBoolean – not a numeric type
        Arguments.of(new AtomicBoolean(true), IllegalArgumentException.class), // Map with recognised key but unsupported value type
        Arguments.of(Map.of("value", new Object()), IllegalArgumentException.class), Arguments.of(Map.of("_v", new Object()), IllegalArgumentException.class), // Map with recognised key but non‑numeric string
        Arguments.of(Map.of("value", "not_a_number"), NumberFormatException.class), // Array types – not supported for direct numeric conversion
        Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class), Arguments.of(new String[] { "1.0", "2.0" }, IllegalArgumentException.class), Arguments.of(new StringBuilder("123.45"), IllegalArgumentException.class));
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
