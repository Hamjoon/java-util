package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toStringBuilder_Test {

    /**
     * Mocked {@link Converter} – the method under test does not use it, but it must be supplied.
     */
    @Mock
    private Converter converter;

    /**
     * Mocked {@link Converter}. The method under test ignores it, but we need a non‑null instance for some cases.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Initialise Mockito annotations before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies all test cases. Each {@link Arguments} entry corresponds to one row in the original JSON.
     *
     * The order of parameters matches the signature of {@link #toStringBuilder_variousScenarios}.
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// ----- Normal and edge cases -------------------------------------------------
        Arguments.of(new Character[] { 'a', 'b', 'c' }, false, "abc", null, "Standard case: non‑empty Character array should be converted to a StringBuilder containing the concatenated characters."), Arguments.of(new Character[] {}, false, "", null, "Empty array: should return an empty StringBuilder (length 0)."), Arguments.of(new Character[] { 'x', null, 'y' }, false, "xnully", null, "Array containing a null element: StringBuilder.append(null) appends the string \"null\"."), Arguments.of(null, false, null, NullPointerException.class, "Null 'from' argument: casting null to Character[] succeeds, but accessing length triggers NPE."), Arguments.of(new String[] { "a", "b" }, false, null, ClassCastException.class, "Incorrect array type: casting a String[] to Character[] throws ClassCastException."), Arguments.of(new Character[] { '1', '2' }, true, "12", null, "Non‑null Converter argument: method ignores the converter, behavior identical to the null converter case."), // ----- Additional scenarios -------------------------------------------------
        Arguments.of(new Character[] { '\n', '\t', ' ' }, false, "\n\t ", null, "Array with newline, tab and space characters to ensure they are appended correctly."), Arguments.of(new Character[] { null }, false, "null", null, "Single null element array; StringBuilder.append(null) should produce the string \"null\"."), Arguments.of(new Character[] { '\u00A9', '\uD83D', '\uDE00' }, false, "©😀", null, "Array containing Unicode characters, including a surrogate pair representing a smiley face."), Arguments.of(new Object[] { 'a', 'b' }, false, null, ClassCastException.class, "Object[] with Character elements cannot be cast to Character[]; should throw ClassCastException."), Arguments.of(new Character[] { 'Z' }, false, "Z", null, "Single‑character array to verify basic non‑empty conversion."), // ----- Additional exception scenarios ----------------------------------------
        Arguments.of(new char[] { 'a', 'b' }, false, null, ClassCastException.class, "Primitive char[] cannot be cast to Character[]; casting triggers ClassCastException."), Arguments.of(new Character[][] { { 'a', 'b' }, { 'c' } }, false, null, ClassCastException.class, "Multi‑dimensional Character array (Character[][]) is not compatible with Character[]; casting throws ClassCastException."), Arguments.of(java.util.Arrays.asList('x', 'y'), false, null, ClassCastException.class, "A List<Character> is not an array; casting to Character[] results in ClassCastException."), Arguments.of(Integer.valueOf(42), false, null, ClassCastException.class, "A non‑array object (Integer) cannot be cast to Character[]; casting throws ClassCastException."));
    }

    /**
     * Happy‑path test: a normal Character array is converted to a matching StringBuilder.
     */
    @Test
    void toStringBuilder_convertsCharactersCorrectly() {
        // given
        Character[] source = new Character[] { 'J', 'a', 'v', 'a' };
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(result, "Resulting StringBuilder should not be null");
        assertEquals("Java", result.toString(), "StringBuilder content should match the input characters");
        assertEquals(source.length, result.length(), "Length of StringBuilder should equal the array length");
    }

    /**
     * Edge case test: an empty Character array yields an empty StringBuilder.
     */
    @Test
    void toStringBuilder_emptyArray_returnsEmptyBuilder() {
        // given
        Character[] source = new Character[0];
        // when
        StringBuilder result = CharacterArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(result, "Resulting StringBuilder should not be null");
        assertEquals(0, result.length(), "StringBuilder should be empty for an empty array");
        assertEquals("", result.toString(), "StringBuilder string representation should be empty");
    }

    /**
     * Null element test: the method should throw a NullPointerException when the array contains a null.
     */
    @Test
    void toStringBuilder_arrayWithNullElement_throwsNPE() {
        // given
        Character[] source = new Character[] { 'X', null, 'Y' };
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuilder(source, converter), "A null element in the Character array should cause NullPointerException");
    }

    /**
     * Parameterized test that drives all scenarios defined in the JSON specification.
     *
     * @param from            the input object supplied to {@code toStringBuilder}
     * @param useMockConverter whether to pass the {@code mockConverter} (true) or {@code null} (false)
     * @param expected        the expected {@link StringBuilder} content when no exception is expected
     * @param expectedException the exception class expected to be thrown, or {@code null} for success cases
     * @param description     a human‑readable description of the test case (used only for documentation)
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideTestCases")
    void toStringBuilder_variousScenarios(Object from, boolean useMockConverter, String expected, Class<? extends Throwable> expectedException, String description) {
        Converter converter = useMockConverter ? mockConverter : null;
        if (expectedException != null) {
            // Verify that the expected exception type is thrown.
            assertThrows(expectedException, () -> CharacterArrayConversions.toStringBuilder(from, converter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        } else {
            // Normal execution – verify the resulting StringBuilder.
            StringBuilder result = CharacterArrayConversions.toStringBuilder(from, converter);
            assertNotNull(result, "Result must not be null for case: " + description);
            assertEquals(expected, result.toString(), () -> "StringBuilder content mismatch for case: " + description);
            assertEquals(expected.length(), result.length(), () -> "StringBuilder length mismatch for case: " + description);
        }
    }
}
