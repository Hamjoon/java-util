package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; using the default options.
//         converter = new Converter(new Converter.ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the static reference.
        converter = null;
    }

    @Test
    void toStringBuffer_givenCharBuffer_returnsMatchingStringBuffer() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("charBufferContent");
        // WHEN
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals("charBufferContent", result.toString(), "StringBuffer content must match the original CharBuffer");
    }

    @Test
    void toStringBuffer_givenString_returnsMatchingStringBuffer() {
        // GIVEN
        String source = "plainString";
        // WHEN
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result.toString(), "StringBuffer content must match the original String");
    }

    @Test
    void toStringBuffer_givenByteBuffer_returnsMatchingStringBuffer() {
        // GIVEN
        ByteBuffer source = ByteBuffer.wrap("byteBufferData".getBytes(StandardCharsets.UTF_8));
        // WHEN
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals("byteBufferData", result.toString(), "StringBuffer content must match the data from the ByteBuffer");
    }

    @Test
    void toStringBuffer_givenEmptyCharBuffer_returnsEmptyStringBuffer() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("");
        // WHEN
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "Empty CharBuffer should produce an empty StringBuffer");
    }

    /**
     * {@code Null Input} – the source object is {@code null}.
     * Expected behaviour: a {@link NullPointerException} is propagated
     * because {@code toCharBuffer} will be invoked with a {@code null} argument.
     */
    @Test
    void toStringBuffer_givenNullFrom_throwsNullPointerException() {
        // GIVEN
        Object from = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer(from, converter), "Calling toStringBuffer with a null source should throw NullPointerException");
    }

    /**
     * {@code null Converter} – the {@link Converter} argument is {@code null}.
     * Expected behaviour: a {@link NullPointerException} is thrown because the
     * conversion logic inside {@code toCharBuffer} requires a non‑null converter.
     */
    @Test
    void toStringBuffer_givenNullConverter_throwsNullPointerException() {
        // GIVEN
        String from = "sample";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer(from, null), "Calling toStringBuffer with a null Converter should throw NullPointerException");
    }
}