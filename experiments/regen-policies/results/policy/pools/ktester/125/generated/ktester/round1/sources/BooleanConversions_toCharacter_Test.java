package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toCharacter_Test {

    /**
     * Mocked {@link Converter} used in all tests.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Mocked {@link ConverterOptions} returned by the mock converter.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Characters that will be used by the mocked options.
     */
    private static final char TRUE_CHAR = 'Y';

    private static final char FALSE_CHAR = 'N';

    /**
     * Default characters used by the original test methods.
     */
    private static final char DEFAULT_TRUE_CHAR = 'Y';

    private static final char DEFAULT_FALSE_CHAR = 'N';

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (handled automatically by @ExtendWith, but kept for clarity).
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test interference.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Supplies a stream of arguments covering all custom‑character scenarios from the JSON spec.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> customCharProvider() {
        return Stream.of(// Unicode check‑mark / cross
        arguments(Boolean.TRUE, '✔', '✘', '✔'), arguments(Boolean.FALSE, '✔', '✘', '✘'), // Identical characters
        arguments(Boolean.TRUE, '*', '*', '*'), arguments(Boolean.FALSE, '*', '*', '*'), // Whitespace characters (space and tab)
        arguments(Boolean.TRUE, ' ', '\t', ' '), arguments(Boolean.FALSE, ' ', '\t', '\t'), // Numeric characters
        arguments(Boolean.TRUE, '1', '0', '1'), arguments(Boolean.FALSE, '1', '0', '0'));
    }

    @Test
    @DisplayName("toCharacter returns trueChar when Boolean is true")
    void testTrueReturnsTrueChar() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.trueChar()).thenReturn(DEFAULT_TRUE_CHAR);
        when(mockOptions.falseChar()).thenReturn(DEFAULT_FALSE_CHAR);
        // WHEN
        char result = BooleanConversions.toCharacter(source, mockConverter);
        // THEN
        assertEquals(DEFAULT_TRUE_CHAR, result, "Expected trueChar to be returned for Boolean.TRUE");
        verify(mockConverter).getOptions();
        verify(mockOptions).trueChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    @DisplayName("toCharacter returns falseChar when Boolean is false")
    void testFalseReturnsFalseChar() {
        // GIVEN
        Boolean source = Boolean.FALSE;
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.trueChar()).thenReturn(DEFAULT_TRUE_CHAR);
        when(mockOptions.falseChar()).thenReturn(DEFAULT_FALSE_CHAR);
        // WHEN
        char result = BooleanConversions.toCharacter(source, mockConverter);
        // THEN
        assertEquals(DEFAULT_FALSE_CHAR, result, "Expected falseChar to be returned for Boolean.FALSE");
        verify(mockConverter).getOptions();
        verify(mockOptions).falseChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    @DisplayName("toCharacter throws NullPointerException when source is null")
    void testNullSourceThrowsException() {
        // GIVEN
        Object source = null;
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(source, mockConverter), "Casting null to Boolean should result in NullPointerException");
        // The method obtains the options before detecting the null source.
        verify(mockConverter).getOptions();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for custom true/false characters.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] from={0}, trueChar=''{1}'', falseChar=''{2}'' => expected=''{3}''")
    @MethodSource("customCharProvider")
    @DisplayName("toCharacter returns the correct custom character based on Boolean value")
    void testCustomCharacters(Boolean from, char trueChar, char falseChar, char expected) {
        // GIVEN – re‑configure the mock to return the custom characters for this invocation
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.trueChar()).thenReturn(trueChar);
        when(mockOptions.falseChar()).thenReturn(falseChar);
        // WHEN
        char result = BooleanConversions.toCharacter(from, mockConverter);
        // THEN
        assertEquals(expected, result, () -> String.format("Expected %c for Boolean %s with trueChar='%c' and falseChar='%c'", expected, from, trueChar, falseChar));
        verify(mockConverter).getOptions();
        if (from) {
            verify(mockOptions).trueChar();
            verify(mockOptions, never()).falseChar();
        } else {
            verify(mockOptions).falseChar();
            verify(mockOptions, never()).trueChar();
        }
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    @DisplayName("toCharacter throws ClassCastException when source is not a Boolean")
    void testNonBooleanSourceThrowsClassCastException() {
        // GIVEN
        Object source = Integer.valueOf(1);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toCharacter(source, mockConverter), "Passing a non‑Boolean source should cause a ClassCastException");
        // The method obtains the options before attempting the cast.
        verify(mockConverter).getOptions();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    @DisplayName("toCharacter throws NullPointerException when converter is null")
    void testNullConverterThrowsException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(source, nullConverter), "Calling getOptions() on a null converter should throw NullPointerException");
        // No interaction with the (non‑existent) converter, so nothing to verify.
    }

    @Test
    @DisplayName("toCharacter throws NullPointerException when ConverterOptions is null")
    void testNullOptionsThrowsException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        // Configure the converter mock to return null for getOptions()
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(source, mockConverter), "Calling trueChar() on a null options reference should throw NullPointerException");
        verify(mockConverter).getOptions();
        verifyNoMoreInteractions(mockConverter);
    }
}
