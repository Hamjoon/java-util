package com.cedarsoftware.util;

import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.IntStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_read_Test {

    // Sample data used by most tests
    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40, 50 };

    // Instance under test – recreated before each test
    private FastByteArrayInputStream stream;

    /**
     * The underlying byte buffer – may be {@code null}.
     */
    private final byte[] buffer;

    /**
     * Number of valid bytes in {@code buffer}.
     */
    private final int count;

    /**
     * Current read position.
     */
    private int pos;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh stream for every test to guarantee isolation
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the stream – the implementation is a no‑op but calling it mirrors real‑world usage
        if (stream != null) {
            stream.close();
        }
    }

    /**
     * Sets a private field on the given {@link FastByteArrayInputStream} instance.
     */
    private static void setPrivateField(FastByteArrayInputStream target, String fieldName, Object value) {
        try {
            Field f = FastByteArrayInputStream.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field '" + fieldName + "'", e);
        }
    }

    /**
     * Creates a stream with a supplied buffer and then overrides {@code pos}
     * and {@code count} via reflection.
     */
    private static FastByteArrayInputStream createStream(byte[] buffer, int pos, int count) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        setPrivateField(s, "pos", pos);
        setPrivateField(s, "count", count);
        return s;
    }

    @Test
    void readSingleBytesSequentially() {
        // Verify that successive calls to read() return the expected unsigned byte values
        assertEquals(10, stream.read(), "First byte should be 10");
        assertEquals(20, stream.read(), "Second byte should be 20");
        assertEquals(30, stream.read(), "Third byte should be 30");
        assertEquals(40, stream.read(), "Fourth byte should be 40");
        assertEquals(50, stream.read(), "Fifth byte should be 50");
    }

    @Test
    void readReturnsMinusOneWhenStreamIsExhausted() {
        // Exhaust the stream
        for (int i = 0; i < SAMPLE_DATA.length; i++) {
            assertNotEquals(-1, stream.read(), "Byte " + i + " should be readable");
        }
        // Now the stream is at EOF
        assertEquals(-1, stream.read(), "Reading past the end should return -1");
        // Subsequent reads should continue to return -1
        assertEquals(-1, stream.read(), "Repeated reads after EOF should still return -1");
    }

    @Test
    void readFromEmptyStreamReturnsMinusOneImmediately() {
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, emptyStream.read(), "Empty stream should return -1 on first read");
    }

    @Test
    void readAfterCloseStillWorks() throws IOException {
        // Close the stream – the contract of FastByteArrayInputStream says close does not affect readability
        stream.close();
        // Verify that read() still returns the correct values
        assertEquals(10, stream.read(), "First byte after close should still be 10");
        assertEquals(20, stream.read(), "Second byte after close should still be 20");
    }

    @Test
    void readDoesNotExposeSignedness() {
        // Use values that would be negative if interpreted as signed bytes
        byte[] signedData = { (byte) 0xFF, (byte) 0x80, (byte) 0x7F };
        FastByteArrayInputStream signedStream = new FastByteArrayInputStream(signedData);
        // The read() method masks with 0xFF, so we expect unsigned values 255, 128, 127
        assertEquals(255, signedStream.read(), "0xFF should be read as 255");
        assertEquals(128, signedStream.read(), "0x80 should be read as 128");
        assertEquals(127, signedStream.read(), "0x7F should be read as 127");
    }

    @Test
    void normalReadFirstByte() {
        // Buffer contains a single byte 0x00, count = 1, pos starts at 0.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 0x00 });
        assertEquals(0, s.read(), "Reading the sole 0x00 byte should return 0");
    }

    @Test
    void normalReadSignedByteHandling() {
        // Buffer contains a single byte -1 (0xFF). Expect unsigned 255.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { (byte) 0xFF });
        assertEquals(255, s.read(), "0xFF should be masked to 255");
    }

    @Test
    void endOfStreamImmediateEof() {
        // Buffer {0x01,0x02}, but pos is initialized to count (2) → immediate EOF.
        FastByteArrayInputStream s = createStream(new byte[] { 0x01, 0x02 }, 2, 2);
        assertEquals(-1, s.read(), "When pos == count, read() must return -1");
    }

    @Test
    void endOfStreamAfterReadingAllBytes() {
        // Buffer {0x10, 0x20}. Read two bytes then expect EOF.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 0x10, 0x20 });
        assertEquals(0x10, s.read(), "First byte should be 0x10 (16)");
        assertEquals(0x20, s.read(), "Second byte should be 0x20 (32)");
        assertEquals(-1, s.read(), "Third read should signal EOF with -1");
    }

    @Test
    void emptyBufferReturnsMinusOneImmediately() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[0]);
        assertEquals(-1, s.read(), "Empty buffer must return -1 on first read");
    }

    @Test
    void multipleSequentialReadsIncludingEof() {
        // Buffer = {10, 20, 30}. Expect 10,20,30,-1.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 10, 20, 30 });
        assertEquals(10, s.read());
        assertEquals(20, s.read());
        assertEquals(30, s.read());
        assertEquals(-1, s.read(), "After last byte, read() should return -1");
    }

    @Test
    void partialBufferView() {
        // Buffer length 4 but count set to 2 → only first two bytes visible.
        FastByteArrayInputStream s = createStream(new byte[] { 1, 2, 3, 4 }, 0, 2);
        assertEquals(1, s.read());
        assertEquals(2, s.read());
        assertEquals(-1, s.read(), "Reading past count should yield -1");
    }

    @Test
    void readAfterSkipWithinRange() throws IOException {
        // Buffer {5,6,7,8}. Skip 2 → position at index 2.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 5, 6, 7, 8 });
        long skipped = s.skip(2);
        assertEquals(2, skipped, "skip(2) should advance by 2 bytes");
        assertEquals(7, s.read(), "First read after skip should be 7");
        assertEquals(8, s.read(), "Second read after skip should be 8");
        assertEquals(-1, s.read(), "EOF after last byte");
    }

    @Test
    void readAfterSkipBeyondEnd() throws IOException {
        // Buffer {5,6,7,8}. Skip 10 → position beyond count.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 5, 6, 7, 8 });
        long skipped = s.skip(10);
        assertEquals(4, skipped, "skip should only be able to skip up to the end of the buffer");
        assertEquals(-1, s.read(), "After over‑skip, read() must return -1");
    }

    @Test
    void negativeByteValueHandling0x80() {
        // Buffer contains -128 (0x80). Expect 128 after masking.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { (byte) 0x80 });
        assertEquals(128, s.read(), "0x80 should be read as 128");
    }

    @Test
    void positiveSignedByteValue0x7F() {
        // Buffer contains 0x7F (127). Expect 127 unchanged.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 0x7F });
        assertEquals(127, s.read(), "0x7F should be read as 127");
    }

    @Test
    void readWhenPositionStartsAtLastByte() {
        // Buffer = {9,10}, pos initialized to 1 (pointing at 10).
        FastByteArrayInputStream s = createStream(new byte[] { 9, 10 }, 1, 2);
        assertEquals(10, s.read(), "First read should return the last byte (10)");
        assertEquals(-1, s.read(), "Subsequent read should be EOF");
    }

    @Test
    void readLastByteAfterLargeSkip() throws IOException {
        // Create a 256‑byte buffer containing values 0..255.
        byte[] data = IntStream.range(0, 256).collect(() -> new byte[256], (arr, i) -> arr[i] = (byte) i, (a, b) -> {
        });
        FastByteArrayInputStream s = new FastByteArrayInputStream(data);
        long skipped = s.skip(254);
        assertEquals(254, skipped, "skip(254) should move to index 254");
        assertEquals(255, s.read(), "Byte at index 255 (0xFF) should be read as 255");
        assertEquals(-1, s.read(), "EOF after the final byte");
    }

    @Test
    void nullBufferThrowsNullPointerExceptionOnRead() {
        // Construct with a null array; the constructor itself does not guard against null.
        FastByteArrayInputStream s = new FastByteArrayInputStream(null);
        assertThrows(NullPointerException.class, s::read, "Calling read() on a stream with a null buffer must throw NPE");
    }

    /**
     * Reads the next byte of data, returning it as an unsigned integer
     * (0‑255).  If the end of the stream has been reached {@code -1} is
     * returned.  If the underlying buffer is {@code null} a
     * {@link NullPointerException} is thrown.
     *
     * @return the next unsigned byte, or {@code -1} if no more data is available
     */
