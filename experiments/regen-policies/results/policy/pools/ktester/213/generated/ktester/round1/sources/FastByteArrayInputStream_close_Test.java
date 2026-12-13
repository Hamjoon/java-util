package com.cedarsoftware.util;

import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_close_Test {

    /**
     * Verifies that invoking {@link FastByteArrayInputStream#close()} does not
     * alter the observable behaviour of the stream. After closing, the stream
     * should still report the correct number of available bytes and allow reads.
     */
    @Test
    void testCloseDoesNotAffectStream() throws IOException {
        // GIVEN
        byte[] data = { 42, 43, 44 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Pre‑condition: the stream reports the full length as available.
        assertEquals(3, stream.available(), "Pre‑condition failed: available bytes should be 3");
        // WHEN
        // should be a no‑op
        stream.close();
        // THEN
        // The stream should still be readable and report the same number of available bytes.
        assertEquals(3, stream.available(), "Available bytes after close should remain unchanged");
        assertEquals(42, stream.read(), "First byte after close should be 42");
        assertEquals(43, stream.read(), "Second byte after close should be 43");
        assertEquals(44, stream.read(), "Third byte after close should be 44");
        // End of stream now.
        assertEquals(-1, stream.read(), "Reading past the end should return -1");
    }

    /**
     * Invoking {@code close()} on a freshly created stream must not throw an {@link IOException}.
     */
    @Test
    void testCloseOnNewStreamDoesNotThrow() {
        // GIVEN
        byte[] data = { 1, 2, 3 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // WHEN / THEN
        assertDoesNotThrow(() -> stream.close(), "Calling close() on a new stream should not throw any exception");
    }

    /**
     * The {@code close()} method should be idempotent – calling it multiple times must
     * not change behaviour nor throw an exception.
     */
    @Test
    void testCloseIdempotent() {
        // GIVEN
        byte[] data = { 5, 6 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // First close – should succeed.
        assertDoesNotThrow(() -> stream.close(), "First call to close() should not throw");
        // Second close – also should succeed and be a no‑op.
        assertDoesNotThrow(() -> stream.close(), "Second call to close() should also not throw (idempotent behavior)");
    }

    /**
     * After a partial read, invoking {@code close()} must not affect the subsequent read
     * position. The next {@code read()} should return the following byte.
     */
    @Test
    void testCloseAfterPartialRead() throws IOException {
        // GIVEN
        byte[] data = { 10, 20, 30 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Read the first byte.
        int first = stream.read();
        assertEquals(10, first, "First read before close should return 10");
        // WHEN: close the stream after a partial read.
        assertDoesNotThrow(() -> stream.close(), "Calling close() after a partial read should not throw");
        // THEN: the next read must return the second byte (20) and continue normally.
        int second = stream.read();
        assertEquals(20, second, "Second read after close should return 20");
        int third = stream.read();
        assertEquals(30, third, "Third read after close should return 30");
        // End of stream.
        assertEquals(-1, stream.read(), "Reading past the end should return -1");
    }
}
