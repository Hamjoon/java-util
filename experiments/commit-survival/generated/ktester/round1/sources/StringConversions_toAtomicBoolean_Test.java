package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toAtomicBoolean_Test {

    @Mock
    private Converter // Mocked dependency used by the focal method
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock interactions before each test to guarantee isolation
        reset(mockConverter);
    }

//     private static Stream<Arguments> defaultConversionSuccessProvider() {
//         return Stream.of(// Null handling
//         Arguments.of("null → false", null, false), // Direct Boolean values
//         Arguments.of("Boolean.TRUE → true", Boolean.TRUE, true), Arguments.of("Boolean.FALSE → false", Boolean.FALSE, false), // String true‑like
//         Arguments.of("\"true\" → true", "true", true), Arguments.of("\"TRUE\" → true", "TRUE", true), Arguments.of("\"Yes\" → true", "Yes", true), Arguments.of("\"1\" → true", "1", true), // String false‑like
//         Arguments.of("\"false\" → false", "false", false), Arguments.of("\"FALSE\" → false", "FALSE", false), Arguments.of("\"No\" → false", "No", false), Arguments.of("\"0\" → false", "0", false), // Numeric types
//         Arguments.of("int 1 → true", 1, true), Arguments.of("int 0 → false", 0, false), Arguments.of("int -5 → true", -5, true), Arguments.of("double 3.14 → true", 3.14, true), // Empty / whitespace strings
//         Arguments.of("empty string → false", "", false), Arguments.of("whitespace string → false", "   ", false), // Unrecognized strings
//         Arguments.of("\"maybe\" → false", "maybe", false), Arguments.of("\"2\" → true", "2", true), // Single‑character truthy/falsy
//         Arguments.of("\"y\" → true", "y", true), Arguments.of("\"N\" → false", "N", false), Arguments.of("\"t\" → true", "t", true), Arguments.of("\"f\" → false", "f", false), // Character objects (passed as Character)
//         Arguments.of("Character 'Y' → true", 'Y', true), Arguments.of("Character 'n' → false", 'n', false), // Other numeric wrapper types
//         Arguments.of("Double 0.0 → false", 0.0, false), Arguments.of("Double -0.001 → true", -0.001, true), Arguments.of("Long 1234567890123L → true", 1234567890123L, true), // BigDecimal zero (represented as java.math.BigDecimal)
//         Arguments.of("BigDecimal.ZERO → false", new java.math.BigDecimal("0"), false), Arguments.of("BigDecimal 123 → true", new java.math.BigDecimal("123"), true), // String representing a non‑zero integer
//         Arguments.of("\"12345\" → true", "12345", true), // AtomicBoolean source (should preserve value)
//         Arguments.of("AtomicBoolean(true) → true", new AtomicBoolean(true), true), Arguments.of("AtomicBoolean(false) → false", new AtomicBoolean(false), false), // Enum conversion
//         Arguments.of("TestEnum.TRUE → true", TestEnum.TRUE, true), Arguments.of("TestEnum.FALSE → false", TestEnum.FALSE, false));
//     }

    private static Stream<Arguments> defaultConversionExceptionProvider() {
        return Stream.of(Arguments.of("plain Object → IllegalArgumentException", new Object()), Arguments.of("int[] array → IllegalArgumentException", new int[] { 1, 0, 1 }), Arguments.of("List<Boolean> → IllegalArgumentException", Arrays.asList(true, false)));
    }

    /**
     * Verify that a Boolean input is converted directly to an {@link AtomicBoolean}
     * with the same logical value. The {@link Converter} is not consulted in this
     * particular path, but we still pass a mock to satisfy the method signature.
     */
    @Test
    void toAtomicBoolean_givenBoolean_true_returnsTrueAtomicBoolean() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting AtomicBoolean should not be null");
        assertTrue(result.get(), "AtomicBoolean should contain true");
        // No interaction with the mock is expected because the source is already a Boolean
        verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that a Boolean input of {@code false} yields an {@link AtomicBoolean}
     * containing {@code false}.
     */
    @Test
    void toAtomicBoolean_givenBoolean_false_returnsFalseAtomicBoolean() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertFalse(result.get());
        verifyNoInteractions(mockConverter);
    }

    /**
     * Verify that a non‑Boolean input is delegated to the {@link Converter}.
     * The mock is programmed to return {@code true} for the specific string
     * {@code "yes"} and {@code false} for any other value.
     */
    @Test
    void toAtomicBoolean_givenString_yes_returnsTrueAtomicBoolean() {
        // GIVEN
        String source = "yes";
        // Stub the mock to return Boolean.TRUE when asked to convert the string "yes"
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertTrue(result.get(), "AtomicBoolean should contain true for input \"yes\"");
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    /**
     * Verify that a non‑Boolean input that the {@link Converter} maps to {@code false}
     * results in an {@link AtomicBoolean} containing {@code false}.
     */
    @Test
    void toAtomicBoolean_givenString_no_returnsFalseAtomicBoolean() {
        // GIVEN
        String source = "no";
        // Stub the mock to return Boolean.FALSE for the string "no"
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should contain false for input \"no\"");
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    /**
     * Verify that a {@code null} source value results in an {@link AtomicBoolean}
     * containing {@code false}. The mock is not expected to be called because the
     * conversion logic typically treats {@code null} as {@code false} for Booleans.
     */
    @Test
    void toAtomicBoolean_givenNull_returnsFalseAtomicBoolean() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertFalse(result.get(), "AtomicBoolean should be false when source is null");
        verifyNoInteractions(mockConverter);
    }

    /**
     * Tests that the default conversion logic correctly maps various inputs
     * to the expected {@link AtomicBoolean} value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("defaultConversionSuccessProvider")
    void toAtomicBoolean_defaultConversion_success(String description, Object from, boolean expected) {
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(from, null);
        // THEN
        assertNotNull(result, description);
        assertEquals(expected, result.get(), description);
    }

    /**
     * Tests that unsupported input types without a {@link Converter} cause an
     * {@link IllegalArgumentException} to be thrown.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("defaultConversionExceptionProvider")
    void toAtomicBoolean_defaultConversion_throws(String description, Object from) {
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toAtomicBoolean(from, null), description);
    }

    @Test
    void toAtomicBoolean_converterReturnsTrue() {
        // GIVEN
        String source = "customObject";
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.TRUE);
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertTrue(result.get());
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    @Test
    void toAtomicBoolean_converterReturnsFalse() {
        // GIVEN
        String source = "customObject";
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(Boolean.FALSE);
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertFalse(result.get());
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    @Test
    void toAtomicBoolean_converterThrowsRuntimeException() {
        // GIVEN
        String source = "customObject";
        RuntimeException ex = new RuntimeException("Conversion failed");
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenThrow(ex);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> StringConversions.toAtomicBoolean(source, mockConverter));
        assertSame(ex, thrown);
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    @Test
    void toAtomicBoolean_converterReturnsNull_isTreatedAsFalse() {
        // GIVEN
        String source = "anyObject";
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn(null);
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertFalse(result.get(), "Null from converter should be interpreted as false");
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    @Test
    void toAtomicBoolean_converterReturnsNonBoolean_throwsClassCastException() {
        // GIVEN
        String source = "anyObject";
        // Return an Integer disguised as a Boolean to provoke a ClassCastException
        when(mockConverter.convert(eq(source), eq(Boolean.class))).thenReturn((Boolean) (Object) Integer.valueOf(42));
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> StringConversions.toAtomicBoolean(source, mockConverter));
        verify(mockConverter, times(1)).convert(eq(source), eq(Boolean.class));
    }

    @Test
    void toAtomicBoolean_nullSource_nullConverter_returnsFalseAtomicBoolean() {
        // GIVEN
        Object source = null;
        // WHEN
        AtomicBoolean result = StringConversions.toAtomicBoolean(source, null);
        // THEN
        assertNotNull(result);
        assertFalse(result.get(), "Null source without converter should yield false");
    }
}