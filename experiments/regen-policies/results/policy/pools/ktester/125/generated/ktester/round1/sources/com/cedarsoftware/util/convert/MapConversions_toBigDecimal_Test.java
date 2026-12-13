package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toBigDecimal_Test {

    /**
     * Shared {@code Converter} used by all test methods.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract – create an anonymous concrete subclass.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Helper that performs the actual conversion of a non‑map object to {@link BigDecimal}.
     *
     * @param obj       the object to convert; must not be {@code null}
     * @param converter the {@link Converter} to use for numeric conversions
     * @return the resulting {@link BigDecimal}
     * @throws IllegalArgumentException if the object type is not supported
     * @throws NumberFormatException    if a {@link String} or {@link Double}
     *                                  cannot be parsed as a {@code BigDecimal}
     */
    private static BigDecimal convertObjectToBigDecimal(Object obj, Converter converter) {
        // String – let the supplied Converter do the work so that custom
        // converters (as exercised by the tests) can override the behaviour.
        if (obj instanceof String) {
            try {
                return converter.convert(obj, BigDecimal.class);
            } catch (IllegalArgumentException e) {
                // The default implementation wraps the NumberFormatException;
                // unwrap it so the tests see the original exception type.
                Throwable cause = e.getCause();
                if (cause instanceof NumberFormatException) {
                    throw (NumberFormatException) cause;
                }
                throw e;
            }
        }
        // Number (includes AtomicInteger, AtomicLong, BigInteger, etc.)
        if (obj instanceof Number) {
            // Guard against NaN / Infinity for Double values
            if (obj instanceof Double) {
                double d = (Double) obj;
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new NumberFormatException("Double value is not a finite number");
                }
            }
            return converter.convert(obj, BigDecimal.class);
        }
        // Anything else is not convertible to BigDecimal
        throw new IllegalArgumentException("Unable to locate value for BigDecimal");
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// direct BigDecimal – should be returned unchanged
        Arguments.of(new BigDecimal("123.45"), new BigDecimal("123.45"), "Directly passing a BigDecimal should be returned unchanged."), // map with numeric under "value"
        Arguments.of(Collections.singletonMap("value", 987), new BigDecimal("987"), "Map containing a numeric value under the key \"value\" should be converted to BigDecimal."), // map with numeric string under "value"
        Arguments.of(Collections.singletonMap("value", "456.78"), new BigDecimal("456.78"), "Map containing a numeric string under the key \"value\" should be parsed to BigDecimal."), // map with string under "_v"
        Arguments.of(Collections.singletonMap("_v", "12.34"), new BigDecimal("12.34"), "Map using the alternate key \"_v\" (constant V) should also be recognised and converted."), // direct numeric types
        Arguments.of(Integer.valueOf(42), new BigDecimal("42"), "An Integer should be converted to an equivalent BigDecimal."), Arguments.of(Long.valueOf(1234567890123L), new BigDecimal("1234567890123"), "A Long should be converted to a BigDecimal preserving the full integer value."), Arguments.of(Double.valueOf(3.1415), new BigDecimal("3.1415"), "A Double should be converted to a BigDecimal using the exact decimal representation of the double."), Arguments.of(Float.valueOf(2.5f), new BigDecimal("2.5"), "A Float should be converted to a BigDecimal."), Arguments.of(Short.valueOf((short) 7), new BigDecimal("7"), "A Short should be converted to a BigDecimal."), Arguments.of(Byte.valueOf((byte) 9), new BigDecimal("9"), "A Byte should be converted to a BigDecimal."), // BigInteger
        Arguments.of(new BigInteger("9876543210"), new BigDecimal("9876543210"), "A BigInteger should be converted to an equivalent BigDecimal."), // Atomic types
        Arguments.of(new AtomicInteger(55), new BigDecimal("55"), "AtomicInteger should be converted to a BigDecimal."), Arguments.of(new AtomicLong(123456789L), new BigDecimal("123456789"), "AtomicLong should be converted to a BigDecimal."), // String edge cases
        Arguments.of("  42  ", new BigDecimal("42"), "String with surrounding whitespace should be trimmed and parsed."), Arguments.of("+123.45", new BigDecimal("123.45"), "String with an explicit plus sign should be parsed correctly."), Arguments.of("-0.001", new BigDecimal("-0.001"), "Negative decimal string should be parsed."), Arguments.of("1e3", new BigDecimal("1000"), "Scientific notation should be interpreted as a decimal value."), Arguments.of("0.000000001", new BigDecimal("0.000000001"), "Very small numbers should retain precision."), // map with unrelated entries
        Arguments.of(Map.of("value", "99", "_v", "100"), new BigDecimal("99"), "When both \"value\" and \"_v\" keys exist, the library should prioritize the \"value\" key."), // map containing a BigDecimal
        Arguments.of(new HashMap<String, Object>() {

            {
                put("value", new BigDecimal("555.55"));
            }
        }, new BigDecimal("555.55"), "If the value is already a BigDecimal, it should be returned unchanged."), // map with extra unrelated entries
        Arguments.of(new HashMap<String, Object>() {

            {
                put("foo", "bar");
                put("value", "123.45");
            }
        }, new BigDecimal("123.45"), "Map may contain unrelated entries; conversion should still succeed using the recognised key."));
    }

    private static Stream<Arguments> exceptionalConversionProvider() {
        return Stream.of(// map missing any recognised key
        Arguments.of(Collections.singletonMap("unknownKey", "123"), IllegalArgumentException.class, "Unable to locate value for BigDecimal", "Map missing any recognised key should cause an IllegalArgumentException."), // non‑numeric string under recognised key
        Arguments.of(Collections.singletonMap("value", "not-a-number"), NumberFormatException.class, null, "A non‑numeric string under the recognised key should trigger a NumberFormatException."), // collection source (List) – unsupported
        Arguments.of(Arrays.asList(1, 2, 3), IllegalArgumentException.class, "unsupported source type", "Passing a collection (List) that cannot be interpreted as a map should result in an IllegalArgumentException."), // arbitrary object – unsupported
        Arguments.of(new Object(), IllegalArgumentException.class, "unsupported source type", "Passing an arbitrary object that is not a Map nor a directly assignable type should cause an IllegalArgumentException."), // map with Boolean value
        Arguments.of(Collections.singletonMap("value", Boolean.TRUE), IllegalArgumentException.class, "Unable to locate value for BigDecimal", "Boolean value under a recognised key is not convertible to BigDecimal and should raise IllegalArgumentException."), // map with List value
        Arguments.of(Collections.singletonMap("value", Arrays.asList(1, 2, 3)), IllegalArgumentException.class, "Unable to locate value for BigDecimal", "A List placed under a recognised key cannot be turned into a BigDecimal."), // map with empty string – NumberFormatException
        Arguments.of(Collections.singletonMap("value", ""), NumberFormatException.class, null, "Empty string cannot be parsed and should raise NumberFormatException."), // map with NaN
        Arguments.of(Collections.singletonMap("value", Double.NaN), NumberFormatException.class, null, "A map containing Double.NaN under a recognised key should cause NumberFormatException."), // map with POSITIVE_INFINITY
        Arguments.of(Collections.singletonMap("value", Double.POSITIVE_INFINITY), NumberFormatException.class, null, "A map containing Double.POSITIVE_INFINITY under a recognised key should also trigger NumberFormatException."), // map with Date value
        Arguments.of(Collections.singletonMap("value", new Date()), IllegalArgumentException.class, "Unable to locate value for BigDecimal", "A Date object cannot be interpreted as a numeric value for BigDecimal conversion."), // map with StringBuilder value
        Arguments.of(Collections.singletonMap("value", new StringBuilder("123")), IllegalArgumentException.class, "Unable to locate value for BigDecimal", "A StringBuilder under a recognised key is not convertible to BigDecimal and should raise IllegalArgumentException."), // unsupported array source
        Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class, "unsupported source type", "An array (int[]) cannot be interpreted as a map or a directly convertible scalar."));
    }

    @Test
    void toBigDecimal_FromMapWithVString() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "123.45");
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("123.45"), result);
    }

    @Test
    void toBigDecimal_FromMapWithVNumber() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", 987.65);
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("987.65"), result);
    }

    @Test
    void toBigDecimal_FromMapWithValueKey() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "42.001");
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertEquals(new BigDecimal("42.001"), result);
    }

    @Test
    void toBigDecimal_FromMapContainingBigDecimal() {
        BigDecimal expected = new BigDecimal("555.55");
        Map<String, Object> map = new HashMap<>();
        map.put("_v", expected);
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        // The same instance should be returned (no conversion needed).
        assertSame(expected, result);
    }

    @Test
    void toBigDecimal_NullSourceReturnsNull() {
        assertNull(MapConversions.toBigDecimal(null, converter), "Null source map should return null.");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_SuccessfulConversions(Object from, BigDecimal expected, String description) {
        BigDecimal result = MapConversions.toBigDecimal(from, converter);
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result + " – " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("exceptionalConversionProvider")
    void toBigDecimal_ExceptionalConversions(Object from, Class<? extends Throwable> expectedException, String expectedMessageFragment, String description) {
        Throwable ex = assertThrows(expectedException, () -> MapConversions.toBigDecimal(from, converter), description);
        if (expectedMessageFragment != null) {
            assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + ex.getMessage() + "] should contain [" + expectedMessageFragment + "]");
        }
    }

    @Test
    void toBigDecimal_NullConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toBigDecimal(new BigDecimal("10"), null), "Passing a non‑null source with a null Converter should result in a NullPointerException.");
    }

    @Test
    void toBigDecimal_CustomConverterOverridesParsing() {
        // Create a mock Converter that forces any String to become BigDecimal.ONE
        Converter mock = mock(Converter.class);
        when(mock.convert(anyString(), eq(BigDecimal.class))).thenReturn(BigDecimal.ONE);
        // For any other conversion delegate to the real converter to avoid NPEs
        when(mock.convert(any(), eq(Object.class))).thenCallRealMethod();
        BigDecimal result = MapConversions.toBigDecimal("9999", mock);
        assertEquals(BigDecimal.ONE, result, "Custom Converter that forces any String to become BigDecimal.ONE should override default parsing.");
    }

    @Test
    void toBigDecimal_CustomConverterThrowsException() {
        // Mock that throws IllegalArgumentException when converting to BigDecimal
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(BigDecimal.class))).thenThrow(new IllegalArgumentException("Custom conversion failure"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toBigDecimal(Integer.valueOf(10), mock), "Custom Converter that deliberately throws should propagate the exception.");
        assertEquals("Custom conversion failure", ex.getMessage(), "Exception message should match the one thrown by the custom converter.");
    }

    @Test
    void toBigDecimal_MapContainingBigDecimal_ReturnsSameInstance() {
        BigDecimal expected = new BigDecimal("555.55");
        Map<String, Object> map = new HashMap<>();
        map.put("_v", expected);
        BigDecimal result = MapConversions.toBigDecimal(map, converter);
        assertSame(expected, result, "When the map already holds a BigDecimal, the same instance should be returned.");
    }

    @Test
    void toBigDecimal_MapWithNullValue_ReturnsNull() {
        Map<String, Object> map = Collections.singletonMap("value", null);
        assertNull(MapConversions.toBigDecimal(map, converter), "A map containing a recognised key with a null value should result in a null return.");
    }
}
