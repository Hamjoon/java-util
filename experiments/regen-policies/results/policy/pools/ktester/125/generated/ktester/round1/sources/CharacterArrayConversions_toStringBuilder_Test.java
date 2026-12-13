package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toStringBuilder_Test {

    @Mock
    private Converter // mock is injected by MockitoExtension
    converter;

    private static Stream<Arguments> provideToStringBuilderSuccess() {
        return Stream.of(// typical non‑empty array
        Arguments.of(new Character[] { 'a', 'b', 'c' }, "abc", "Typical case – a non‑empty Character array is converted to a StringBuilder whose content equals the concatenated characters."), // empty array
        Arguments.of(new Character[] {}, "", "Empty Character array should produce an empty StringBuilder (length 0)."), // array with a null element
        Arguments.of(new Character[] { 'x', null, 'y' }, "xnully", "Array contains a null element; StringBuilder.append(null) appends the string \"null\". Result should be \"xnully\"."), // null source
        // (handled in the exception group)
        // Unicode characters
        Arguments.of(new Character[] { 'Ω', 'π' }, "Ωπ", "Unicode characters are handled correctly; the resulting StringBuilder contains the same Unicode sequence."), // using a mock converter (converter argument is ignored)
        Arguments.of(new Character[] { 'a', 'b', 'c' }, "abc", "The `converter` argument is unused; passing a mock instance must not affect the outcome."), // single null element
        Arguments.of(new Character[] { null }, "null", "Array with a single null element; StringBuilder.append(null) yields the literal string \"null\"."), // two null elements
        Arguments.of(new Character[] { null, null }, "nullnull", "Array consisting only of null elements; each null is converted to the string \"null\", resulting in \"nullnull\"."), // mixed nulls
        Arguments.of(new Character[] { 'a', null, null, 'b' }, "anullnullb", "Mixed array with characters and multiple nulls; verifies concatenation order and handling of consecutive nulls."), // whitespace character
        Arguments.of(new Character[] { ' ' }, " ", "Array containing a single whitespace character; ensures whitespace is preserved in the result."), // newline character
        Arguments.of(new Character[] { '\n' }, "\n", "Array with a newline character; checks that control characters are appended unchanged."), // highest BMP character
        Arguments.of(new Character[] { '\uFFFF' }, "\uFFFF", "Array containing the highest BMP character (\\uFFFF); validates handling of edge Unicode code points."), // single‑element array
        Arguments.of(new Character[] { 'a' }, "a", "Single-element array to confirm basic concatenation works for the minimal non‑empty case."), // large alphabet array
        Arguments.of(new Character[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z' }, "abcdefghijklmnopqrstuvwxyz", "Larger alphabet array to ensure the loop correctly processes many elements without overflow or truncation."));
    }

    private static Stream<Arguments> provideToStringBuilderExceptions() {
        return Stream.of(// null source
        Arguments.of(null, NullPointerException.class, "Passing a null reference for `from` leads to a NPE when the method tries to read `chars.length`."), // non‑Character[] source (String[])
        Arguments.of(new String[] { "a", "b" }, ClassCastException.class, "`from` is not a Character[]; the cast fails and a ClassCastException is thrown."), // primitive char[]
        Arguments.of(new char[] { 'a', 'b' }, ClassCastException.class, "Primitive char[] cannot be cast to Character[]; the method should throw a ClassCastException."), // Integer[]
        Arguments.of(new Integer[] { 1, 2, 3 }, ClassCastException.class, "The `from` argument is an Integer[]; casting to Character[] fails and a ClassCastException must be thrown."), // Object[] containing Characters (but not a Character[])
        Arguments.of(new Object[] { "a", "b" }, ClassCastException.class, "An Object[] (even though it holds Character autoboxed values) cannot be cast to Character[]; the method should throw ClassCastException."), // primitive int[]
        Arguments.of(new int[] { 1, 2, 3 }, ClassCastException.class, "A primitive int[] cannot be cast to Character[]; the method must raise a ClassCastException."), // two‑dimensional Character array
        Arguments.of(new Character[][] { { 'a', 'b' } }, ClassCastException.class, "A two‑dimensional Character array is not assignable to Character[]; casting triggers a ClassCastException."), // unrelated type (ArrayList)
        Arguments.of(new ArrayList<>(), ClassCastException.class, "`from` is a completely unrelated type (ArrayList); the cast to Character[] fails with ClassCastException."));
    }

    @Test
    void toStringBuilder_withTypicalCharacterArray_returnsCorrectBuilder() {
        // given
        Character[] source = new Character[] { 'J', 'a', 'v', 'a' };
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(result, "Resulting StringBuilder should not be null");
        assertEquals("Java", result.toString(), "StringBuilder content should match the character array");
        assertEquals(source.length, result.length(), "Length of the builder should equal the array length");
    }

    @Test
    void toStringBuilder_withEmptyArray_returnsEmptyBuilder() {
        // given
        Character[] source = new Character[0];
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(result);
        assertEquals(0, result.length(), "Builder should be empty for an empty array");
        assertEquals("", result.toString(), "Builder's string representation should be empty");
    }

    @Test
    void toStringBuilder_withNullElements_includesLiteralNullString() {
        // given
        Character[] source = new Character[] { null, 'A', 'B' };
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(source, converter);
        // then
        // StringBuilder.append(Object) converts a null reference to the four‑character string "null"
        assertEquals("nullAB", result.toString(), "Null elements should be rendered as the literal string \"null\"");
    }

    @Test
    void toStringBuilder_withInvalidSource_throwsClassCastException() {
        // given
        Object notACharacterArray = new String[] { "x", "y" };
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toStringBuilder(notACharacterArray, converter), "Passing a non‑Character[] source must result in a ClassCastException");
    }

    @Test
    void toStringBuilder_withNullSource_throwsNullPointerException() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuilder(nullSource, converter), "Passing null as the source should cause a NullPointerException during casting");
    }

    /**
     * Covers all successful conversion scenarios described in the JSON test
     * specification. The expected string is the exact content of the resulting
     * {@link StringBuilder}.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToStringBuilderSuccess")
    void toStringBuilder_success(Object from, String expected, String description) {
        // The converter argument is unused; we reuse the mock injected by Mockito.
        StringBuilder result = CharacterArrayConversions.toStringBuilder(from, converter);
        assertNotNull(result, "Resulting StringBuilder must not be null");
        assertEquals(expected, result.toString(), description);
    }

    /**
     * Covers all scenarios where the method is expected to throw an exception,
     * as described in the JSON test specification.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideToStringBuilderExceptions")
    void toStringBuilder_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> CharacterArrayConversions.toStringBuilder(from, converter), description);
    }
}
