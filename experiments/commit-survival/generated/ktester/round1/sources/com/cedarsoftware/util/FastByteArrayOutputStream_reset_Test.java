package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_reset_Test {

    /**
     * Instance created before each test.
     */
    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to guarantee isolation.
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the garbage collector
        // and makes the intent clear.
        outputStream = null;
    }

    @Test
    @DisplayName("reset() clears the buffer after a single byte write")
    void resetAfterSingleByte() {
        // given: a stream with one byte written
        // 'A'
        outputStream.write(65);
        assertEquals(1, outputStream.size(), "Pre‑condition: size should be 1 after writing a byte");
        // when: reset is invoked
        outputStream.reset();
        // then: the stream reports an empty state
        assertEquals(0, outputStream.size(), "After reset the size must be 0");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "After reset the underlying buffer must be empty");
    }

    @Test
    @DisplayName("reset() clears the buffer after multiple writes")
    void resetAfterMultipleWrites()throws Exception {
        // given: a stream with several bytes written
        byte[] data = "Hello World".getBytes();
        outputStream.write(data);
        assertEquals(data.length, outputStream.size(), "Pre‑condition: size should match written data length");
        // when: reset is called
        outputStream.reset();
        // then: the stream is empty again
        assertEquals(0, outputStream.size(), "Size must be 0 after reset");
        assertArrayEquals(new byte[0], outputStream.toByteArray(), "Buffer must be empty after reset");
    }

    @Test
    @DisplayName("reset() can be called repeatedly without side effects")
    void repeatedResets() {
        // given: a fresh stream
        assertEquals(0, outputStream.size());
        // when/then: call reset multiple times
        // first call – no data yet
        outputStream.reset();
        assertEquals(0, outputStream.size());
        outputStream.write(1);
        outputStream.write(2);
        assertEquals(2, outputStream.size());
        // second call – after data
        outputStream.reset();
        assertEquals(0, outputStream.size());
        // third call – already empty
        outputStream.reset();
        assertEquals(0, outputStream.size());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("Write 5 bytes, reset, verify empty state")
    void resetAfterFiveBytes()throws Exception {
        byte[] five = { 1, 2, 3, 4, 5 };
        outputStream.write(five);
        assertEquals(5, outputStream.size(), "Pre‑condition: size should be 5");
        outputStream.reset();
        assertEquals(0, outputStream.size(), "After reset size must be 0");
        assertEquals(0, outputStream.toByteArray().length, "Buffer length after reset must be 0");
        assertEquals("", outputStream.toString(), "toString() after reset must be empty");
    }

    @Test
    @DisplayName("Reset on a newly created stream leaves it empty")
    void resetOnNewStream() {
        // No prior writes
        outputStream.reset();
        assertEquals(0, outputStream.size());
        assertEquals(0, outputStream.toByteArray().length);
        assertEquals("", outputStream.toString());
    }

    @Test
    @DisplayName("Three consecutive resets keep count at zero")
    void threeConsecutiveResets() {
        outputStream.reset();
        outputStream.reset();
        outputStream.reset();
        assertEquals(0, outputStream.size());
        assertEquals(0, outputStream.toByteArray().length);
    }

    @Test
    @DisplayName("Write‑reset‑write new data reflects only the second write")
    void writeResetWriteNewData()throws Exception {
        // first write of 3 bytes
        outputStream.write(new byte[] { 10, 20, 30 });
        assertEquals(3, outputStream.size());
        // reset
        outputStream.reset();
        assertEquals(0, outputStream.size());
        // second write of 4 bytes
        byte[] second = { 10, 20, 30, 40 };
        outputStream.write(second);
        assertEquals(4, outputStream.size());
        assertArrayEquals(second, outputStream.toByteArray(), "Buffer must contain only the second write");
    }

    @Test
    @DisplayName("reset() never throws, even after close or large capacity")
    void resetNeverThrows()throws Exception {
        // Fill the buffer to force an internal expansion
        byte[] big = new byte[2048];
        Arrays.fill(big, (byte) 1);
        outputStream.write(big);
        assertEquals(2048, outputStream.size());
        // Close the stream – according to the API close does not make it unusable
        assertDoesNotThrow(() -> outputStream.close());
        // reset must not throw
        assertDoesNotThrow(() -> outputStream.reset());
        // After reset we should be able to write again
        outputStream.write(new byte[] { 100, 101 });
        assertEquals(2, outputStream.size());
        assertArrayEquals(new byte[] { 100, 101 }, outputStream.toByteArray());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("write(int) then reset clears the stream")
    void resetAfterWriteIntSingleByte() {
        // 'A'
        outputStream.write(65);
        assertEquals(1, outputStream.size());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        assertEquals(0, outputStream.toByteArray().length);
        assertEquals("", outputStream.toString());
    }

    @Test
    @DisplayName("write(int), reset, then write two bytes")
    void resetAfterWriteIntThenTwoWrites() {
        // 'B'
        outputStream.write(66);
        assertEquals(1, outputStream.size());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        // 'B'
        outputStream.write(66);
        // 'C'
        outputStream.write(67);
        assertEquals(2, outputStream.size());
        assertArrayEquals(new byte[] { 66, 67 }, outputStream.toByteArray());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("writeBytes of 10 bytes then reset clears the stream")
    void resetAfterWriteBytesTen() {
        byte[] ten = new byte[10];
        for (int i = 0; i < ten.length; i++) ten[i] = (byte) i;
        outputStream.writeBytes(ten);
        assertEquals(10, outputStream.size());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        assertEquals(0, outputStream.toByteArray().length);
        assertEquals("", outputStream.toString());
    }

    @Test
    @DisplayName("writeBytes, reset, then write a smaller array")
    void resetAfterWriteBytesThenSmaller() {
        byte[] ten = new byte[10];
        Arrays.fill(ten, (byte) 9);
        outputStream.writeBytes(ten);
        assertEquals(10, outputStream.size());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        byte[] three = { 1, 2, 3 };
        outputStream.writeBytes(three);
        assertEquals(3, outputStream.size());
        assertArrayEquals(three, outputStream.toByteArray());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("Large buffer (1024) then reset then small write")
    void resetAfterLargeBufferThenSmallWrite()throws Exception {
        byte[] big = new byte[1024];
        for (int i = 0; i < big.length; i++) big[i] = (byte) (i & 0xFF);
        outputStream.write(big);
        assertEquals(1024, outputStream.size());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        byte[] small = { 9, 8, 7, 6, 5 };
        outputStream.write(small);
        assertEquals(5, outputStream.size());
        assertArrayEquals(small, outputStream.toByteArray());
    }

    @Test
    @DisplayName("Large buffer (2048) then reset, no further writes")
    void resetAfterVeryLargeBufferNoFurtherWrites()throws Exception {
        byte[] huge = new byte[2048];
        Arrays.fill(huge, (byte) 2);
        outputStream.write(huge);
        assertEquals(2048, outputStream.size());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        assertEquals(0, outputStream.toByteArray().length);
        assertEquals("", outputStream.toString());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("Close then reset then write two bytes")
    void resetAfterCloseThenWriteTwoBytes() throws IOException {
        // should not make the stream unusable
        outputStream.close();
        assertDoesNotThrow(() -> outputStream.reset());
        outputStream.write(new byte[] { 100, 101 });
        assertEquals(2, outputStream.size());
        assertArrayEquals(new byte[] { 100, 101 }, outputStream.toByteArray());
    }

    @Test
    @DisplayName("Close, reset, then write a single byte 0xFF")
    void resetAfterCloseThenWriteByteFF() throws IOException {
        outputStream.close();
        assertDoesNotThrow(() -> outputStream.reset());
        outputStream.write(0xFF);
        assertEquals(1, outputStream.size());
        assertArrayEquals(new byte[] { (byte) 0xFF }, outputStream.toByteArray());
    }

    // ----------------------------------------------------------------------
    @Test
    @DisplayName("UTF‑8 Japanese greeting preserved after reset")
    void resetPreservesJapaneseString()throws Exception {
        // 5 characters, 15 UTF‑8 bytes
        String original = "こんにちは";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        assertEquals(15, bytes.length, "Pre‑condition: UTF‑8 byte length must be 15");
        outputStream.write(bytes);
        assertEquals(15, outputStream.size());
        assertEquals(original, outputStream.toString());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        // write the same bytes again
        outputStream.write(bytes);
        assertEquals(15, outputStream.size());
        assertEquals(original, outputStream.toString(), "toString() after reset must reproduce the original Japanese string");
    }

    @Test
    @DisplayName("UTF‑8 emoji string preserved after reset")
    void resetPreservesEmojiString()throws Exception {
        // each emoji 4 bytes, total 8 bytes
        String original = "😀🐍";
        byte[] bytes = original.getBytes(StandardCharsets.UTF_8);
        assertEquals(8, bytes.length, "Pre‑condition: emoji UTF‑8 length must be 8");
        outputStream.write(bytes);
        assertEquals(8, outputStream.size());
        assertEquals(original, outputStream.toString());
        outputStream.reset();
        assertEquals(0, outputStream.size());
        outputStream.write(bytes);
        assertEquals(8, outputStream.size());
        assertEquals(original, outputStream.toString(), "toString() after reset must reproduce the original emoji string");
    }
}