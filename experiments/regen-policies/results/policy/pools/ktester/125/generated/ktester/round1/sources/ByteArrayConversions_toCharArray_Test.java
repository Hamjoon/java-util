package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toCharArray_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Default {@link Converter} used for the majority of tests.
     */
    private static Converter defaultConverter;

    /**
     * Simple POJO used for custom‑converter tests.
     */
    private static final class CustomObject {

        private final String payload;

        CustomObject(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomObject{" + payload + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter no longer requires a ConverterOptions instance for default usage.
        // Use the no‑arg constructor (or the appropriate factory method) provided by the library.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references (helps GC in larger test suites).
        converter = null;
        defaultConverter = null;
    }

    @Test
    void toCharArray_fromString_returnsCorrectCharArray() {
        String source = "hello";
        char[] expected = new char[] { 'h', 'e', 'l', 'l', 'o' };
        char[] actual = ByteArrayConversions.toCharArray(source, converter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_fromByteArray_returnsCorrectCharArray() {
        byte[] source = "world".getBytes(StandardCharsets.UTF_8);
        char[] expected = new char[] { 'w', 'o', 'r', 'l', 'd' };
        char[] actual = ByteArrayConversions.toCharArray(source, converter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_fromCharBuffer_returnsCorrectCharArray() {
        CharBuffer source = CharBuffer.wrap("abc");
        char[] expected = new char[] { 'a', 'b', 'c' };
        char[] actual = ByteArrayConversions.toCharArray(source, converter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_fromNull_throwsNullPointerException() {
        // According to the implementation, a null source leads to a null String,
        // and invoking toCharArray() on that String throws NPE.
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, converter));
    }

    @Test
    void toCharArray_nullFromAndNullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, null));
    }

    @Test
    void toCharArray_nullSourceWithNonNullConverter_throwsNullPointerException() {
        Converter mock = mock(Converter.class);
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray(null, mock));
    }

    @Test
    void toCharArray_stringSource_returnsCorrectCharArray() {
        String source = "hello";
        char[] expected = { 'h', 'e', 'l', 'l', 'o' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_stringBuilderSource_returnsCorrectCharArray() {
        StringBuilder source = new StringBuilder("world");
        char[] expected = { 'w', 'o', 'r', 'l', 'd' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_byteArrayUtf8_returnsCorrectCharArray() {
        byte[] source = "abc".getBytes(StandardCharsets.UTF_8);
        char[] expected = { 'a', 'b', 'c' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_charBuffer_returnsCorrectCharArray() {
        CharBuffer source = CharBuffer.wrap("xyz");
        char[] expected = { 'x', 'y', 'z' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_byteBufferFull_returnsCorrectCharArray() {
        // "abc"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 0x61, 0x62, 0x63 });
        char[] expected = { 'a', 'b', 'c' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_byteBufferWithPosition_returnsRemainingChars() {
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 0x78, 0x79, 0x7A, 0x31, 0x32, 0x33 });
        // remaining bytes are "123"
        source.position(3);
        char[] expected = { '1', '2', '3' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_charBufferSlice_returnsCorrectChars() {
        CharBuffer source = CharBuffer.wrap("ABCDEFGHIJ");
        source.position(2);
        source.limit(5);
        char[] expected = { 'C', 'D', 'E' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_stringBuffer_returnsCorrectCharArray() {
        StringBuffer source = new StringBuffer("buffer");
        char[] expected = { 'b', 'u', 'f', 'f', 'e', 'r' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_integerWrapper_returnsDigitsCharArray() {
        Integer source = Integer.valueOf(123);
        char[] expected = { '1', '2', '3' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_emptyString_returnsEmptyArray() {
        char[] actual = ByteArrayConversions.toCharArray("", defaultConverter);
        assertEquals(0, actual.length);
    }

    @Test
    void toCharArray_emptyByteArray_returnsEmptyArray() {
        char[] actual = ByteArrayConversions.toCharArray(new byte[] {}, defaultConverter);
        assertEquals(0, actual.length);
    }

    @Test
    void toCharArray_emptyCharBuffer_returnsEmptyArray() {
        CharBuffer source = CharBuffer.allocate(0);
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertEquals(0, actual.length);
    }

    @Test
    void toCharArray_utf8MultiByteCharacter_returnsCorrectChar() {
        // "é"
        byte[] source = new byte[] { (byte) 0xC3, (byte) 0xA9 };
        char[] expected = { 'é' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toCharArray_customConverter_successfulConversion() {
        Object source = new CustomObject("payload");
        Converter mock = mock(Converter.class);
        when(mock.convert(source, String.class)).thenReturn("custom");
        char[] expected = { 'c', 'u', 's', 't', 'o', 'm' };
        char[] actual = ByteArrayConversions.toCharArray(source, mock);
        assertArrayEquals(expected, actual);
        verify(mock).convert(source, String.class);
    }

//     @Test
//     void toCharArray_customConverter_propagatesConversionException() {
//         Object source = new CustomObject("payload");
//         Converter mock = mock(Converter.class);
//         when(mock.convert(source, String.class)).thenThrow(new ConversionException("cannot convert"));
//         assertThrows(ConversionException.class, () -> ByteArrayConversions.toCharArray(source, mock));
//     }

    @Test
    void toCharArray_converterReturnsNull_throwsNullPointerException() {
        Converter mock = mock(Converter.class);
        when(mock.convert("some text", String.class)).thenReturn(null);
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharArray("some text", mock));
    }

    @Test
    void toCharArray_converterReturnsNonString_throwsClassCastException() {
        Converter mock = mock(Converter.class);
        // Force the mock to return an Integer while the method signature expects a String.
        // unchecked cast
        when(mock.convert("123", String.class)).thenReturn((String) (Object) Integer.valueOf(5));
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toCharArray("123", mock));
    }

    @Test
    void toCharArray_charArraySource_usesObjectToStringRepresentation() {
        char[] source = new char[] { 'a', 'b', 'c' };
        char[] actual = ByteArrayConversions.toCharArray(source, defaultConverter);
        // The default toString of a char[] is something like "[C@1a2b3c".
        // We assert that the first three characters match the expected prefix.
        assertTrue(actual.length >= 3, "Result should contain at least the prefix \"[C@\"");
        assertEquals('[', actual[0]);
        assertEquals('C', actual[1]);
        assertEquals('@', actual[2]);
    }
}