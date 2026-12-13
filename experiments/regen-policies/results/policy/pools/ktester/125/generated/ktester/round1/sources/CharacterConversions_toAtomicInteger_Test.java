package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicInteger_Test {

    @Mock
    private Converter // not used by the method but required by signature
    converter;

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// simple letters
        Arguments.of(Character.valueOf('A'), 65, "Character 'A' (Unicode 65)"), // null character
        Arguments.of(Character.valueOf('\u0000'), 0, "Null character '\\u0000'"), // maximum char value
        Arguments.of(Character.valueOf('\uffff'), 65535, "Maximum char '\\uffff'"), // lower‑case letter with a non‑null dummy converter (ignored)
        Arguments.of(Character.valueOf('z'), 122, "Character 'z' with dummy converter"), // surrogate high‑value
        Arguments.of(Character.valueOf('\uD800'), 55296, "High‑surrogate '\\uD800'"), // surrogate low‑value
        Arguments.of(Character.valueOf('\uDC00'), 56320, "Low‑surrogate '\\uDC00'"), // another arbitrary character
        Arguments.of(Character.valueOf('M'), 77, "Character 'M' (Unicode 77)"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(123), ClassCastException.class, "Integer 123"), Arguments.of("string", ClassCastException.class, "String \"string\""), Arguments.of(Boolean.TRUE, ClassCastException.class, "Boolean true"), Arguments.of(Byte.valueOf((byte) 1), ClassCastException.class, "Byte 1"), Arguments.of(Short.valueOf((short) 2), ClassCastException.class, "Short 2"), Arguments.of(Long.valueOf(3L), ClassCastException.class, "Long 3L"), Arguments.of(Float.valueOf(4.0f), ClassCastException.class, "Float 4.0f"), Arguments.of(Double.valueOf(5.0), ClassCastException.class, "Double 5.0"), Arguments.of(new StringBuilder("test"), ClassCastException.class, "StringBuilder \"test\""), Arguments.of(new int[] { 1, 2, 3 }, ClassCastException.class, "int array {1,2,3}"), Arguments.of(new Object(), ClassCastException.class, "generic Object"));
    }

    @Test
    void toAtomicInteger_WithCharacter_ReturnsCorrectValue() {
        // given
        Character input = 'Z';
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, converter);
        // then
        assertNotNull(result);
        assertEquals((int) input.charValue(), result.get(), "AtomicInteger value should match the numeric value of the character");
    }

    @Test
    void toAtomicInteger_WithCharPrimitiveBoxed_ReturnsCorrectValue() {
        // given
        char primitive = 'a';
        // boxed
        Character input = primitive;
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, converter);
        // then
        assertEquals((int) primitive, result.get(), "AtomicInteger should contain the int representation of the char");
    }

    @Test
    void toAtomicInteger_WithNullInput_ThrowsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicInteger(input, converter), "Casting null to char should result in NullPointerException");
    }

    @Test
    void toAtomicInteger_WithInvalidType_ThrowsClassCastException() {
        // given
        // not a Character
        Object input = Integer.valueOf(123);
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicInteger(input, converter), "Casting a non‑Character to char should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Valid conversions – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void toAtomicInteger_ValidConversions(Object input, int expected, String description) {
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.get(), () -> "AtomicInteger value should be " + expected + " for input: " + description);
    }

    /* -------------------------------------------------------------
     *  Converter side‑effects – ensure it is ignored
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_ConverterIgnoredEvenIfThrowing() {
        // a mock that throws on any interaction
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("Converter should not be invoked");
        });
        Character input = 'M';
        // when
        AtomicInteger result = CharacterConversions.toAtomicInteger(input, throwingConverter);
        // then
        assertNotNull(result);
        assertEquals(77, result.get(), "Even with a throwing converter the method must return the correct value");
    }

    /* -------------------------------------------------------------
     *  Invalid type handling – parameterized
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidTypeProvider")
    void toAtomicInteger_InvalidTypes(Object input, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> CharacterConversions.toAtomicInteger(input, converter), () -> "Expected " + expectedException.getSimpleName() + " for input: " + description);
    }

    /* -------------------------------------------------------------
     *  Null source handling
     * ------------------------------------------------------------- */
    @Test
    void toAtomicInteger_NullSource_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicInteger(null, converter), "Casting null to char should result in NullPointerException");
    }
}
