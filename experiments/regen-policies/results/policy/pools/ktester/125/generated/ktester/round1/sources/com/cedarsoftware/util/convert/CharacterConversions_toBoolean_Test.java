package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toBoolean_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not use the Converter, but we provide a real instance
        // to satisfy the signature and avoid null‑pointer surprises in future changes.
        // ConverterOptions is abstract, so we instantiate it via an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    private static Stream<Arguments> falseBranchProvider() {
        return Stream.of(// space character
        Arguments.of(' '), // newline
        Arguments.of('\n'), // Unicode code point 2
        Arguments.of((char) 2));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null input – NPE because of cast to primitive char
        Arguments.of(null, NullPointerException.class), // Wrong type – ClassCastException for each non‑Character value
        Arguments.of("true", ClassCastException.class), Arguments.of(Integer.valueOf(1), ClassCastException.class), Arguments.of(new Object(), ClassCastException.class));
    }

    // -----------------------------------------------------------------
    @Test
    void toBoolean_charT_returnsTrue() {
        assertTrue(CharacterConversions.toBoolean('t', converter));
    }

    @Test
    void toBoolean_charUpperT_returnsTrue() {
        assertTrue(CharacterConversions.toBoolean('T', converter));
    }

    @Test
    void toBoolean_charY_returnsTrue() {
        assertTrue(CharacterConversions.toBoolean('y', converter));
    }

    @Test
    void toBoolean_charUpperY_returnsTrue() {
        assertTrue(CharacterConversions.toBoolean('Y', converter));
    }

    @Test
    void toBoolean_charOneDigit_returnsTrue() {
        assertTrue(CharacterConversions.toBoolean('1', converter));
    }

    @Test
    void toBoolean_charControlOne_returnsTrue() {
        assertTrue(CharacterConversions.toBoolean((char) 1, converter));
    }

    // -----------------------------------------------------------------
    @Test
    void toBoolean_charZeroDigit_returnsFalse() {
        assertFalse(CharacterConversions.toBoolean('0', converter));
    }

    @Test
    void toBoolean_charF_returnsFalse() {
        assertFalse(CharacterConversions.toBoolean('f', converter));
    }

    @Test
    void toBoolean_charUpperF_returnsFalse() {
        assertFalse(CharacterConversions.toBoolean('F', converter));
    }

    @Test
    void toBoolean_charN_returnsFalse() {
        assertFalse(CharacterConversions.toBoolean('n', converter));
    }

    @Test
    void toBoolean_charUpperN_returnsFalse() {
        assertFalse(CharacterConversions.toBoolean('N', converter));
    }

    @Test
    void toBoolean_charA_returnsFalse() {
        assertFalse(CharacterConversions.toBoolean('a', converter));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] from={0} -> false")
    @MethodSource("falseBranchProvider")
    void toBoolean_additionalFalseCases(Object from) {
        // converter is not used, we can safely pass the instance created in @BeforeEach
        assertFalse(CharacterConversions.toBoolean(from, converter));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] from={0} -> {1}")
    @MethodSource("exceptionProvider")
    void toBoolean_illegalInputs_throwException(Object from, Class<? extends Throwable> expectedException) {
        // The converter argument is deliberately passed as null to match the JSON test data.
        assertThrows(expectedException, () -> CharacterConversions.toBoolean(from, null));
    }
}
