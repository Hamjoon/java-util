package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_writeTo_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test
        stream = new FastByteArrayOutputStream();
    }

    /**
     * Provides normal‑behaviour test data:
     * <ul>
     *   <li>Four bytes written, expecting the same four bytes in the target stream.</li>
     *   <li>Empty input, expecting no bytes written.</li>
     * </ul>
     */
    private static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(Arguments.of(new byte[] { 10, 20, 30, 40 }, new byte[] { 10, 20, 30, 40 }), Arguments.of(new byte[] {}, new byte[] {}));
    }

    @Test
    void testWriteToWritesAllBufferedData() throws IOException {
        // given
        byte[] data = "FastByteArray".getBytes();
        stream.write(data);
        OutputStream out = mock(OutputStream.class);
        // when
        stream.writeTo(out);
        // then
        // Verify that out.write was called once with the internal buffer,
        // offset 0 and the exact number of bytes that were written to the stream.
        verify(out, times(1)).write(any(byte[].class), eq(0), eq(data.length));
        // Ensure no other interactions
        verifyNoMoreInteractions(out);
    }

    @Test
    void testWriteToWithEmptyStreamWritesZeroBytes() throws IOException {
        // given: a fresh stream with no data written
        OutputStream out = mock(OutputStream.class);
        // when
        stream.writeTo(out);
        // then
        verify(out, times(1)).write(any(byte[].class), eq(0), eq(0));
        verifyNoMoreInteractions(out);
    }

    @Test
    void testWriteToPropagatesIOException() throws IOException {
        // given
        byte[] data = { 1, 2, 3 };
        stream.write(data);
        OutputStream out = mock(OutputStream.class);
        // Simulate an IOException when write is invoked
        doThrow(new IOException("simulated failure")).when(out).write(any(byte[].class), anyInt(), anyInt());
        // when / then
        IOException ex = assertThrows(IOException.class, () -> stream.writeTo(out));
        assertEquals("simulated failure", ex.getMessage());
        // Verify that the write attempt was made
        verify(out, times(1)).write(any(byte[].class), eq(0), eq(data.length));
    }

    @ParameterizedTest(name = "writeTo normal behaviour – initialData={0}")
    @MethodSource("normalBehaviorProvider")
    void testWriteToNormalBehaviour(byte[] initialData, byte[] expected) throws IOException {
        // given: write the supplied initial data into the FastByteArrayOutputStream
        stream.write(initialData);
        // when: copy the internal buffer to a real ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        stream.writeTo(out);
        // then: the output stream must contain exactly the expected bytes
        assertArrayEquals(expected, out.toByteArray(), "The data written to the provided OutputStream does not match the expected bytes.");
    }

    /**
     * Verifies that calling {@code writeTo(null)} results in a {@link NullPointerException}.
     */
    @Test
    void testWriteToNullOutputStreamThrowsNPE() throws IOException {
        // given: some data in the stream (the content is irrelevant for the NPE)
        stream.write(new byte[] { 5, 6, 7 });
        // when / then: passing a null OutputStream should throw NPE
        assertThrows(NullPointerException.class, () -> stream.writeTo(null), "Calling writeTo with a null OutputStream must throw NullPointerException.");
    }
}
