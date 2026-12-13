package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_writeBytes_Test {

    /**
     * Instance under test – created fresh for each test case.
     */
    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // default constructor
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required; the instance will be GC‑ed.
        outputStream = null;
    }

    /**
     * Returns a hex representation (e.g. "0x01,0xFF") of the supplied byte array.
     */
    private static String toHexString(byte[] data) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.length; i++) {
            if (i > 0)
                sb.append(',');
            sb.append(String.format("0x%02X", data[i]));
        }
        return sb.toString();
    }

    @Test
    void writeBytes_writesEntireArray() {
        byte[] data = "FastByteArrayOutputStream".getBytes();
        // when
        outputStream.writeBytes(data);
        // then
        assertEquals(data.length, outputStream.size(), "Size after writeBytes should match the length of the supplied array");
        assertArrayEquals(data, outputStream.toByteArray(), "Internal buffer content must equal the supplied byte array");
    }

    @Test
    void writeBytes_withEmptyArrayLeavesStreamUnchanged() {
        byte[] empty = new byte[0];
        // when
        outputStream.writeBytes(empty);
        // then
        assertEquals(0, outputStream.size(), "Writing an empty array must not change the size");
        assertArrayEquals(empty, outputStream.toByteArray(), "Buffer should remain empty after writing an empty array");
    }

    @Test
    void writeBytes_nullArray_throwsNullPointerException() {
        // then
        assertThrows(NullPointerException.class, () -> outputStream.writeBytes(null), "Passing null to writeBytes should result in NPE");
    }

    @Test
    void writeBytes_multipleCallsAccumulateData() {
        byte[] first = "Hello".getBytes();
        byte[] second = "World".getBytes();
        // when
        outputStream.writeBytes(first);
        outputStream.writeBytes(second);
        // then
        byte[] expected = new byte[first.length + second.length];
        System.arraycopy(first, 0, expected, 0, first.length);
        System.arraycopy(second, 0, expected, first.length, second.length);
        assertEquals(expected.length, outputStream.size(), "Size must reflect the total number of bytes written across calls");
        assertArrayEquals(expected, outputStream.toByteArray(), "Buffer must contain concatenated data from successive writeBytes calls");
    }

    @Test
    void writeBytes_afterResetWritesFreshData() {
        // arrange – write something, then reset
        outputStream.writeBytes(new byte[] { 0x11, 0x22 });
        outputStream.reset();
        byte[] newData = new byte[] { 0x55, 0x66 };
        // when
        outputStream.writeBytes(newData);
        // then
        assertEquals(2, outputStream.size(), "Size after reset + write must equal new data length");
        assertArrayEquals(newData, outputStream.toByteArray(), "Buffer must contain only the bytes written after reset");
    }

    @Test
    void writeBytes_defensiveCopy_preventsExternalModification() {
        byte[] src = new byte[] { 0x11, 0x22 };
        // when
        outputStream.writeBytes(src);
        // mutate the original array after the write
        src[0] = (byte) 0x33;
        // then
        byte[] expected = new byte[] { 0x11, 0x22 };
        assertArrayEquals(expected, outputStream.toByteArray(), "Internal buffer must not be affected by changes to the source array");
    }

    @Test
    void writeBytes_largePayload_isHandledCorrectly() {
        byte[] large = new byte[1024];
        Arrays.fill(large, (byte) 0x7F);
        // when
        outputStream.writeBytes(large);
        // then
        assertEquals(1024, outputStream.size(), "Size must match the length of the large payload");
        assertArrayEquals(large, outputStream.toByteArray(), "All bytes of the large payload must be present unchanged");
    }

    @Test
    void writeBytes_afterClose_throwsIOException() throws IOException {
        // close the stream first
        outputStream.close();
        assertThrows(IOException.class, () -> outputStream.writeBytes(new byte[] { 0x5A }), "Writing after close should propagate IOException");
    }

    @Test
    void writeBytes_multipleLargeWrites_accumulateCorrectly() {
        byte[] first = new byte[2048];
        Arrays.fill(first, (byte) 0x01);
        byte[] second = new byte[4096];
        Arrays.fill(second, (byte) 0x02);
        // when
        outputStream.writeBytes(first);
        outputStream.writeBytes(second);
        // then
        assertEquals(6144, outputStream.size(), "Total size must be the sum of both large writes");
        byte[] result = outputStream.toByteArray();
        // verify first part
        for (int i = 0; i < first.length; i++) {
            assertEquals((byte) 0x01, result[i], "Byte at position " + i + " should be 0x01");
        }
        // verify second part
        for (int i = first.length; i < result.length; i++) {
            assertEquals((byte) 0x02, result[i], "Byte at position " + i + " should be 0x02");
        }
    }

    @Test
    void writeBytes_signedByteValues_areStoredUnchanged() {
        byte[] signed = new byte[] { // 0x80
        (byte) -128, // 0xFF
        (byte) -1, // 0x00
        (byte) 0, // 0x7F
        (byte) 127 };
        // when
        outputStream.writeBytes(signed);
        // then
        assertEquals(4, outputStream.size(), "Size must equal number of signed bytes written");
        assertArrayEquals(signed, outputStream.toByteArray(), "Internal buffer must contain the exact two‑complement representation");
        assertEquals("0x80,0xFF,0x00,0x7F", toHexString(outputStream.toByteArray()), "Hex view of the buffer should match expected unsigned representation");
    }

    @Test
    void writeBytes_repeatedResetAndWrite_behavesLikeFreshInstanceEachTime() {
        // first write
        outputStream.writeBytes(new byte[] { 0x0A, 0x0B });
        // first reset
        outputStream.reset();
        // second write
        outputStream.writeBytes(new byte[] { 0x0C });
        // second reset
        outputStream.reset();
        // final write
        byte[] finalData = new byte[] { 0x0D, 0x0E };
        outputStream.writeBytes(finalData);
        // then
        assertEquals(2, outputStream.size(), "Only the bytes from the final write after the last reset should remain");
        assertArrayEquals(finalData, outputStream.toByteArray(), "Buffer must contain exactly the final bytes");
    }

    @Test
    void writeBytes_afterToByteArray_continuesAppending() {
        // write first byte
        outputStream.writeBytes(new byte[] { 0x55 });
        // invoke toByteArray – result is ignored
        byte[] ignored = outputStream.toByteArray();
        assertNotNull(ignored, "toByteArray should return a non‑null array");
        // write second byte
        outputStream.writeBytes(new byte[] { 0x66 });
        // then
        byte[] expected = new byte[] { 0x55, 0x66 };
        assertEquals(2, outputStream.size(), "Size after two writes (with an intermediate toByteArray) must be 2");
        assertArrayEquals(expected, outputStream.toByteArray(), "Buffer must contain both bytes in order");
    }

    @Test
    void writeBytes_multipleSequentialSmallWrites_concatenateCorrectly() {
        byte[] first = new byte[] { 0x0A };
        byte[] second = new byte[] { 0x0B, 0x0C };
        // when
        outputStream.writeBytes(first);
        outputStream.writeBytes(second);
        // then
        byte[] expected = new byte[] { 0x0A, 0x0B, 0x0C };
        assertEquals(3, outputStream.size(), "Total size must be the sum of both small writes");
        assertArrayEquals(expected, outputStream.toByteArray(), "Buffer must contain concatenated bytes in call order");
    }
}
