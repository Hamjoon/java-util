package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

class CharacterConversions_toInt_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we create an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Convert a Character 'A' to its int Unicode code point (65).
        Arguments.of(Character.valueOf('A'), null, 65, "Convert Character 'A' → 65"), // Convert the null character (U+0000) to int 0.
        Arguments.of(Character.valueOf('\u0000'), null, 0, "Convert Character '\\u0000' → 0"), // Convert the maximum char value (U+FFFF) to its int representation.
        Arguments.of(Character.valueOf('\uFFFF'), null, 65535, "Convert Character '\\uFFFF' → 65535"));
    }

    private static Stream<Arguments> nullFromProvider() {
        return Stream.of(Arguments.of(null, null, NullPointerException.class, "Passing null 'from' should throw NullPointerException"));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(// Integer value 65 (not a Character)
        Arguments.of(Integer.valueOf(65), null, ClassCastException.class, "Integer source should cause ClassCastException"), // String "A"
        Arguments.of("A", null, ClassCastException.class, "String source should cause ClassCastException"));
    }

    private static Stream<Arguments> nonNullConverterProvider() {
        // Create a Mockito mock of Converter – the method does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(Arguments.of(Character.valueOf('z'), mockConverter, 122, "Non‑null Converter ignored; 'z' → 122"));
    }

    private static Stream<Arguments> surrogateCharacterProvider() {
        return Stream.of(// High‑surrogate character U+D800 (value 55296)
        Arguments.of(Character.valueOf('\uD800'), null, 55296, "High‑surrogate '\\uD800' → 55296"));
    }

    @Test
    void toInt_WithCharacter_ReturnsCorrectInt() {
        // given
        Character source = 'Z';
        // when
        int result = CharacterConversions.toInt(source, converter);
        // then
        assertEquals((int) 'Z', result, "The int value should be the numeric value of the character 'Z'");
    }

    @Test
    void toInt_WithNull_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toInt(source, converter), "Casting null to a primitive char should throw NullPointerException");
    }

    @Test
    void toInt_WithIncompatibleType_ThrowsClassCastException() {
        // given
        String source = "A";
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toInt(source, converter), "Casting a non‑character object to char should throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulConversionProvider")
    void toInt_successfulConversions(Object from, Converter conv, int expected, String description) {
        // when
        int result = CharacterConversions.toInt(from, conv);
        // then
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullFromProvider")
    void toInt_nullFrom(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toInt(from, conv), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidTypeProvider")
    void toInt_invalidType(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> CharacterConversions.toInt(from, conv), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonNullConverterProvider")
    void toInt_nonNullConverterIgnored(Object from, Converter conv, int expected, String description) {
        // when
        int result = CharacterConversions.toInt(from, conv);
        // then
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("surrogateCharacterProvider")
    void toInt_surrogateCharacter(Object from, Converter conv, int expected, String description) {
        // when
        int result = CharacterConversions.toInt(from, conv);
        // then
        assertEquals(expected, result, description);
    }
}
