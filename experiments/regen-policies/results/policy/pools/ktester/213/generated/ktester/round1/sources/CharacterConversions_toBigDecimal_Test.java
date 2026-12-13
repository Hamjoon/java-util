package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CharacterConversions_toBigDecimal_Test {

    /**
     * A mock Converter – the method under test does not use it, but the signature requires it.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Open mocks before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Supplies the successful conversion scenarios.
     */
    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// 'A' → 65
        Arguments.of(Character.valueOf('A'), BigDecimal.valueOf(65L)), // Null character → 0
        Arguments.of(Character.valueOf('\u0000'), BigDecimal.valueOf(0L)), // Euro sign → 8364
        Arguments.of(Character.valueOf('\u20AC'), BigDecimal.valueOf(8364L)));
    }

    /**
     * Supplies a variety of unsupported source objects.
     */
    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(123)), Arguments.of("A string"), Arguments.of(Boolean.TRUE), Arguments.of(new BigDecimal("10.5")), Arguments.of(new Object()));
    }

    /**
     * Test conversion of a regular character.
     */
    @Test
    void toBigDecimal_regularCharacter() {
        // given
        // Unicode 65
        Character input = 'A';
        // when
        BigDecimal result = CharacterConversions.toBigDecimal(input, mockConverter);
        // then
        assertEquals(BigDecimal.valueOf(65L), result, "BigDecimal value should match the numeric value of the character 'A' (65).");
    }

    /**
     * Test conversion of the null character (\\u0000).
     */
    @Test
    void toBigDecimal_nullCharacter() {
        // given
        // numeric value 0
        Character input = '\u0000';
        // when
        BigDecimal result = CharacterConversions.toBigDecimal(input, mockConverter);
        // then
        assertEquals(BigDecimal.valueOf(0L), result, "BigDecimal value should be 0 for the null character '\\u0000'.");
    }

    /**
     * Test that an inappropriate source type results in a ClassCastException.
     */
    @Test
    void toBigDecimal_invalidSourceType() {
        // given
        Integer invalidInput = 123;
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBigDecimal(invalidInput, mockConverter), "Passing a non‑character source should throw ClassCastException.");
    }

    /**
     * Verifies that a {@link Character} is converted to a {@link BigDecimal}
     * representing its Unicode code point.
     */
    @ParameterizedTest(name = "[{index}] ''{0}'' → {1}")
    @MethodSource("successfulConversionProvider")
    void toBigDecimal_successfulConversions(Character input, BigDecimal expected) {
        // Act
        BigDecimal result = CharacterConversions.toBigDecimal(input, mockConverter);
        // Assert
        assertEquals(expected, result, () -> "Expected BigDecimal " + expected + " for character '" + input + "' (code point " + (int) input + ").");
    }

    /**
     * Passing {@code null} as the source object should result in a
     * {@link NullPointerException} because the method attempts to cast the
     * argument to a primitive {@code char}.
     */
    @Test
    void toBigDecimal_nullSource_throwsNPE() {
        assertThrows(NullPointerException.class, () -> CharacterConversions.toBigDecimal(null, null), "A null source should trigger NullPointerException.");
    }

    /**
     * Verifies that source objects that are not {@link Character} (or its
     * primitive wrapper) cause a {@link ClassCastException}.
     */
    @ParameterizedTest(name = "[{index}] Invalid source: {0}")
    @MethodSource("invalidSourceProvider")
    void toBigDecimal_invalidSourceTypes(Object invalidInput) {
        assertThrows(ClassCastException.class, () -> CharacterConversions.toBigDecimal(invalidInput, null), () -> "Source of type " + (invalidInput == null ? "null" : invalidInput.getClass().getSimpleName()) + " should cause ClassCastException.");
    }
}
