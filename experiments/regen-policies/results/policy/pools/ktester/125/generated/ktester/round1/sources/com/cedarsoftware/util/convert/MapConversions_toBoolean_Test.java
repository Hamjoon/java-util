package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class MapConversions_toBoolean_Test {

    /**
     * Converter instance used for all tests.
     */
    private Converter converter;

    /**
     * Real Converter used for the majority of tests (no special behaviour required).
     */
    private Converter realConverter;

    @Mock
    private Converter // Used in the “converter‑assisted” groups.
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class provides a no‑arg constructor that uses default options.
//         converter = new Converter();
//         realConverter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
        realConverter = null;
        mockConverter = null;
    }

    private static Stream<Arguments> directBooleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true), Arguments.of(Boolean.FALSE, false));
    }

    private static Stream<Arguments> stringVariationsProvider() {
        return Stream.of(Arguments.of("true", true), Arguments.of("false", false), Arguments.of("TRUE", true), Arguments.of("FALSE", false), Arguments.of("TrUe", true), Arguments.of(" false ", false), Arguments.of("", false), Arguments.of("yes", true), Arguments.of("no", false), Arguments.of("on", true), Arguments.of("off", false), Arguments.of("0", false), Arguments.of("2", true), Arguments.of("  YeS  ", true));
    }

    private static Stream<Arguments> numericProvider() {
        return Stream.of(Arguments.of(1, "int 1", true), Arguments.of(0, "int 0", false), Arguments.of(2, "int 2 (non‑zero)", true), Arguments.of(0L, "long 0L", false), Arguments.of(123L, "long 123L", true), Arguments.of(0.0d, "double 0.0d", false), Arguments.of(0.5d, "double 0.5d", true), Arguments.of(BigInteger.ZERO, "BigInteger.ZERO", false), Arguments.of(BigInteger.ONE, "BigInteger.ONE", true), Arguments.of(BigDecimal.ZERO, "BigDecimal.ZERO", false), Arguments.of(new BigDecimal("123.45"), "BigDecimal non‑zero", true), Arguments.of((byte) 0, "byte 0", false), Arguments.of((byte) 5, "byte 5", true), Arguments.of((short) 0, "short 0", false), Arguments.of((short) -3, "short -3 (non‑zero)", true));
    }

    private static Stream<Arguments> characterProvider() {
        return Stream.of(Arguments.of('t', true), Arguments.of('T', true), Arguments.of('f', false), Arguments.of('F', false), Arguments.of('1', true), Arguments.of('0', false));
    }

    private static Stream<Arguments> atomicBooleanProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), true), Arguments.of(new AtomicBoolean(false), false));
    }

    private static Stream<Arguments> mapProvider() {
        return Stream.of(// simple "value" key with Boolean
        Arguments.of(mapOf("value", true), true), // alternative "_v" key with String
        Arguments.of(mapOf("_v", "false"), false), // alternative "V" key with numeric 1
        Arguments.of(mapOf("V", 1), true), // unknown key – should yield null
        Arguments.of(mapOf("unknown", "true"), null), // both keys present – "value" takes precedence
        Arguments.of(mapOf("value", false, "_v", true), false), // only "_v" present with Boolean
        Arguments.of(mapOf("_v", true), true), // "value" present with null value
        Arguments.of(mapOf("value", null), null), // empty map
        Arguments.of(Collections.emptyMap(), null), // "value" as string "yes"
        Arguments.of(mapOf("value", "yes"), true), // "value" as numeric zero
        Arguments.of(mapOf("value", 0), false), // "value" as numeric non‑zero
        Arguments.of(mapOf("value", 2), true), // alternative "V" with string "false"
        Arguments.of(mapOf("V", "false"), false));
    }

