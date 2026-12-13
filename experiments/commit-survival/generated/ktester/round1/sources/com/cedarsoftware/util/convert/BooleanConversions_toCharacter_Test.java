package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toCharacter_Test {

    /**
     * Mocks used in the tests
     */
    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    /**
     * The characters that will be returned by the mocked options
     */
    private static final char TRUE_CHAR = 'Y';

    private static final char FALSE_CHAR = 'N';

    /**
     * Default characters returned by the mocked {@link ConverterOptions}.
     */
    private static final char DEFAULT_TRUE_CHAR = 'Y';

    private static final char DEFAULT_FALSE_CHAR = 'N';

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the behaviour of the mocks for each test.
        // These stubbings are lenient – they will not be reported as unnecessary.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.trueChar()).thenReturn(TRUE_CHAR);
        lenient().when(mockOptions.falseChar()).thenReturn(FALSE_CHAR);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Provides a matrix of inputs, option characters and the expected result.
     * The first two rows correspond to the default true/false characters.
     * The last two rows use custom characters (null char and max Unicode char).
     */
    private static Stream<Arguments> provideBooleanAndOptionChars() {
        return Stream.of(// from, trueChar, falseChar, expected
        // default true
        Arguments.of(Boolean.TRUE, 'Y', 'N', 'Y'), // default false
        Arguments.of(Boolean.FALSE, 'Y', 'N', 'N'), // custom true char
        Arguments.of(Boolean.TRUE, '\u0000', '\uFFFF', '\u0000'), // custom false char
        Arguments.of(Boolean.FALSE, '\u0000', '\uFFFF', '\uFFFF'));
    }

    @Test
    void toCharacter_TrueBoolean_ReturnsTrueChar() {
        // GIVEN
        Boolean input = Boolean.TRUE;
        // WHEN
        char result = BooleanConversions.toCharacter(input, mockConverter);
        // THEN
        assertEquals(TRUE_CHAR, result, "Expected trueChar to be returned for Boolean.TRUE");
        // Verify interaction
        verify(mockConverter).getOptions();
        verify(mockOptions).trueChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_FalseBoolean_ReturnsFalseChar() {
        // GIVEN
        Boolean input = Boolean.FALSE;
        // WHEN
        char result = BooleanConversions.toCharacter(input, mockConverter);
        // THEN
        assertEquals(FALSE_CHAR, result, "Expected falseChar to be returned for Boolean.FALSE");
        // Verify interaction
        verify(mockConverter).getOptions();
        verify(mockOptions).falseChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_NullInput_ThrowsClassCastException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toCharacter(input, mockConverter), "Casting null (or non‑Boolean) to Boolean should throw ClassCastException");
    }

    @ParameterizedTest(name = "[{index}] from={0}, trueChar={1}, falseChar={2} => expected={3}")
    @MethodSource("provideBooleanAndOptionChars")
    void toCharacter_VariousScenarios(Object from, char trueChar, char falseChar, char expected) {
        // GIVEN – re‑configure the mock options for this specific scenario.
        // These stubbings are also lenient because only one of them is exercised.
        lenient().when(mockOptions.trueChar()).thenReturn(trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(falseChar);
        // WHEN
        char result = BooleanConversions.toCharacter(from, mockConverter);
        // THEN
        assertEquals(expected, result, () -> String.format("Expected %c for input %s with trueChar=%c and falseChar=%c", expected, from, trueChar, falseChar));
        // Verify the correct option method was called based on the boolean value.
        verify(mockConverter).getOptions();
        if (Boolean.TRUE.equals(from)) {
            verify(mockOptions).trueChar();
            verify(mockOptions, never()).falseChar();
        } else {
            verify(mockOptions).falseChar();
            verify(mockOptions, never()).trueChar();
        }
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_NullSource_ThrowsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(input, mockConverter), "A null source should cause NullPointerException due to unboxing a null Boolean");
        // No interaction with the converter is expected because the NPE occurs before any call.
        verifyNoInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_NonBooleanSource_ThrowsClassCastException() {
        // GIVEN
        Object input = "some string";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> BooleanConversions.toCharacter(input, mockConverter), "A non‑Boolean source should cause ClassCastException when cast to Boolean");
        // The cast fails before any interaction with the converter.
        verifyNoInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_NullConverter_ThrowsNullPointerException() {
        // GIVEN
        Boolean input = Boolean.TRUE;
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(input, nullConverter), "Passing a null Converter should result in NullPointerException when getOptions() is invoked");
        // No interactions because the converter itself is null.
        verifyNoInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_NullInput_ThrowsNullPointerException() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(input, mockConverter), "Casting null (or non‑Boolean) to Boolean should throw NullPointerException");
    }

    @Test
    void toCharacter_NullInput_ThrowsNullPointerException_Duplicate() {
        // GIVEN
        Object input = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(input, mockConverter), "Casting a null source to Boolean results in a NullPointerException");
    }
}
