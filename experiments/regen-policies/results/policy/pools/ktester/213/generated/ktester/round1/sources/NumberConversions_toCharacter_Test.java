package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;

class NumberConversions_toCharacter_Test {

    /**
     * Shared Converter instance used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default options is sufficient for the tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    private static Stream<Arguments> validCharacterProvider() {
        return Stream.of(// Integer within range
        Arguments.of(65, 'A'), // Zero value
        Arguments.of(0, '\u0000'), // String representing the max char value
        Arguments.of("65535", '\uffff'), // Typical in‑range numeric value
        Arguments.of(12345, (char) 12345), // Double whole‑number
        Arguments.of(65.0d, 'A'), // Double with fractional part (truncates toward zero)
        Arguments.of(66.9d, 'B'), // String representing a floating‑point number
        Arguments.of("67.0", 'C'), // Float primitive
        Arguments.of(68.0f, 'D'), // BigDecimal
        Arguments.of(new BigDecimal("69"), 'E'), // BigInteger
        Arguments.of(new BigInteger("70"), 'F'), // AtomicInteger
        Arguments.of(new AtomicInteger(71), 'G'), // AtomicLong
        Arguments.of(new AtomicLong(72L), 'H'), // Boundary – max char code as int
        Arguments.of(65535, '\uffff'), // String "0"
        Arguments.of("0", '\u0000'), // Explicit integer zero (duplicate check)
        Arguments.of(Integer.valueOf(0), '\u0000'), // Mid‑range value
        Arguments.of(32767, (char) 32767), // Primitive wrappers
        Arguments.of(Byte.valueOf((byte) 73), 'I'), Arguments.of(Short.valueOf((short) 74), 'J'), Arguments.of(Integer.valueOf(75), 'K'), Arguments.of(Long.valueOf(76L), 'L'));
    }

    private static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(Arguments.of(-1), Arguments.of(70000), // BigDecimal out of range
        Arguments.of(new BigDecimal("70000")), // BigInteger out of range
        Arguments.of(new BigInteger("80000")));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// Non‑numeric string
        Arguments.of("abc", "non‑numeric string"), // Null input
        Arguments.of(null, "null input"), // Empty string
        Arguments.of("", "empty string"), // Whitespace‑only string
        Arguments.of("   ", "whitespace string"), // Boolean true
        Arguments.of(Boolean.TRUE, "boolean true"), // Boolean false
        Arguments.of(Boolean.FALSE, "boolean false"), // Array (int[])
        Arguments.of(new int[] { 1, 2, 3 }, "int array"), // Collection (Map with a list)
        Arguments.of(Collections.singletonMap("list", Arrays.asList(4, 5)), "map containing a list"), // Special floating‑point values
        Arguments.of(Double.NaN, "Double.NaN"), Arguments.of(Double.POSITIVE_INFINITY, "Double.POSITIVE_INFINITY"), Arguments.of(Float.NEGATIVE_INFINITY, "Float.NEGATIVE_INFINITY"), // Character object (should not be considered numeric for toLong)
        Arguments.of(Character.valueOf('Z'), "Character instance"));
    }

    @Test
    void toCharacter_fromIntegerWithinRange_returnsCorrectChar() {
        // given
        // ASCII 'A'
        Integer source = 65;
        // when
        char result = NumberConversions.toCharacter(source, converter);
        // then
        assertEquals('A', result);
    }

    @Test
    void toCharacter_fromStringWithinRange_returnsCorrectChar() {
        // given
        // ASCII 'B'
        String source = "66";
        // when
        char result = NumberConversions.toCharacter(source, converter);
        // then
        assertEquals('B', result);
    }

    @Test
    void toCharacter_fromCharacterReturnsSameChar() {
        // given
        Character source = 'C';
        // when
        char result = NumberConversions.toCharacter(source, converter);
        // then
        assertEquals('C', result);
    }

    @Test
    void toCharacter_fromLongWithinRange_returnsCorrectChar() {
        // given
        // Greek capital letter Omega (Ω)
        Long source = 0x03A9L;
        // when
        char result = NumberConversions.toCharacter(source, converter);
        // then
        assertEquals('\u03A9', result);
    }

    @Test
    void toCharacter_valueGreaterThanMax_throwsIllegalArgumentException() {
        // given
        // 65536
        int outOfRange = Character.MAX_VALUE + 1;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(outOfRange, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @Test
    void toCharacter_negativeValue_throwsIllegalArgumentException() {
        // given
        int negative = -5;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(negative, converter));
        assertTrue(ex.getMessage().contains("out of range"));
    }

    @ParameterizedTest(name = "[{index}] from={0} => expected=''{1}''")
    @MethodSource("validCharacterProvider")
    void toCharacter_validValues(Object from, char expected) {
        // when
        char result = NumberConversions.toCharacter(from, converter);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] from={0} should throw IllegalArgumentException")
    @MethodSource("outOfRangeProvider")
    void toCharacter_outOfRangeValues(Object from) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
        // The message must contain the offending value.
        assertTrue(ex.getMessage().contains("out of range"), () -> "Exception message does not contain expected text: " + ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] from={0} (type={1}) should throw IllegalArgumentException")
    @MethodSource("invalidInputProvider")
    void toCharacter_invalidInputs(Object from, String description) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(from, converter));
        // For most cases we only need to ensure an exception is thrown.
        // For the special “out of range” cases we already covered them above.
        assertNotNull(ex.getMessage(), "Exception message should not be null");
    }

    @Test
    void toCharacter_negativeValue_messageContainsValue() {
        int negative = -5;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(negative, converter));
        assertTrue(ex.getMessage().contains(String.valueOf(negative)), "Exception message should contain the offending value");
    }

    @Test
    void toCharacter_valueGreaterThanMax_messageContainsValue() {
        // 65536
        int tooBig = Character.MAX_VALUE + 1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> NumberConversions.toCharacter(tooBig, converter));
        assertTrue(ex.getMessage().contains(String.valueOf(tooBig)), "Exception message should contain the offending value");
    }
}