//     private static Map<String, Object> mapOf(Object... keyValues) {
//         Map<String, Object> map = new HashMap<>();
//         map.put(key, value);
//         return map;
//     }

    /**
     * Simple helper to create a map from var‑args.
     */
    private static Map<String, Object> mapOf(String key, Object value) {
        Map<String, Object> map = new HashMap<>();
        map.put(key, value);
        return map;
    }

    @Test
    void toBoolean_givenBooleanTrue_returnsTrue() {
        Boolean source = Boolean.TRUE;
        Boolean result = MapConversions.toBoolean(source, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenBooleanFalse_returnsFalse() {
        Boolean source = Boolean.FALSE;
        Boolean result = MapConversions.toBoolean(source, converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenStringTrue_returnsTrue() {
        String source = "true";
        Boolean result = MapConversions.toBoolean(source, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenStringFalse_returnsFalse() {
        String source = "false";
        Boolean result = MapConversions.toBoolean(source, converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenMapWithValueKeyContainingTrue_returnsTrue() {
        Map<String, Object> map = new HashMap<>();
        // The MapConversions implementation looks for the special key "_v" (constant V) or "value".
        map.put(MapConversions.V, "true");
        Boolean result = MapConversions.toBoolean(map, converter);
        assertTrue(result);
    }

    @Test
    void toBoolean_givenMapWithValueKeyContainingFalse_returnsFalse() {
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, "false");
        Boolean result = MapConversions.toBoolean(map, converter);
        assertFalse(result);
    }

    @Test
    void toBoolean_givenNull_returnsNull() {
        Object source = null;
        Boolean result = MapConversions.toBoolean(source, converter);
        assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] from={0} => expected={1}")
    @MethodSource("directBooleanProvider")
    void toBoolean_directBoolean(Object from, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from=\"{0}\" => expected={1}")
    @MethodSource("stringVariationsProvider")
    void toBoolean_stringVariations(String from, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} ({1}) => expected={2}")
    @MethodSource("numericProvider")
    void toBoolean_numeric(Object from, String description, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, null);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] from=''{0}'' => expected={1}")
    @MethodSource("characterProvider")
    void toBoolean_character(Character from, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from=AtomicBoolean({0}) => expected={1}")
    @MethodSource("atomicBooleanProvider")
    void toBoolean_atomicBoolean(AtomicBoolean from, Boolean expected) {
        Boolean result = MapConversions.toBoolean(from, null);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] map={0} => expected={1}")
    @MethodSource("mapProvider")
    void toBoolean_mapBased(Map<String, Object> map, Boolean expected) {
        Boolean result = MapConversions.toBoolean(map, null);
        assertEquals(expected, result);
    }

    @Test
    void toBoolean_nullSource_returnsNull() {
        assertNull(MapConversions.toBoolean(null, null));
    }

    @Test
    void toBoolean_unsupportedObject_returnsNull() {
        Object unsupported = new Object();
        assertNull(MapConversions.toBoolean(unsupported, null));
    }

    @Test
    void toBoolean_converterReturnsTrueForMaybe() {
        // Mock converter: when asked to convert "maybe" to Boolean, return true.
        when(mockConverter.convert("maybe", Boolean.class)).thenReturn(Boolean.TRUE);
        Boolean result = MapConversions.toBoolean("maybe", mockConverter);
        assertTrue(result);
        verify(mockConverter).convert("maybe", Boolean.class);
    }

//     @Test
//     void toBoolean_converterThrowsConversionException() {
//         // Mock converter throws a checked ConversionException.
//         when(mockConverter.convert(42, Boolean.class)).thenThrow(new ConversionException("cannot convert"));
//         ConversionException ex = assertThrows(ConversionException.class, () -> MapConversions.toBoolean(42, mockConverter));
//         assertEquals("cannot convert", ex.getMessage());
//         verify(mockConverter).convert(42, Boolean.class);
//     }

    @Test
    void toBoolean_converterReturnsNullWhenUnableToDecide() {
        // Mock converter returns null for any input.
        when(mockConverter.convert("maybe", Boolean.class)).thenReturn(null);
        Boolean result = MapConversions.toBoolean("maybe", mockConverter);
        assertNull(result);
        verify(mockConverter).convert("maybe", Boolean.class);
    }

    @Test
    void toBoolean_converterThrowsIllegalArgumentException_isPropagated() {
        // Mock converter throws an unchecked exception.
        when(mockConverter.convert("maybe", Boolean.class)).thenThrow(new IllegalArgumentException("bad argument"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toBoolean("maybe", mockConverter));
        assertEquals("bad argument", ex.getMessage());
        verify(mockConverter).convert("maybe", Boolean.class);
    }
}