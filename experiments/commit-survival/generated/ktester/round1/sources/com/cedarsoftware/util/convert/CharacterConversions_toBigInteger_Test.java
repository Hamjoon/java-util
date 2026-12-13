package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toBigInteger_Test {

    /**
     * The Converter dependency required by the method under test.
     */
    @Mock
    private Converter // a mock – the method does not use it
    converter;

    @AfterEach
    void teardownAfterEach() {
        // Ensure the mock has not been interacted with (the method should ignore it).
        verifyNoInteractions(converter);
    }

    private static Stream<Arguments> provideValidConversions() {
        return Stream.of(// regular ASCII character
        Arguments.of('A', BigInteger.valueOf('A')), // minimum char value (null character)
        Arguments.of('\u0000', BigInteger.valueOf(0)), // maximum char value
        Arguments.of('\uFFFF', BigInteger.valueOf(65535)), // Character object created via constructor
        Arguments.of(new Character('z'), BigInteger.valueOf('z')), // high‑surrogate character (first part of a surrogate pair)
        Arguments.of('\uD834', BigInteger.valueOf(0xD834)), // arbitrary code point 12345
        Arguments.of((char) 12345, BigInteger.valueOf(12345)), // low‑surrogate character (second part of a surrogate pair)
        Arguments.of('\uDD1E', BigInteger.valueOf(0xDD1E)), // whitespace (space)
        Arguments.of(' ', BigInteger.valueOf(32)), // newline
        Arguments.of('\n', BigInteger.valueOf(10)), // tab
        Arguments.of('\t', BigInteger.valueOf(9)));
    }

    private static Stream<Arguments> provideInvalidConversions() {
        return Stream.of(// null source object
        Arguments.of(null, NullPointerException.class), // non‑character types
        Arguments.of("string", ClassCastException.class), Arguments.of(Integer.valueOf(65), ClassCastException.class), Arguments.of(new char[] { 'a', 'b' }, ClassCastException.class), Arguments.of(new StringBuilder("X"), ClassCastException.class), Arguments.of(Byte.valueOf((byte) 1), ClassCastException.class), Arguments.of(Short.valueOf((short) 2), ClassCastException.class), Arguments.of(Long.valueOf(3L), ClassCastException.class), Arguments.of(Float.valueOf(4.0f), ClassCastException.class), Arguments.of(Double.valueOf(5.0), ClassCastException.class), Arguments.of(Boolean.TRUE, ClassCastException.class), Arguments.of(new java.math.BigInteger("123"), ClassCastException.class), Arguments.of(new java.math.BigDecimal("123.45"), ClassCastException.class), Arguments.of(new AtomicBoolean(true), ClassCastException.class), Arguments.of(new AtomicInteger(10), ClassCastException.class), Arguments.of(new AtomicLong(20L), ClassCastException.class), Arguments.of(new Character[] { 'a' }, ClassCastException.class), Arguments.of(new Object(), ClassCastException.class));
    }

    @Test
    void toBigInteger_givenCharacter_returnsCorrespondingBigInteger() {
        // given
        Character input = 'A';
        // when
        BigInteger result = CharacterConversions.toBigInteger(input, converter);
        // then
        assertEquals(BigInteger.valueOf('A'), result);
    }

    @Test
    void toBigInteger_givenPrimitiveChar_returnsCorrespondingBigInteger() {
        // given
        char input = 'z';
        // when
        BigInteger result = CharacterConversions.toBigInteger(input, converter);
        // then
        assertEquals(BigInteger.valueOf('z'), result);
    }

    @Test
    void toBigInteger_givenNull_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBigInteger(input, converter));
    }

    @ParameterizedTest(name = "toBigInteger({0}) → {1}")
    @MethodSource("provideValidConversions")
    void toBigInteger_validInputs(Object from, BigInteger expected) {
        // The mock converter is passed – the method must ignore it.
        BigInteger result = CharacterConversions.toBigInteger(from, converter);
        assertEquals(expected, result, () -> "Expected BigInteger value of char '" + from + "'");
    }

    /**
     * Verify that a non‑null {@link Converter} implementation does not affect the result.
     */
//     @Test
//     void toBigInteger_withNonNullConverter_ignoresConverter() {
//         // given
//         Object from = 'A';
//         // Create a real (non‑mock) Converter instance using its no‑arg constructor.
//         Converter dummy = new Converter();
//         // when
//         BigInteger result = CharacterConversions.toBigInteger(from, dummy);
//         // then
//         assertEquals(BigInteger.valueOf('A'), result);
//         // No interaction verification needed – dummy is not a mock.
//     }

    @ParameterizedTest(name = "toBigInteger({0}) throws {1}")
    @MethodSource("provideInvalidConversions")
    void toBigInteger_invalidInputs(Object from, Class<? extends Throwable> expectedException) {
        // The mock converter is passed (or null for the null‑source case);
        // the method must not interact with it.
        assertThrows(expectedException, () -> CharacterConversions.toBigInteger(from, converter));
    }
}