package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CharacterConversions_toDouble_Test {

    @Mock
    private Converter mockConverter;

    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close Mockito mocks to avoid memory leaks.
        mocks.close();
    }

    /**
     * Supplies the arguments for {@link #toDouble_SuccessfulConversions}.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Group: toDouble - successful conversions
        arguments("Character 'A' -> 65.0", Character.valueOf('A'), 65.0d), arguments("Character '\\u0000' (null char) -> 0.0", Character.valueOf('\u0000'), 0.0d), arguments("Character '9' -> 57.0", Character.valueOf('9'), 57.0d), // Group: toDouble - edge Unicode values
        arguments("Character '\\uFFFF' (max BMP) -> 65535.0", Character.valueOf('\uFFFF'), 65535.0d), arguments("Character '\\uD800' (high surrogate) -> 55296.0", Character.valueOf('\uD800'), 55296.0d));
    }

    private static Stream<Arguments> provideInvalidTypes() {
        return Stream.of(arguments("String \"A\"", "A"), arguments("Integer 65", Integer.valueOf(65)));
    }

    @Test
    void toDouble_WithCharacter_ReturnsCorrectDouble() {
        // GIVEN
        Object from = Character.valueOf('Z');
        // WHEN
        double result = CharacterConversions.toDouble(from, mockConverter);
        // THEN
        assertEquals((double) 'Z', result, "The double value should equal the numeric value of the character");
    }

    @Test
    void toDouble_WithNull_ThrowsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toDouble(from, mockConverter), "Casting null to char should throw NullPointerException");
    }

    @Test
    void toDouble_WithNonCharacterObject_ThrowsClassCastException() {
        // GIVEN
        Object from = "A";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toDouble(from, mockConverter), "Casting a non‑Character object to char should throw ClassCastException");
    }

    /**
     * Parameterised test covering normal characters and edge Unicode values.
     *
     * <p>All cases expect the numeric Unicode code point of the supplied
     * {@link Character} to be returned as a {@code double}.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessfulConversions")
    void toDouble_SuccessfulConversions(String description, Object from, double expected) {
        // GIVEN: 'from' is a Character instance, converter is irrelevant (null here)
        // WHEN
        double result = CharacterConversions.toDouble(from, null);
        // THEN
        assertEquals(expected, result, () -> "Expected double value " + expected + " for " + description);
    }

    @Test
    void toDouble_NullFrom_ThrowsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharacterConversions.toDouble(from, null), "Casting null to char should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideInvalidTypes")
    void toDouble_InvalidTypes_ThrowsClassCastException(String description, Object from) {
        // GIVEN a non‑Character object
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharacterConversions.toDouble(from, null), () -> "Expected ClassCastException for " + description);
    }

    @Test
    void toDouble_WithNonNullConverter_IgnoresConverter() {
        // GIVEN: a Character and a non‑null Converter implementation (mocked)
        Object from = Character.valueOf('Z');
        // WHEN
        double result = CharacterConversions.toDouble(from, mockConverter);
        // THEN
        assertEquals(90.0d, result, "Even with a non‑null Converter, the method should return the numeric value of 'Z' (90.0)");
    }
}
