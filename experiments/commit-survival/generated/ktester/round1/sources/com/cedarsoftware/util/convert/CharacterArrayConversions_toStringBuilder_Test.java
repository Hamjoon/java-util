package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toStringBuilder_Test {

    @Mock
    private Converter // Converter is not used by the method but required as a parameter
    mockConverter;

    /*  Helper class used in one test case – a Converter that throws on any
     *  method call. The method under test never touches the converter, so
     *  the exception is never triggered.
     * --------------------------------------------------------------------- */
//     private static class ThrowingConverter implements Converter {

        // All methods throw to make any accidental use obvious.
//         @Override
//         public String toString(Object o) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Object fromString(String s, Class<?> c) {
//             throw new UnsupportedOperationException();
//         }
        // Add other methods required by the real Converter interface if necessary.
        // For the purpose of this test they are never invoked.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean mock for each test
        Mockito.reset(mockConverter);
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulCases() {
        return Stream.of(// typical non‑empty array
        arguments("Typical case – three letters", new Character[] { 'a', 'b', 'c' }, null, "abc"), // empty array
        arguments("Edge case – empty array", new Character[0], null, ""), // single element
        arguments("Single‑element array", new Character[] { 'Z' }, null, "Z"), // whitespace characters (space, tab, newline)
        arguments("Whitespace characters", new Character[] { ' ', '\t', '\n' }, null, " \t\n"), // null‑character (code point 0) followed by a normal character
        arguments("Null‑character element", new Character[] { '\0', 'a' }, null, "\u0000a"), // large array (100 elements, repeating a‑z)
        arguments("Large array (100 elements)", IntStream.range(0, 100).mapToObj(i -> (char) ('a' + (i % 26))).toArray(Character[]::new), null, IntStream.range(0, 100).mapToObj(i -> String.valueOf((char) ('a' + (i % 26)))).reduce("", String::concat)), // non‑null Converter is ignored – we supply a mock instance
        arguments("Non‑null Converter is ignored", new Character[] { 'J', 'a', 'v', 'a' }, Mockito.mock(Converter.class), "Java"), // Converter that would throw if used (method never calls it)
        arguments("Throwing Converter – method does not use it", new Character[] { 'a', 'b', 'c' }, Mockito.mock(Converter.class, invocation -> {
            throw new UnsupportedOperationException();
        }), "abc"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionalCases() {
        return Stream.of(// null source array – NPE when accessing length
        arguments("Null source array", null, null, NullPointerException.class), // array containing a null element – NPE on builder.append(null)
        arguments("Array with a null element", new Character[] { 'x', null, 'y' }, null, NullPointerException.class), // wrong object type – ClassCastException on cast
        arguments("Wrong type – String[] instead of Character[]", new String[] { "not", "char", "array" }, null, ClassCastException.class), // primitive char[] – illegal cast
        arguments("Primitive char[]", new char[] { 'a', 'b', 'c' }, null, ClassCastException.class), // non‑array object – ClassCastException
        arguments("Non‑array object (String)", "abc", null, ClassCastException.class));
    }

    @Test
    void toStringBuilder_WithTypicalCharacterArray_ReturnsCorrectBuilder() {
        // given
        Character[] input = new Character[] { 'J', 'a', 'v', 'a' };
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(input, mockConverter);
        // then
        assertNotNull(result, "Resulting StringBuilder should not be null");
        assertEquals("Java", result.toString(), "StringBuilder content should match the input characters");
        assertEquals(4, result.length(), "StringBuilder length should equal the number of characters");
    }

    @Test
    void toStringBuilder_WithEmptyCharacterArray_ReturnsEmptyBuilder() {
        // given
        Character[] input = new Character[0];
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(input, mockConverter);
        // then
        assertNotNull(result, "Result should not be null for an empty array");
        assertEquals(0, result.length(), "Resulting StringBuilder should be empty");
        assertEquals("", result.toString(), "String representation should be an empty string");
    }

    @Test
    void toStringBuilder_WithNullArray_ThrowsNullPointerException() {
        // given
        Character[] input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuilder(input, mockConverter), "Calling toStringBuilder with a null array should throw NPE");
    }

    @Test
    void toStringBuilder_WithIncorrectObjectType_ThrowsClassCastException() {
        // given
        Object notACharArray = new String[] { "not", "char", "array" };
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toStringBuilder(notACharArray, mockConverter), "Calling toStringBuilder with a non‑Character[] object should throw ClassCastException");
    }

    /**
     * Test cases that expect a successful conversion to a {@link StringBuilder}
     * containing the concatenated characters.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulCases")
    void toStringBuilder_Successful(String description, Object from, Converter converter, String expected) {
        // when
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(from, converter);
        // then
        assertNotNull(sb, "Result must not be null");
        assertEquals(expected, sb.toString(), () -> "Unexpected StringBuilder content for case: " + description);
        assertEquals(expected.length(), sb.length(), () -> "Unexpected length for case: " + description);
    }

    /**
     * Test cases that are expected to throw an exception.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionalCases")
    void toStringBuilder_Exceptional(String description, Object from, Converter converter, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterArrayConversions.toStringBuilder(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}