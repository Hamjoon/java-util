package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.Mockito;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;

class CharacterConversions_toBigInteger_Test {

    /**
     * The Converter instance required by the method signature.
     *  It is not used by {@code CharacterConversions.toBigInteger},
     *  but we provide a real instance to keep the test realistic.
     */
    private static Converter converter;

    /**
     * A Converter instance used for the tests that require a non‑null value.
     * The implementation of {@code CharacterConversions.toBigInteger} ignores the
     * converter, so a simple mock is sufficient.
     */
    private static final Converter CONVERTER = Mockito.mock(Converter.class);

    /**
     * A minimal stub that extends {@link Converter} so that we can pass a
     * non‑null instance without needing any real conversion logic.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a default Converter – it needs a ConverterOptions instance.
//         ConverterOptions options = new ConverterOptions();
        converter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

//     private static Stream<Arguments> validConversionProvider() {
//         return Stream.of(// Normal characters
//         Arguments.of(Character.valueOf('A'), null, BigInteger.valueOf('A')), Arguments.of(Character.valueOf('z'), Mockito.mock(Converter.class), BigInteger.valueOf('z')), // Edge cases – null character, highest BMP char, surrogate values
//         Arguments.of(Character.valueOf('\u0000'), null, BigInteger.valueOf(0)), Arguments.of(Character.valueOf('\uFFFF'), null, BigInteger.valueOf(65535)), Arguments.of(Character.valueOf('\uD800'), Mockito.mock(Converter.class), BigInteger.valueOf(0xD800)), Arguments.of(Character.valueOf('\uDC00'), null, BigInteger.valueOf(0xDC00)));
//     }

//     private static Stream<Arguments> invalidConversionProvider() {
//         return Stream.of(Arguments.of(null, null, NullPointerException.class), Arguments.of(Integer.valueOf(65), null, ClassCastException.class), Arguments.of("A", null, ClassCastException.class), Arguments.of(new Object(), Mockito.mock(Converter.class), ClassCastException.class));
//     }

    @Test
    void toBigInteger_givenCharacter_returnsCorrectBigInteger() {
        // given
        Character input = 'A';
        // when
        BigInteger result = CharacterConversions.toBigInteger(input, CONVERTER);
        // then
        assertEquals(BigInteger.valueOf('A'), result, "BigInteger value should match the char code point");
    }

    @Test
    void toBigInteger_givenCharPrimitive_autoboxed_returnsCorrectBigInteger() {
        // given
        char input = 'z';
        // when
        BigInteger result = CharacterConversions.toBigInteger(input, CONVERTER);
        // then
        assertEquals(BigInteger.valueOf('z'), result, "BigInteger value should match the char code point");
    }

    @Test
    void toBigInteger_givenInvalidType_throwsClassCastException() {
        // given
        Integer invalid = 123;
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBigInteger(invalid, CONVERTER), "Casting a non‑char object should result in ClassCastException");
    }

    @Test
    void toBigInteger_givenNull_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBigInteger(nullObj, CONVERTER), "Passing null should cause a NullPointerException during unboxing");
    }

//     @ParameterizedTest(name = "[{index}] from={0} converter={1}")
//     @MethodSource("validConversionProvider")
//     void toBigInteger_validConversions(Character from, Converter conv, BigInteger expected) {
//         // when
//         BigInteger result = CharacterConversions.toBigInteger(from, conv);
//         // then
//         assertEquals(expected, result, () -> "Expected BigInteger value " + expected + " for character '" + from + "'");
//     }

//     @ParameterizedTest(name = "[{index}] from={0} (expect {2})")
//     @MethodSource("invalidConversionProvider")
//     void toBigInteger_invalidConversions(Object from, Converter conv, Class<? extends Throwable> expectedException) {
//         // when / then
//         assertThrows(expectedException, () -> CharacterConversions.toBigInteger(from, conv), () -> "Expected " + expectedException.getSimpleName() + " when converting " + from);
//     }

    @Test
    void toBigInteger_converterThrowsIfInvoked_isIgnored() {
        // given – a mock that would throw if any method were called (we don't set any stubbing)
        Converter throwingConverter = Mockito.mock(Converter.class);
        Character input = 'B';
        // when – no exception should be propagated because the converter is not used
        BigInteger result = CharacterConversions.toBigInteger(input, throwingConverter);
        // then
        assertEquals(BigInteger.valueOf('B'), result, "Method must ignore the converter and return the correct code point");
        // Verify that no interaction with the mock occurred
        Mockito.verifyNoInteractions(throwingConverter);
    }

    @Test
    void toBigInteger_converterIsRecordedButNotUsed() {
        // given – a mock that records any interaction
        Converter spyConverter = Mockito.mock(Converter.class);
        Character input = '0';
        // when
        BigInteger result = CharacterConversions.toBigInteger(input, spyConverter);
        // then
        assertEquals(BigInteger.valueOf('0'), result, "Result should match the Unicode code point of '0'");
        // The converter must not have been called at all
        Mockito.verifyNoInteractions(spyConverter);
    }
}