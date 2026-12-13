package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_inputStreamToBytes_Test {

    /**
     * Sample data used by several tests.
     */
    private static final byte[] SAMPLE_DATA = "Sample payload for IOUtilities.inputStreamToBytes test".getBytes();

    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(Arguments.of("A regular ByteArrayInputStream containing four bytes should be fully read and returned unchanged.", new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 }), new byte[] { 1, 2, 3, 4 }), Arguments.of("An empty stream should result in an empty byte array.", new ByteArrayInputStream(new byte[0]), new byte[0]), Arguments.of("Large sample payload should be returned unchanged.", new ByteArrayInputStream(SAMPLE_DATA), SAMPLE_DATA));
    }

    /**
     * Verify that a normal {@link InputStream} is fully read and the exact
     * byte content is returned.
     */
    @Test
    void testInputStreamToBytesReturnsExactData() {
        InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertNotNull(result, "Result should not be null for a valid stream");
        assertArrayEquals(SAMPLE_DATA, result, "Returned byte array must match the original input");
    }

    /**
     * Verify that an empty stream yields an empty byte array (not {@code null}).
     */
    @Test
    void testInputStreamToBytesEmptyStream() {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        byte[] result = IOUtilities.inputStreamToBytes(empty);
        assertNotNull(result, "Result should not be null for an empty stream");
        assertEquals(0, result.length, "Resulting array should be empty");
    }

    /**
     * Verify that if the underlying {@link InputStream} throws an exception,
     * the utility method returns {@code null} instead of propagating the exception.
     */
    @Test
    void testInputStreamToBytesHandlesException(@Mock InputStream failingStream) throws IOException {
        // Simulate a read that always throws an IOException.
        when(failingStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("Simulated read failure"));
        when(failingStream.read()).thenThrow(new IOException("Simulated read failure"));
        byte[] result = IOUtilities.inputStreamToBytes(failingStream);
        assertNull(result, "Method should return null when an exception occurs while reading");
        // Verify that the stream was indeed accessed.
        verify(failingStream, atLeastOnce()).read(any(byte[].class), anyInt(), anyInt());
    }

    /**
     * Verify that a normal {@link InputStream} is fully read and the exact
     * byte content is returned.  Covers both a non‑empty and an empty stream.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalOperationProvider")
    void testInputStreamToBytesNormalOperation(String description, InputStream in, byte[] expected) {
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertNotNull(result, "Result should not be null for a valid stream");
        assertArrayEquals(expected, result, description);
    }

    /**
     * Verify that if the underlying {@link InputStream} throws an {@link IOException},
     * the utility method returns {@code null} instead of propagating the exception.
     */
    @Test
    void testInputStreamToBytesHandlesIOException(@Mock InputStream failingStream) throws IOException {
        // Simulate a read that always throws an IOException.
        when(failingStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("Simulated read failure"));
        when(failingStream.read()).thenThrow(new IOException("Simulated read failure"));
        byte[] result = IOUtilities.inputStreamToBytes(failingStream);
        assertNull(result, "Method should return null when an IOException occurs while reading");
        // Verify that the stream was indeed accessed.
        verify(failingStream, atLeastOnce()).read(any(byte[].class), anyInt(), anyInt());
    }

    /**
     * Verify that passing {@code null} as the InputStream results in {@code null}
     * (the internal {@code transfer} call throws NPE which is caught).
     */
    @Test
    void testInputStreamToBytesNullInputStream() {
        byte[] result = IOUtilities.inputStreamToBytes(null);
        assertNull(result, "Method should return null when the supplied InputStream is null");
    }

    /**
     * Verify that an unchecked {@link RuntimeException} thrown by the stream is also
     * caught and results in a {@code null} return value.
     */
    @Test
    void testInputStreamToBytesHandlesRuntimeException() {
        InputStream runtimeFailing = new InputStream() {

            @Override
            public int read() {
                throw new IllegalStateException("forced runtime");
            }
        };
        byte[] result = IOUtilities.inputStreamToBytes(runtimeFailing);
        assertNull(result, "Method should return null when a RuntimeException occurs while reading");
    }
}
