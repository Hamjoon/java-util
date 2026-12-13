package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;

class CharacterArrayConversions_toStringBuffer_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
    }

    /* --------------------------------------------------------------
     * Helper utilities
     * -------------------------------------------------------------- */
    private static Character[] chars(Object... values) {
        Character[] result = new Character[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = (Character) values[i];
        }
        return result;
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(of("Typical case: three characters", chars('A', 'b', 'C'), "AbC"), of("Longer array: five characters", chars('x', 'y', 'z', '1', '2'), "xyz12"));
    }

    private static Stream<Arguments> normalConversionAdditionalProvider() {
        return Stream.of(of("Single‑element array", chars('Z'), "Z"), of("Control characters (\\n, \\t, \\r)", chars('\n', '\t', '\r'), "\n\t\r"));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(of("Empty array", new Character[0], ""), of("Array with a null element in the middle", new Character[] { 'A', null, 'B' }, "AnullB"));
    }

    private static Stream<Arguments> edgeCaseAdditionalProvider() {
        return Stream.of(of("All null elements", new Character[] { null, null }, "nullnull"), of("Null at start and end", new Character[] { null, 'A', 'B', null }, "nullABnull"), of("Unicode characters ©, €, \\uFFFF", new Character[] { '\u00A9', '\u20AC', '\uFFFF' }, "\u00A9\u20AC\uFFFF"));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Null input
        of("Null 'from' argument", null, NullPointerException.class), // Wrong array type – String[]
        of("String[] instead of Character[]", new String[] { "A", "B" }, ClassCastException.class), // Wrong array type – Integer[]
        of("Integer[] instead of Character[]", new Integer[] { 1, 2, 3 }, ClassCastException.class), // Primitive char[]
        of("Primitive char[] cannot be cast", new char[] { 'a', 'b' }, ClassCastException.class), // Multi‑dimensional Character[][]
        of("Two‑dimensional Character array", new Character[][] { { 'A', 'B' }, { 'C' } }, ClassCastException.class), // Single Character (not an array)
        of("Single Character value", 'A', ClassCastException.class), // Wrong type with a non‑null Converter that would throw if used
        of("String[] with custom Converter that throws", new String[] { "A", "B" }, ClassCastException.class), // Wrong type with a valid Converter (should still fail on cast)
        of("String[] with valid Converter", new String[] { "A", "B" }, ClassCastException.class));
    }

    @Test
    @DisplayName("toStringBuffer should concatenate characters into a StringBuffer")
    void testToStringBufferWithCharacters() {
        // GIVEN
        Character[] input = new Character[] { 'J', 'a', 'v', 'a' };
        // WHEN
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals("Java", result.toString(), "StringBuffer content does not match expected value");
    }

    @Test
    @DisplayName("toStringBuffer should return an empty StringBuffer for an empty array")
    void testToStringBufferEmptyArray() {
        // GIVEN
        Character[] input = new Character[0];
        // WHEN
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals(0, result.length(), "StringBuffer should be empty for empty input array");
    }

    @Test
    @DisplayName("toStringBuffer should throw NullPointerException when input is null")
    void testToStringBufferNullInputThrowsNPE() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), "Expected NullPointerException when input is null");
    }

    @Test
    @DisplayName("toStringBuffer should throw ClassCastException for non‑Character[] input")
    void testToStringBufferInvalidTypeThrowsClassCastException() {
        // GIVEN
        // wrong type
        Object input = new String[] { "a", "b" };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), "Expected ClassCastException when input is not a Character[]");
    }

    /* --------------------------------------------------------------
     * Normal conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalConversionProvider")
    @DisplayName("Normal conversions – typical and longer arrays")
    void testNormalConversions(String description, Character[] input, String expected) {
        // WHEN
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result.toString(), () -> "Unexpected StringBuffer content for case: " + description);
    }

    /* --------------------------------------------------------------
     * Normal conversions – additional
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalConversionAdditionalProvider")
    @DisplayName("Normal conversions – additional cases")
    void testNormalConversionsAdditional(String description, Character[] input, String expected) {
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.toString(), () -> "Unexpected result for: " + description);
    }

    /* --------------------------------------------------------------
     * Edge cases
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCaseProvider")
    @DisplayName("Edge cases – empty and null elements")
    void testEdgeCases(String description, Character[] input, String expected) {
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.toString(), () -> "Edge case failed: " + description);
    }

    /* --------------------------------------------------------------
     * Edge cases – additional (null elements, Unicode)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCaseAdditionalProvider")
    @DisplayName("Edge cases – additional")
    void testEdgeCasesAdditional(String description, Character[] input, String expected) {
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);
        assertNotNull(result);
        assertEquals(expected, result.toString(), () -> "Failed for: " + description);
    }

    /* --------------------------------------------------------------
     * Error handling – null input, wrong type, etc.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("errorHandlingProvider")
    @DisplayName("Error handling – expected exceptions")
    void testErrorHandling(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharacterArrayConversions.toStringBuffer(input, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
