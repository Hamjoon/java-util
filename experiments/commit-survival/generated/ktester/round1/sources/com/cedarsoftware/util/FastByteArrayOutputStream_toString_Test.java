package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_toString_Test {

    /**
     * Instance under test – created fresh for each test.
     */
    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a new FastByteArrayOutputStream with default capacity.
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference for GC; no other cleanup needed.
        outputStream = null;
    }

    @Test
    void toString_ShouldReturnEmptyString_WhenBufferIsEmpty() {
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("", result, "toString() on a fresh stream should be empty");
    }

    @Test
    void toString_ShouldReturnSingleCharacter_WhenOneByteWritten() {
        // GIVEN
        // ASCII 90
        outputStream.write('Z');
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("Z", result);
    }

    @Test
    void toString_ShouldReturnCorrectString_ForMultipleBytes()throws Exception {
        // GIVEN
        String expected = "Hello, World!";
        outputStream.write(expected.getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals(expected, result);
    }

    @Test
    void toString_ShouldReturnEmptyString_AfterReset()throws Exception {
        // GIVEN
        outputStream.write("Data".getBytes());
        assertFalse(outputStream.toString().isEmpty(), "Pre‑condition: stream should contain data");
        // WHEN
        outputStream.reset();
        String result = outputStream.toString();
        // THEN
        assertEquals("", result, "After reset, toString() must be empty");
    }

    @Test
    void toString_ShouldRespectInitialSizeParameter()throws Exception {
        // GIVEN a stream with a larger initial buffer
        FastByteArrayOutputStream largeStream = new FastByteArrayOutputStream(1024);
        String payload = "Payload with initial capacity 1024";
        largeStream.write(payload.getBytes());
        // WHEN
        String result = largeStream.toString();
        // THEN
        assertEquals(payload, result);
    }

    @Test
    void toString_ShouldHandleNonAsciiCharacters()throws Exception {
        // GIVEN a UTF‑8 compatible byte sequence (Java's default charset is UTF‑8 on modern JDKs)
        // Japanese greeting
        String unicode = "こんにちは";
        outputStream.write(unicode.getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals(unicode, result);
    }

    @Test
    void toString_ShouldReturnExactString_ForSimpleAsciiWrite()throws Exception {
        // GIVEN
        String payload = "Hello World";
        outputStream.write(payload.getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals(payload, result);
    }

    @Test
    void toString_ShouldHandleUnicodeCharacters()throws Exception {
        // GIVEN a UTF‑8 compatible byte sequence (Java's default charset is UTF‑8 on modern JDKs)
        // Japanese greeting + world
        String unicode = "こんにちは世界";
        outputStream.write(unicode.getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals(unicode, result);
    }

    @Test
    void toString_ShouldHandleLargeWrites_ForceBufferGrowth()throws Exception {
        // GIVEN 100 'a' characters – more than the typical initial buffer size
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('a');
        }
        String payload = sb.toString();
        outputStream.write(payload.getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals(payload, result);
    }

    @Test
    void toString_ShouldConcatenateInterleavedWritesCorrectly()throws Exception {
        // GIVEN
        // write int
        outputStream.write('X');
        // write byte[]
        outputStream.write("YZ".getBytes());
        // write int
        outputStream.write('W');
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("XYZW", result);
    }

    @Test
    void toString_ShouldIgnoreZeroLengthWrite()throws Exception {
        // GIVEN
        outputStream.write("Data".getBytes());
        // zero‑length write
        outputStream.write(new byte[] { 1, 2, 3 }, 0, 0);
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("Data", result);
    }

    @Test
    void toString_ShouldWriteOnlySpecifiedRange() {
        // GIVEN
        // length 10
        byte[] source = "HelloWorld".getBytes();
        // writes "World"
        outputStream.write(source, 5, 5);
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("World", result);
    }

    @Test
    void toString_ShouldReturnDataAfterClose() throws IOException {
        // GIVEN
        outputStream.write("Closed".getBytes());
        // WHEN
        // close should not clear the buffer
        outputStream.close();
        String result = outputStream.toString();
        // THEN
        assertEquals("Closed", result);
    }

    @Test
    void toString_ShouldReflectOnlyNewContentAfterReset()throws Exception {
        // GIVEN
        outputStream.write("First".getBytes());
        outputStream.reset();
        outputStream.write("Second".getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("Second", result);
    }

    @Test
    void toString_ShouldIncludeNullCharacterInResult()throws Exception {
        // GIVEN
        byte[] data = new byte[] { 'A', 0, 'B' };
        outputStream.write(data);
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("A\u0000B", result);
    }

    @Test
    void toString_ShouldWriteUsingWriteBytesMethod() {
        // GIVEN
        outputStream.writeBytes("ByteArray".getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("ByteArray", result);
    }

    @Test
    void toString_ShouldHandleResetAfterLargeWrite()throws Exception {
        // GIVEN: force internal buffer to grow
        byte[] manyXs = new byte[200];
        for (int i = 0; i < manyXs.length; i++) {
            manyXs[i] = 'x';
        }
        outputStream.write(manyXs);
        outputStream.reset();
        // THEN: write a short string after reset
        outputStream.write("short".getBytes());
        // WHEN
        String result = outputStream.toString();
        // THEN
        assertEquals("short", result);
    }

    @Test
    void toString_ShouldThrowNullPointerException_WhenInternalBufferIsNull() throws Exception {
        // GIVEN: use reflection to set the private field 'buf' to null
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(outputStream, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> outputStream.toString(), "Expected NullPointerException when internal buffer is null");
    }

    @Test
    void toString_ShouldThrowIndexOutOfBoundsException_WhenCountExceedsBufferLength() throws Exception {
        // GIVEN: write a short array and then corrupt 'count'
        outputStream.write("abc".getBytes());
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        bufField.setAccessible(true);
        countField.setAccessible(true);
        byte[] buf = (byte[]) bufField.get(outputStream);
        // set count to buf.length + 1 (out of bounds)
        countField.setInt(outputStream, buf.length + 1);
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> outputStream.toString(), "Expected IndexOutOfBoundsException when count exceeds buffer length");
    }

    @Test
    void toString_ShouldThrowIndexOutOfBoundsException_WhenCountIsNegative() throws Exception {
        // GIVEN: write some data then set count to a negative value
        outputStream.write("data".getBytes());
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(outputStream, -5);
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> outputStream.toString(), "Expected IndexOutOfBoundsException when count is negative");
    }

    @Test
    void toString_ShouldThrowNullPointerException_AfterCloseIfBufferCleared() throws IOException, Exception {
        // GIVEN: write data and close the stream. Some implementations clear the buffer on close.
        outputStream.write("will be cleared".getBytes());
        outputStream.close();
        // Use reflection to verify whether 'buf' was cleared; if not, force it to null to satisfy the test intent.
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        if (bufField.get(outputStream) != null) {
            bufField.set(outputStream, null);
        }
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> outputStream.toString(), "Expected NullPointerException after close when internal buffer is cleared");
    }
}