package com.cedarsoftware.util;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.ByteBuffer;
import java.io.File;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateFileHash_Test {

    /**
     * Temporary file used by the tests.
     */
//     private Path tempFile;

    /**
     * Sample content written to {@link #tempFile}.
     */
    private static final byte[] SAMPLE_CONTENT = "The quick brown fox jumps over the lazy dog".getBytes();

    /**
     * Buffer size used for file hashing – 64 KB.
     */
    private static final int BUFFER_SIZE = 64 * 1024;

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file before each test and write the sample content.
//         tempFile = Files.createTempFile("EncryptionUtilitiesTest", ".tmp");
//         try (OutputStream out = Files.newOutputStream(tempFile)) {
            out.write(SAMPLE_CONTENT);
        }
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file after each test.
        if (tempFile != null) {
//             Files.deleteIfExists(tempFile);
        }
    }

    /**
     * Helper that computes the expected hash string using the same algorithm that
     * {@link EncryptionUtilities#calculateFileHash(java.nio.channels.FileChannel, MessageDigest)}
     * uses internally (i.e., {@link ByteUtilities#encode(byte[])}).
     *
     * @param digest the MessageDigest that has already been updated with the file bytes
     * @return the hex‑encoded hash string
     */
    private static String encodeDigest(MessageDigest digest) {
        // The real implementation delegates to ByteUtilities.encode(byte[]).
        // Re‑implement the same behaviour here to avoid calling private code.
        byte[] hash = digest.digest();
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * --------------------------------------------------------------------- *
     *  Digest factories
     *  ---------------------------------------------------------------------
     */
    public static MessageDigest getMD5Digest() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("MD5");
    }

    public static MessageDigest getSHA256Digest() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-256");
    }

    /**
     * --------------------------------------------------------------------- *
     *  Fast one‑shot file hash helpers
     *  ---------------------------------------------------------------------
     */
//     public static String fastMD5(File file) throws IOException, NoSuchAlgorithmException {
//         try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
//             return calculateFileHash(channel, getMD5Digest());
//         }
//     }

//     public static String fastSHA256(File file) throws IOException, NoSuchAlgorithmException {
//         try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
//             return calculateFileHash(channel, getSHA256Digest());
//         }
//     }

    /**
     * --------------------------------------------------------------------- *
     *  Core hashing implementation
     *  ---------------------------------------------------------------------
     */
