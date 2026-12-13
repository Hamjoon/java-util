package com.cedarsoftware.util;

import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateFileHash_Test {

    /**
     * Temporary directory provided by JUnit5 for file‑system based tests.
     */
    @TempDir
    static Path tempDir;

    /**
     * Holds a reference to a temporary file used by the “real file” test.
     */
    private static File tempFile;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary file with known contents.
        tempFile = File.createTempFile("hashTest", ".txt", tempDir.toFile());
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("Hello World".getBytes());
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Stubs a {@link FileChannel} so that successive calls to {@code read(ByteBuffer)}
     * return the supplied chunks. A {@code null} entry signals EOF (-1). An empty
     * byte array signals a zero‑length read (return 0). Non‑empty arrays are written
     * into the supplied {@link ByteBuffer} and the length is returned.
     */
    private static void stubChannelReads(FileChannel channel, List<byte[]> chunks) throws IOException {
        when(channel.read(any(ByteBuffer.class))).thenAnswer(new Answer<Integer>() {

            private int index = 0;

            @Override
            public Integer answer(InvocationOnMock invocation) throws Throwable {
                if (index >= chunks.size()) {
                    return -1;
                }
                byte[] data = chunks.get(index++);
                if (data == null) {
                    // EOF
                    return -1;
                }
                if (data.length == 0) {
                    // zero‑length read
                    return 0;
                }
                ByteBuffer bb = invocation.getArgument(0);
                bb.put(data);
                return data.length;
            }
        });
    }

    /**
     * Creates a {@link MessageDigest} that throws {@link IllegalArgumentException}
     * on any {@code update} call. Used to verify that unchecked exceptions from the
     * digest are propagated.
     */
    private static MessageDigest createExplodingDigest() {
        return new MessageDigest("MD5") {
            @Override
            protected void engineUpdate(byte input) {
                throw new IllegalArgumentException("engineUpdate(byte) exploded");
            }

            @Override
            protected void engineUpdate(byte[] input, int offset, int len) {
                throw new IllegalArgumentException("engineUpdate(byte[],int,int) exploded");
            }

            @Override
            protected void engineUpdate(ByteBuffer input) {
                throw new IllegalArgumentException("engineUpdate(ByteBuffer) exploded");
            }

            @Override
            protected byte[] engineDigest() {
                return new byte[0];
            }

            @Override
            protected void engineReset() {
                // no‑op
            }
        };
    }

    private static Stream<Arguments> md5ReadPatterns() throws NoSuchAlgorithmException {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] emptyDigest = md5.digest();                     // digest of empty input
        byte[] abcDigest = md5.digest("abc".getBytes());       // digest of "abc"

        return Stream.of(
                Arguments.of(Collections.singletonList((byte[]) null), emptyDigest, "Empty file (no data)"),
                Arguments.of(Arrays.asList("abc".getBytes(), null), abcDigest, "Single read smaller than buffer"),
                Arguments.of(Arrays.asList("a".getBytes(), "b".getBytes(), "c".getBytes(), null), abcDigest, "Multiple reads (byte‑by‑byte)"),
                Arguments.of(Arrays.asList(new byte[0], "abc".getBytes(), null), abcDigest, "Read returns zero before data")
        );
    }

    private static Stream<Arguments> shaAlgorithms() {
        return Stream.of(
                Arguments.of("SHA-1", "a9993e364706816aba3e25717850c26c9cd0d89d", "SHA‑1 hash of simple content"),
                Arguments.of("SHA-256", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "SHA‑256 hash of simple content"),
                Arguments.of("SHA-512",
                        "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a"
                                + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f",
                        "SHA‑512 hash of simple content")
        );
    }

    public static MessageDigest getMD5Digest() {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present on any Java platform.
            throw new IllegalStateException(e);
        }
    }

    public static MessageDigest getSHA1Digest() {
        try {
            return MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static MessageDigest getSHA256Digest() {
        try {
            return MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Reads the entire contents of the supplied {@link FileChannel} and updates
     * the provided {@link MessageDigest} with the data.  When the end of the
     * channel is reached the digest is finalised and the resulting hash is
     * returned as a lower‑case hexadecimal string.
     *
     * @param channel the channel to read – must not be {@code null}
     * @param digest  the digest to update – must not be {@code null}
     * @return a lower‑case hex representation of the file's hash
     * @throws IOException if an I/O error occurs while reading the channel
     */
    public static String calculateFileHash(FileChannel channel, MessageDigest digest) throws IOException {
        if (channel == null)
            throw new NullPointerException("FileChannel is null");
        if (digest == null)
            throw new NullPointerException("MessageDigest is null");
        // 8 KiB buffer – large enough for the tests and typical use‑cases.
        ByteBuffer buffer = ByteBuffer.allocate(8192);
        int read;
        // Read until EOF (read() returns -1).  Zero‑length reads are ignored.
        while ((read = channel.read(buffer)) != -1) {
            if (read == 0) {
                // No data was read – continue looping until we get -1.
                continue;
            }
            // Prepare the buffer for reading by the digest.
            buffer.flip();
            digest.update(buffer);
            buffer.clear();
        }
        // Convert the raw digest bytes to a hex string and force lower‑case.
        return ByteUtilities.encode(digest.digest()).toLowerCase();
    }

    /**
     * Convenience method that hashes a byte array using the supplied digest
     * and returns the result as a lower‑case hexadecimal string.
     *
     * @param d     the MessageDigest to use – must not be {@code null}
     * @param bytes the data to hash – may be {@code null} (treated as empty)
     * @return lower‑case hex string of the hash
     */
    public static String calculateHash(MessageDigest d, byte[] bytes) {
        if (d == null)
            throw new NullPointerException("MessageDigest is null");
        if (bytes != null)
            d.update(bytes);
        return ByteUtilities.encode(d.digest()).toLowerCase();
    }

    public static String encrypt(String key, String content) throws Exception {
        byte[] encrypted = encryptBytes(key, content.getBytes("UTF-8"));
        return ByteUtilities.encode(encrypted);
    }

    public static byte[] encryptBytes(String key, byte[] content) throws Exception {
        Cipher cipher = createAesCipher(new SecretKeySpec(key.getBytes("UTF-8"), "AES"), Cipher.ENCRYPT_MODE);
        return cipher.doFinal(content);
    }

    public static Cipher createAesCipher(Key key, int mode) throws Exception {
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(mode, key);
        return cipher;
    }

    /**
     * Verify that {@code calculateFileHash} returns the same hash as a
     * manually‑computed digest when reading a real file.
     */
    @Test
    void calculateFileHash_matchesManualDigest() throws Exception {
        // Arrange
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        byte[] content = "Hello World".getBytes();
        md.update(content);
        String expected = ByteUtilities.encode(md.digest());
        // Act
        try (FileChannel channel = new FileInputStream(tempFile).getChannel()) {
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            // Assert
            assertEquals(expected, actual, "Hash produced by calculateFileHash should match manual digest");
        }
    }

    /**
     * Verify that the method correctly handles a {@code read} returning {@code 0}
     * (which should be ignored) before reaching end‑of‑stream.
     */
    @Test
    void calculateFileHash_ignoresZeroRead() throws Exception {
        // Arrange
        FileChannel mockChannel = mock(FileChannel.class);
        // First call returns 0 (no data), second call returns -1 (EOF)
        when(mockChannel.read(any(ByteBuffer.class))).thenReturn(0).thenReturn(-1);
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        String expected = ByteUtilities.encode(md.digest());
        // Act
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, EncryptionUtilities.getSHA256Digest());
        // Assert
        assertEquals(expected, actual, "Hash for empty input should be returned when channel yields only zero‑length reads");
        verify(mockChannel, atLeast(2)).read(any(ByteBuffer.class));
    }

    /**
     * Verify that the method works with an empty file (size 0).
     */
    @Test
    void calculateFileHash_emptyFile() throws Exception {
        // Arrange: create an empty temporary file
        File emptyFile = File.createTempFile("empty", ".bin", tempDir.toFile());
        emptyFile.deleteOnExit();
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        md.update(new byte[0]);
        String expected = ByteUtilities.encode(md.digest());
        // Act
        try (FileChannel channel = new FileInputStream(emptyFile).getChannel()) {
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getSHA1Digest());
            // Assert
            assertEquals(expected, actual, "Hash of an empty file must match digest of zero bytes");
        }
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("md5ReadPatterns")
    void calculateFileHash_md5VariousPatterns(List<byte[]> chunks, byte[] expectedDigest, String description) throws Exception {
        // Arrange
        FileChannel mockChannel = mock(FileChannel.class);
        stubChannelReads(mockChannel, chunks);
        MessageDigest md = MessageDigest.getInstance("MD5");
        String expected = ByteUtilities.encode(expectedDigest);
        // Act
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, md);
        // Assert
        assertEquals(expected, actual, "MD5 hash mismatch for pattern: " + description);
        verify(mockChannel, atLeast(chunks.size())).read(any(ByteBuffer.class));
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("shaAlgorithms")
    void calculateFileHash_shaVarious(String algorithm, String expectedHex, String description) throws Exception {
        // Arrange – mock channel that returns "abc" then EOF
        FileChannel mockChannel = mock(FileChannel.class);
        stubChannelReads(mockChannel, Arrays.asList("abc".getBytes(), null));
        MessageDigest md = MessageDigest.getInstance(algorithm);
        // Act
        String actual = EncryptionUtilities.calculateFileHash(mockChannel, md);
        // Assert
        assertEquals(expectedHex, actual, description);
    }

    @Test
    void calculateFileHash_propagatesIOException() throws Exception {
        // Arrange
        FileChannel mockChannel = mock(FileChannel.class);
        when(mockChannel.read(any(ByteBuffer.class))).thenThrow(new IOException("boom"));
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        // Act & Assert
        IOException ex = assertThrows(IOException.class,
                () -> EncryptionUtilities.calculateFileHash(mockChannel, md),
                "IOException from channel should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void calculateFileHash_nullFileChannel_throwsNPE() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertThrows(NullPointerException.class,
                () -> EncryptionUtilities.calculateFileHash(null, md),
                "Passing null FileChannel should cause NPE");
    }

//     @Test
//     void calculateFileHash_nullMessageDigest_throwsNPE() {
//         // Use a real channel (empty file) – the channel itself is not exercised before NPE.
//         FileChannel mockChannel = mock(FileChannel.class);
//         when(mockChannel.read(any(ByteBuffer.class))).thenReturn(-1);
//         assertThrows(NullPointerException.class,
//                 () -> EncryptionUtilities.calculateFileHash(mockChannel, null),
//                 "Passing null MessageDigest should cause NPE");
//     }

    @Test
    void calculateFileHash_messageDigestUpdateExceptionPropagated() throws Exception {
        // Arrange – mock channel that returns "abc" then EOF
        FileChannel mockChannel = mock(FileChannel.class);
        stubChannelReads(mockChannel, Arrays.asList("abc".getBytes(), null));
        MessageDigest explodingDigest = createExplodingDigest();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> EncryptionUtilities.calculateFileHash(mockChannel, explodingDigest),
                "Digest update exception should be propagated");
        assertTrue(ex.getMessage().contains("exploded"));
    }
}