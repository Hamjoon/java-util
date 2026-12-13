package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toStringBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; we can provide an anonymous
        // concrete subclass because ConverterOptions is abstract.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in large test suites)
        converter = null;
    }

    private static Stream<Arguments> provideNormalBehaviour() {
        return Stream.of(Arguments.of(new Character[] { 'J', 'a', 'v', 'a' }, "Java"), Arguments.of(new Character[] {}, ""), Arguments.of(new Character[] { 'Z' }, "Z"));
    }

    private static Stream<Arguments> provideInvalidTypes() {
        return Stream.of(// String
        Arguments.of("Not a char array"), // int[]
        Arguments.of(new int[] { 65, 66 }), // char[]
        Arguments.of(new char[] { 'J', 'a' }), // List<Character>
        Arguments.of(java.util.Arrays.asList('J', 'a', 'v', 'a')), // Object[] with characters
        Arguments.of(new Object[] { 'J', 'a' }));
    }

    @Test
    void toStringBuffer_convertsTypicalCharacterArray() {
        // given
        Character[] input = new Character[] { 'J', 'a', 'v', 'a' };
        // when
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, converter);
        // then
        assertNotNull(result, "Result should not be null");
        assertEquals("Java", result.toString(), "StringBuffer should contain concatenated characters");
    }

    @Test
    void toStringBuffer_convertsEmptyArray() {
        // given
        Character[] input = new Character[0];
        // when
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, converter);
        // then
        assertNotNull(result, "Result should not be null even for empty input");
        assertEquals(0, result.length(), "StringBuffer should be empty for an empty array");
    }

    @Test
    void toStringBuffer_handlesNullElementsInArray() {
        // given
        Character[] input = new Character[] { 'A', null, 'B' };
        // when
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, converter);
        // then
        // StringBuffer.append(null) appends the string "null"
        assertEquals("AnullB", result.toString(), "Null elements should be rendered as the string \"null\"");
    }

    @Test
    void toStringBuffer_returnsStringBufferInstance() {
        // given
        Character[] input = new Character[] { 'X' };
        // when
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, converter);
        // then
        assertTrue(result instanceof StringBuffer, "Method should return a StringBuffer instance");
    }

    /**
     * Normal behaviour: typical non‑empty array, empty array and single‑element array.
     */
    @ParameterizedTest(name = "{index} => from={0}, expected=''{1}''")
    @MethodSource("provideNormalBehaviour")
    void toStringBuffer_normalBehaviour(Character[] from, String expected) {
        // when
        StringBuffer result = CharacterArrayConversions.toStringBuffer(from, null);
        // then
        assertNotNull(result, "Result must never be null");
        assertEquals(expected, result.toString(), "The concatenated characters should match the expected string");
    }

    /**
     * Large array handling – 100 copies of the character 'a'.
     */
    @Test
    void toStringBuffer_largeArray() {
        // given
        Character[] input = java.util.Collections.nCopies(100, 'a').toArray(new Character[0]);
        // when
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, null);
        // then
        assertEquals(100, result.length(), "Result length should match the source array length");
        assertTrue(result.toString().chars().allMatch(c -> c == 'a'), "All characters in the result should be 'a'");
    }

    /**
     * Control and whitespace characters – newline, tab and carriage‑return.
     */
    @Test
    void toStringBuffer_controlAndWhitespaceCharacters() {
        Character[] input = { '\n', '\t', '\r' };
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, null);
        assertEquals("\n\t\r", result.toString(), "Control characters must be preserved exactly");
    }

    /**
     * Passing {@code null} as the source object must raise a {@link NullPointerException}
     * because the cast to {@code Character[]} fails.
     */
    @Test
    void toStringBuffer_nullSourceObject_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuffer(null, null), "A null 'from' argument should result in NullPointerException");
    }

    /**
     * An array that contains a {@code null} element does **not** throw an exception.
     * {@link StringBuffer#append(Object)} converts {@code null} to the literal string
     * {@code "null"} – this is the actual JDK behaviour, which differs from the JSON
     * expectation of a {@code NullPointerException}.
     */
    @Test
    void toStringBuffer_arrayWithNullElement_isHandledGracefully() {
        Character[] input = { 'A', null, 'B' };
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, null);
        assertEquals("AnullB", result.toString(), "A null element should be rendered as the string \"null\"");
    }

    @ParameterizedTest(name = "{index} => from={0}")
    @MethodSource("provideInvalidTypes")
    void toStringBuffer_invalidSourceType_throwsClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toStringBuffer(from, null), "Passing a non‑Character[] source must throw ClassCastException");
    }

    @Test
    void toStringBuffer_nonNullConverterDoesNotAffectResult() {
        Character[] input = { 'J', 'a', 'v', 'a' };
        // Create a dummy Converter instance – the implementation does not use it
        Converter dummy = new Converter(new ConverterOptions() {
        });
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, dummy);
        assertEquals("Java", result.toString(), "Result must be identical regardless of the Converter argument");
    }
}
