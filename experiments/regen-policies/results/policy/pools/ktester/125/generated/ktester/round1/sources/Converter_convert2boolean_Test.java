package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convert2boolean_Test {

    static Stream<Arguments> booleanPrimitiveProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, true, "Boolean.TRUE should become true"), Arguments.of(Boolean.FALSE, false, "Boolean.FALSE should become false"));
    }

    static Stream<Arguments> stringTruthinessProvider() {
        return Stream.of(Arguments.of("true", true, "String \"true\" (case‑insensitive) maps to true"), Arguments.of("TRUE", true, "String \"TRUE\" (case‑insensitive) maps to true"), Arguments.of("false", false, "String \"false\" (case‑insensitive) maps to false"), Arguments.of("FALSE", false, "String \"FALSE\" (case‑insensitive) maps to false"), Arguments.of("yes", true, "String \"yes\" is treated as a truthy value"), Arguments.of("No", false, "String \"No\" is treated as a falsy value"), Arguments.of("1", true, "Numeric string \"1\" is interpreted as true"), Arguments.of("0", false, "Numeric string \"0\" is interpreted as false"), Arguments.of("on", true, "String \"on\" is a truthy synonym"), Arguments.of("off", false, "String \"off\" is a falsy synonym"), Arguments.of("randomText", false, "Unrecognised strings default to false"));
    }

    static Stream<Arguments> numericTruthinessProvider() {
        return Stream.of(Arguments.of(0, false, "Integer zero is falsy"), Arguments.of(42, true, "Any non‑zero integer is truthy"), Arguments.of(-7, true, "Negative non‑zero integers are also truthy"), Arguments.of(0.0, false, "Floating‑point zero is falsy"), Arguments.of(0.0001, true, "Any non‑zero floating‑point number is truthy"), Arguments.of(-0.5, true, "Negative non‑zero floating‑point numbers are truthy"), Arguments.of(0.0d, false, "Scientific notation zero remains falsy"), Arguments.of(1000.0d, true, "Scientific notation non‑zero number is truthy"), Arguments.of(new BigDecimal("10"), true, "BigDecimal 10 should become true"), Arguments.of(new BigDecimal("0"), false, "BigDecimal 0 should become false"), Arguments.of(new BigInteger("42"), true, "BigInteger 42 should become true"), Arguments.of(new BigInteger("0"), false, "BigInteger 0 should become false"));
    }

    static Stream<Arguments> characterTruthinessProvider() {
        return Stream.of(Arguments.of('t', true, "Character 't' (or 'T') is interpreted as true"), Arguments.of('F', false, "Character 'F' (or 'f') is interpreted as false"), Arguments.of('1', true, "Character '1' maps to true"), Arguments.of('0', false, "Character '0' maps to false"), Arguments.of('x', false, "Any other character defaults to false"));
    }

    static Stream<Arguments> collectionTruthinessProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), false, "Empty list/array is falsy"), Arguments.of(Arrays.asList(1, 2, 3), true, "Non‑empty list/array is truthy"), Arguments.of(Collections.emptyMap(), false, "Empty map is falsy"), Arguments.of(Collections.singletonMap("key", "value"), true, "Non‑empty map is truthy"), Arguments.of(Collections.emptySet(), false, "Empty Set is falsy"), Arguments.of(new HashSet<>(Arrays.asList(1, 2)), true, "Non‑empty Set is truthy"));
    }

    static Stream<Arguments> atomicBooleanProvider() {
        return Stream.of(Arguments.of(new AtomicBoolean(true), true, "AtomicBoolean true converts to true"), Arguments.of(new AtomicBoolean(false), false, "AtomicBoolean false converts to false"));
    }

    static Stream<Arguments> unsupportedTypesProvider() {
        return Stream.of(Arguments.of(CharBuffer.wrap("test"), "CharBuffer is not a supported source type for boolean conversion"), Arguments.of(ByteBuffer.wrap(new byte[] { 0x01, 0x02, 0x03 }), "ByteBuffer is not a supported source type for boolean conversion"), Arguments.of(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"), "UUID cannot be sensibly interpreted as a boolean"), Arguments.of(DayOfWeek.MONDAY, "Enum values are not convertible to boolean by default"), Arguments.of(new Object(), "A plain Object instance has no defined boolean conversion"));
    }

    @Test
    @DisplayName("convert2boolean returns false for null input")
    void testNullReturnsFalse() {
        assertFalse(Converter.convert2boolean(null), "A null source should be interpreted as false");
    }

    @Test
    @DisplayName("convert2boolean correctly converts Boolean values")
    void testBooleanValues() {
        assertTrue(Converter.convert2boolean(Boolean.TRUE), "Boolean.TRUE should become true");
        assertFalse(Converter.convert2boolean(Boolean.FALSE), "Boolean.FALSE should become false");
    }

    @Test
    @DisplayName("convert2boolean correctly converts String representations")
    void testStringValues() {
        assertTrue(Converter.convert2boolean("true"), "String \"true\" should become true");
        assertTrue(Converter.convert2boolean("TRUE"), "Case‑insensitive \"TRUE\" should become true");
        assertFalse(Converter.convert2boolean("false"), "String \"false\" should become false");
        assertFalse(Converter.convert2boolean("FALSE"), "Case‑insensitive \"FALSE\" should become false");
        // Any non‑boolean string that can be parsed as a number follows numeric rules
        assertTrue(Converter.convert2boolean("1"), "String \"1\" should become true");
        assertFalse(Converter.convert2boolean("0"), "String \"0\" should become false");
    }

    @Test
    @DisplayName("convert2boolean correctly converts numeric values")
    void testNumericValues() {
        assertTrue(Converter.convert2boolean(1), "Integer 1 should become true");
        assertFalse(Converter.convert2boolean(0), "Integer 0 should become false");
        assertTrue(Converter.convert2boolean(123L), "Long 123 should become true");
        assertFalse(Converter.convert2boolean(0L), "Long 0 should become false");
        assertTrue(Converter.convert2boolean(0.5f), "Float 0.5 should become true");
        assertFalse(Converter.convert2boolean(0.0d), "Double 0.0 should become false");
        assertTrue(Converter.convert2boolean(new java.math.BigDecimal("10")), "BigDecimal 10 should become true");
        assertFalse(Converter.convert2boolean(new java.math.BigDecimal("0")), "BigDecimal 0 should become false");
        assertTrue(Converter.convert2boolean(new java.math.BigInteger("42")), "BigInteger 42 should become true");
        assertFalse(Converter.convert2boolean(new java.math.BigInteger("0")), "BigInteger 0 should become false");
    }

    @Test
    @DisplayName("convert2boolean treats other objects as false when conversion is not possible")
    void testUnsupportedConversion() {
        // An object that has no obvious boolean conversion – the converter falls back to false.
        Object unknown = new Object();
        assertFalse(Converter.convert2boolean(unknown), "An unsupported type should result in false");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("booleanPrimitiveProvider")
    void testBooleanPrimitives(Object input, boolean expected, String description) {
        assertEquals(expected, Converter.convert2boolean(input), description);
    }

    @ParameterizedTest(name = "{index}: '{0}' → {1}")
    @MethodSource("characterTruthinessProvider")
    void testCharacterValues(Character input, boolean expected, String description) {
        assertEquals(expected, Converter.convert2boolean(input), description);
    }

    @ParameterizedTest(name = "{index}: {0} → {1}")
    @MethodSource("collectionTruthinessProvider")
    void testCollectionSizes(Object input, boolean expected, String description) {
        assertEquals(expected, Converter.convert2boolean(input), description);
    }

    @ParameterizedTest(name = "{index}: AtomicBoolean({0}) → {1}")
    @MethodSource("atomicBooleanProvider")
    void testAtomicBoolean(AtomicBoolean input, boolean expected, String description) {
        assertEquals(expected, Converter.convert2boolean(input), description);
    }

    @Test
    @DisplayName("AtomicInteger conversion throws IllegalArgumentException")
    void testAtomicIntegerUnsupported() {
        AtomicInteger ai = new AtomicInteger(5);
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(ai), "AtomicInteger is not directly convertible to primitive boolean");
    }

    @Test
    @DisplayName("AtomicLong conversion throws IllegalArgumentException")
    void testAtomicLongUnsupported() {
        AtomicLong al = new AtomicLong(0L);
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(al), "AtomicLong is not directly convertible to primitive boolean");
    }

    @Test
    @DisplayName("Malformed numeric string throws NumberFormatException")
    void testMalformedNumericString() {
        assertThrows(NumberFormatException.class, () -> Converter.convert2boolean("12abc"), "String that looks numeric but contains non‑digit characters should cause NumberFormatException");
    }

    @ParameterizedTest(name = "{index}: {0} throws IllegalArgumentException")
    @MethodSource("unsupportedTypesProvider")
    void testUnsupportedTypes(Object input, String description) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(input), description);
    }

    @Test
    @DisplayName("Null elements collection (simulating missing Set placeholder) throws IllegalArgumentException")
    void testMissingSetPlaceholderFields() {
        // Simulate a malformed Set placeholder by passing a null reference where a Set is expected.
        Set<?> nullSet = null;
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2boolean(nullSet), "Null Set placeholder should cause IllegalArgumentException");
    }

    @Test
    @DisplayName("Set without elements (empty) is evaluated correctly")
    void testEmptySetEvaluatedCorrectly() {
        // An empty Set is a valid collection; conversion should return false (falsy).
        Set<Integer> empty = Collections.emptySet();
        assertFalse(Converter.convert2boolean(empty), "Empty Set should be evaluated as false");
    }
}
