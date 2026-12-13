package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.security.MessageDigest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.FileInputStream;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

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
        return Stream.of(// Empty file (no data) – EOF immediately
        Arguments.of(Collections.singletonList((byte[]) null), md5.digest(), "Empty file (no data)"), // Single read smaller than buffer ("abc")
        Arguments.of(Arrays.asList("abc".getBytes(), null), md5.digest("abc".getBytes()), "Single read smaller than buffer"), // Multiple reads byte‑by‑byte ("a","b","c")
        Arguments.of(Arrays.asList("a".getBytes(), "b".getBytes(), "c".getBytes(), null), md5.digest("abc".getBytes()), "Multiple reads (byte‑by‑byte)"), // Zero read before data ("abc")
        Arguments.of(Arrays.asList(new byte[0], "abc".getBytes(), null), md5.digest("abc".getBytes()), "Read returns zero before data"));
    }

    private static Stream<Arguments> shaAlgorithms() {
        return Stream.of(Arguments.of("SHA-1", "a9993e364706816aba3e25717850c26c9cd0d89d", "SHA‑1 hash of simple content"), Arguments.of("SHA-256", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "SHA‑256 hash of simple content"), Arguments.of("SHA-512", "ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a" + "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f", "SHA‑512 hash of simple content"));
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
        IOException ex = assertThrows(IOException.class, () -> EncryptionUtilities.calculateFileHash(mockChannel, md), "IOException from channel should be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void calculateFileHash_nullFileChannel_throwsNPE() throws Exception {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateFileHash(null, md), "Passing null FileChannel should cause NPE");
    }

    @Test
    void calculateFileHash_nullMessageDigest_throwsNPE() throws Exception {
        // Use a real channel (empty file) – the channel itself is not exercised before NPE.
        FileChannel mockChannel = mock(FileChannel.class);
        when(mockChannel.read(any(ByteBuffer.class))).thenReturn(-1);
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateFileHash(mockChannel, null), "Passing null MessageDigest should cause NPE");
    }

    @Test
    void calculateFileHash_messageDigestUpdateExceptionPropagated() throws Exception {
        // Arrange – mock channel that returns "abc" then EOF
        FileChannel mockChannel = mock(FileChannel.class);
        stubChannelReads(mockChannel, Arrays.asList("abc".getBytes(), null));
        MessageDigest explodingDigest = createExplodingDigest();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.calculateFileHash(mockChannel, explodingDigest), "Digest update exception should be propagated");
        assertTrue(ex.getMessage().contains("exploded"));
    }
}
