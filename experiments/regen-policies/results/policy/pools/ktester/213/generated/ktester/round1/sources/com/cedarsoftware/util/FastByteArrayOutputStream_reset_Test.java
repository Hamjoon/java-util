package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_reset_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        stream = null;
    }

    @Test
    void testResetOnEmptyStreamDoesNotThrowAndLeavesSizeZero() {
        assertDoesNotThrow(() -> stream.reset(), "reset() should not throw");
        assertEquals(0, stream.size(), "Size should be zero after reset on an empty stream");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Byte array should be empty after reset");
    }

    @Test
    void testResetAfterWritingDataClearsContent() {
        // Write some data
        byte[] data = "HelloWorld".getBytes();
        stream.write(data, 0, data.length);
        assertEquals(data.length, stream.size(), "Pre‑condition: size should reflect written data");
        assertArrayEquals(data, stream.toByteArray(), "Pre‑condition: buffer should contain written data");
        // Reset
        stream.reset();
        // Verify that the stream is cleared
        assertEquals(0, stream.size(), "Size should be zero after reset");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Buffer should be empty after reset");
    }

    @Test
    void testWriteAfterResetStartsFromBeginning()throws Exception {
        // Write initial data
        stream.write(new byte[] { 1, 2, 3 });
        assertEquals(3, stream.size());
        // Reset the stream
        stream.reset();
        assertEquals(0, stream.size());
        // Write new data after reset
        byte[] newData = { 9, 8, 7, 6 };
        stream.write(newData, 0, newData.length);
        // Verify that only the new data is present
        assertEquals(newData.length, stream.size(), "Size should reflect only the data written after reset");
        assertArrayEquals(newData, stream.toByteArray(), "Buffer should contain only the data written after reset");
    }

    @Test
    void testMultipleResetsMaintainCorrectBehavior()throws Exception {
        // First write
        stream.write(new byte[] { 10, 20 });
        stream.reset();
        // Second write
        stream.write(new byte[] { 30 });
        assertEquals(1, stream.size());
        assertArrayEquals(new byte[] { 30 }, stream.toByteArray());
        // Reset again
        stream.reset();
        assertEquals(0, stream.size());
        assertArrayEquals(new byte[0], stream.toByteArray());
        // Third write
        stream.write(new byte[] { 40, 50, 60 });
        assertEquals(3, stream.size());
        assertArrayEquals(new byte[] { 40, 50, 60 }, stream.toByteArray());
    }

    /**
     * JSON case: reset on a newly created stream (no data ever written).
     */
    @Test
    void testResetOnNeverWrittenStream() {
        // The stream is freshly created by @BeforeEach.
        // should be a no‑op
        stream.reset();
        assertEquals(0, stream.size(), "Size must remain 0 after reset on a never‑written stream");
        assertArrayEquals(new byte[0], stream.toByteArray(), "toByteArray() must return an empty array after such a reset");
    }

    /**
     * JSON case: write a known sequence, verify size > 0, then reset.
     */
    @Test
    void testResetAfterWritingKnownSequence() {
        byte[] payload = { 1, 2, 3, 4, 5 };
        stream.write(payload, 0, payload.length);
        assertTrue(stream.size() > 0, "Pre‑condition: size should be > 0 after write");
        assertArrayEquals(payload, stream.toByteArray(), "Pre‑condition: buffer must contain the written payload");
        stream.reset();
        assertEquals(0, stream.size(), "Size must be 0 after reset");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Buffer must be empty after reset");
    }

    /**
     * JSON case: write first sequence, reset, then write a second sequence.
     * Only the second sequence should be present.
     */
    @Test
    void testResetDiscardFirstWriteKeepsSecond()throws Exception {
        // First write
        stream.write(new byte[] { 1, 2, 3, 4, 5 });
        // Reset
        stream.reset();
        // Second write
        byte[] second = { 9, 8, 7 };
        stream.write(second, 0, second.length);
        assertEquals(3, stream.size(), "Size should reflect only the second write");
        assertArrayEquals(second, stream.toByteArray(), "Buffer should contain only the second write");
    }

    /**
     * JSON case: write data, close the stream, then reset.
     * Closing must not affect the internal count, and reset must clear it.
     */
    @Test
    void testResetAfterCloseDoesNotAlterBehavior() throws IOException {
        stream.write(new byte[] { 42, 43, 44 });
        assertEquals(3, stream.size());
        // Close – FastByteArrayOutputStream's close is a no‑op but we call it
        // to ensure it does not modify the internal state.
        stream.close();
        // Verify state unchanged after close
        assertEquals(3, stream.size(), "Size should stay unchanged after close()");
        // Now reset
        stream.reset();
        assertEquals(0, stream.size(), "Size must be 0 after reset following close");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Buffer must be empty after reset following close");
    }

    /**
     * JSON case: invoke reset twice consecutively on an already empty stream.
     * The second reset must be a harmless no‑op.
     */
    @Test
    void testConsecutiveResetsOnEmptyStream() {
        // First reset on a fresh stream
        stream.reset();
        assertEquals(0, stream.size());
        // Second reset – should still be empty
        stream.reset();
        assertEquals(0, stream.size(), "Second reset should leave size at 0");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Second reset should leave buffer empty");
    }

    /**
     * JSON case: write a single byte via {@code write(int)} then reset.
     */
    @Test
    void testResetAfterWriteInt() {
        // Write a single byte using the int overload
        stream.write(0xAB);
        assertEquals(1, stream.size(), "Pre‑condition: size should be 1 after write(int)");
        assertArrayEquals(new byte[] { (byte) 0xAB }, stream.toByteArray(), "Pre‑condition: buffer must contain the single written byte");
        // Reset
        stream.reset();
        assertEquals(0, stream.size(), "Size must be 0 after reset");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Buffer must be empty after reset");
    }
}