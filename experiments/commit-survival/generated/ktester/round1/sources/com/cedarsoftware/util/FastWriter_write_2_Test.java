package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastWriter_write_2_Test {

    /**
     * The writer that FastWriter delegates to – mocked so we can verify interactions.
     */
    @Mock
    private Writer mockWriter;

    /**
     * Instance under test.
     */
    private FastWriter fastWriter;

    /**
     * Small buffer size used for the tests that need to trigger a flush.
     */
    private static final int SMALL_BUFFER = 4;

    @Nested
    @DisplayName("write(String, int, int) – normal write without flushing")
    class NormalWrite {

        @Test
        void writesShortStringFitsInBuffer() throws Exception {
            fastWriter = createFastWriter(10);
            fastWriter.write("hello", 0, 5);
            assertEquals(5, getNextChar(fastWriter), "nextChar should point after the written chars");
            assertEquals("hello", getBufferContent(fastWriter), "Buffer must contain the written characters");
            assertEquals(0, getFlushCalls(), "No flush should have occurred");
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – write with offset and length")
    class WriteWithOffset {

        @Test
        void writesSliceOfString() throws Exception {
            fastWriter = createFastWriter(10);
            // "cdefg"
            fastWriter.write("abcdefghij", 2, 5);
            assertEquals(5, getNextChar(fastWriter));
            assertEquals("cdefg", getBufferContent(fastWriter));
            assertEquals(0, getFlushCalls());
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – write causing a single flush")
    class SingleFlush {

        @Test
        void writesExactlyBufferCapacity() throws Exception {
            fastWriter = createFastWriter(10);
            fastWriter.write("1234567890", 0, 10);
            // Buffer should be empty after automatic flush
            assertEquals(0, getNextChar(fastWriter));
            assertEquals("", getBufferContent(fastWriter));
            // One flush to the underlying writer
            assertEquals(1, getFlushCalls());
            // Verify the flushed data matches the input
            ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
            verify(mockWriter).write(captor.capture(), eq(0), eq(10));
            assertArrayEquals("1234567890".toCharArray(), captor.getValue(),
                    "Flushed characters must equal the written string");
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – write causing multiple flushes")
    class MultipleFlushes {

        @Test
        void writesLongStringWithTwoFullBuffers() throws Exception {
            fastWriter = createFastWriter(10);
            fastWriter.write("abcdefghijklmnopqrstuvwxyz", 0, 26);
            // After two full flushes, 6 chars remain in the buffer
            assertEquals(6, getNextChar(fastWriter));
            assertEquals("uvwxyz", getBufferContent(fastWriter));
            // Two automatic flushes should have happened
            assertEquals(2, getFlushCalls());
            // Verify the two flushes wrote the correct chunks
            ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
            verify(mockWriter, times(2)).write(captor.capture(), eq(0), eq(10));
            assertArrayEquals("abcdefghij".toCharArray(), captor.getAllValues().get(0));
            assertArrayEquals("klmnopqrst".toCharArray(), captor.getAllValues().get(1));
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – zero‑length write")
    class ZeroLengthWrite {

        @Test
        void zeroLengthDoesNothing() throws Exception {
            fastWriter = createFastWriter(10);
            fastWriter.write("any", 1, 0);
            assertEquals(0, getNextChar(fastWriter));
            assertEquals("", getBufferContent(fastWriter));
            assertEquals(0, getFlushCalls());
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – stream closed")
    class StreamClosed {

        @Test
        void throwsIOExceptionWhenWriterIsClosed() throws Exception {
            fastWriter = createFastWriter(10);
            // should set out to null
            fastWriter.close();
            IOException ex = assertThrows(IOException.class,
                    () -> fastWriter.write("data", 0, 4));
            assertEquals("FastWriter stream is closed.", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – negative offset or length")
    class NegativeOffsetOrLength {

        static Stream<Arguments> negativeParams() {
            return Stream.of(Arguments.of("test", -1, 2), Arguments.of("test", 1, -3));
        }

        @ParameterizedTest(name = "write(\"{0}\", off={1}, len={2}) throws StringIndexOutOfBoundsException")
        @MethodSource("negativeParams")
        void throwsStringIndexOutOfBounds(String str, int off, int len) throws Exception {
            fastWriter = createFastWriter(10);
            assertThrows(StringIndexOutOfBoundsException.class,
                    () -> fastWriter.write(str, off, len));
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – offset/length exceeding string bounds")
    class OutOfBounds {

        @Test
        void throwsStringIndexOutOfBoundsWhenSliceExceeds() throws Exception {
            fastWriter = createFastWriter(10);
            assertThrows(StringIndexOutOfBoundsException.class,
                    () -> fastWriter.write("short", 3, 5));
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – buffer size of one (frequent flushes)")
    class BufferSizeOne {

        @Test
        void eachCharTriggersFlush() throws Exception {
            fastWriter = createFastWriter(1);
            fastWriter.write("abc", 0, 3);
            // Buffer should be empty after each automatic flush
            assertEquals(0, getNextChar(fastWriter));
            assertEquals("", getBufferContent(fastWriter));
            // Three flushes, one per character
            assertEquals(3, getFlushCalls());
            // Verify each flush wrote a single character
            ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
            verify(mockWriter, times(3)).write(captor.capture(), eq(0), eq(1));
            assertArrayEquals(new char[]{'a'}, captor.getAllValues().get(0));
            assertArrayEquals(new char[]{'b'}, captor.getAllValues().get(1));
            assertArrayEquals(new char[]{'c'}, captor.getAllValues().get(2));
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – null string parameter")
    class NullString {

        @Test
        void throwsNullPointerExceptionWhenStringIsNull() throws Exception {
            fastWriter = createFastWriter(10);
            assertThrows(NullPointerException.class,
                    () -> fastWriter.write((String) null, 0, 1));
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – internal buffer null")
    class NullInternalBuffer {

        @Test
        void throwsNullPointerExceptionWhenBufferIsNull() throws Exception {
            fastWriter = createFastWriter(10);
            // Force the internal buffer to null via reflection
            Field cbField = FastWriter.class.getDeclaredField("cb");
            cbField.setAccessible(true);
            cbField.set(fastWriter, null);
            assertThrows(NullPointerException.class,
                    () -> fastWriter.write("x", 0, 1));
        }
    }

    @Nested
    @DisplayName("write(String, int, int) – underlying writer throws IOException on flush")
    class WriterThrowsOnFlush {

        @Test
        void propagatesIOExceptionFromUnderlyingWriter() throws Exception {
            // Mock writer that throws on write
            Writer throwingWriter = mock(Writer.class);
            doThrow(new IOException("underlying failure"))
                    .when(throwingWriter).write(any(char[].class), anyInt(), anyInt());
            // buffer size 2
            fastWriter = new FastWriter(throwingWriter, 2);
            IOException ex = assertThrows(IOException.class,
                    () -> fastWriter.write("AB", 0, 2));
            assertEquals("underlying failure", ex.getMessage());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a FastWriter that wraps the mocked Writer.
        // Using a small buffer makes it easy to test the internal flush behaviour.
        fastWriter = new FastWriter(mockWriter, SMALL_BUFFER);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the writer is closed after each test to avoid side‑effects.
        fastWriter.close();
    }

    /**
     * Helper to create a FastWriter with a given buffer size.
     */
    private FastWriter createFastWriter(int bufferSize) {
        // The FastWriter constructor used in the original test framework takes a Writer and a buffer size.
        return new FastWriter(mockWriter, bufferSize);
    }

    /**
     * Retrieve the private {@code cb} field via reflection.
     */
    private char[] getBufferArray(FastWriter fw) throws Exception {
        Field cbField = FastWriter.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        return (char[]) cbField.get(fw);
    }

    /**
     * Retrieve the private {@code nextChar} field via reflection.
     */
    private int getNextChar(FastWriter fw) throws Exception {
        Field nextCharField = FastWriter.class.getDeclaredField("nextChar");
        nextCharField.setAccessible(true);
        return (int) nextCharField.get(fw);
    }

    /**
     * Return the current logical content of the buffer (up to {@code nextChar}).
     */
    private String getBufferContent(FastWriter fw) throws Exception {
        char[] cb = getBufferArray(fw);
        int next = getNextChar(fw);
        return new String(cb, 0, next);
    }

    /**
     * Count how many times the underlying writer's {@code write(char[],int,int)} was invoked.
     */
    private long getFlushCalls() {
        // Any call to write(char[],int,int) is a flush of the internal buffer.
        return mockingDetails(mockWriter).getInvocations().stream()
                .filter(i -> i.getMethod().getName().equals("write"))
                .count();
    }

    /**
     * Verify that writing a string whose length fits entirely in the internal buffer
     * does **not** cause an immediate write to the underlying Writer.
     * The data should be written only when {@code flush()} is called.
     */
    @Test
    void writeFitsInBuffer_NoImmediateFlush() throws IOException {
        // length == 4, exactly the buffer size
        String data = "test";
        fastWriter.write(data, 0, data.length());
        // No interaction with the underlying writer yet.
        verify(mockWriter, never()).write(any(char[].class), anyInt(), anyInt());
        // Flushing should push the buffered characters to the underlying writer.
        fastWriter.flush();
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter).write(captor.capture(), eq(0), eq(data.length()));
        assertArrayEquals(data.toCharArray(), captor.getValue(),
                "Flushed characters must match the original string");
    }

    /**
     * Verify that when the amount of data exceeds the internal buffer,
     * {@code flushBuffer()} is invoked automatically and the underlying writer
     * receives the first full buffer.
     */
    @Test
    void writeExceedsBuffer_TriggersAutomaticFlush() throws IOException {
        // 6 characters, buffer size is 4
        String data = "abcdef";
        fastWriter.write(data, 0, data.length());
        // The first 4 characters should have been written automatically.
        ArgumentCaptor<char[]> captor = ArgumentCaptor.forClass(char[].class);
        verify(mockWriter, atLeastOnce()).write(captor.capture(), eq(0), eq(SMALL_BUFFER));
        // The captured buffer must contain the first four characters of the input.
        char[] firstChunk = captor.getAllValues().get(0);
        assertArrayEquals(new char[]{'a', 'b', 'c', 'd'}, firstChunk,
                "First automatic flush should contain the first bufferSize characters");
        // The remaining two characters stay in the buffer until an explicit flush.
        reset(mockWriter);
        fastWriter.flush();
        verify(mockWriter).write(captor.capture(), eq(0), eq(2));
        assertArrayEquals(new char[]{'e', 'f'}, captor.getValue(),
                "Final flush should contain the remaining characters");
    }

    /**
     * After the FastWriter has been closed, any subsequent write operation must
     * throw an {@link IOException}.
     */
    @Test
    void writeAfterClose_ThrowsIOException() throws IOException {
        fastWriter.close();
        IOException ex = assertThrows(IOException.class,
                () -> fastWriter.write("oops", 0, 4), "Writing after close should raise IOException");
        assertEquals("FastWriter stream is closed.", ex.getMessage());
    }
}