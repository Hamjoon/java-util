package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toCharacter_Test {

    @Mock
    private Converter mockConverter;

    @Mock
    private ConverterOptions mockOptions;

    private AutoCloseable mocks;

    /* --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final AtomicBoolean source;

        final Character trueChar;

        final Character falseChar;

        final Character expected;

        ArgumentsHolder(AtomicBoolean source, Character trueChar, Character falseChar, Character expected) {
            this.source = source;
            this.trueChar = trueChar;
            this.falseChar = falseChar;
            this.expected = expected;
        }

        @Override
        public String toString() {
            return String.format("source=%s, trueChar=%s, falseChar=%s, expected=%s", source.get(), formatChar(trueChar), formatChar(falseChar), formatChar(expected));
        }

        private static String formatChar(Character c) {
            return c == null ? "null" : "'" + (c == '\0' ? "\\0" : c) + "'";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // Default stubbing for the converter to return the mocked options.
        // Use lenient stubbing so that unused stubs do not cause UnnecessaryStubbingException.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the Mockito session and reset interactions.
        mocks.close();
    }

    // ---------- Custom true/false characters ----------
    private static Stream<ArgumentsHolder> customCharProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), '1', '0', '1'), new ArgumentsHolder(new AtomicBoolean(false), '1', '0', '0'));
    }

    // ---------- Same character for true and false ----------
    private static Stream<ArgumentsHolder> sameCharProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), 'X', 'X', 'X'), new ArgumentsHolder(new AtomicBoolean(false), 'X', 'X', 'X'));
    }

    // ---------- Unicode characters ----------
    private static Stream<ArgumentsHolder> unicodeCharProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), '★', '☆', '★'), new ArgumentsHolder(new AtomicBoolean(false), '★', '☆', '☆'));
    }

    // ---------- Null character ('\\0') ----------
    private static Stream<ArgumentsHolder> nullCharProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), '\0', 'A', '\0'), new ArgumentsHolder(new AtomicBoolean(false), 'B', '\0', '\0'));
    }

    // ---------- Whitespace characters ----------
    private static Stream<ArgumentsHolder> whitespaceCharProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), ' ', '\t', ' '), new ArgumentsHolder(new AtomicBoolean(false), ' ', '\t', '\t'));
    }

    // ---------- Both option characters null ----------
    private static Stream<ArgumentsHolder> bothNullProvider() {
        return Stream.of(new ArgumentsHolder(new AtomicBoolean(true), null, null, null), new ArgumentsHolder(new AtomicBoolean(false), null, null, null));
    }

    @Test
    void toCharacter_returnsTrueChar_whenAtomicBooleanIsTrue() {
        // given
        AtomicBoolean source = new AtomicBoolean(true);
        lenient().when(mockOptions.trueChar()).thenReturn('T');
        lenient().when(mockOptions.falseChar()).thenReturn('F');
        // when
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('T', result);
        verify(mockOptions).trueChar();
        verify(mockOptions, never()).falseChar();
    }

    @Test
    void toCharacter_returnsFalseChar_whenAtomicBooleanIsFalse() {
        // given
        AtomicBoolean source = new AtomicBoolean(false);
        lenient().when(mockOptions.trueChar()).thenReturn('T');
        lenient().when(mockOptions.falseChar()).thenReturn('F');
        // when
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        // then
        assertEquals('F', result);
        verify(mockOptions).falseChar();
        verify(mockOptions, never()).trueChar();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("customCharProvider")
    void toCharacter_customTrueFalseCharacters(ArgumentsHolder holder) {
        // given
        lenient().when(mockOptions.trueChar()).thenReturn(holder.trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(holder.falseChar);
        // when
        Character result = AtomicBooleanConversions.toCharacter(holder.source, mockConverter);
        // then
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sameCharProvider")
    void toCharacter_sameCharForBothValues(ArgumentsHolder holder) {
        lenient().when(mockOptions.trueChar()).thenReturn(holder.trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(holder.falseChar);
        Character result = AtomicBooleanConversions.toCharacter(holder.source, mockConverter);
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unicodeCharProvider")
    void toCharacter_unicodeCharacters(ArgumentsHolder holder) {
        lenient().when(mockOptions.trueChar()).thenReturn(holder.trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(holder.falseChar);
        Character result = AtomicBooleanConversions.toCharacter(holder.source, mockConverter);
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullCharProvider")
    void toCharacter_nullCharacterHandling(ArgumentsHolder holder) {
        lenient().when(mockOptions.trueChar()).thenReturn(holder.trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(holder.falseChar);
        Character result = AtomicBooleanConversions.toCharacter(holder.source, mockConverter);
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("whitespaceCharProvider")
    void toCharacter_whitespaceCharacters(ArgumentsHolder holder) {
        lenient().when(mockOptions.trueChar()).thenReturn(holder.trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(holder.falseChar);
        Character result = AtomicBooleanConversions.toCharacter(holder.source, mockConverter);
        assertEquals(holder.expected, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("bothNullProvider")
    void toCharacter_bothOptionCharactersNull(ArgumentsHolder holder) {
        lenient().when(mockOptions.trueChar()).thenReturn(holder.trueChar);
        lenient().when(mockOptions.falseChar()).thenReturn(holder.falseChar);
        Character result = AtomicBooleanConversions.toCharacter(holder.source, mockConverter);
        assertNull(result);
    }

    // ---------- Options return null characters (one side null) ----------
    @Test
    void toCharacter_trueCharNull_returnsNull() {
        AtomicBoolean source = new AtomicBoolean(true);
        lenient().when(mockOptions.trueChar()).thenReturn(null);
        lenient().when(mockOptions.falseChar()).thenReturn('N');
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        assertNull(result);
    }

    @Test
    void toCharacter_falseCharNull_returnsNull() {
        AtomicBoolean source = new AtomicBoolean(false);
        lenient().when(mockOptions.trueChar()).thenReturn('Y');
        lenient().when(mockOptions.falseChar()).thenReturn(null);
        Character result = AtomicBooleanConversions.toCharacter(source, mockConverter);
        assertNull(result);
    }

    @Test
    void toCharacter_nullAtomicBoolean_throwsNullPointerException() {
        // source is null, converter is a normal mock
        // stubbing not required but harmless
        lenient().when(mockOptions.trueChar()).thenReturn('Y');
        lenient().when(mockOptions.falseChar()).thenReturn('N');
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(null, mockConverter));
    }

    @Test
    void toCharacter_invalidSourceType_throwsClassCastException() {
        String notAtomic = "not an atomic boolean";
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toCharacter(notAtomic, mockConverter));
    }

    @Test
    void toCharacter_nullConverter_throwsNullPointerException() {
        AtomicBoolean source = new AtomicBoolean(true);
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, null));
    }

    @Test
    void toCharacter_converterReturnsNullOptions_throwsNullPointerException() {
        AtomicBoolean source = new AtomicBoolean(true);
        // Stub converter to return null options
        lenient().when(mockConverter.getOptions()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, mockConverter));
    }

    @Test
    void toCharacter_converterGetOptionsThrowsRuntimeException_propagates() {
        AtomicBoolean source = new AtomicBoolean(true);
        when(mockConverter.getOptions()).thenThrow(new RuntimeException("options failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> AtomicBooleanConversions.toCharacter(source, mockConverter));
        assertEquals("options failure", ex.getMessage());
    }
}
