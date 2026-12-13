package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.math.BigInteger;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toLong_Test {

    /**
     * Converter instance used for the tests – the method under test does not actually use it.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito mock; no real functionality is required.
        converter = org.mockito.Mockito.mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Supplies the successful conversion test data.
     *
     * The {@code converter} argument is either {@code null} or a mock,
     * demonstrating that the method ignores it.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        return Stream.of(// Basic valid conversion
        arguments(Character.valueOf('A'), null, 65L, "Valid conversion: Character 'A' → 65L"), // Explicit Character instance (using valueOf to avoid deprecated constructor)
        arguments(Character.valueOf('z'), null, 122L, "Explicit Character instance: 'z' → 122L"), // Edge values
        arguments(Character.valueOf('\u0000'), null, 0L, "Minimum char value (null character) → 0L"), arguments(Character.valueOf('\uFFFF'), null, 65535L, "Maximum char value (0xFFFF) → 65535L"), arguments(Character.valueOf('\n'), null, 10L, "Line‑feed character '\\n' → 10L"), arguments(Character.valueOf('5'), null, 53L, "Digit character '5' → 53L"), arguments(Character.valueOf('\uD800'), null, 55296L, "High‑surrogate '\\uD800' → 55296L"), arguments(Character.valueOf('\uDC00'), null, 56320L, "Low‑surrogate '\\uDC00' → 56320L"), // Non‑null converter (should be ignored)
        arguments(Character.valueOf('G'), mockConverter, 71L, "Non‑null converter ignored: 'G' → 71L"));
    }

    /**
     * Supplies the exception‑expecting test data.
     *
     * The {@code converter} argument is deliberately set to {@code null}
     * for all cases except where a non‑null mock is needed to prove that the
     * converter does not affect the outcome.
     */
    private static Stream<Arguments> exceptionProvider() {
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        return Stream.of(// Non‑character objects
        arguments(Integer.valueOf(123), null, ClassCastException.class, "Invalid type: Integer cannot be cast to char → ClassCastException"), arguments("not a character", null, ClassCastException.class, "Wrong object type: String cannot be cast to char → ClassCastException"), arguments(Long.valueOf(123L), null, ClassCastException.class, "Long instance cannot be cast to char → ClassCastException"), arguments(Double.valueOf(1.23), null, ClassCastException.class, "Double instance cannot be cast to char → ClassCastException"), arguments(new Object(), null, ClassCastException.class, "Generic Object cannot be cast to char → ClassCastException"), arguments(new StringBuilder("C"), null, ClassCastException.class, "StringBuilder cannot be cast to char → ClassCastException"), arguments(Byte.valueOf((byte) 5), null, ClassCastException.class, "Byte instance cannot be cast to char → ClassCastException"), arguments(Short.valueOf((short) 10), null, ClassCastException.class, "Short instance cannot be cast to char → ClassCastException"), arguments(Float.valueOf(1.23f), null, ClassCastException.class, "Float instance cannot be cast to char → ClassCastException"), arguments(Boolean.TRUE, null, ClassCastException.class, "Boolean instance cannot be cast to char → ClassCastException"), arguments(BigInteger.valueOf(123), null, ClassCastException.class, "BigInteger instance cannot be cast to char → ClassCastException"), arguments(new java.util.concurrent.atomic.AtomicInteger(7), null, ClassCastException.class, "AtomicInteger instance cannot be cast to char → ClassCastException"), // Null input
        arguments(null, null, NullPointerException.class, "Null input should cause NullPointerException due to unboxing"), // Non‑character with non‑null converter (still ClassCastException)
        arguments(Integer.valueOf(10), mockConverter, ClassCastException.class, "Non‑character with non‑null converter still throws ClassCastException"));
    }

    @Test
    void toLong_returnsCharValueAsLong_whenGivenCharacter() {
        // GIVEN
        Character input = 'A';
        // WHEN
        long result = CharacterConversions.toLong(input, converter);
        // THEN
        assertEquals(65L, result, "The long value should match the character's numeric code point");
    }

    @Test
    void toLong_throwsClassCastException_whenGivenIncompatibleObject() {
        // GIVEN
        String input = "not a character";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toLong(input, converter), "A non‑character object should cause a ClassCastException");
    }

    @Test
    void toLong_throwsNullPointerException_whenGivenNull() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toLong(input, converter), "Passing null should result in a NullPointerException due to unboxing");
    }

    /**
     * Parameterised test covering all scenarios where a {@link Character}
     * (or a {@code char} boxed as {@link Character}) should be converted
     * to its numeric {@code long} representation.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("successfulConversionProvider")
    void toLong_returnsExpectedLong_whenGivenCharacter(Object from, Converter conv, long expected, String description) {
        // WHEN
        long result = CharacterConversions.toLong(from, conv);
        // THEN
        assertEquals(expected, result, description);
    }

    /**
     * Parameterised test covering all inputs that must result in an exception
     * (either {@link ClassCastException} or {@link NullPointerException}).
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("exceptionProvider")
    void toLong_throwsExpectedException_whenGivenInvalidInput(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> CharacterConversions.toLong(from, conv), description);
    }
}
