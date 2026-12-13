package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AtomicBooleanConversions_toCharacter_Test {

    @Mock
    private Converter // the Converter passed to the method
    mockConverter;

    @Mock
    private ConverterOptions // options returned by Converter#getOptions()
    mockOptions;

    // for closing MockitoAnnotations
    private AutoCloseable mocks;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
        // Stub the converter to return our mocked options (lenient, may be overridden in individual tests)
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Define the default characters that will be used for true / false values
        when(mockOptions.trueChar()).thenReturn('T');
        when(mockOptions.falseChar()).thenReturn('F');
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources
        mocks.close();
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// Default options (already covered by simple tests, but kept for completeness)
        Arguments.of(new AtomicBoolean(true), 'T', 'F', 'T'), Arguments.of(new AtomicBoolean(false), 'T', 'F', 'F'), // Custom true/false characters
        Arguments.of(new AtomicBoolean(true), 'Y', 'N', 'Y'), Arguments.of(new AtomicBoolean(false), 'Y', 'N', 'N'), // Identical trueChar and falseChar
        Arguments.of(new AtomicBoolean(true), '*', '*', '*'), Arguments.of(new AtomicBoolean(false), '*', '*', '*'), // Special characters (newline and tab)
        Arguments.of(new AtomicBoolean(true), '\n', '\t', '\n'), Arguments.of(new AtomicBoolean(false), '\n', '\t', '\t'), // Unicode surrogate characters
        Arguments.of(new AtomicBoolean(true), '\uD83D', '\uDE00', '\uD83D'), Arguments.of(new AtomicBoolean(false), '\uD83D', '\uDE00', '\uDE00'));
    }

    @Test
    void toCharacter_returnsTrueChar_whenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('T', result);
        // ensure options were consulted
        verify(mockConverter).getOptions();
        verify(mockOptions).trueChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_returnsFalseChar_whenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('F', result);
        verify(mockConverter).getOptions();
        verify(mockOptions).falseChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_throwsClassCastException_whenSourceIsNotAtomicBoolean() {
        // given
        Object notAtomic = "not an atomic boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toCharacter(notAtomic, mockConverter));
        // No interaction with options should have occurred because the cast fails first
        verifyNoInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_returnsTrueChar_whenAtomicBooleanTrueAndCustomChars() {
        // given a different configuration of true/false characters
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        AtomicBoolean source = new AtomicBoolean(true);
        // when
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('Y', result);
    }

    @Test
    void toCharacter_returnsFalseChar_whenAtomicBooleanFalseAndCustomChars() {
        // given a different configuration of true/false characters
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        AtomicBoolean source = new AtomicBoolean(false);
        // when
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('N', result);
    }

    @ParameterizedTest(name = "[{index}] {0} -> ''{2}'' (trueChar=''{3}'', falseChar=''{4}'')")
    @MethodSource("normalConversionProvider")
    void toCharacter_normalConversion(AtomicBoolean source, char trueChar, char falseChar, char expected) {
        // Arrange – stub the options for this specific case
        when(mockOptions.trueChar()).thenReturn(trueChar);
        when(mockOptions.falseChar()).thenReturn(falseChar);
        // Act
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // Assert
        assertEquals(expected, result);
        verify(mockConverter).getOptions();
        if (source.get()) {
            verify(mockOptions).trueChar();
        } else {
            verify(mockOptions).falseChar();
        }
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_doesNotMutateAtomicBoolean_trueCase() {
        AtomicBoolean source = new AtomicBoolean(true);
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        assertEquals('Y', result);
        assertTrue(source.get(), "AtomicBoolean should remain true after conversion");
    }

    @Test
    void toCharacter_doesNotMutateAtomicBoolean_falseCase() {
        AtomicBoolean source = new AtomicBoolean(false);
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        assertEquals('N', result);
        assertFalse(source.get(), "AtomicBoolean should remain false after conversion");
    }

    @Test
    void toCharacter_throwsNullPointerException_whenSourceIsNull() {
        // The cast succeeds (null), but b.get() triggers NPE
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(null, mockConverter));
        // getOptions is still called before NPE
        verify(mockConverter).getOptions();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_throwsClassCastException_whenSourceIsWrongType() {
        Object notAtomic = Boolean.TRUE;
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toCharacter(notAtomic, mockConverter));
        verifyNoInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_throwsNullPointerException_whenConverterReturnsNullOptions() {
        when(mockConverter.getOptions()).thenReturn(null);
        AtomicBoolean source = new AtomicBoolean(true);
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, mockConverter));
        verify(mockConverter).getOptions();
        verifyNoMoreInteractions(mockConverter);
    }

    @Test
    void toCharacter_throwsNullPointerException_whenConverterIsNull() {
        AtomicBoolean source = new AtomicBoolean(true);
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, null));
        // No interaction with mocks because the method fails before calling them
    }

    @Test
    void toCharacter_propagatesException_fromConverterGetOptions() {
        RuntimeException ex = new RuntimeException("options failed");
        when(mockConverter.getOptions()).thenThrow(ex);
        AtomicBoolean source = new AtomicBoolean(false);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> AtomicBooleanConversions.toCharacter(source, mockConverter));
        assertSame(ex, thrown);
    }

    @Test
    void toCharacter_propagatesException_fromTrueChar() {
        when(mockOptions.trueChar()).thenThrow(new IllegalStateException("trueChar failed"));
        // not used in this case
        when(mockOptions.falseChar()).thenReturn('F');
        AtomicBoolean source = new AtomicBoolean(true);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> AtomicBooleanConversions.toCharacter(source, mockConverter));
        assertEquals("trueChar failed", thrown.getMessage());
        verify(mockConverter).getOptions();
        verify(mockOptions).trueChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }

    @Test
    void toCharacter_propagatesException_fromFalseChar() {
        when(mockOptions.falseChar()).thenThrow(new IllegalArgumentException("falseChar failed"));
        // not used in this case
        when(mockOptions.trueChar()).thenReturn('T');
        AtomicBoolean source = new AtomicBoolean(false);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> AtomicBooleanConversions.toCharacter(source, mockConverter));
        assertEquals("falseChar failed", thrown.getMessage());
        verify(mockConverter).getOptions();
        verify(mockOptions).falseChar();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
