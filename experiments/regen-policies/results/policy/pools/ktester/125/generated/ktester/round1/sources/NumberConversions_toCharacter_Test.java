package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toCharacter_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    /**
     * Instance‑level {@link Converter} – created fresh for each test to avoid cross‑test state.
     */
    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh Converter for each test; isolates side‑effects.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the static reference.
        sharedConverter = null;
    }

    /**
     * Parses a value specification used in the JSON test data.
     */
    private static Object parseValue(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number) {
            // already a numeric type (Integer, Long, Double, etc.)
            return raw;
        }
        String s = raw.toString();
        // BigInteger – format: "java.math.BigInteger:<decimal>"
        if (s.startsWith("java.math.BigInteger:")) {
            return new BigInteger(s.substring("java.math.BigInteger:".length()));
        }
        // BigDecimal – format: "java.math.BigDecimal:<decimal>"
        if (s.startsWith("java.math.BigDecimal:")) {
            return new BigDecimal(s.substring("java.math.BigDecimal:".length()));
        }
        // AtomicInteger – format: "java.util.concurrent.atomic.AtomicInteger:<value>"
        if (s.startsWith("java.util.concurrent.atomic.AtomicInteger:")) {
            return new AtomicInteger(Integer.parseInt(s.substring("java.util.concurrent.atomic.AtomicInteger:".length())));
        }
        // AtomicLong – format: "java.util.concurrent.atomic.AtomicLong:<value>"
        if (s.startsWith("java.util.concurrent.atomic.AtomicLong:")) {
            return new AtomicLong(Long.parseLong(s.substring("java.util.concurrent.atomic.AtomicLong:".length())));
        }
        // Duration – format: "java.time.Duration:<ISO-8601>"
        if (s.startsWith("java.time.Duration:")) {
            return Duration.parse(s.substring("java.time.Duration:".length()));
        }
        // Date – format: "java.util.Date:<epochMillis>"
        if (s.startsWith("java.util.Date:")) {
            return new Date(Long.parseLong(s.substring("java.util.Date:".length())));
        }
        // Instant – format: "java.time.Instant:<epochMillis>"
        if (s.startsWith("java.time.Instant:")) {
            return Instant.ofEpochMilli(Long.parseLong(s.substring("java.time.Instant:".length())));
        }
        // LocalDateTime – format: "java.time.LocalDateTime:<ISO>"
        if (s.startsWith("java.time.LocalDateTime:")) {
            return LocalDateTime.parse(s.substring("java.time.LocalDateTime:".length()));
        }
        // Double special values – e.g. "java.lang.Double:NaN"
        if (s.startsWith("java.lang.Double:")) {
            String val = s.substring("java.lang.Double:".length());
            switch(val) {
                case "NaN":
                    return Double.NaN;
                case "Infinity":
                    return Double.POSITIVE_INFINITY;
                case "-Infinity":
                    return Double.NEGATIVE_INFINITY;
                default:
                    return Double.valueOf(val);
            }
        }
        // Boolean, Map, etc. – for unsupported‑type tests we just return the raw string.
        return raw;
    }

    /**
     * Returns a {@link Converter} that always yields the supplied {@code long} value.
     */
    private static Converter mockConverterReturning(long forcedLong) {
        Converter mock = mock(Converter.class);
        // Stub any conversion that asks for a {@code Long} (or {@code long}) to return the forced value.
        when(mock.convert(any(), eq(Long.class))).thenReturn(forcedLong);
        when(mock.convert(any(), eq(long.class))).thenReturn(forcedLong);
        // Fallback – if the implementation uses a different overload we simply return the value for any call.
        when(mock.convert(any(), any())).thenReturn(forcedLong);
        return mock;
    }

    // ---------- valid conversions (within char range) ----------
    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Integer 65 -> 'A'
        Arguments.of(65, 'A'), // String "66" -> 'B'
        Arguments.of("66", 'B'), // Zero (lower bound)
        Arguments.of(0, '\u0000'), // Maximum char value
        Arguments.of(Character.MAX_VALUE, '\uffff'), // Typical in‑range value 1000 -> Unicode character Ϩ
        Arguments.of(1000, (char) 1000), // BigInteger 12345 -> 〹 (U+3039)
        Arguments.of("java.math.BigInteger:12345", '\u3039'), // BigDecimal 67 -> 'C'
        Arguments.of("java.math.BigDecimal:67", 'C'), // AtomicInteger 68 -> 'D'
        Arguments.of("java.util.concurrent.atomic.AtomicInteger:68", 'D'), // Double 69.0 -> 'E'
        Arguments.of(69.0, 'E'), // Duration PT70S -> 'F' (70)
        Arguments.of("java.time.Duration:PT70S", 'F'));
    }

    // ---------- out‑of‑range numeric values ----------
    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of(-1), Arguments.of(65536), Arguments.of("70000"), Arguments.of("-5"));
    }

    // ---------- unsupported or null inputs ----------
    private static Stream<Arguments> unsupportedProvider() {
        return Stream.of(Arguments.of((Object) null), Arguments.of(true), Arguments.of(Collections.emptyMap()));
    }

    // ---------- custom converter usage ----------
    private static Stream<Arguments> customConverterProvider() {
        return Stream.of(// Force long 42 -> '*'
        Arguments.of("anyObject", 42L, '*'), // Force long 65535 -> '\uffff'
        Arguments.of("anyObject", 65535L, '\uffff'));
    }

    // ---------- custom converter returning out‑of‑range ----------
    private static Stream<Arguments> customConverterOutOfRangeProvider() {
        return Stream.of(Arguments.of("anyObject", 70000L));
    }

    // ---------- non‑numeric string ----------
    private static Stream<Arguments> nonNumericStringProvider() {
        return Stream.of(Arguments.of("abc123"));
    }

    // ---------- floating‑point special values ----------
    private static Stream<Arguments> floatingSpecialProvider() {
        return Stream.of(Arguments.of("java.lang.Double:NaN"), Arguments.of("java.lang.Double:Infinity"), Arguments.of("java.lang.Double:-Infinity"));
    }

    // ---------- date/time types out of range ----------
    private static Stream<Arguments> dateTimeOutOfRangeProvider() {
        return Stream.of(Arguments.of("java.util.Date:1000000"), Arguments.of("java.time.Instant:1000000"), Arguments.of("java.time.LocalDateTime:2023-01-01T00:00"));
    }

    // ---------- atomic long out of range ----------
    private static Stream<Arguments> atomicLongOutOfRangeProvider() {
        return Stream.of(Arguments.of("java.util.concurrent.atomic.AtomicLong:100000"));
    }

    // ---------- big integer/decimal out of range ----------
    private static Stream<Arguments> bigNumberOutOfRangeProvider() {
        return Stream.of(Arguments.of("java.math.BigInteger:70000"), Arguments.of("java.math.BigDecimal:80000"));
    }

    @Test
    void toCharacter_fromIntegerWithinRange() {
        Integer source = 65;
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('A', result);
    }

    @Test
    void toCharacter_fromLongWithinRange() {
        Long source = 97L;
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('a', result);
    }

    @Test
    void toCharacter_fromStringNumericWithinRange() {
        String source = "48";
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('0', result);
    }

    @Test
    void toCharacter_fromByteWithinRange() {
        Byte source = 33;
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals('!', result);
    }

    @Test
    void toCharacter_fromNullReturnsDefaultChar() {
        Object source = null;
        char result = NumberConversions.toCharacter(source, converter);
        // Converter returns 0 for numeric primitives when source is null; 0 maps to '\u0000'.
        assertEquals('\u0000', result);
    }

    @Test
    void toCharacter_fromLongOutOfRange_throwsException() {
        Long source = (long) Character.MAX_VALUE + 1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @Test
    void toCharacter_fromNegativeNumber_throwsException() {
        Integer source = -1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @Test
    void toCharacter_fromStringNonNumeric_throwsException() {
        String source = "not-a-number";
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] valid conversion from {0}")
    @MethodSource("validConversionProvider")
    void toCharacter_validConversions(Object rawInput, char expected) {
        Object source = parseValue(rawInput);
        char result = NumberConversions.toCharacter(source, converter);
        assertEquals(expected, result, () -> "Expected character '" + expected + "' but got '" + result + "' for input: " + rawInput);
    }

    @ParameterizedTest(name = "[{index}] out‑of‑range value {0} throws IllegalArgumentException")
    @MethodSource("outOfRangeProvider")
    void toCharacter_outOfRangeValues(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] unsupported input {0} throws IllegalArgumentException")
    @MethodSource("unsupportedProvider")
    void toCharacter_unsupportedInputs(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range") || ex.getMessage().contains("cannot"));
    }

    @ParameterizedTest(name = "[{index}] custom converter forces value {1} -> char {2}")
    @MethodSource("customConverterProvider")
    void toCharacter_customConverter(Object rawInput, long forcedLong, char expected) {
        Converter mock = mockConverterReturning(forcedLong);
        char result = NumberConversions.toCharacter(parseValue(rawInput), mock);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] custom converter forces out‑of‑range value {1}")
    @MethodSource("customConverterOutOfRangeProvider")
    void toCharacter_customConverterOutOfRange(Object rawInput, long forcedLong) {
        Converter mock = mockConverterReturning(forcedLong);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(parseValue(rawInput), mock));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] non‑numeric string \"{0}\" throws IllegalArgumentException")
    @MethodSource("nonNumericStringProvider")
    void toCharacter_nonNumericString(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] floating‑point special value \"{0}\" throws IllegalArgumentException")
    @MethodSource("floatingSpecialProvider")
    void toCharacter_floatingSpecialValues(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] date/time out of range \"{0}\" throws IllegalArgumentException")
    @MethodSource("dateTimeOutOfRangeProvider")
    void toCharacter_dateTimeOutOfRange(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] atomic long out of range \"{0}\" throws IllegalArgumentException")
    @MethodSource("atomicLongOutOfRangeProvider")
    void toCharacter_atomicLongOutOfRange(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] big number out of range \"{0}\" throws IllegalArgumentException")
    @MethodSource("bigNumberOutOfRangeProvider")
    void toCharacter_bigNumberOutOfRange(Object rawInput) {
        Object source = parseValue(rawInput);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @Test
    void toCharacter_fromNullThrowsException() {
        Object source = null;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(source, converter));
        assertTrue(ex.getMessage().contains("out of range") || ex.getMessage().contains("null"));
    }
}