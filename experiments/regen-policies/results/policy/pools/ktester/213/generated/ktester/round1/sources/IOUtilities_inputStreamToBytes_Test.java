package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IOUtilities_inputStreamToBytes_Test {

    /**
     * Supplies the streams and expected byte arrays for {@link #shouldReadVariousSizedStreams}.
     */
    private static Stream<Arguments> provideStreamsForSizeTests() {
        // empty stream
        byte[] empty = new byte[0];
        InputStream emptyStream = new ByteArrayInputStream(empty);
        // small stream (< 16 384)
        byte[] small = new byte[] { 10, 20, 30, 40, 50 };
        InputStream smallStream = new ByteArrayInputStream(small);
        // exact buffer size (16 384)
        byte[] exact = new byte[16_384];
        for (int i = 0; i < exact.length; i++) {
            exact[i] = (byte) (i % 256);
        }
        InputStream exactStream = new ByteArrayInputStream(exact);
        // large stream (> 16 384)
        byte[] large = new byte[25_000];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i % 256);
        }
        InputStream largeStream = new ByteArrayInputStream(large);
        return Stream.of(Arguments.of("empty stream", emptyStream, empty), Arguments.of("small stream (< buffer)", smallStream, small), Arguments.of("exact buffer size (16384)", exactStream, exact), Arguments.of("large stream (> buffer)", largeStream, large));
    }

    /**
     * Verify that a normal {@link InputStream} is fully read and the exact byte
     * content is returned.
     */
    @Test
    void shouldReturnAllBytesFromInputStream() {
        // given
        byte[] expected = "Hello, IOUtilities!".getBytes();
        InputStream in = new ByteArrayInputStream(expected);
        // when
        byte[] actual = IOUtilities.inputStreamToBytes(in);
        // then
        assertArrayEquals(expected, actual, "The byte array returned by inputStreamToBytes should match the source stream");
    }

    /**
     * Verify that passing {@code null} as the argument triggers the null‑check
     * in {@link Convention#throwIfNull(Object, String)} (the exact exception type
     * is not part of the public contract, so we only assert that an exception is
     * thrown).
     */
    @Test
    void shouldThrowWhenInputStreamIsNull() {
        // given
        InputStream in = null;
        // when / then
        assertThrows(RuntimeException.class, () -> IOUtilities.inputStreamToBytes(in), "A null InputStream must cause an exception (the exact type depends on Convention implementation)");
    }

    /**
     * Verify that when an {@link IOException} occurs while reading from the
     * supplied stream, the method swallows the exception and returns {@code null}
     * (as per the implementation's catch‑all block).
     */
    @Test
    void shouldReturnNullWhenTransferThrowsException(@Mock InputStream failingStream) throws IOException {
        // given – the mock throws an IOException on the first read attempt
        when(failingStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("simulated read failure"));
        // when
        byte[] result = IOUtilities.inputStreamToBytes(failingStream);
        // then
        assertNull(result, "If an exception occurs during transfer, inputStreamToBytes should return null");
        // Verify that the read method was indeed invoked
        verify(failingStream, atLeastOnce()).read(any(byte[].class), anyInt(), anyInt());
    }

    /**
     * Parameterized test covering several stream sizes:
     * <ul>
     *   <li>empty stream</li>
     *   <li>small stream (size &lt; default buffer)</li>
     *   <li>exact buffer size (16384 bytes)</li>
     *   <li>large stream (greater than default buffer)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideStreamsForSizeTests")
    void shouldReadVariousSizedStreams(String description, InputStream in, byte[] expected) {
        // when
        byte[] actual = IOUtilities.inputStreamToBytes(in);
        // then
        assertArrayEquals(expected, actual, () -> "Failed for case: " + description);
    }

    /**
     * Verify that when an {@link IOException} occurs while reading from the
     * supplied stream, the method swallows the exception and returns {@code null}
     * (as per the implementation's catch‑all block).
     */
    @Test
    void shouldReturnNullWhenTransferThrowsIOException(@Mock InputStream failingStream) throws IOException {
        // given – the mock throws an IOException on the first read attempt
        when(failingStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("simulated read failure"));
        // when
        byte[] result = IOUtilities.inputStreamToBytes(failingStream);
        // then
        assertNull(result, "If an IOException occurs during transfer, inputStreamToBytes should return null");
        // Verify that the read method was indeed invoked
        verify(failingStream, atLeastOnce()).read(any(byte[].class), anyInt(), anyInt());
    }

    /**
     * Verify that when a runtime exception (e.g., {@link IllegalStateException})
     * is thrown during read, the method also returns {@code null}.
     */
    @Test
    void shouldReturnNullWhenTransferThrowsRuntimeException(@Mock InputStream failingStream) throws IOException {
        // given – the mock throws an unchecked exception on read
        when(failingStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IllegalStateException("simulated runtime failure"));
        // when
        byte[] result = IOUtilities.inputStreamToBytes(failingStream);
        // then
        assertNull(result, "If a RuntimeException occurs during transfer, inputStreamToBytes should return null");
        verify(failingStream, atLeastOnce()).read(any(byte[].class), anyInt(), anyInt());
    }
}