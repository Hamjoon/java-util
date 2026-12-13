package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toString_Test {

    /**
     * A mock {@link Converter} – the implementation is irrelevant for this method.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Provider for the "Normal behavior" group.
     *
     * Each {@link Arguments} contains:
     *   1. the source object (normally a {@code char[]}),
     *   2. the {@link Converter} to pass (may be {@code null}),
     *   3. the expected {@link String} result.
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        // 1. Standard non‑empty char array
        char[] arrJava = new char[] { 'J', 'a', 'v', 'a' };
        // 2. Unicode characters – éñ€
        char[] arrUnicode = new char[] { '\u00E9', '\u00F1', '\u20AC' };
        // 3. Empty array
        char[] arrEmpty = new char[0];
        // 4. Large array (1000 × 'x')
        char[] arrLarge = generateCharArray(1000, 'x');
        // 5. A real Converter instance – the method under test should ignore it.
        // The Converter class is final and requires a ConverterOptions argument.
        // Since ConverterOptions is abstract, we instantiate an anonymous subclass.
        Converter ignoringConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(arguments(arrJava, null, "Java"), arguments(arrUnicode, null, "éñ€"), arguments(arrEmpty, null, ""), arguments(arrLarge, null, "x".repeat(1000)), arguments(new char[] { 'A', 'B', 'C' }, ignoringConverter, "ABC"));
    }

    /**
     * Provider for the "Error handling" group.
     *
     * Each {@link Arguments} contains:
     *   1. the source object,
     *   2. the {@link Converter} to pass (may be {@code null}),
     *   3. the expected exception class.
     */
    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(arguments(null, null, NullPointerException.class), arguments("Not a char array", null, ClassCastException.class));
    }

    /**
     * Generates a {@code char[]} filled with the supplied character.
     *
     * @param length the desired length of the array
     * @param ch     the character to repeat
     * @return a new {@code char[]} of the given length
     */
    private static char[] generateCharArray(int length, char ch) {
        char[] arr = new char[length];
        for (int i = 0; i < length; i++) {
            arr[i] = ch;
        }
        return arr;
    }

    @Test
    void toString_withTypicalCharArray_returnsCorrectString() {
        // given
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // when
        String result = CharArrayConversions.toString(source, mockConverter);
        // then
        assertEquals("Java", result);
    }

    @Test
    void toString_withEmptyCharArray_returnsEmptyString() {
        // given
        char[] source = new char[0];
        // when
        String result = CharArrayConversions.toString(source, mockConverter);
        // then
        assertEquals("", result);
    }

    @Test
    void toString_withNullArray_throwsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toString(source, mockConverter));
    }

    @Test
    void toString_withInvalidSourceType_throwsClassCastException() {
        // given
        Object source = "not a char array";
        // when / then
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toString(source, mockConverter));
    }

    @ParameterizedTest(name = "Normal behavior: {2}")
    @MethodSource("normalBehaviorProvider")
    void toString_normalBehavior(Object source, Converter converter, String expected) {
        // when
        String result = CharArrayConversions.toString(source, converter);
        // then
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "Error handling: expecting {2}")
    @MethodSource("errorHandlingProvider")
    void toString_errorHandling(Object source, Converter converter, Class<? extends Throwable> expectedException) {
        // when / then
        assertThrows(expectedException, () -> CharArrayConversions.toString(source, converter));
    }
}