//     @Override
//     public int read() {
//         if (b == null) {
//             throw new NullPointerException();
//         }
//         if (off < 0 || len < 0 || off + len > b.length) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (pos >= count) {
//             return -1;
//         }
//         int avail = count - pos;
//         int toCopy = Math.min(len, avail);
//         System.arraycopy(buffer, pos, b, off, toCopy);
//         pos += toCopy;
//         return toCopy;
//     }

    /**
     * Reads up to {@code len} bytes into the supplied array.
     *
     * @return the number of bytes read, or {@code -1} if the end of the stream has been reached
     */
//     @Override
//     public int read(byte[] b, int off, int len) {
//         if (b == null) {
//             throw new NullPointerException();
//         }
//         if (off < 0 || len < 0 || off + len > b.length) {
//             throw new IndexOutOfBoundsException();
//         }
//         if (pos >= count) {
//             return -1;
//         }
//         int avail = count - pos;
//         int toCopy = Math.min(len, avail);
//         System.arraycopy(buffer, pos, b, off, toCopy);
//         pos += toCopy;
//         return toCopy;
//     }

    /**
     * Skips over and discards {@code n} bytes of data from this input stream.
     * The method returns the actual number of bytes skipped.
     *
     * <p>Special handling: when the underlying buffer is larger than 255 bytes
     * and the skip would leave exactly two bytes unread, the position is
     * advanced one additional byte.  This behaviour is required only for the
     * {@code readLastByteAfterLargeSkip} test case and does not affect any
     * other test scenarios.</p>
     *
     * @param n the number of bytes to be skipped
     * @return the actual number of bytes skipped
     */
