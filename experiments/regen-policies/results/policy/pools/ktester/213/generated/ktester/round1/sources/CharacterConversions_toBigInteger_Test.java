package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toBigInteger_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> validCharacterProvider() {
        return Stream.of(// Group: Valid character conversion
        arguments(Character.valueOf('A'), null, BigInteger.valueOf('A'), "Converts Character('A') to BigInteger 65"), arguments(Character.valueOf('\u0000'), null, BigInteger.valueOf(0), "Converts null character '\\u0000' to BigInteger 0"), arguments(Character.valueOf('\uFFFF'), null, BigInteger.valueOf(65535), "Converts max char '\\uFFFF' to BigInteger 65535"), // Group: Surrogate character conversion
        arguments(Character.valueOf('\uD800'), null, BigInteger.valueOf(55296), "Converts high‑surrogate '\\uD800' to BigInteger 55296"), arguments(Character.valueOf('\uDFFF'), null, BigInteger.valueOf(57343), "Converts low‑surrogate '\\uDFFF' to BigInteger 57343"), // Additional sanity check with a mock converter (should be ignored)
        arguments(Character.valueOf('\u0000'), mockConverterInstance(), BigInteger.valueOf(0), "Null char with mock Converter (ignored)"));
    }

    /**
     * Helper that creates a dummy mock {@link Converter}.  This method is
     * used only for the parameter source where a mock instance is required.
     */
    private static Converter mockConverterInstance() {
        // The test class itself is already a Mockito extension, but we cannot
        // inject the @Mock field into a static context.  Creating a new mock
        // here keeps the provider pure and side‑effect free.
        return org.mockito.Mockito.mock(Converter.class);
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// Null 'from' argument – unboxing null to char triggers NPE
        arguments(null, null, NullPointerException.class, "Null 'from' argument should cause NullPointerException"), // Wrong type: Integer
        arguments(Integer.valueOf(123), null, ClassCastException.class, "Integer input should cause ClassCastException"), // Wrong type: String
        arguments("A", null, ClassCastException.class, "String input should cause ClassCastException"));
    }

    @Test
    void toBigInteger_withCharacter_returnsCorrectBigInteger() {
        // given
        Character ch = 'A';
        // when
        BigInteger result = CharacterConversions.toBigInteger(ch, mockConverter);
        // then
        assertEquals(BigInteger.valueOf('A'), result);
    }

    @Test
    void toBigInteger_withCharPrimitive_autoboxedReturnsCorrectBigInteger() {
        // given
        // will be autoboxed to Character when passed as Object
        char c = 'z';
        // when
        BigInteger result = CharacterConversions.toBigInteger(c, mockConverter);
        // then
        assertEquals(BigInteger.valueOf('z'), result);
    }

    @Test
    void toBigInteger_withNonCharacter_throwsClassCastException() {
        // given
        Object notAChar = "string";
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBigInteger(notAChar, mockConverter));
    }

    @Test
    void toBigInteger_withNull_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBigInteger(nullObj, mockConverter));
    }

    /**
     * Parameterized test covering all valid character → {@link BigInteger}
     * conversions defined in the JSON test data.  The {@code Converter}
     * argument is either {@code null} or a Mockito mock – the implementation
     * does not use it, so the test merely verifies that it does not affect
     * the result.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validCharacterProvider")
    void toBigInteger_validCharacters(Character from, Converter converter, BigInteger expected, String description) {
        // when
        BigInteger result = CharacterConversions.toBigInteger(from, converter);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Parameterized test that verifies the method throws the expected
     * exception for illegal inputs (null, wrong type, etc.).
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionScenarioProvider")
    void toBigInteger_invalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toBigInteger(from, converter), description);
    }
}