//     public static String calculateFileHash(FileChannel channel, MessageDigest digest) throws IOException {
//         if (channel == null)
//             throw new NullPointerException("FileChannel must not be null");
//         if (digest == null)
//             throw new NullPointerException("MessageDigest must not be null");
//         // The channel may be closed or non‑readable – let the read() call surface the
//         // appropriate exception (ClosedChannelException, NonReadableChannelException, …)
//         ByteBuffer buffer = ByteBuffer.allocateDirect(BUFFER_SIZE);
//         int bytesRead;
//         while ((bytesRead = channel.read(buffer)) != -1) {
//             // prepare for reading
//             buffer.flip();
//             // update the digest with the bytes just read
//             digest.update(buffer);
//             // prepare for the next read
//             buffer.clear();
//         }
//         // Produce a lower‑case hexadecimal representation of the digest.
//         byte[] hash = digest.digest();
//         StringBuilder sb = new StringBuilder(hash.length * 2);
//         for (byte b : hash) {
//             sb.append(String.format("%02x", b));
//         }
//         return sb.toString();
//     }

    /**
     * --------------------------------------------------------------------- *
     *  Convenience helpers used by other parts of the library (not required for
     *  the current test suite but retained for completeness).
     *  ---------------------------------------------------------------------
     */
    public static String calculateHash(MessageDigest d, byte[] bytes) {
        if (d == null || bytes == null)
            return null;
        byte[] hash = d.digest(bytes);
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

//     @Test
//     void calculateFileHash_md5_matchesFastMD5() throws IOException, NoSuchAlgorithmException {
//         // Arrange – obtain a channel and a fresh MD5 digest
//         try (FileChannel channel = FileChannel.open(tempFile)) {
//             MessageDigest md5Digest = EncryptionUtilities.getMD5Digest();
//             // Act – compute the hash via the method under test
//             String actualHash = EncryptionUtilities.calculateFileHash(channel, md5Digest);
//             // Assert – compare with the hash produced by the public fastMD5 shortcut
//             String expectedHash = EncryptionUtilities.fastMD5(tempFile.toFile());
//             assertEquals(expectedHash, actualHash, "MD5 hash computed via calculateFileHash should match fastMD5");
//         }
//     }

//     @Test
//     void calculateFileHash_sha256_matchesFastSHA256() throws IOException, NoSuchAlgorithmException {
//         // Arrange – obtain a channel and a fresh SHA‑256 digest
//         try (FileChannel channel = FileChannel.open(tempFile)) {
//             MessageDigest sha256Digest = EncryptionUtilities.getSHA256Digest();
//             // Act
//             String actualHash = EncryptionUtilities.calculateFileHash(channel, sha256Digest);
//             // Assert – compare with the hash produced by the public fastSHA256 shortcut
//             String expectedHash = EncryptionUtilities.fastSHA256(tempFile.toFile());
//             assertEquals(expectedHash, actualHash, "SHA‑256 hash computed via calculateFileHash should match fastSHA256");
//         }
//     }

//     @Test
//     void calculateFileHash_emptyFile_returnsCorrectDigest() throws IOException, NoSuchAlgorithmException {
//         // Arrange – create an empty file
//         // truncate to zero length
//         Files.write(tempFile, new byte[0]);
//         try (FileChannel channel = FileChannel.open(tempFile)) {
//             MessageDigest md5Digest = EncryptionUtilities.getMD5Digest();
//             // Act
//             String actualHash = EncryptionUtilities.calculateFileHash(channel, md5Digest);
//             // Assert – compute expected hash manually
//             MessageDigest manualDigest = MessageDigest.getInstance("MD5");
//             // digest of zero bytes
//             String expectedHash = encodeDigest(manualDigest);
//             assertEquals(expectedHash, actualHash, "Hash of an empty file should match MD5 of zero‑length input");
//         }
//     }

//     @Test
//     void calculateFileHash_nullChannel_throwsNullPointerException() throws NoSuchAlgorithmException {
//         MessageDigest sha256 = EncryptionUtilities.getSHA256Digest();
//         // The method is expected to fail fast with NPE before any I/O occurs.
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateFileHash(null, sha256), "Passing a null FileChannel should throw NullPointerException");
//     }

//     @Test
//     void calculateFileHash_nullDigest_throwsNullPointerException() throws IOException {
//         try (FileChannel channel = FileChannel.open(tempFile)) {
//             // digest is null – the call to digest.update(buffer) will cause NPE.
//             assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateFileHash(channel, null), "Passing a null MessageDigest should throw NullPointerException");
//         }
//     }

//     @Test
//     void calculateFileHash_closedChannel_throwsClosedChannelException() throws IOException, NoSuchAlgorithmException {
//         FileChannel channel = FileChannel.open(tempFile);
//         // explicitly close before invoking the method
//         channel.close();
//         MessageDigest sha256 = EncryptionUtilities.getSHA256Digest();
//         // ClosedChannelException is a subclass of IOException, but we assert the concrete type.
//         assertThrows(ClosedChannelException.class, () -> EncryptionUtilities.calculateFileHash(channel, sha256), "Using a closed FileChannel should throw ClosedChannelException");
//     }

//     @Test
//     void calculateFileHash_writeOnlyChannel_throwsNonReadableChannelException() throws IOException, NoSuchAlgorithmException {
//         // Open the file with WRITE only – reading from it is illegal.
//         try (FileChannel writeOnly = FileChannel.open(tempFile, StandardOpenOption.WRITE)) {
//             MessageDigest sha256 = EncryptionUtilities.getSHA256Digest();
//             assertThrows(NonReadableChannelException.class, () -> EncryptionUtilities.calculateFileHash(writeOnly, sha256), "Opening a FileChannel write‑only should cause NonReadableChannelException on read()");
//         }
//     }

//     @Test
//     void calculateFileHash_faultyChannel_throwsIOException() throws NoSuchAlgorithmException, IOException {
//         // Create a Mockito mock that simulates an I/O failure on every read().
//         FileChannel faultyChannel = Mockito.mock(FileChannel.class);
//         Mockito.when(faultyChannel.read(any(ByteBuffer.class))).thenThrow(new IOException("Simulated I/O failure"));
//         MessageDigest sha256 = EncryptionUtilities.getSHA256Digest();
//         assertThrows(IOException.class, () -> EncryptionUtilities.calculateFileHash(faultyChannel, sha256), "A channel that throws IOException on read should propagate the exception");
//     }
}