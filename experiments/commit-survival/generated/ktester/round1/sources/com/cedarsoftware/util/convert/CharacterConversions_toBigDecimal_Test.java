package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method, just a placeholder
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks for each test.
        MockitoAnnotations.openMocks(this);
    }

    private static Stream<Arguments> provideValidConversions() {
        // a reusable mock converter for cases where a non‑null instance is required
        Converter nonNullMock = Mockito.mock(Converter.class);
        return Stream.of(// regular uppercase character
        Arguments.of(Character.valueOf('A'), null, BigDecimal.valueOf(65L)), // null character (code point 0)
        Arguments.of(Character.valueOf('\u0000'), null, BigDecimal.valueOf(0L)), // digit character
        Arguments.of(Character.valueOf('9'), null, BigDecimal.valueOf(57L)), // non‑null converter is ignored
        Arguments.of(Character.valueOf('Z'), nonNullMock, BigDecimal.valueOf(90L)), // high surrogate (U+D800)
        Arguments.of(Character.valueOf('\uD800'), null, BigDecimal.valueOf(55296L)), // low surrogate (U+DC00)
        Arguments.of(Character.valueOf('\uDC00'), null, BigDecimal.valueOf(56320L)), // maximum char value (U+FFFF)
        Arguments.of(Character.valueOf('\uFFFF'), null, BigDecimal.valueOf(65535L)), // space character
        Arguments.of(Character.valueOf(' '), null, BigDecimal.valueOf(32L)), // lowercase 'a'
        Arguments.of(Character.valueOf('a'), null, BigDecimal.valueOf(97L)), // DELETE control character (U+007F)
        Arguments.of(Character.valueOf('\u007F'), null, BigDecimal.valueOf(127L)), // Greek capital omega (U+03A9) with a non‑null converter
        Arguments.of(Character.valueOf('\u03A9'), nonNullMock, BigDecimal.valueOf(937L)));
    }

    private static Stream<Arguments> provideInvalidConversions() {
        // a reusable mock converter for the case where the 'from' argument itself is a Converter
        Converter nonNullMock = Mockito.mock(Converter.class);
        return Stream.of(// null 'from' argument – triggers NullPointerException during cast/unboxing
        Arguments.of(null, null, NullPointerException.class), // String instead of Character
        Arguments.of("A", null, ClassCastException.class), // Integer instead of Character
        Arguments.of(Integer.valueOf(5), null, ClassCastException.class), // Converter instance supplied as 'from' argument
        Arguments.of(nonNullMock, null, ClassCastException.class), // Double object
        Arguments.of(Double.valueOf(1.23), null, ClassCastException.class), // Boolean object
        Arguments.of(Boolean.TRUE, null, ClassCastException.class), // Generic Object
        Arguments.of(new Object(), null, ClassCastException.class), // Byte wrapper
        Arguments.of(Byte.valueOf((byte) 1), null, ClassCastException.class), // Short wrapper
        Arguments.of(Short.valueOf((short) 2), null, ClassCastException.class), // Long wrapper
        Arguments.of(Long.valueOf(3L), null, ClassCastException.class), // Float wrapper
        Arguments.of(Float.valueOf(4.0f), null, ClassCastException.class), // char array
        Arguments.of(new char[] { 'x', 'y' }, null, ClassCastException.class), // StringBuilder instance
        Arguments.of(new StringBuilder("Z"), null, ClassCastException.class), // Object array
        Arguments.of(new Object[] {}, null, ClassCastException.class));
    }

    @Test
    void toBigDecimal_givenCharacter_returnsCorrectBigDecimal() {
        // given
        // Unicode value 65
        Character input = 'A';
        BigDecimal expected = BigDecimal.valueOf(65L);
        // when
        BigDecimal result = CharacterConversions.toBigDecimal(input, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toBigDecimal_givenPrimitiveChar_returnsCorrectBigDecimal() {
        // given
        // Unicode value 122
        char input = 'z';
        BigDecimal expected = BigDecimal.valueOf(122L);
        // when
        BigDecimal result = CharacterConversions.toBigDecimal(input, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toBigDecimal_givenNonCharacterObject_throwsClassCastException() {
        // given
        Integer notAChar = 5;
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBigDecimal(notAChar, mockConverter));
    }

    @Test
    void toBigDecimal_givenNull_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBigDecimal(nullObj, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideValidConversions")
    void toBigDecimal_valid(Object from, Converter converter, BigDecimal expected) {
        // when
        BigDecimal result = CharacterConversions.toBigDecimal(from, converter);
        // then
        assertEquals(expected, result, "BigDecimal conversion result does not match expected value");
        // The converter must not be used – verify no interactions.
        if (converter != null) {
            Mockito.verifyNoInteractions(converter);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideInvalidConversions")
    void toBigDecimal_invalid(Object from, Converter converter, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toBigDecimal(from, converter), "Expected exception was not thrown");
    }
}
