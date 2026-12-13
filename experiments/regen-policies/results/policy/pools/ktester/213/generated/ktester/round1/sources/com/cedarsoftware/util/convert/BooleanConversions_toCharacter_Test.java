package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that may not be used
@MockitoSettings(strictness = Strictness.LENIENT)
class BooleanConversions_toCharacter_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock converter to return the mocked options.
        when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockConverter, mockOptions);
    }

    /**
     * Supplies combinations of Boolean source, trueChar, falseChar and the
     * expected result. Includes printable and non‑printable Unicode chars.
     */
    private static Stream<Arguments> trueFalseCharProvider() {
        return Stream.of(// classic printable chars
        Arguments.of(Boolean.TRUE, 'Y', 'N', 'Y'), Arguments.of(Boolean.FALSE, 'Y', 'N', 'N'), // non‑printable / edge Unicode chars
        Arguments.of(Boolean.TRUE, '\u0000', '\uFFFF', '\u0000'), Arguments.of(Boolean.FALSE, '\u0000', '\uFFFF', '\uFFFF'));
    }

    @Test
    void toCharacter_returnsTrueChar_whenBooleanIsTrue() {
        // given
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        Boolean source = Boolean.TRUE;
        // when
        char result = BooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('Y', result, "Expected trueChar to be returned for Boolean.TRUE");
        verify(mockOptions, times(1)).trueChar();
        verify(mockOptions, never()).falseChar();
    }

    @Test
    void toCharacter_returnsFalseChar_whenBooleanIsFalse() {
        // given
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        Boolean source = Boolean.FALSE;
        // when
        char result = BooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('N', result, "Expected falseChar to be returned for Boolean.FALSE");
        verify(mockOptions, times(1)).falseChar();
        verify(mockOptions, never()).trueChar();
    }

    @Test
    void toCharacter_throwsClassCastException_whenSourceIsNotBoolean() {
        // given
        Object notABoolean = "not a boolean";
        // when / then
        assertThrows(ClassCastException.class, () -> BooleanConversions.toCharacter(notABoolean, mockConverter), "A non‑Boolean source should cause a ClassCastException");
    }

    @Test
    void toCharacter_throwsNullPointerException_whenSourceIsNull() {
        // given
        when(mockOptions.trueChar()).thenReturn('Y');
        when(mockOptions.falseChar()).thenReturn('N');
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(null, mockConverter), "Passing null as the source should result in a NullPointerException");
    }

    @ParameterizedTest(name = "toCharacter returns ''{3}'' for Boolean {0} with trueChar=''{1}'' falseChar=''{2}''")
    @MethodSource("trueFalseCharProvider")
    void toCharacter_returnsCorrectChar(Boolean from, char trueChar, char falseChar, char expected) {
        // given
        when(mockOptions.trueChar()).thenReturn(trueChar);
        when(mockOptions.falseChar()).thenReturn(falseChar);
        // when
        char result = BooleanConversions.toCharacter(from, mockConverter);
        // then
        assertEquals(expected, result, () -> String.format("Expected %c for Boolean %s", expected, from));
        // verify that only the appropriate option method was called
        if (from) {
            verify(mockOptions, times(1)).trueChar();
            verify(mockOptions, never()).falseChar();
        } else {
            verify(mockOptions, times(1)).falseChar();
            verify(mockOptions, never()).trueChar();
        }
    }

    @Test
    void toCharacter_throwsNullPointerException_whenConverterIsNull() {
        // given
        // (no stubbing needed – the converter itself is null)
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(Boolean.TRUE, null), "Passing a null Converter should result in a NullPointerException");
    }

    @Test
    void toCharacter_throwsNullPointerException_whenOptionsIsNull() {
        // given: mockConverter returns null options
        when(mockConverter.getOptions()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> BooleanConversions.toCharacter(Boolean.TRUE, mockConverter), "If Converter.getOptions() returns null, a NullPointerException should be thrown");
        // verify that getOptions() was indeed called
        verify(mockConverter, times(1)).getOptions();
    }
}
