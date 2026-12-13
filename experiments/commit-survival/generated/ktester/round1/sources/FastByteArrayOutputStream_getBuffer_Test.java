package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_getBuffer_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this class.
        stream = null;
    }

    // Example of a MethodSource for future extensions; currently not used.
    static Stream<Arguments> dummySource() {
        return Stream.empty();
    }

    @Test
    void testGetBufferWhenEmpty() {
        // given – a newly created stream (size == 0)
        // when
        byte[] buffer = stream.getBuffer();
        // then
        assertNotNull(buffer, "Returned buffer should never be null");
        assertEquals(0, buffer.length, "Buffer length should be 0 for an empty stream");
    }

    @Test
    void testGetBufferAfterWritingData() {
        // given
        byte[] data = "FastByteArray".getBytes();
        stream.write(data, 0, data.length);
        // when
        byte[] buffer = stream.getBuffer();
        // then
        assertArrayEquals(data, buffer, "Buffer should contain exactly the written bytes");
    }

    @Test
    void testGetBufferReturnsCopyNotReference()throws Exception {
        // given
        byte[] data = "CopyTest".getBytes();
        stream.write(data);
        byte[] firstCopy = stream.getBuffer();
        // Mutate the returned array – this must NOT affect the internal state.
        firstCopy[0] = (byte) '~';
        // when
        byte[] secondCopy = stream.getBuffer();
        // then
        // The second copy must still match the original data, proving that the first
        // array was a defensive copy.
        assertArrayEquals(data, secondCopy, "Subsequent calls to getBuffer must reflect the current internal state, not modifications to previous copies");
        // Also ensure the first copy was indeed altered (sanity check)
        assertNotEquals(data[0], firstCopy[0], "The first returned array should have been modified by the test");
    }

    @Test
    void testGetBufferAfterReset()throws Exception {
        // given
        stream.write("BeforeReset".getBytes());
        // clears internal buffer
        stream.reset();
        // when
        byte[] buffer = stream.getBuffer();
        // then
        assertEquals(0, buffer.length, "Buffer should be empty after reset");
    }

    @Test
    void testSingleByteWrite() {
        // Write a single byte using write(int)
        stream.write(0x7F);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(new byte[] { (byte) 0x7F }, buffer, "Buffer should contain exactly the single written byte 0x7F");
    }

    @Test
    void testWriteZeroLengthArray()throws Exception {
        // Writing an empty array must not change the internal buffer.
        stream.write(new byte[0]);
        byte[] buffer = stream.getBuffer();
        assertEquals(0, buffer.length, "Buffer should remain empty after writing a zero‑length array");
    }

    @Test
    void testWriteByteArrayWithOffsetAndLength() {
        byte[] source = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04 };
        // off = 1, len = 3 -> expect 0x01,0x02,0x03
        stream.write(source, 1, 3);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03 }, buffer, "Buffer should contain the three bytes selected by offset/length");
    }

    @Test
    void testMultipleWritesByteArrayAndInt()throws Exception {
        byte[] first = new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC };
        stream.write(first);
        stream.write(0xDD);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC, (byte) 0xDD }, buffer, "Buffer should contain concatenated bytes from both writes");
    }

    @Test
    void testWriteBeyondInitialCapacityGrowth()throws Exception {
        // Fill a 1024‑byte array with i & 0xFF
        byte[] large = new byte[1024];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        stream.write(large);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(large, buffer, "Buffer must contain all 1024 bytes in the correct order after growth");
    }

    @Test
    void testCloseDoesNotAffectBuffer() throws IOException {
        byte[] data = new byte[] { 0x09, 0x08, 0x07 };
        stream.write(data);
        // should not discard data
        stream.close();
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(data, buffer, "Closing the stream must not clear the internal buffer");
    }

    @Test
    void testWriteNullArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> stream.writeBytes(null), "writeBytes(null) must throw NullPointerException");
        // Ensure the internal state is still empty
        assertEquals(0, stream.getBuffer().length, "Buffer should remain empty after NPE");
    }

    @Test
    void testWriteWithInvalidOffsetThrowsIOOBE() {
        byte[] src = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04 };
        // off == length (5) -> out of bounds
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(src, 5, 1), "Offset equal to array length must throw IndexOutOfBoundsException");
        // len exceeds bounds
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(src, 2, 4), "Length that exceeds array bounds must throw IndexOutOfBoundsException");
        // buffer must stay unchanged
        assertEquals(0, stream.getBuffer().length, "Buffer should remain empty after failed writes");
    }

    @Test
    void testWriteAfterCloseIsAllowed() throws IOException {
        byte[] first = new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC };
        stream.write(first);
        // close should not prevent further writes
        stream.close();
        stream.write(0xDD);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC, (byte) 0xDD }, buffer, "Writes after close must still be accepted");
    }

    @Test
    void testMultipleResetsAndWrites_FirstScenario()throws Exception {
        // Write, reset, then write new data
        stream.write(new byte[] { 0x11, 0x22, 0x33 });
        stream.reset();
        stream.write(new byte[] { 0x55, 0x66 });
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(new byte[] { 0x55, 0x66 }, buffer, "After reset, only data written afterwards should be present");
    }

    @Test
    void testMultipleResetsAndWrites_SecondScenario()throws Exception {
        // Write, reset twice, no further writes
        stream.write(new byte[] { (byte) 0x99 });
        stream.reset();
        // second reset without new data
        stream.reset();
        byte[] buffer = stream.getBuffer();
        assertEquals(0, buffer.length, "Buffer should be empty after two consecutive resets with no new data");
    }

    @Test
    void testDefensiveCopyPersistsAfterSubsequentWrites()throws Exception {
        // Capture buffer, mutate it, then write more data and capture again.
        stream.write(new byte[] { 0x01, 0x02, 0x03 });
        byte[] buffer1 = stream.getBuffer();
        // external mutation
        buffer1[0] = (byte) 0xFF;
        // Write an additional byte
        stream.write(0x04);
        byte[] buffer2 = stream.getBuffer();
        // Verify that internal state reflects the new write and is not affected by the earlier mutation
        assertArrayEquals(new byte[] { 0x01, 0x02, 0x03, 0x04 }, buffer2, "Second buffer must include the newly written byte and ignore external mutation of the first copy");
        // Also ensure the first captured copy still holds the mutated value (sanity)
        assertEquals((byte) 0xFF, buffer1[0], "First captured copy should retain the mutation we performed");
    }

    @Test
    void testZeroLengthWriteWithOffsetDoesNotAffectBuffer() {
        byte[] src = new byte[] { 0x10, 0x20, 0x30, 0x40, 0x50 };
        // len = 0
        stream.write(src, 2, 0);
        assertEquals(0, stream.getBuffer().length, "Zero‑length write with a valid offset must not modify the buffer");
    }

    @Test
    void testLargeWriteCausingMultipleExpansions() {
        // Create a 5000‑byte array with values i & 0xFF
        byte[] large = new byte[5000];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        stream.writeBytes(large);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(large, buffer, "Buffer must contain the full 5000‑byte sequence after multiple growth operations");
    }

    @Test
    void testWriteWithNegativeLengthThrowsIOOBE() {
        byte[] src = new byte[] { 0x01, 0x02, 0x03 };
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(src, 0, -1), "Negative length must cause IndexOutOfBoundsException");
        // Ensure no data was added
        assertEquals(0, stream.getBuffer().length, "Buffer should remain empty after illegal write");
    }
}