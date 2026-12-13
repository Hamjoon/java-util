package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateFileHash_Test {

    /**
     * Temporary file used by the tests
     */
    private Path tempFile;

    /**
     * Content written to the temporary file
     */
    private byte[] fileContent;

    /**
     * FileChannel opened for each test (closed in @AfterEach)
     */
    private FileChannel channel;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file with deterministic content
        tempFile = Files.createTempFile("encUtilTest", ".bin");
        fileContent = "The quick brown fox jumps over the lazy dog".getBytes();
        Files.write(tempFile, fileContent, StandardOpenOption.WRITE);
        // Open a read‑only channel – this is the exact type used by the production code
        channel = FileChannel.open(tempFile, StandardOpenOption.READ);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the channel is closed before deleting the file
        if (channel != null && channel.isOpen()) {
            channel.close();
        }
        Files.deleteIfExists(tempFile);
    }

    /**
     * Verifies that {@code calculateFileHash} produces the same hash as a direct
     * {@link MessageDigest} calculation on the same byte array.
     */
    @Test
    void calculateFileHash_matchesDirectDigest_SHA256() throws IOException, NoSuchAlgorithmException {
        // Arrange – a fresh SHA‑256 digest
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        // Act – compute the hash via the method under test
        String actualHash = EncryptionUtilities.calculateFileHash(channel, digest);
        // Compute the expected hash using the public convenience method (which uses the same
        // ByteUtilities.encode implementation)
        String expectedHash = EncryptionUtilities.calculateSHA256Hash(fileContent);
        // Assert
        assertEquals(expectedHash, actualHash, "Hash produced by calculateFileHash should match direct SHA‑256 computation");
    }

    /**
     * Same verification but using MD5 to ensure the method works with a different algorithm.
     */
    @Test
    void calculateFileHash_matchesDirectDigest_MD5() throws IOException, NoSuchAlgorithmException {
        // Arrange
        MessageDigest md5Digest = MessageDigest.getInstance("MD5");
        // Act
        String actual = EncryptionUtilities.calculateFileHash(channel, md5Digest);
        // Expected using the public helper
        String expected = EncryptionUtilities.calculateMD5Hash(fileContent);
        // Assert
        assertEquals(expected, actual, "MD5 hash from calculateFileHash must match the helper method");
    }

    /**
     * Edge case: an empty file should produce the hash of an empty byte array.
     */
    @Test
    void calculateFileHash_emptyFile() throws IOException, NoSuchAlgorithmException {
        // Arrange – replace the file with an empty one
        Files.write(tempFile, new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
        // Re‑open the channel to reset its position
        channel.close();
        channel = FileChannel.open(tempFile, StandardOpenOption.READ);
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        // Act
        String actual = EncryptionUtilities.calculateFileHash(channel, sha256);
        // Expected hash of an empty array
        String expected = EncryptionUtilities.calculateSHA256Hash(new byte[0]);
        // Assert
        assertEquals(expected, actual, "Hash of an empty file should match hash of empty byte array");
    }

    @Test
    void calculateFileHash_emptyFile_EOFOnFirstRead() throws Exception {
        // Mock: read() returns -1 immediately (empty file)
        FileChannel mockChannel = mock(FileChannel.class);
        when(mockChannel.read(any(ByteBuffer.class))).thenReturn(-1);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, digest);
        // Expected hash of an empty byte array
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        String expected = ByteUtilities.encode(expectedDigest.digest());
        assertEquals(expected, actual);
    }

    @Test
    void calculateFileHash_singleReadLessThanBuffer() throws Exception {
        // Mock: first read returns 3 bytes ("abc"), then -1
        final byte[] data = "abc".getBytes();
        FileChannel mockChannel = mock(FileChannel.class);
        Answer<Integer> answer = new Answer<Integer>() {

            private int call = 0;

            @Override
            public Integer answer(InvocationOnMock inv) throws Throwable {
                ByteBuffer buf = inv.getArgument(0);
                if (call == 0) {
                    buf.put(data);
                    call++;
                    return data.length;
                }
                return -1;
            }
        };
        when(mockChannel.read(any(ByteBuffer.class))).thenAnswer(answer);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, digest);
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        expectedDigest.update(data);
        String expected = ByteUtilities.encode(expectedDigest.digest());
        assertEquals(expected, actual);
    }

    @Test
    void calculateFileHash_exactBufferSizeRead() throws Exception {
        // 64 KB of zero bytes
        final int BUFFER_SIZE = 64 * 1024;
        final byte[] zeros = new byte[BUFFER_SIZE];
        FileChannel mockChannel = mock(FileChannel.class);
        Answer<Integer> answer = new Answer<Integer>() {

            private int call = 0;

            @Override
            public Integer answer(InvocationOnMock inv) throws Throwable {
                ByteBuffer buf = inv.getArgument(0);
                if (call == 0) {
                    buf.put(zeros);
                    call++;
                    return BUFFER_SIZE;
                }
                return -1;
            }
        };
        when(mockChannel.read(any(ByteBuffer.class))).thenAnswer(answer);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, digest);
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        expectedDigest.update(zeros);
        String expected = ByteUtilities.encode(expectedDigest.digest());
        assertEquals(expected, actual);
    }

    @Test
    void calculateFileHash_multipleReadsNotMultipleOfBuffer() throws Exception {
        // 64 KB of 0x01 followed by 7 KB (7168 bytes) of 0x02
        final int BUFFER_SIZE = 64 * 1024;
        final byte[] firstChunk = new byte[BUFFER_SIZE];
        final byte[] secondChunk = new byte[7168];
        java.util.Arrays.fill(firstChunk, (byte) 0x01);
        java.util.Arrays.fill(secondChunk, (byte) 0x02);
        FileChannel mockChannel = mock(FileChannel.class);
        Answer<Integer> answer = new Answer<Integer>() {

            private int call = 0;

            @Override
            public Integer answer(InvocationOnMock inv) throws Throwable {
                ByteBuffer buf = inv.getArgument(0);
                if (call == 0) {
                    buf.put(firstChunk);
                    call++;
                    return firstChunk.length;
                } else if (call == 1) {
                    buf.put(secondChunk);
                    call++;
                    return secondChunk.length;
                }
                return -1;
            }
        };
        when(mockChannel.read(any(ByteBuffer.class))).thenAnswer(answer);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, digest);
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        expectedDigest.update(firstChunk);
        expectedDigest.update(secondChunk);
        String expected = ByteUtilities.encode(expectedDigest.digest());
        assertEquals(expected, actual);
    }

    @Test
    void calculateFileHash_multipleExactMultipleOfBuffer() throws Exception {
        // 64 KB of 0xAA then 64 KB of 0xBB
        final int BUFFER_SIZE = 64 * 1024;
        final byte[] chunkA = new byte[BUFFER_SIZE];
        final byte[] chunkB = new byte[BUFFER_SIZE];
        java.util.Arrays.fill(chunkA, (byte) 0xAA);
        java.util.Arrays.fill(chunkB, (byte) 0xBB);
        FileChannel mockChannel = mock(FileChannel.class);
        Answer<Integer> answer = new Answer<Integer>() {

            private int call = 0;

            @Override
            public Integer answer(InvocationOnMock inv) throws Throwable {
                ByteBuffer buf = inv.getArgument(0);
                if (call == 0) {
                    buf.put(chunkA);
                    call++;
                    return BUFFER_SIZE;
                } else if (call == 1) {
                    buf.put(chunkB);
                    call++;
                    return BUFFER_SIZE;
                }
                return -1;
            }
        };
        when(mockChannel.read(any(ByteBuffer.class))).thenAnswer(answer);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, digest);
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        expectedDigest.update(chunkA);
        expectedDigest.update(chunkB);
        String expected = ByteUtilities.encode(expectedDigest.digest());
        assertEquals(expected, actual);
    }

    @Test
    void calculateFileHash_readReturnsZeroBeforeEof() throws Exception {
        // First read returns 0, second read returns 10 bytes "0123456789", then -1
        final byte[] tenBytes = "0123456789".getBytes();
        FileChannel mockChannel = mock(FileChannel.class);
        Answer<Integer> answer = new Answer<Integer>() {

            private int call = 0;

            @Override
            public Integer answer(InvocationOnMock inv) throws Throwable {
                ByteBuffer buf = inv.getArgument(0);
                if (call == 0) {
                    // return 0 without writing anything
                    call++;
                    return 0;
                } else if (call == 1) {
                    buf.put(tenBytes);
                    call++;
                    return tenBytes.length;
                }
                return -1;
            }
        };
        when(mockChannel.read(any(ByteBuffer.class))).thenAnswer(answer);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, digest);
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        expectedDigest.update(tenBytes);
        String expected = ByteUtilities.encode(expectedDigest.digest());
        assertEquals(expected, actual);
    }

    @Test
    void calculateFileHash_propagatesIOException() throws Exception {
        FileChannel mockChannel = mock(FileChannel.class);
        when(mockChannel.read(any(ByteBuffer.class))).thenThrow(new IOException("boom"));
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        IOException ex = assertThrows(IOException.class, () -> EncryptionUtilities.calculateFileHash(mockChannel, digest));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void calculateFileHash_nullMessageDigest_throwsNPE() throws Exception {
        FileChannel mockChannel = mock(FileChannel.class);
        // immediate EOF
        when(mockChannel.read(any(ByteBuffer.class))).thenReturn(-1);
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateFileHash(mockChannel, null));
    }

    @Test
    void calculateFileHash_nullFileChannel_throwsNPE() throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateFileHash(null, digest));
    }

    @Test
    void calculateFileHash_messageDigestThrowsOnUpdate() throws Exception {
        // Channel supplies 5 bytes then EOF
        final byte[] data = "hello".getBytes();
        FileChannel mockChannel = mock(FileChannel.class);
        Answer<Integer> answer = new Answer<Integer>() {

            private int call = 0;

            @Override
            public Integer answer(InvocationOnMock inv) throws Throwable {
                ByteBuffer buf = inv.getArgument(0);
                if (call == 0) {
                    buf.put(data);
                    call++;
                    return data.length;
                }
                return -1;
            }
        };
        when(mockChannel.read(any(ByteBuffer.class))).thenAnswer(answer);
        // Mock MessageDigest that throws on update(ByteBuffer)
        MessageDigest mockDigest = mock(MessageDigest.class);
        doThrow(new IllegalStateException("digest broken")).when(mockDigest).update(any(ByteBuffer.class));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.calculateFileHash(mockChannel, mockDigest));
        assertEquals("digest broken", ex.getMessage());
    }
}
