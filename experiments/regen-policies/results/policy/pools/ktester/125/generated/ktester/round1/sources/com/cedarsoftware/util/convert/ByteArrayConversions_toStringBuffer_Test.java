package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuffer_Test {

    /**
     * Mocked Converter used in all test cases
     */
    private Converter converter;

    /**
     * Helper converters used in several tests
     */
//     private static class HexByteConverter extends Converter {

        @Override
        public Object convert(Object from, Class toClass) {
            if (from instanceof byte[] && toClass == String.class) {
                byte[] bytes = (byte[]) from;
                StringBuilder sb = new StringBuilder();
                for (byte b : bytes) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            }
            throw new IllegalArgumentException("Unsupported conversion");
        }
    }

//     private static class ThrowingConverter extends Converter {

        @Override
        public Object convert(Object from, Class toClass) {
            throw new RuntimeException("Converter forced failure");
        }
    }

    /* -------------------------------------------------------------
     *  DummyConverter – a simple pass‑through used for null‑converter tests
     * ------------------------------------------------------------- */
//     private static class DummyConverter extends Converter {

        @Override
        public Object convert(Object from, Class toClass) {
            // Simple fallback: use String.valueOf for String conversion
            if (toClass == String.class) {
                return String.valueOf(from);
            }
            throw new IllegalArgumentException("Unsupported conversion in DummyConverter");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock before each test to avoid cross‑test interference
        converter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions – not strictly necessary with a fresh mock per test,
        // but kept for symmetry with the template.
        clearInvocations(converter);
    }

    @Test
    void toStringBuffer_returnsStringBufferContainingConvertedString() {
        // GIVEN
        byte[] source = new byte[] { 10, 20, 30 };
        String expectedString = "converted‑bytes";
        // Stub the converter so that it returns the expected string when asked to convert to String
        when(converter.convert(source, String.class)).thenReturn(expectedString);
        // WHEN
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "The returned StringBuffer should not be null");
        assertEquals(expectedString, result.toString(), "StringBuffer should contain the string produced by the Converter");
        // Verify that the mock was used exactly once with the correct arguments
        verify(converter, times(1)).convert(source, String.class);
    }

    @Test
    void toStringBuffer_nullConvertedString_throwsNullPointerException() {
        // GIVEN
        Object source = new Object();
        // The Converter returns null for the conversion to String
        when(converter.convert(source, String.class)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toStringBuffer(source, converter), "A null string from the Converter should cause a NullPointerException because StringBuffer(String) does not accept null");
        // Verify the interaction
        verify(converter, times(1)).convert(source, String.class);
    }

    @Test
    void toStringBuffer_nullSourceAndNullConverter_returnsLiteralNullString() {
        // GIVEN both arguments null
        Object source = null;
        Converter conv = null;
        // WHEN
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, conv);
        // THEN
        assertEquals("null", result.toString(), "When both source and converter are null the literal \"null\" should be returned");
    }

    @Test
    void toStringBuffer_nullSourceWithNonNullConverter_returnsLiteralNullString() {
        // GIVEN a null source but a real converter (should be ignored)
        Object source = null;
        // dummy converter – never invoked
        Converter conv = mock(Converter.class);
        // WHEN
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, conv);
        // THEN
        assertEquals("null", result.toString(), "A null source must produce the literal \"null\" regardless of the converter");
    }

    @Test
    void toStringBuffer_stringSource_nullConverter_returnsSameString() {
        String source = "hello";
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("hello", result.toString());
    }

    @Test
    void toStringBuffer_byteArraySource_nullConverter_decodesUtf8() {
        // "ABC"
        byte[] source = new byte[] { 65, 66, 67 };
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("ABC", result.toString());
    }

    @Test
    void toStringBuffer_byteArraySource_withHexConverter_returnsHexString() {
        byte[] source = new byte[] { 0x0, 0x1, 0x2 };
        // Create a mock that mimics a hex‑converter
        Converter hexConv = mock(Converter.class);
        when(hexConv.convert(source, String.class)).thenReturn("000102");
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, hexConv);
        assertEquals("000102", result.toString());
    }

    @Test
    void toStringBuffer_charArraySource_nullConverter_returnsSameChars() {
        char[] source = new char[] { 'x', 'y', 'z' };
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("xyz", result.toString());
    }

    @Test
    void toStringBuffer_charBufferSource_nullConverter_returnsBufferContent() {
        CharBuffer source = CharBuffer.wrap("buffer");
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("buffer", result.toString());
    }

    @Test
    void toStringBuffer_byteBufferSource_nullConverter_decodesUtf8() {
        // "DEF"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 68, 69, 70 });
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("DEF", result.toString());
    }

    @Test
    void toStringBuffer_emptyString_returnsEmptyStringBuffer() {
        String source = "";
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("", result.toString());
    }

    @Test
    void toStringBuffer_emptyByteArray_returnsEmptyStringBuffer() {
        byte[] source = new byte[0];
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("", result.toString());
    }

    @Test
    void toStringBuffer_emptyCharArray_returnsEmptyStringBuffer() {
        char[] source = new char[0];
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("", result.toString());
    }

    @Test
    void toStringBuffer_customObjectWithToString_returnsItsString() {
        Object source = new Object() {

            @Override
            public String toString() {
                return "custom";
            }
        };
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("custom", result.toString());
    }

    @Test
    void toStringBuffer_stringSource_withThrowingConverter_doesNotInvokeConverter() {
        // The ThrowingConverter would throw if used; the method must bypass it for String sources.
        String source = "test";
        Converter throwing = mock(Converter.class);
        when(throwing.convert(any(), eq(String.class))).thenThrow(new RuntimeException("Converter forced failure"));
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, throwing);
        assertEquals("test", result.toString(), "Converter must not be called for a String source");
    }

    @Test
    void toStringBuffer_byteArraySource_withThrowingConverter_propagatesException() {
        byte[] source = new byte[] { 9, 10 };
        Converter throwing = mock(Converter.class);
        when(throwing.convert(source, String.class)).thenThrow(new RuntimeException("Converter forced failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuffer(source, throwing));
        assertEquals("Converter forced failure", ex.getMessage());
    }

    @Test
    void toStringBuffer_largeZeroByteArray_isFullyConverted() {
        // all zeros
        byte[] source = new byte[1000];
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals(1000, result.length(), "The resulting StringBuffer must have length 1000");
        // Verify that every character is the NUL character
        for (int i = 0; i < result.length(); i++) {
            assertEquals('\u0000', result.charAt(i), "Character at position " + i + " should be '\\u0000'");
        }
    }

    @Test
    void toStringBuffer_largeZeroCharArray_isFullyConverted() {
        // all zeros
        char[] source = new char[2000];
        StringBuffer result = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals(2000, result.length(), "The resulting StringBuffer must have length 2000");
        for (int i = 0; i < result.length(); i++) {
            assertEquals('\u0000', result.charAt(i), "Character at position " + i + " should be '\\u0000'");
        }
    }

    @Test
    void toStringBuffer_isMutable_afterAppendReflectsChange() {
        String source = "base";
        StringBuffer buffer = ByteArrayConversions.toStringBuffer(source, null);
        assertEquals("base", buffer.toString());
        buffer.append("+extra");
        assertEquals("base+extra", buffer.toString(), "StringBuffer must be mutable – after append the content should change");
    }

    @Test
    void toStringBuffer_charBufferWithThrowingConverter_propagatesException() {
        CharBuffer source = CharBuffer.wrap("abc");
        Converter throwing = mock(Converter.class);
        when(throwing.convert(source, String.class)).thenThrow(new RuntimeException("Converter forced failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuffer(source, throwing));
        assertEquals("Converter forced failure", ex.getMessage());
    }

    @Test
    void toStringBuffer_byteBufferWithThrowingConverter_propagatesException() {
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 1, 2, 3 });
        Converter throwing = mock(Converter.class);
        when(throwing.convert(source, String.class)).thenThrow(new RuntimeException("Converter forced failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuffer(source, throwing));
        assertEquals("Converter forced failure", ex.getMessage());
    }
}