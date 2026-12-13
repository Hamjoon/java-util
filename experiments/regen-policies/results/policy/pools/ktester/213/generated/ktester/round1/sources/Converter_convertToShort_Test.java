package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToShort_Test {

    static Stream<Arguments> numericWithinRangeProvider() {
        return Stream.of(// Integer
        Arguments.of(123, (short) 123), // Long (value fits in Short)
        Arguments.of(32767L, (short) 32767), // Double (fractional part dropped)
        Arguments.of(12.34, (short) 12), // Negative Double (truncates toward zero)
        Arguments.of(-5.6, (short) -5), // Byte (auto‑boxed)
        Arguments.of((byte) 10, (short) 10), // BigDecimal (truncates fractional part)
        Arguments.of(new BigDecimal("123.99"), (short) 123), // BigInteger (within range)
        Arguments.of(new BigInteger("200"), (short) 200));
    }

    static Stream<Arguments> numericStringProvider() {
        return Stream.of(Arguments.of("456", (short) 456), Arguments.of("-12", (short) -12), Arguments.of("  78  ", (short) 78));
    }

    static Stream<Arguments> malformedStringProvider() {
        return Stream.of(Arguments.of("abc", NumberFormatException.class), Arguments.of("0x10", NumberFormatException.class));
    }

    static Stream<Arguments> booleanProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, (short) 1), Arguments.of(Boolean.FALSE, (short) 0));
    }

    static Stream<Arguments> characterProvider() {
        return Stream.of(// Unicode 65
        Arguments.of('A', (short) 65), // Unicode 48
        Arguments.of('0', (short) 48));
    }

    static Stream<Arguments> outOfRangeProvider() {
        return Stream.of(// Integer too large
        Arguments.of(40000), // Integer too small
        Arguments.of(-40000), // Long too large
        Arguments.of(40000L), // BigDecimal exceeding range
        Arguments.of(new BigDecimal("40000.99")), // BigInteger exceeding range
        Arguments.of(new BigInteger("40000")));
    }

    static Stream<Arguments> stringEdgeCaseProvider() {
        return Stream.of(// Explicit plus sign
        Arguments.of("+123", (short) 123), // Scientific notation not supported
        Arguments.of("1e2", NumberFormatException.class), // Empty string
        Arguments.of("", NumberFormatException.class), // Whitespace only
        Arguments.of("   ", NumberFormatException.class));
    }

    static Stream<Arguments> temporalProvider() {
        return Stream.of(// java.util.Date (milliseconds since epoch)
        Arguments.of(new Date(123L), (short) 123), // java.time.Instant (seconds since epoch)
        Arguments.of(Instant.ofEpochSecond(200L), (short) 200), // LocalDateTime (seconds part after epoch, ignoring date)
        Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 30), (short) 30), // ZonedDateTime (seconds after epoch)
        Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 1, 0, 0, ZoneOffset.UTC), (short) 60));
    }

    static Stream<Arguments> unsupportedCollectionProvider() {
        return Stream.of(Arguments.of(List.of(1, 2, 3)), Arguments.of(Map.of("a", 1)), Arguments.of(new int[] { 1, 2, 3 }));
    }

    @Test
    @DisplayName("convertToShort(null) should return null")
    void testConvertNullReturnsNull() {
        Short result = Converter.convertToShort(null);
        assertNull(result, "Converting a null source should yield null for the wrapper type");
    }

    @Test
    @DisplayName("convertToShort(Number) should convert using Number.shortValue()")
    void testConvertFromNumber() {
        // Integer
        Short fromInt = Converter.convertToShort(123);
        assertEquals(Short.valueOf((short) 123), fromInt);
        // Long
        Short fromLong = Converter.convertToShort(456L);
        assertEquals(Short.valueOf((short) 456), fromLong);
        // Double (fractional part is dropped)
        Short fromDouble = Converter.convertToShort(78.99);
        assertEquals(Short.valueOf((short) 78), fromDouble);
        // Byte
        Short fromByte = Converter.convertToShort((byte) 12);
        assertEquals(Short.valueOf((short) 12), fromByte);
        // BigDecimal
        Short fromBigDecimal = Converter.convertToShort(new BigDecimal("321"));
        assertEquals(Short.valueOf((short) 321), fromBigDecimal);
        // BigInteger
        Short fromBigInteger = Converter.convertToShort(new BigInteger("654"));
        assertEquals(Short.valueOf((short) 654), fromBigInteger);
    }

    @Test
    @DisplayName("convertToShort(String) should parse numeric strings")
    void testConvertFromString() {
        Short fromNumericString = Converter.convertToShort("199");
        assertEquals(Short.valueOf((short) 199), fromNumericString);
        // Leading/trailing whitespace is tolerated by the underlying conversion logic
        Short fromPaddedString = Converter.convertToShort("  42  ");
        assertEquals(Short.valueOf((short) 42), fromPaddedString);
    }

    @Test
    @DisplayName("convertToShort(Boolean) should map true→1 and false→0")
    void testConvertFromBoolean() {
        Short trueResult = Converter.convertToShort(Boolean.TRUE);
        assertEquals(Short.valueOf((short) 1), trueResult);
        Short falseResult = Converter.convertToShort(Boolean.FALSE);
        assertEquals(Short.valueOf((short) 0), falseResult);
    }

    @Test
    @DisplayName("convertToShort(Character) should use the character's numeric value")
    void testConvertFromCharacter() {
        // 'A' == 65
        Short fromChar = Converter.convertToShort('A');
        assertEquals(Short.valueOf((short) 65), fromChar);
    }

    @Test
    @DisplayName("convertToShort(Object that is already a Short) should return the same value")
    void testConvertFromShortInstance() {
        Short original = Short.valueOf((short) 77);
        Short result = Converter.convertToShort(original);
        assertSame(original, result, "When the source is already a Short, the same instance should be returned");
    }

    @Test
    @DisplayName("convertToShort(Object) with out‑of‑range value should follow Number.shortValue() semantics")
    void testConvertOutOfRange() {
        // 40000 exceeds Short.MAX_VALUE (32767); shortValue() wraps the low 16 bits.
        Short wrapped = Converter.convertToShort(40000);
        assertEquals(Short.valueOf((short) 40000), wrapped);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → expected={1}")
    @MethodSource("numericWithinRangeProvider")
    @DisplayName("Numeric types within Short range")
    void testNumericWithinRange(Object from, short expected) {
        Short result = Converter.convertToShort(from);
        assertEquals(Short.valueOf(expected), result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: \"{0}\" → {1}")
    @MethodSource("numericStringProvider")
    @DisplayName("String numeric conversions")
    void testStringNumericConversions(String source, short expected) {
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf(expected), result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: \"{0}\" → throws {1}")
    @MethodSource("malformedStringProvider")
    @DisplayName("Malformed string inputs")
    void testMalformedStringConversions(String source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToShort(source), "Converting \"" + source + "\" should throw " + expectedException.getSimpleName());
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: Boolean {0} → {1}")
    @MethodSource("booleanProvider")
    @DisplayName("Boolean to Short conversion")
    void testBooleanConversions(Boolean source, short expected) {
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf(expected), result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: Char '{0}' → {1}")
    @MethodSource("characterProvider")
    @DisplayName("Character to Short conversion")
    void testCharacterConversions(Character source, short expected) {
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf(expected), result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} → throws IllegalArgumentException")
    @MethodSource("outOfRangeProvider")
    @DisplayName("Out‑of‑range numeric conversions")
    void testOutOfRangeNumeric(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(source), "Value " + source + " is outside Short range and should cause IllegalArgumentException");
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: \"{0}\" → {1}")
    @MethodSource("stringEdgeCaseProvider")
    @DisplayName("String edge‑case conversions")
    void testStringEdgeCases(String source, Object expected) {
        if (expected instanceof Class) {
            // Expected exception
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> Converter.convertToShort(source));
        } else {
            // Expected numeric value
            short expectedShort = ((Number) expected).shortValue();
            Short result = Converter.convertToShort(source);
            assertEquals(Short.valueOf(expectedShort), result);
        }
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0} → {1}")
    @MethodSource("temporalProvider")
    @DisplayName("Temporal objects to Short conversion")
    void testTemporalConversions(Object source, short expected) {
        Short result = Converter.convertToShort(source);
        assertEquals(Short.valueOf(expected), result);
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0} → throws IllegalArgumentException")
    @MethodSource("unsupportedCollectionProvider")
    @DisplayName("Unsupported collection/array conversions")
    void testUnsupportedCollections(Object source) {
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(source), "Conversion from " + source.getClass().getSimpleName() + " should not be supported");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Conversion from an arbitrary Object should throw IllegalArgumentException")
    void testUnsupportedObject() {
        Object unsupported = new Object();
        assertThrows(IllegalArgumentException.class, () -> Converter.convertToShort(unsupported), "Arbitrary Object instances are not convertible to Short");
    }
}
