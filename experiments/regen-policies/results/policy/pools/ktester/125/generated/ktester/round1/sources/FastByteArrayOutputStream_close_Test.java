package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_close_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private FastByteArrayOutputStream outputStream;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a new, empty FastByteArrayOutputStream.
        outputStream = new FastByteArrayOutputStream();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Clean‑up reference – helps GC in long test suites.
        outputStream = null;
    }

    /**
     * Verifies that {@code close()} does not throw and does not alter the stream state.
     */
    @Test
    void testCloseDoesNotThrow() {
        // WHEN: the close method is invoked.
        assertDoesNotThrow(() -> outputStream.close(), "close() should not throw any exception");
        // THEN: the stream should still be usable – size remains unchanged (0 for a fresh stream).
        assertEquals(0, outputStream.size(), "Stream size should remain unchanged after close()");
    }

    /**
     * Calls {@code close()} repeatedly to confirm idempotence.
     */
    @Test
    void testCloseIdempotent() {
        // Invoke close several times – none should throw.
        for (int i = 0; i < 5; i++) {
            assertDoesNotThrow(() -> outputStream.close(), "close() should be idempotent and never throw (iteration " + i + ")");
        }
        // Stream must still be usable.
        assertEquals(0, outputStream.size(), "Size should stay at 0 after multiple close() calls");
    }

    /**
     * Writes a known byte array, closes the stream and checks that the data
     * remains intact.
     */
    @Test
    void testCloseAfterWriteDoesNotAffectData() throws IOException {
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        outputStream.write(data);
        // pre‑condition
        assertEquals(5, outputStream.size(), "Pre‑condition: size must be 5 after write");
        // WHEN
        outputStream.close();
        // THEN
        assertEquals(5, outputStream.size(), "Size must stay 5 after close()");
        assertArrayEquals(data, outputStream.toByteArray(), "Buffer content must be unchanged after close()");
    }

    /**
     * After writing data, {@code reset()} clears the buffer. Closing afterwards
     * must keep the stream in the reset state.
     */
    @Test
    void testCloseAfterResetKeepsResetState() throws IOException {
        outputStream.write(new byte[] { 9, 8, 7 });
        // clear the stream
        outputStream.reset();
        // sanity check
        assertEquals(0, outputStream.size(), "Pre‑condition: size must be 0 after reset");
        // WHEN
        outputStream.close();
        // THEN
        assertEquals(0, outputStream.size(), "Size should remain 0 after close()");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "toByteArray() must return an empty array after close()");
    }

    /**
     * Ensures that writing after a close works exactly like before the close.
     */
    @Test
    void testCloseThenWriteContinuesNormally() throws IOException {
        // close first
        outputStream.close();
        // write after close
        byte[] more = new byte[] { 9, 8, 7 };
        outputStream.write(more);
        // THEN
        assertEquals(3, outputStream.size(), "Size must reflect bytes written after close()");
        assertArrayEquals(more, outputStream.toByteArray(), "Content must match bytes written after close()");
    }

    /**
     * Verifies that {@code writeTo(OutputStream)} works after the stream has been closed.
     */
    @Test
    void testCloseThenWriteToDoesNotThrow() throws IOException {
        byte[] payload = "HelloWorld".getBytes();
        outputStream.write(payload);
        outputStream.close();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        // WHEN
        assertDoesNotThrow(() -> outputStream.writeTo(target), "writeTo() should not throw after close()");
        // THEN
        assertArrayEquals(payload, target.toByteArray(), "Target stream must contain the original bytes");
    }

    /**
     * Checks that the internal buffer reference returned by {@code getBuffer()}
     * is unchanged by {@code close()}.
     */
    @Test
    void testCloseDoesNotAlterInternalBufferReference() throws IOException {
        // Capture reference before close
        byte[] before = outputStream.getBuffer();
        // Ensure the buffer is not null (implementation detail)
        assertNotNull(before, "Internal buffer should be non‑null before close()");
        // WHEN
        outputStream.close();
        // THEN
        byte[] after = outputStream.getBuffer();
        assertSame(before, after, "Internal buffer reference must be identical before and after close()");
    }

    /**
     * Writes a large payload (10 000 bytes) and ensures that close does not
     * disturb size or boundary values.
     */
    @Test
    void testCloseAfterLargeWrite() throws IOException {
        int length = 10_000;
        byte[] large = new byte[length];
        // Fill with a pattern: 0,1,2,...,255,0,1,...
        for (int i = 0; i < length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        outputStream.write(large);
        assertEquals(length, outputStream.size(), "Pre‑condition: size must equal written length");
        // WHEN
        outputStream.close();
        // THEN
        assertEquals(length, outputStream.size(), "Size must remain unchanged after close()");
        byte[] internal = outputStream.toByteArray();
        assertEquals(large[0], internal[0], "First byte must stay unchanged after close()");
        assertEquals(large[length - 1], internal[length - 1], "Last byte must stay unchanged after close()");
    }

    /**
     * Calls {@code close()} on an empty stream and then writes via {@code write(int)}.
     * The stream should behave as if it had never been closed.
     */
    @Test
    void testCloseWhenStreamIsEmptyAndUsedLater() throws IOException {
        // Ensure stream is empty
        assertEquals(0, outputStream.size(), "Pre‑condition: newly created stream must be empty");
        // WHEN
        outputStream.close();
        outputStream.write(0xAB);
        outputStream.write(0xCD);
        // THEN
        assertEquals(2, outputStream.size(), "Size must be 2 after writing two bytes post‑close");
        byte[] expected = new byte[] { (byte) 0xAB, (byte) 0xCD };
        assertArrayEquals(expected, outputStream.toByteArray(), "Content must match the two bytes written after close()");
    }
}
