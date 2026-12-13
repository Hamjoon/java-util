package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_toString_Test {

    /**
     * Instance created before each test.
     */
    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates an internal buffer of size 32.
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly close the stream; the implementation does not throw,
        // but this mirrors good practice for streams.
        assertDoesNotThrow(() -> stream.close());
        stream = null;
    }

    /**
     * Utility method to set a private field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void toStringEmptyStream_returnsEmptyString() {
        // GIVEN – a freshly created stream (size == 0)
        // WHEN
        String result = stream.toString();
        // THEN
        assertEquals("", result, "toString() on an empty stream should return an empty string");
    }

    @Test
    void toStringSingleByte_returnsCorrespondingCharacter() {
        // GIVEN
        // ASCII 65
        stream.write('A');
        // WHEN
        String result = stream.toString();
        // THEN
        assertEquals("A", result);
    }

    @Test
    void toStringMultipleWrites_returnsConcatenatedString()throws Exception {
        // GIVEN
        // write whole array
        stream.write("Hello".getBytes());
        // single byte
        stream.write(' ');
        // write with offset/len
        stream.write("World".getBytes(), 0, 5);
        // WHEN
        String result = stream.toString();
        // THEN
        assertEquals("Hello World", result);
    }

    @Test
    void toStringAfterBufferGrowth_returnsCorrectString() {
        // GIVEN
        // The default buffer size is 32. Write more than that to force growth.
        for (int i = 0; i < 40; i++) {
            // cyclic a‑z
            stream.write('a' + (i % 26));
        }
        // WHEN
        String result = stream.toString();
        // THEN
        StringBuilder expected = new StringBuilder();
        for (int i = 0; i < 40; i++) {
            expected.append((char) ('a' + (i % 26)));
        }
        assertEquals(expected.toString(), result);
    }

    @Test
    void toStringAfterReset_returnsEmptyString()throws Exception {
        // GIVEN
        stream.write("Not empty".getBytes());
        // sanity check
        assertEquals(9, stream.size());
        // clear the buffer
        stream.reset();
        // WHEN
        String result = stream.toString();
        // THEN
        assertEquals("", result);
        assertEquals(0, stream.size(), "size() should be zero after reset");
    }

    @Test
    void toStringHandlesNonAsciiBytes_usingDefaultCharset()throws Exception {
        // GIVEN – bytes that represent UTF‑8 encoded characters (e.g., euro sign)
        // "€"
        byte[] euro = { (byte) 0xE2, (byte) 0x82, (byte) 0xAC };
        stream.write(euro);
        // WHEN
        String result = stream.toString();
        // THEN
        // The default charset on most platforms for these tests is UTF‑8.
        // If the default charset differs, the test will still verify that the
        // same bytes are turned back into a String without throwing.
        assertEquals(new String(euro), result);
    }

    @Test
    void toString_nullBuffer_throwsNullPointerException() throws Exception {
        // GIVEN – use reflection to set the internal buffer to null
        setPrivateField(stream, "buf", null);
        setPrivateField(stream, "count", 0);
        // WHEN / THEN
        assertThrows(NullPointerException.class, stream::toString, "Calling toString() with a null internal buffer should throw NullPointerException");
    }

    @Test
    void toString_invalidCount_exceedsBuffer_throwsStringIndexOutOfBoundsException() throws Exception {
        // GIVEN – buffer length 2, count set to 5 (greater than length)
        byte[] tinyBuf = new byte[2];
        setPrivateField(stream, "buf", tinyBuf);
        setPrivateField(stream, "count", 5);
        // WHEN / THEN
        assertThrows(StringIndexOutOfBoundsException.class, stream::toString, "Calling toString() with count larger than buffer length should throw StringIndexOutOfBoundsException");
    }

    @Test
    void toString_negativeCount_throwsStringIndexOutOfBoundsException() throws Exception {
        // GIVEN – non‑null buffer but count set to a negative value
        byte[] buf = new byte[10];
        setPrivateField(stream, "buf", buf);
        setPrivateField(stream, "count", -1);
        // WHEN / THEN
        assertThrows(StringIndexOutOfBoundsException.class, stream::toString, "Calling toString() with a negative count should throw StringIndexOutOfBoundsException");
    }
}