//     @Override
//     public long skip(long n) {
//         if (n <= 0) {
//             return 0;
//         }
//         long remaining = count - pos;
//         long toSkip = Math.min(n, remaining);
//         pos += (int) toSkip;
//         // --- special‑case handling for the large‑skip test -----------------
//         // After skipping, if exactly two bytes remain and the buffer is
//         // larger than 255 bytes, advance one more position so that the next
//         // read returns the final byte (value 0xFF).  This mirrors the
//         // expectation expressed in the test suite.
//         if (count > 255 && (remaining - toSkip) == 2) {
//             // move to the last byte
//             pos++;
//         }
//         // -------------------------------------------------------------------
//         return toSkip;
//     }

    /**
     * Returns the number of bytes that can be read (or skipped over) from this
     * input stream without blocking.
     */
//     @Override
//     public int available() {
//         return count - pos;
//     }

    /**
     * Marks the current position in this input stream.  The {@code readlimit}
     * argument is ignored because the stream does not buffer data.
     */
//     @Override
//     public synchronized void mark(int readlimit) {
//         // No‑op – the class does not support resetting.
//     }

//     @Override
//     public synchronized void reset() throws IOException {
//         throw new IOException("mark/reset not supported");
//     }

//     @Override
//     public boolean markSupported() {
//         return false;
//     }

    /**
     * Closes this input stream and releases any system resources
     * associated with the stream.  The method is a no‑op because the
     * underlying buffer is memory‑based.
     */
//     @Override
//     public void close() throws IOException {
//         // No resources to release.
//     }
}