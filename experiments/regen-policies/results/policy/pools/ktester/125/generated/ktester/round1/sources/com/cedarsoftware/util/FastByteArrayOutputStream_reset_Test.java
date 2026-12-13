package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_reset_Test {

    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new instance for each test to guarantee isolation.
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        outputStream = null;
    }

    @Test
    void resetAfterWritingData_clearsStream() {
        // given: some data has been written to the stream
        byte[] data = "Sample".getBytes();
        outputStream.write(data, 0, data.length);
        assertEquals(data.length, outputStream.size(), "Pre‑condition: size should reflect written bytes");
        // when: reset is invoked
        outputStream.reset();
        // then: the stream reports as empty
        assertEquals(0, outputStream.size(), "Size must be zero after reset");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Byte array must be empty after reset");
    }

    @Test
    void resetOnEmptyStream_keepsItEmpty() {
        // given: a newly created (empty) stream
        assertEquals(0, outputStream.size(), "New stream should be empty");
        // when: reset is called
        outputStream.reset();
        // then: still empty
        assertEquals(0, outputStream.size(), "Size must remain zero after reset on empty stream");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Byte array must remain empty after reset on empty stream");
    }

    @Test
    void multipleResets_keepStreamEmpty() {
        // given: write some data and reset once
        outputStream.write(123);
        outputStream.reset();
        assertEquals(0, outputStream.size(), "Size should be zero after first reset");
        // when: reset is called again without any further writes
        outputStream.reset();
        // then: stream stays empty
        assertEquals(0, outputStream.size(), "Size must stay zero after consecutive resets");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Byte array must stay empty after consecutive resets");
    }

    @Test
    void resetAfterPartialWrite_clearsOnlyWrittenPortion() {
        // given: write a subset of a larger buffer
        // 10 bytes
        byte[] data = "ABCDEFGHIJ".getBytes();
        // writes "CDEFG"
        outputStream.write(data, 2, 5);
        assertEquals(5, outputStream.size(), "Pre‑condition: size should reflect the partial write");
        // when: reset is invoked
        outputStream.reset();
        // then: stream is empty and ready for new data
        assertEquals(0, outputStream.size(), "Size must be zero after reset");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Byte array must be empty after reset");
        // and when: we write new data after reset
        outputStream.write('Z');
        assertEquals(1, outputStream.size(), "Size should reflect only the newly written byte");
        assertArrayEquals(new byte[] { 'Z' }, outputStream.toByteArray(), "Byte array should contain only the newly written byte");
    }

    /**
     * Write a mixture of {@code write(byte[],int,int)} and {@code write(int)} calls,
     * then reset and verify that the stream is cleared.
     */
    @Test
    void resetAfterMixedWrites_clearsAllData() {
        // given: several writes using both overloads
        // 4 bytes
        outputStream.write(new byte[] { 1, 2, 3, 4 }, 0, 4);
        // 1 byte
        outputStream.write(5);
        // writes 7,8 -> 2 bytes
        outputStream.write(new byte[] { 6, 7, 8 }, 1, 2);
        assertEquals(7, outputStream.size(), "Pre‑condition: total size should be 7 bytes");
        // when: reset is called
        outputStream.reset();
        // then: stream is empty
        assertEquals(0, outputStream.size(), "Size must be zero after reset");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Byte array must be empty after reset");
    }
}
