package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class AtomicBooleanConversions_toCharacter_Test {

    @Mock
    private Converter // mock of the Converter passed to the method
    converter;

    @Mock
    private ConverterOptions // mock of the ConverterOptions returned by Converter
    options;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the Converter mock to return the mocked options.
        when(converter.getOptions()).thenReturn(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test interference.
        Mockito.reset(converter, options);
    }

    @Test
    void toCharacter_returnsTrueChar_whenAtomicBooleanIsTrue() {
        // GIVEN
        char trueChar = 'Y';
        char falseChar = 'N';
        when(options.trueChar()).thenReturn(trueChar);
        when(options.falseChar()).thenReturn(falseChar);
        AtomicBoolean source = new AtomicBoolean(true);
        // WHEN
        Character result = AtomicBooleanConversions.toCharacter(source, converter);
        // THEN
        assertEquals(trueChar, result);
        // ensure trueChar() was consulted
        verify(options).trueChar();
        // falseChar() should not be called
        verify(options, never()).falseChar();
    }

    @Test
    void toCharacter_returnsFalseChar_whenAtomicBooleanIsFalse() {
        // GIVEN
        char trueChar = 'Y';
        char falseChar = 'N';
        when(options.trueChar()).thenReturn(trueChar);
        when(options.falseChar()).thenReturn(falseChar);
        AtomicBoolean source = new AtomicBoolean(false);
        // WHEN
        Character result = AtomicBooleanConversions.toCharacter(source, converter);
        // THEN
        assertEquals(falseChar, result);
        // ensure falseChar() was consulted
        verify(options).falseChar();
        // trueChar() should not be called
        verify(options, never()).trueChar();
    }

    @Test
    void toCharacter_throwsNullPointerException_whenAtomicBooleanIsNull() {
        // GIVEN
        AtomicBoolean source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, converter), "Expected NPE when the AtomicBoolean argument is null");
    }

    @Test
    void toCharacter_throwsClassCastException_whenFromIsNotAtomicBoolean() {
        // GIVEN
        AtomicInteger notAtomicBoolean = new AtomicInteger(1);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> AtomicBooleanConversions.toCharacter(notAtomicBoolean, converter), "Expected ClassCastException when the 'from' argument is not an AtomicBoolean");
    }

    @Test
    void toCharacter_throwsNullPointerException_whenConverterIsNull() {
        // GIVEN
        AtomicBoolean source = new AtomicBoolean(true);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, nullConverter), "Expected NPE when the Converter argument is null");
    }

    @Test
    void toCharacter_throwsNullPointerException_whenConverterOptionsIsNull() {
        // GIVEN
        char trueChar = 'T';
        char falseChar = 'F';
        // Configure the converter to return null options
        when(converter.getOptions()).thenReturn(null);
        AtomicBoolean source = new AtomicBoolean(true);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> AtomicBooleanConversions.toCharacter(source, converter), "Expected NPE when Converter.getOptions() returns null");
    }

    @ParameterizedTest(name = "[{index}] AtomicBoolean={0} → expected ''{1}''")
    @CsvSource({ // ✔
    "true,  \u2714", // ✘
    "false, \u2718" })
    void toCharacter_returnsCustomUnicodeChar_basedOnAtomicBooleanValue(boolean atomicValue, String expectedChar) {
        // GIVEN
        // ✔
        char trueUnicode = '\u2714';
        // ✘
        char falseUnicode = '\u2718';
        when(options.trueChar()).thenReturn(trueUnicode);
        when(options.falseChar()).thenReturn(falseUnicode);
        AtomicBoolean source = new AtomicBoolean(atomicValue);
        // WHEN
        Character result = AtomicBooleanConversions.toCharacter(source, converter);
        // THEN
        assertEquals(expectedChar.charAt(0), result, () -> "Expected Unicode character '" + expectedChar + "' for atomic value " + atomicValue);
        // Verify that the correct option method was called
        if (atomicValue) {
            verify(options).trueChar();
            verify(options, never()).falseChar();
        } else {
            verify(options).falseChar();
            verify(options, never()).trueChar();
        }
    }
}
