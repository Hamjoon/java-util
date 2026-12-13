package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharacterConversions_toAtomicLong_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Regular characters
        Arguments.of(Character.valueOf('A'), 65L, "Valid Character input; 'A' (Unicode 65)"), Arguments.of(Character.valueOf('Z'), 90L, "Another valid Character; 'Z' (Unicode 90)"), // Edge Unicode values
        Arguments.of(Character.valueOf('\u0000'), 0L, "Null character '\\u0000' should map to 0"), Arguments.of(Character.valueOf('\uFFFF'), 65535L, "Maximum char value '\\uFFFF' should map to 65535"), // Surrogate characters (still valid char values)
        Arguments.of(Character.valueOf('\uD800'), 55296L, "High‑surrogate '\\uD800' should map to 55296"), Arguments.of(Character.valueOf('\uDC00'), 56320L, "Low‑surrogate '\\uDC00' should map to 56320"), // Control character with a non‑null Converter (converter is ignored)
        Arguments.of(Character.valueOf('\u0001'), 1L, "Control character '\\u0001' with mock Converter should map to 1"));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(5), ClassCastException.class, "Invalid type (Integer) cannot be cast to char"), Arguments.of("B", ClassCastException.class, "Invalid type (String) cannot be cast to char"), Arguments.of(null, NullPointerException.class, "Null source object should trigger NullPointerException"));
    }

    @Test
    void toAtomicLong_givenCharacter_returnsAtomicLongWithCharValue() {
        // given
        // Unicode 65
        Character input = 'A';
        // when
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        // then
        assertEquals((long) input.charValue(), result.get(), "AtomicLong should contain the numeric value of the character");
    }

    @Test
    void toAtomicLong_givenPrimitiveChar_returnsAtomicLongWithCharValue() {
        // given
        // Unicode 122
        char input = 'z';
        // when
        AtomicLong result = CharacterConversions.toAtomicLong(input, mockConverter);
        // then
        assertEquals((long) input, result.get(), "AtomicLong should contain the numeric value of the primitive char");
    }

    @Test
    void toAtomicLong_givenInvalidObject_throwsClassCastException() {
        // given
        // not a Character
        Object input = Integer.valueOf(5);
        // when / then
        assertThrows(ClassCastException.class, () -> CharacterConversions.toAtomicLong(input, mockConverter), "Casting a non‑character object should result in ClassCastException");
    }

    @Test
    void toAtomicLong_givenNull_throwsNullPointerException() {
        // given
        Object input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> CharacterConversions.toAtomicLong(input, mockConverter), "Casting null to char triggers NullPointerException via unboxing");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionProvider")
    void toAtomicLong_validConversions(Object from, long expectedValue, String description) {
        // Act
        AtomicLong result = CharacterConversions.toAtomicLong(from, mockConverter);
        // Assert
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expectedValue, result.get(), () -> "AtomicLong should contain the numeric value of the character: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    void toAtomicLong_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        // Act & Assert
        assertThrows(expectedException, () -> CharacterConversions.toAtomicLong(from, null), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
    }
}
