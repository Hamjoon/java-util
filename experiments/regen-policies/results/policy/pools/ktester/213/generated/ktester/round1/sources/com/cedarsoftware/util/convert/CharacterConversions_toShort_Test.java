package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toShort_Test {

    /**
     * Mocked Converter – the method under test does not interact with it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Simple ASCII
        arguments('A', (short) 65, "Convert ASCII 'A' (U+0041) to short 65"), // Null character
        arguments('\u0000', (short) 0, "Convert null character '\\u0000' to short 0"), // Highest positive signed short value as char (U+7FFF)
        arguments('\u7FFF', (short) 32767, "Convert char U+7FFF (32767) to short 32767"), // Char that overflows signed short (U+8000)
        arguments('\u8000', (short) -32768, "Convert char U+8000 (32768) to short -32768"), // Maximum char value (U+FFFF) maps to -1
        arguments('\uFFFF', (short) -1, "Convert char U+FFFF (65535) to short -1"), // Char just below positive short limit (U+7FFE)
        arguments('\u7FFE', (short) 32766, "Convert char U+7FFE (32766) to short 32766"), // Overflow edge: U+8001 -> -32767
        arguments('\u8001', (short) -32767, "Convert char U+8001 (32769) to short -32767"), // Maximum char minus one (U+FFFE) -> -2
        arguments('\uFFFE', (short) -2, "Convert char U+FFFE (65534) to short -2"), // High‑surrogate code unit (U+D800) -> -10240
        arguments('\uD800', (short) -10240, "Convert high surrogate '\\uD800' to short -10240"), // Low‑surrogate code unit (U+DC00) -> -9216
        arguments('\uDC00', (short) -9216, "Convert low surrogate '\\uDC00' to short -9216"));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(arguments(null, NullPointerException.class, "Passing null should throw NullPointerException"), arguments("string", ClassCastException.class, "Passing a String should throw ClassCastException"), arguments(123, ClassCastException.class, "Passing an Integer should throw ClassCastException"));
    }

    @Test
    void toShort_givenCharacter_returnsShortValue() {
        // given
        // Unicode 65
        Character input = 'A';
        // when
        short result = CharacterConversions.toShort(input, mockConverter);
        // then
        assertEquals((short) 'A', result, "The short value should equal the char code point.");
    }

    @Test
    void toShort_givenCharPrimitiveViaAutoboxing_returnsShortValue() {
        // given
        // 255
        char input = '\u00FF';
        // when
        short result = CharacterConversions.toShort(input, mockConverter);
        // then
        assertEquals((short) 255, result);
    }

    @Test
    void toShort_givenNull_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toShort(input, mockConverter));
    }

    @Test
    void toShort_givenIncompatibleType_throwsClassCastException() {
        // given
        String input = "not a char";
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toShort(input, mockConverter));
    }

    @Test
    void toShort_ignoresConverterParameter() {
        // given
        Character input = 'Z';
        // when
        short result = CharacterConversions.toShort(input, mockConverter);
        // then
        assertEquals((short) 'Z', result);
        // Verify that the mock was never interacted with.
        // (No need for a strict verification; just ensure no unexpected calls.)
        verifyNoInteractions(mockConverter);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toShort_validConversions(Object from, short expected, String description) {
        // when
        short result = CharacterConversions.toShort(from, mockConverter);
        // then
        assertEquals(expected, result, description);
        // the converter must remain untouched
        verifyNoInteractions(mockConverter);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCasesProvider")
    void toShort_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toShort(from, mockConverter), description);
        verifyNoInteractions(mockConverter);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toShort_converterThrows_isIgnored() {
        // A mock that throws on any method call.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new IllegalStateException("Converter should not be called");
        });
        // Unicode 77
        char input = 'M';
        short result = CharacterConversions.toShort(input, throwingConverter);
        assertEquals((short) 77, result, "Method must ignore a throwing Converter and return char value");
        // No verification needed – any interaction would have thrown.
    }

    @Test
    void toShort_converterRecordedButUnused() {
        // Default mock that records interactions.
        // -1 when cast to short
        char input = '\uFFFF';
        short result = CharacterConversions.toShort(input, mockConverter);
        assertEquals((short) -1, result, "Conversion of '\\uFFFF' should yield -1");
        // Verify that the mock was never touched.
        verifyNoInteractions(mockConverter);
    }
}
