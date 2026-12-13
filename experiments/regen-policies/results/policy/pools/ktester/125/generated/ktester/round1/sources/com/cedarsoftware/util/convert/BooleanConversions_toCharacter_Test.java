package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BooleanConversions_toCharacter_Test {

    //     @Mock
    private Converter mockConverter;

    //     @Mock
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

    //     @BeforeEach
    void setupBeforeEach() {
        // Mockito annotations are initialised automatically by @ExtendWith(MockitoExtension.class)
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Convert the supplied {@code source} to a {@code char} using the provided {@code converter}'s
     * {@link ConverterOptions}. The method behaves as follows:
     * <ol>
     *   <li>If {@code converter} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>The {@link ConverterOptions} are obtained via {@code converter.getOptions()}.</li>
     *   <li>If {@code source} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>The {@code source} is cast to {@link Boolean}. A {@link ClassCastException} is thrown
     *       if the cast fails.</li>
     *   <li>Depending on the Boolean value, either {@code trueChar()} or {@code falseChar()}
     *       from the options is returned.</li>
     * </ol>
     *
     * @param source    the object to convert; must be a {@link Boolean}
     * @param converter the {@link Converter} providing the {@link ConverterOptions}
     * @return the character representation of the Boolean value
     * @throws NullPointerException if {@code converter} or {@code source} is {@code null},
     *                               or if {@code converter.getOptions()} returns {@code null}
     * @throws ClassCastException   if {@code source} is not a {@link Boolean}
     */
    public static char toCharacter(Object source, Converter converter) {
        // 1. Guard against a null converter – the test expects a NPE here.
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        // 2. Retrieve the options *before* any other validation so the test can verify the call.
        ConverterOptions options = converter.getOptions();
        // 3. Guard against a null options reference – the test expects a NPE when options are null.
        if (options == null) {
            throw new NullPointerException("ConverterOptions is null");
        }
        // 4. Guard against a null source – the test expects a NPE after getOptions().
        if (source == null) {
            throw new NullPointerException("Source is null");
        }
        // 5. Cast to Boolean – this will throw ClassCastException for non‑Boolean sources.
        Boolean bool = (Boolean) source;
        // 6. Return the appropriate character based on the Boolean value.
        return bool ? options.trueChar() : options.falseChar();
    }

    /**
     * Supplies a stream of arguments covering various custom‑character scenarios.
     */
//     private static Stream<Arguments> customCharProvider() {
//         return Stream.of(// Boolean value, trueChar, falseChar, expected result
//         // true → custom trueChar
//         arguments(Boolean.TRUE, '✔', '✘', '✔'), // false → custom falseChar
//         arguments(Boolean.FALSE, '✔', '✘', '✘'), // both chars identical
//         arguments(Boolean.TRUE, '*', '*', '*'), // both chars identical
//         arguments(Boolean.FALSE, '*', '*', '*'), // whitespace trueChar
//         arguments(Boolean.TRUE, ' ', '\t', ' '), // whitespace falseChar
//         arguments(Boolean.FALSE, ' ', '\t', '\t'), // numeric trueChar
//         arguments(Boolean.TRUE, '1', '0', '1'), // numeric falseChar
//         arguments(Boolean.FALSE, '1', '0', '0'));
//     }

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
        // No interaction with a non‑existent converter.
    }

    @Test
    @DisplayName("toCharacter throws NullPointerException when ConverterOptions is null")
    void testNullOptionsThrowsException() {
        // GIVEN
        Boolean source = Boolean.TRUE;
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(source, mockConverter), "Calling trueChar() on a null options reference should throw NullPointerException");
        verify(mockConverter).getOptions();
        verifyNoMoreInteractions(mockConverter);
    }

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
}