package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_getBuffer_Test {

    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close to release any resources; FastByteArrayOutputStream close() is a no‑op but we verify it does not throw.
        outputStream.close();
    }

    @Test
    void getBufferReturnsEmptyArrayWhenNoDataWritten() {
        byte[] buffer = outputStream.getBuffer();
        assertNotNull(buffer, "Returned buffer should never be null");
        assertEquals(0, buffer.length, "Buffer length should be 0 for a fresh stream");
    }

    @Test
    void getBufferReturnsCopyOfWrittenData() {
        byte[] data = "HelloWorld".getBytes();
        outputStream.write(data, 0, data.length);
        byte[] buffer = outputStream.getBuffer();
        assertArrayEquals(data, buffer, "Buffer should contain exactly the bytes that were written");
        assertEquals(data.length, outputStream.size(), "Size of stream should match written data length");
    }

    @Test
    void getBufferIsDefensiveCopy()throws Exception {
        byte[] data = "Defensive".getBytes();
        outputStream.write(data);
        byte[] buffer = outputStream.getBuffer();
        // Mutate the returned array
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) (buffer[i] ^ 0xFF);
        }
        // The internal state must remain unchanged
        byte[] bufferAfterMutation = outputStream.getBuffer();
        assertArrayEquals(data, bufferAfterMutation, "Modifying the array returned by getBuffer must not affect the internal buffer");
    }

    @Test
    void getBufferAfterResetReturnsEmptyArray()throws Exception {
        outputStream.write("SomeData".getBytes());
        assertTrue(outputStream.size() > 0, "Pre‑condition: stream should contain data before reset");
        outputStream.reset();
        byte[] buffer = outputStream.getBuffer();
        assertNotNull(buffer, "Returned buffer after reset should not be null");
        assertEquals(0, buffer.length, "Buffer should be empty after reset");
        assertEquals(0, outputStream.size(), "Size should be zero after reset");
    }

    @Test
    void getBufferMatchesToByteArray()throws Exception {
        byte[] data = { 1, 2, 3, 4, 5 };
        outputStream.write(data);
        assertArrayEquals(outputStream.toByteArray(), outputStream.getBuffer(), "getBuffer() should be equivalent to toByteArray()");
    }

    @Test
    @DisplayName("Single byte write – getBuffer should contain that byte")
    void getBufferSingleByteWrite() {
        outputStream.write(0x01);
        byte[] buffer = outputStream.getBuffer();
        assertArrayEquals(new byte[] { 0x01 }, buffer, "Buffer must contain the single written byte");
    }

    @Test
    @DisplayName("Multiple bytes write – getBuffer should be identical copy")
    void getBufferMultipleBytesWrite()throws Exception {
        byte[] data = new byte[] { 5, 10, 15 };
        outputStream.write(data);
        byte[] buffer = outputStream.getBuffer();
        assertArrayEquals(data, buffer, "Buffer must exactly match the written byte array");
    }

    @Test
    @DisplayName("Write with offset and length – buffer contains selected subset")
    void getBufferWriteWithOffsetAndLength() {
        byte[] source = new byte[] { 0, 20, 30, 40, 0 };
        // Write only bytes 20,30,40 (off=1, len=3)
        outputStream.write(source, 1, 3);
        byte[] buffer = outputStream.getBuffer();
        assertArrayEquals(new byte[] { 20, 30, 40 }, buffer, "Buffer must contain only the bytes specified by offset and length");
    }

    @Test
    @DisplayName("Zero‑length write – buffer stays empty")
    void getBufferZeroLengthWrite() {
        byte[] source = new byte[] { 9, 8, 7 };
        // len = 0, nothing should be written
        outputStream.write(source, 0, 0);
        byte[] buffer = outputStream.getBuffer();
        assertNotNull(buffer, "Returned buffer should never be null");
        assertEquals(0, buffer.length, "Buffer must remain empty after zero‑length write");
    }

    @Test
    @DisplayName("Reset after data written – buffer becomes empty")
    void getBufferResetAfterDataWritten()throws Exception {
        outputStream.write(new byte[] { 11, 22, 33 });
        assertTrue(outputStream.size() > 0, "Pre‑condition: data must be present before reset");
        outputStream.reset();
        byte[] buffer = outputStream.getBuffer();
        assertNotNull(buffer, "Returned buffer after reset should not be null");
        assertEquals(0, buffer.length, "Buffer must be empty after reset");
    }

    @Test
    @DisplayName("Get buffer after close – data remains accessible")
    void getBufferAfterClose() throws Exception {
        byte[] data = new byte[] { 11, 22 };
        outputStream.write(data);
        // close is a no‑op but we call it explicitly
        outputStream.close();
        byte[] buffer = outputStream.getBuffer();
        assertArrayEquals(data, buffer, "Buffer should still contain data after stream is closed");
    }

    @Test
    @DisplayName("Returned buffer is a copy – immutability verified")
    void getBufferReturnedCopyImmutability()throws Exception {
        byte[] data = new byte[] { 100, 101 };
        outputStream.write(data);
        byte[] buffer = outputStream.getBuffer();
        // Mutate the returned copy
        buffer[0] = (byte) 0xFF;
        buffer[1] = (byte) 0xEE;
        // Fetch again – should be unchanged
        byte[] bufferAgain = outputStream.getBuffer();
        assertArrayEquals(data, bufferAgain, "Subsequent calls must return the original data, proving a defensive copy");
    }

    @Test
    @DisplayName("Large data write (2000 bytes) – buffer grows correctly")
    void getBufferLargeDataWrite()throws Exception {
        // Create a repeating pattern of 0..255
        byte[] largeData = new byte[2000];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = (byte) (i % 256);
        }
        outputStream.write(largeData);
        byte[] buffer = outputStream.getBuffer();
        assertEquals(2000, buffer.length, "Buffer length must match the amount of data written");
        assertArrayEquals(largeData, buffer, "Buffer content must exactly match the written pattern");
    }

    @Test
    @DisplayName("Null internal buffer – getBuffer should throw NPE")
    void getBufferNullInternalBufferThrowsNPE() throws Exception {
        // Use reflection to set the private 'buf' field to null
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(outputStream, null);
        // The count field must be non‑negative to avoid the other exception first
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(outputStream, 0);
        assertThrows(NullPointerException.class, outputStream::getBuffer, "Calling getBuffer when internal buffer is null must throw NullPointerException");
    }

    @Test
    @DisplayName("Negative count – getBuffer should throw NegativeArraySizeException")
    void getBufferNegativeCountThrowsException() throws Exception {
        // Ensure 'buf' is a valid non‑null array to isolate the negative count case
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(outputStream, new byte[10]);
        // Set count to a negative value
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(outputStream, -1);
        assertThrows(NegativeArraySizeException.class, outputStream::getBuffer, "Calling getBuffer with a negative count must throw NegativeArraySizeException");
    }
}