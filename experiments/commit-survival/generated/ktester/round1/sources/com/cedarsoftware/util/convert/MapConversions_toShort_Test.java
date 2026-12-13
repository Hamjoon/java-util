package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toShort_Test {

    /**
     * Mocked {@link Converter} that will be used by the method under test.
     */
    @Mock
    private Converter converter;

    /**
     * A simple map that mimics the structure expected by {@code fromMap}.
     */
    private Map<String, Object> map;

    /**
     * Mocked {@link Converter} used by the earlier explicit tests.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Custom converter used in one test case – it upper‑cases a string before delegating
     * to the identity conversion (which ultimately parses the number).
     */
//     static class UpperCaseStringToShortConverter extends Converter {

//         @Override
//         public <T> T convert(Object from, Class<T> to) {
//             if (from == null) {
//                 return null;
//             }
//             if (from instanceof String) {
//                 String upper = ((String) from).toUpperCase(Locale.ROOT);
//                 // Re‑use the identity conversion logic for parsing.
//                 return IdentityConverter.INSTANCE.convert(upper, to);
//             }
//             // Fallback to identity behaviour for non‑String inputs.
//             return IdentityConverter.INSTANCE.convert(from, to);
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh map before each test.
        map = new HashMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockConverter);
    }

    /**
     * Provides the "Valid conversions" test cases.
     */
    private static Stream<Arguments> validConversionProvider() {
        // A real Converter instance that performs the library's default conversion logic.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        Converter identity = new Converter(new ConverterOptions() {
        });
        return Stream.of(// Direct Short instance should be returned unchanged.
        Arguments.of((short) 5, identity, (short) 5, null, "Direct Short instance should be returned unchanged."), // Integer numeric value is converted to Short via standard narrowing conversion.
        Arguments.of(Integer.valueOf(123), identity, (short) 123, null, "Integer numeric value is converted to Short via standard narrowing conversion."), // String containing a valid decimal number is parsed to Short.
        Arguments.of("42", identity, (short) 42, null, "String containing a valid decimal number is parsed to Short."), // Map with key \"value\" holding a Number is extracted and converted to Short.
        Arguments.of(Map.of(MapConversions.VALUE, 7), identity, (short) 7, null, "Map with key \"value\" holding a Number is extracted and converted to Short."), // Map with the legacy key \"_v\" holding a numeric String is extracted and parsed.
        Arguments.of(Map.of(MapConversions.V, "9"), identity, (short) 9, null, "Map with the legacy key \"_v\" holding a numeric String is extracted and parsed."), // Nested map where the inner map contains the actual value; fromMap should drill down.
        Arguments.of(Map.of(MapConversions.VALUE, Map.of(MapConversions.VALUE, "12")), identity, (short) 12, null, "Nested map where the inner map contains the actual value; fromMap should drill down."));
    }

    /**
     * Provides the "Invalid conversions / error handling" and "Null and missing inner values" cases.
     */
    private static Stream<Arguments> invalidConversionProvider() {
        Converter identity = new Converter(new ConverterOptions() {
        });
        return Stream.of(// String that cannot be parsed as a number should cause a NumberFormatException.
        Arguments.of("abc", identity, null, NumberFormatException.class, "String that cannot be parsed as a number should cause NumberFormatException."), // Map missing any recognised keys should result in IllegalArgumentException.
        Arguments.of(Map.of("foo", 1), identity, null, IllegalArgumentException.class, "Map missing recognised keys should result in IllegalArgumentException."), // Numeric value that does not fit into a Short range should cause IllegalArgumentException.
        Arguments.of(Long.valueOf(32768L), identity, null, IllegalArgumentException.class, "Numeric value exceeding Short.MAX_VALUE should cause IllegalArgumentException."), // Unsupported source type should result in ClassCastException.
        Arguments.of(new Object(), identity, null, ClassCastException.class, "Unsupported source type should result in ClassCastException."), // Nested map without a recognised key should cause IllegalArgumentException.
        Arguments.of(Map.of(MapConversions.VALUE, Map.of()), identity, null, IllegalArgumentException.class, "Nested map without a recognised key should cause IllegalArgumentException."));
    }

    /**
     * Verify that a map containing a {@code "value"} entry is handed to the
     * {@link Converter} and the converted {@link Short} is returned.
     */
    @Test
    void toShort_usesConverterAndReturnsResult() {
        // GIVEN
        Integer sourceValue = 123;
        map.put("value", sourceValue);
        Short expected = 123;
        when(mockConverter.convert(sourceValue, Short.class)).thenReturn(expected);
        // WHEN
        Short actual = MapConversions.toShort(map, mockConverter);
        // THEN
        assertEquals(expected, actual, "The converted Short should be returned");
        verify(mockConverter, times(1)).convert(sourceValue, Short.class);
    }

    /**
     * When the source map does not contain the {@code "value"} key,
     * {@code fromMap} (and therefore {@code toShort}) should delegate a {@code null}
     * value to the {@link Converter}.  The mock is set up to return {@code null}
     * for that case.
     */
    @Test
    void toShort_missingValueKey_returnsNull() {
        // GIVEN
        when(mockConverter.convert(null, Short.class)).thenReturn(null);
        // WHEN
        Short actual = MapConversions.toShort(map, mockConverter);
        // THEN
        assertNull(actual, "When the map lacks a 'value' entry the result should be null");
        verify(mockConverter, times(1)).convert(null, Short.class);
    }

    /**
     * Passing {@code null} as the source object should result in {@code null}
     * without invoking the {@link Converter}.
     */
    @Test
    void toShort_nullSource_returnsNullWithoutCallingConverter() {
        // WHEN
        Short actual = MapConversions.toShort(null, mockConverter);
        // THEN
        assertNull(actual, "A null source should produce a null result");
        verifyNoInteractions(mockConverter);
    }

    /**
     * If the {@link Converter} returns {@code null} for a non‑null source value,
     * the method should propagate that {@code null}.
     */
    @Test
    void toShort_converterReturnsNull_propagatesNull() {
        // GIVEN
        String sourceValue = "not-a-number";
        map.put("value", sourceValue);
        when(mockConverter.convert(sourceValue, Short.class)).thenReturn(null);
        // WHEN
        Short actual = MapConversions.toShort(map, mockConverter);
        // THEN
        assertNull(actual, "A null conversion result should be propagated");
        verify(mockConverter, times(1)).convert(sourceValue, Short.class);
    }

    /**
     * Valid conversion scenarios – the method should return the expected {@link Short}
     * value without throwing.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validConversionProvider")
    void toShort_validConversions(Object from, Converter converter, Short expected, Class<? extends Throwable> ignored, String description) {
        Short actual = MapConversions.toShort(from, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Invalid conversion / error‑handling scenarios – the method is expected to throw
     * the specified exception type.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("invalidConversionProvider")
    void toShort_invalidConversions(Object from, Converter converter, Short ignored, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MapConversions.toShort(from, converter), description);
    }

    @Test
    void toShort_nullInput_returnsNull() {
        Short actual = MapConversions.toShort(null, new Converter(new ConverterOptions() {
        }));
        assertNull(actual, "Null input should be propagated as null.");
    }

    @Test
    void toShort_mapWithNullValue_returnsNull() {
        Map<String, Object> src = Map.of(MapConversions.VALUE, null);
        Short actual = MapConversions.toShort(src, new Converter(new ConverterOptions() {
        }));
        assertNull(actual, "Map with key \"value\" but null value should result in null output.");
    }
}