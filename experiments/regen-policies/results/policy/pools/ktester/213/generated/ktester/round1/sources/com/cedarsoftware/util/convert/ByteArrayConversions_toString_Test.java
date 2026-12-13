package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toString_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter requires a concrete ConverterOptions instance, which is abstract.
        // For the purpose of these tests we can use a Mockito mock that returns a
        // ConverterOptions mock with a UTF‑8 charset.
        converter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    @Test
    void toString_returnsEmptyWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        String result = ByteArrayConversions.toString(source, converter);
        // THEN
        assertEquals("", result, "A null byte array should produce an empty string");
    }

    @Test
    void toString_returnsEmptyWhenSourceIsEmptyArray() {
        // GIVEN
        byte[] source = new byte[0];
        // WHEN
        String result = ByteArrayConversions.toString(source, converter);
        // THEN
        assertEquals("", result, "An empty byte array should produce an empty string");
    }

    @Test
    void toString_convertsBytesUsingConfiguredCharset() {
        // GIVEN
        // The string contains a non‑ASCII character to ensure charset handling.
        String expected = "café";
        byte[] source = expected.getBytes(StandardCharsets.UTF_8);
        // WHEN
        String result = ByteArrayConversions.toString(source, converter);
        // THEN
        assertEquals(expected, result, "The byte array should be converted to a String using UTF‑8");
    }

    @Test
    void toString_doesNotModifyOriginalArray() {
        // GIVEN
        byte[] source = "immutable".getBytes(StandardCharsets.UTF_8);
        byte[] copy = source.clone();
        // WHEN
        ByteArrayConversions.toString(source, converter);
        // THEN
        assertArrayEquals(copy, source, "The original byte array must remain unchanged");
    }

    @Test
    void toString_throwsClassCastException_whenSourceIsNotByteArray() {
        // GIVEN
        // not a byte[]
        Object source = "some string";
        // Create a simple mock Converter that returns a non‑null options object with UTF‑8 charset.
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toString(source, mockConverter), "Passing a non‑byte[] source should result in a ClassCastException");
    }

    @Test
    void toString_throwsNullPointerException_whenConverterIsNull() {
        // GIVEN
        byte[] source = new byte[] { 0x41, 0x42 };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(source, null), "A null Converter should cause a NullPointerException");
    }

    @Test
    void toString_throwsNullPointerException_whenOptionsIsNull() {
        // GIVEN
        byte[] source = new byte[] { 0x41, 0x42 };
        // Mock a Converter whose getOptions() returns null.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(source, mockConverter), "If Converter#getOptions() returns null, a NullPointerException is expected");
    }

    @Test
    void toString_throwsNullPointerException_whenCharsetIsNull() {
        // GIVEN
        byte[] source = new byte[] { 0x41, 0x42 };
        // Mock a Converter with options that return a null Charset.
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(source, mockConverter), "A null Charset in ConverterOptions should cause a NullPointerException");
    }
}
