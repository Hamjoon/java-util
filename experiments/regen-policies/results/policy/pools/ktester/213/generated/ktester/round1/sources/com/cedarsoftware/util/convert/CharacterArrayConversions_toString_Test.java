package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class CharacterArrayConversions_toString_Test {

    @Mock
    private Converter // Converter is not used by the method but required as a parameter
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for @Mock fields
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies the data for {@link #toString_variousScenarios}.
     *
     * @return a stream of arguments covering all groups from the JSON description
     */
    static Stream<Arguments> provideTestCases() {
        // A Converter mock that throws if any method is invoked – used for the side‑effect test.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new AssertionError("Converter should not be invoked");
        });
        // A generic (non‑null) mock Converter – used for the “converter ignored” test.
        Converter genericMockConverter = Mockito.mock(Converter.class);
        return Stream.of(// Standard conversion – regular characters
        arguments("Standard conversion – non‑empty array of regular characters", new Character[] { 'a', 'b', 'c' }, null, "abc"), // Standard conversion – empty array
        arguments("Standard conversion – empty array", new Character[0], null, ""), // Standard conversion – null element inside array
        arguments("Standard conversion – array containing a null element (should become \"null\")", new Character[] { 'x', null, 'y' }, null, "xnully"), // Converter argument handling – non‑null converter ignored
        arguments("Converter argument handling – non‑null converter is ignored", new Character[] { 'p', 'q' }, genericMockConverter, "pq"), // Error handling – null source
        arguments("Error handling – null source throws NullPointerException", null, null, NullPointerException.class), // Error handling – wrong source type
        arguments("Error handling – source of wrong type throws ClassCastException", new String[] { "a" }, null, ClassCastException.class), // Special characters – whitespace control characters
        arguments("Special characters – newline, tab and space are preserved", new Character[] { '\n', '\t', ' ' }, null, "\n\t "), // Special characters – Unicode characters
        arguments("Special characters – non‑ASCII Unicode characters are preserved", new Character[] { 'é', 'ß', 'Ω' }, null, "éßΩ"), // All‑null elements
        arguments("All‑null elements – each null becomes the literal \"null\"", new Character[] { null, null }, null, "nullnull"), // Single‑element array
        arguments("Single‑element array – verifies loop runs exactly once", new Character[] { 'z' }, null, "z"), // Repeated characters concatenation
        arguments("Repeated characters – ten identical characters are concatenated", new Character[] { 'x', 'x', 'x', 'x', 'x', 'x', 'x', 'x', 'x', 'x' }, null, "xxxxxxxxxx"), // Converter argument ignored (side‑effect test)
        arguments("Converter argument ignored – side‑effect test with throwing converter", new Character[] { 'a', 'b' }, throwingConverter, "ab"));
    }

    @Test
    void toString_convertsCharacterArrayToString() {
        // given
        Character[] input = new Character[] { 'J', 'a', 'v', 'a' };
        // when
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // then
        assertEquals("Java", result);
    }

    @Test
    void toString_emptyArrayReturnsEmptyString() {
        // given
        Character[] input = new Character[0];
        // when
        String result = CharacterArrayConversions.toString(input, mockConverter);
        // then
        assertEquals("", result);
    }

    @Test
    void toString_nullArrayThrowsNullPointerException() {
        // given
        Character[] input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(input, mockConverter));
    }

    @Test
    void toString_arrayContainingNullElementThrowsNullPointerException() {
        // given
        Character[] input = new Character[] { 'A', null, 'B' };
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterArrayConversions.toString(input, mockConverter));
    }

    /**
     * Executes a wide range of scenarios defined in the JSON test matrix.
     *
     * @param description human‑readable description of the scenario
     * @param from        the source object passed to {@code toString}
     * @param converter   the {@link Converter} argument (may be {@code null})
     * @param expected    either the expected {@link String} result or a
     *                    {@link Class} representing the expected exception type
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTestCases")
    void toString_variousScenarios(String description, Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception
            assertThrows((Class<? extends Throwable>) expected, () -> CharacterArrayConversions.toString(from, converter), description);
        } else {
            // Expected a normal string result
            String result = CharacterArrayConversions.toString(from, converter);
            assertEquals(expected, result, description);
        }
    }
}
