package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but the method is kept for symmetry
        // with the provided template.
        converter = null;
    }

    @Test
    void toStringBuilder_fromString_returnsMatchingBuilder() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Resulting StringBuilder should not be null");
        assertEquals(source, result.toString(), "StringBuilder content must match the original String");
    }

    @Test
    void toStringBuilder_fromCharBuffer_returnsMatchingBuilder() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBuffer content");
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuilder content must match the CharBuffer content");
    }

    @Test
    void toStringBuilder_fromCharArray_returnsMatchingBuilder() {
        // GIVEN
        char[] source = new char[] { 'a', 'b', 'c', '1', '2', '3' };
        String expected = new String(source);
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString(), "StringBuilder content must match the char[] conversion");
    }

    @Test
    void toStringBuilder_fromNull_returnsEmptyBuilder() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result, "Result should never be null even for null input");
        assertEquals(0, result.length(), "StringBuilder created from null should be empty");
    }

    @Test
    @DisplayName("Both arguments null → NullPointerException")
    void toStringBuilder_bothNull_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        Converter conv = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(from, conv), "Both null arguments should cause a NullPointerException");
    }

//     @Test
//     @DisplayName("Null source, non‑null converter → NullPointerException")
//     void toStringBuilder_nullFrom_throwsNullPointerException() {
//         // GIVEN
//         Object from = null;
//         // Use a real (but otherwise idle) Converter – the method should fail
//         // before the converter is consulted.
//         Converter conv = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(from, conv), "Null source should cause a NullPointerException");
//     }

    @Test
    @DisplayName("Non‑null source, null converter → NullPointerException")
    void toStringBuilder_nullConverter_throwsNullPointerException() {
        // GIVEN
        String from = "sample string";
        Converter conv = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(from, conv), "Null converter should cause a NullPointerException");
    }

//     @Test
//     @DisplayName("Unsupported source type (Integer) → IllegalArgumentException")
//     void toStringBuilder_unsupportedType_throwsIllegalArgumentException() {
//         // GIVEN
//         Integer from = Integer.valueOf(42);
//         Converter conv = new Converter(new ConverterOptions());
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuilder(from, conv), "Unsupported source type should result in IllegalArgumentException");
//     }

    @Test
    @DisplayName("Converter throws RuntimeException → exception propagates")
    void toStringBuilder_converterThrowsException_propagatesRuntimeException() {
        // GIVEN
        String from = "test";
        // Create a mock Converter that throws RuntimeException for any method call.
        Converter throwingConverter = mock(Converter.class, invocation -> {
            throw new RuntimeException("forced exception from mock Converter");
        });
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharBufferConversions.toStringBuilder(from, throwingConverter), "Exception thrown by the Converter should propagate unchanged");
        assertEquals("forced exception from mock Converter", ex.getMessage(), "Propagated exception message should match the original");
    }
}