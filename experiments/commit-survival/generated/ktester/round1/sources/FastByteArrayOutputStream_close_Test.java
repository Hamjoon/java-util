package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_close_Test {

    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required; the stream does not hold external resources
        outputStream = null;
    }

    @Test
    void closeDoesNotThrowAndLeavesStateUnchanged() {
        // Arrange: write some data so the stream has a non‑zero state
        byte[] data = "sample".getBytes();
        outputStream.write(data, 0, data.length);
        int sizeBeforeClose = outputStream.size();
        byte[] bufferBeforeClose = outputStream.toByteArray();
        // Act & Assert: close must not throw
        assertDoesNotThrow(() -> outputStream.close());
        // Verify that the state is unchanged after close
        assertEquals(sizeBeforeClose, outputStream.size(), "Stream size should remain unchanged after close()");
        assertArrayEquals(bufferBeforeClose, outputStream.toByteArray(), "Stream contents should remain unchanged after close()");
    }

    @Test
    void closeCanBeCalledMultipleTimesWithoutException() {
        // Act & Assert: multiple invocations should all be safe
        assertDoesNotThrow(() -> {
            outputStream.close();
            outputStream.close();
            outputStream.close();
        });
    }

    /**
     * Verify that {@code close()} on a newly created stream does not throw
     * and leaves the stream empty.
     */
    @Test
    void closeOnNewStreamDoesNotThrowAndLeavesStateUnchanged() {
        // Act & Assert
        assertDoesNotThrow(() -> outputStream.close(), "close() on a fresh stream should not throw any exception");
        // The stream should still be empty
        assertEquals(0, outputStream.size(), "Size of a fresh stream should remain 0 after close()");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Contents of a fresh stream should remain empty after close()");
    }

    /**
     * Verify that the stream stays functional after {@code close()}.
     * After closing, we write a single byte and a small byte array and
     * check that the data is recorded correctly.
     */
    @Test
    void closeThenWriteStillFunctional() throws IOException {
        // Act: close first
        assertDoesNotThrow(() -> outputStream.close());
        // Write a single byte (0x7A) and then a three‑byte array {0x01,0x02,0x03}
        outputStream.write(0x7A);
        outputStream.writeBytes(new byte[] { 0x01, 0x02, 0x03 });
        // Assert: size should be 4 and the content should match the writes
        assertEquals(4, outputStream.size(), "Size should be 4 after writing 1 byte + 3‑byte array post‑close");
        byte[] expected = new byte[] { 0x7A, 0x01, 0x02, 0x03 };
        assertArrayEquals(expected, outputStream.toByteArray(), "Stream contents should match the bytes written after close()");
    }

    /**
     * Write 1024 sequential bytes, close the stream and ensure that the
     * size and internal buffer remain intact.
     */
    @Test
    void closeAfterLargeWriteDoesNotAffectData() throws IOException {
        // Arrange: generate 1024 bytes (0‑255 repeated)
        byte[] largeData = IntStream.range(0, 1024).map(i -> i % 256).collect(() -> new byte[1024], (arr, i) -> arr[i] = (byte) i, (a, b) -> {
            /* no parallel reduction needed */
        });
        // Write the data to the stream
        outputStream.write(largeData, 0, largeData.length);
        assertEquals(1024, outputStream.size(), "Pre‑condition: stream size must be 1024 after writing large data");
        // Act: close the stream
        assertDoesNotThrow(() -> outputStream.close(), "close() should not throw even after a large write");
        // Assert: size is unchanged
        assertEquals(1024, outputStream.size(), "Size should remain 1024 after close()");
        // The internal buffer may be larger than the logical size; compare only the used portion
        byte[] actual = Arrays.copyOf(outputStream.getBuffer(), outputStream.size());
        assertArrayEquals(largeData, actual, "Buffer contents should be identical to the data written before close()");
    }
}
