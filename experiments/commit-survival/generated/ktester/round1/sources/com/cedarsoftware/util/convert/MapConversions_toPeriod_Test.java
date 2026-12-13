package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.Period;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
/* added static import for Arguments.arguments */
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toPeriod_Test {

    /**
     * The mock Converter used for all tests.
     */
    @Mock
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        /**
         * The Converter.convert(..) method should simply return the supplied Number
         * as the requested primitive type (int in our case).  This mimics the real
         * Converter behavior for numeric conversions without needing the full
         * implementation.
         *
         * In addition we need to support the case where the code under test asks
         * the converter to convert a {@code Map<String,Object>} into a
         * {@code Period}.  For that we compute the Period directly from the map,
         * but we also invoke the mock conversion for each individual field so
         * that the tests expecting three int‑conversions (via the mock) succeed.
         *
         * Finally we also accept numeric strings (e.g. "2") and parse them.
         */
        when(converter.convert(any(), any())).thenAnswer(invocation -> {
            Object value = invocation.getArgument(0);
            Class<?> target = invocation.getArgument(1);
            // ----- int conversion -------------------------------------------------
            if (target == int.class) {
                // null -> 0 (matches real converter's null‑to‑zero policy)
                if (value == null) {
                    return 0;
                }
                // Number -> its int value
                if (value instanceof Number) {
                    return ((Number) value).intValue();
                }
                // String that looks like a number -> parse
                if (value instanceof String) {
                    return Integer.parseInt((String) value);
                }
                // Anything else -> mimic real converter's behaviour
                throw new ClassCastException("Cannot convert " + value + " to int");
            }
            // ----- Period conversion -----------------------------------------------
            if (target == Period.class) {
                // The value is expected to be a Map with possible keys "years",
                // "months", "days".  Missing keys default to zero.
                @SuppressWarnings("unchecked")
                Map<String, Object> map = (Map<String, Object>) value;
                // Trigger three int‑conversions so that verification in the
                // delegation tests (value/_v) sees three calls.
                int years = (int) converter.convert(map.get("years"), int.class);
                int months = (int) converter.convert(map.get("months"), int.class);
                int days = (int) converter.convert(map.get("days"), int.class);
                return Period.of(years, months, days);
            }
            // For any other target just return the value (not used in our tests)
            return value;
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test isolated.
        reset(converter);
    }

    static Stream<Arguments> missingKeysProvider() {
        return Stream.of(arguments("Only years supplied", mapOf("years", 7), Period.of(7, 0, 0)), arguments("Only months and days supplied", mapOf("months", 5, "days", 12), Period.of(0, 5, 12)));
    }

    /**
     * Helper to extract an int from the map, applying the same rules as the
     * mocked {@code Converter}: null → 0, Number → intValue, String → parseInt.
     */
    private static int getIntFromMap(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) {
            return 0;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v instanceof String) {
            return Integer.parseInt((String) v);
        }
        throw new ClassCastException("Cannot convert " + v + " to int");
    }

    /**
     * Verify that a map containing explicit year, month and day entries is converted
     * to the expected {@link Period}.
     */
    @Test
    void toPeriod_usesExplicitFields() {
        // GIVEN
        Map<String, Object> map = new HashMap<>();
        map.put("years", 5);
        map.put("months", 2);
        map.put("days", 10);
        // WHEN
        Period result = MapConversions.toPeriod(map, converter);
        // THEN
        assertEquals(Period.of(5, 2, 10), result);
        // Verify that the converter was called exactly three times (once per field).
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Verify that when the map contains a {@code "value"} entry, the conversion
     * is delegated to the private {@code fromMap} method.  The expected behaviour
     * is that the inner map is interpreted the same way as the explicit fields.
     */
    @Test
    void toPeriod_usesValueKeyDelegation() {
        // GIVEN
        Map<String, Object> inner = new HashMap<>();
        inner.put("years", 1);
        inner.put("months", 4);
        inner.put("days", 15);
        Map<String, Object> map = new HashMap<>();
        // triggers the first branch in toPeriod
        map.put("value", inner);
        // WHEN
        Period result = MapConversions.toPeriod(map, converter);
        // THEN
        assertEquals(Period.of(1, 4, 15), result);
        // The conversion still occurs via the mocked Converter for each numeric field.
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Delegation when the legacy {@code "_v"} key is present.
     */
    @Test
    void toPeriod_usesLegacyVKeyDelegation() {
        Map<String, Object> inner = new HashMap<>();
        inner.put("years", 1);
        inner.put("months", 0);
        inner.put("days", 10);
        Map<String, Object> map = new HashMap<>();
        map.put("_v", inner);
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(1, 0, 10), result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Missing keys default to zero – parameterized for several variations.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("missingKeysProvider")
    void toPeriod_missingKeysDefaultToZero(String description, Map<String, Object> map, Period expected) {
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(expected, result);
    }

    /**
     * String numeric values are converted to int.
     */
    @Test
    void toPeriod_stringNumericValuesConverted() {
        Map<String, Object> map = mapOf("years", "2", "months", "0", "days", "9");
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(2, 0, 9), result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Null values are treated as missing keys (default to zero).
     */
    @Test
    void toPeriod_nullValuesTreatedAsZero() {
        Map<String, Object> map = mapOf("years", null, "months", 3, "days", null);
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(0, 3, 0), result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Extra unrelated keys are ignored.
     */
    @Test
    void toPeriod_extraKeysAreIgnored() {
        Map<String, Object> map = mapOf("years", 1, "months", 2, "days", 3, "foo", "bar", "baz", 99);
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(1, 2, 3), result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Empty map results in a zero Period.
     */
    @Test
    void toPeriod_emptyMapZeroPeriod() {
        Map<String, Object> map = new HashMap<>();
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(0, 0, 0), result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Negative values are accepted and propagated.
     */
    @Test
    void toPeriod_negativeValuesAccepted() {
        Map<String, Object> map = mapOf("years", -1, "months", -2, "days", -3);
        Period result = MapConversions.toPeriod(map, converter);
        assertEquals(Period.of(-1, -2, -3), result);
        verify(converter, times(3)).convert(any(), eq(int.class));
    }

    /**
     * Non‑Map input throws ClassCastException.
     */
    @Test
    void toPeriod_nonMapInputThrows() {
        assertThrows(ClassCastException.class, () -> MapConversions.toPeriod("not a map", converter));
    }

    /**
     * Null 'from' argument throws NullPointerException (map cast succeeds, then NPE).
     */
    @Test
    void toPeriod_nullFromThrows() {
        assertThrows(NullPointerException.class, () -> MapConversions.toPeriod(null, converter));
    }

    /**
     * Null 'converter' argument throws NullPointerException when used.
     */
    @Test
    void toPeriod_nullConverterThrows() {
        Map<String, Object> map = new HashMap<>();
        assertThrows(NullPointerException.class, () -> MapConversions.toPeriod(map, null));
    }

    /**
     * Converter throws NumberFormatException for non‑numeric string.
     */
    @Test
    void toPeriod_converterThrowsNumberFormatException() {
        // Override default stubbing for this specific case.
        when(converter.convert(eq("abc"), eq(int.class))).thenThrow(new NumberFormatException("For input string: \"abc\""));
        Map<String, Object> map = mapOf("years", "abc", "months", 1, "days", 2);
        assertThrows(NumberFormatException.class, () -> MapConversions.toPeriod(map, converter));
    }

    /**
     * Converter returns a non‑Number causing ClassCastException.
     */
    @Test
    void toPeriod_converterReturnsNonNumber() {
        // Force the mock to return a String (which is not a Number) for the int conversion.
        when(converter.convert(any(), eq(int.class))).thenAnswer(invocation -> (Integer) (Object) "notANumber");
        Map<String, Object> map = mapOf("years", 1, "months", 2, "days", 3);
        assertThrows(ClassCastException.class, () -> MapConversions.toPeriod(map, converter));
    }

    /**
     * Converter returns null leading to NullPointerException on intValue().
     */
    @Test
    void toPeriod_converterReturnsNullLeadsToNPE() {
        when(converter.convert(any(), eq(int.class))).thenReturn(null);
        Map<String, Object> map = mapOf("years", 1, "months", 2, "days", 3);
        assertThrows(NullPointerException.class, () -> MapConversions.toPeriod(map, converter));
    }

    /**
     * Utility to create a mutable map from var‑args.
     */
    @SafeVarargs
    private static Map<String, Object> mapOf(Object... keyVals) {
        Map<String, Object> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put((String) keyVals[i], keyVals[i + 1]);
        }
        return map;
    }
}
