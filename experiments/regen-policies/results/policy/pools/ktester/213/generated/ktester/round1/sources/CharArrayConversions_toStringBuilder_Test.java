package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared real {@link Converter} instance used by the happy‑path tests.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise Converters with default options – sufficient for the
        // built‑in conversions exercised by CharArrayConversions.
        // The no‑arg constructor of {@link Converter} creates a default
        // {@link ConverterOptions} instance internally, so we do not need to
        // instantiate ConverterOptions directly (it is abstract).
//         converter = new Converter();
//         realConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – helps the GC in long test suites.
        converter = null;
        realConverter = null;
    }

    @Test
    void toStringBuilder_fromString_returnsEquivalentBuilder() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, realConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuilder must not be null");
        assertEquals(source, result.toString(), "StringBuilder content should match the original String");
    }

    @Test
    void toStringBuilder_fromCharArray_returnsEquivalentBuilder() {
        // GIVEN
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, realConverter);
        // THEN
        assertNotNull(result);
        assertEquals(new String(source), result.toString(), "StringBuilder content should match the original char array");
    }

    @Test
    void toStringBuilder_fromCharBuffer_returnsEquivalentBuilder() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBufferContent");
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, realConverter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuilder content should match the original CharBuffer");
    }

    @Test
    void toStringBuilder_fromByteArray_isHandledByConverter() {
        // GIVEN
        // The library can convert a byte[] representing UTF‑8 characters to a CharBuffer.
        // Using a simple ASCII example keeps the test deterministic.
        // default charset is sufficient for ASCII
        byte[] source = "byte array".getBytes();
        // WHEN
        StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals("byte array", result.toString(), "StringBuilder should contain the characters represented by the byte array");
    }

    @Test
    void testToStringBuilder_nullParameters_nullFrom_throwsNPE() {
        // GIVEN
        Object from = null;
        // valid converter
        Converter converter = realConverter;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, converter), "Calling toStringBuilder with a null 'from' argument should throw NullPointerException");
    }

    @Test
    void testToStringBuilder_nullParameters_nullConverter_throwsNPE() {
        // GIVEN
        String from = "sample";
        // null converter
        Converter converter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, converter), "Calling toStringBuilder with a null 'converter' argument should throw NullPointerException");
    }

    @Test
    void testToStringBuilder_invalidType_unsupportedSource_throwsIAE() {
        // GIVEN
        Integer from = 12345;
        Converter converter = realConverter;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(from, converter), "Providing an unsupported source type should cause IllegalArgumentException");
    }

    @Test
    void testToStringBuilder_converterThrows_propagatesRuntimeException(@Mock Converter throwingConverter) {
        // GIVEN
        String from = "test";
        // Simulate the Converter throwing a RuntimeException when asked to convert to CharBuffer.
        when(throwingConverter.convert(any(), eq(CharBuffer.class))).thenThrow(new RuntimeException("simulated converter failure"));
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuilder(from, throwingConverter), "RuntimeException thrown by the Converter should propagate out of toStringBuilder");
        assertEquals("simulated converter failure", ex.getMessage());
    }

    @Test
    void testToStringBuilder_toCharBufferReturnsNull_throwsNPE(@Mock Converter nullReturningConverter) {
        // GIVEN
        String from = "nullCharBuffer";
        // Stub the conversion so that toCharBuffer receives a null CharBuffer.
        when(nullReturningConverter.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, nullReturningConverter), "When toCharBuffer returns null, StringBuilder constructor should throw NullPointerException");
    }
}