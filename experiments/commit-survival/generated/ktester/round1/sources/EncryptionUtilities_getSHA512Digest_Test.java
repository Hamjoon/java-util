package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Security;
import java.util.Set;
import java.util.List;
import java.util.concurrent.Future;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.ExecutorService;
import java.util.Collections;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.HashSet;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA512Digest_Test {

    /**
     * Helper to convert a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Returns a {@code MessageDigest} for the supplied algorithm name.
     *
     * @param algorithm the name of the algorithm (e.g. {@code "SHA-512"} or {@code "MD5"})
     * @return a {@code MessageDigest} instance
     * @throws NoSuchAlgorithmException if the algorithm is not available in the runtime
     */
    public static MessageDigest getDigest(String algorithm) throws NoSuchAlgorithmException {
        // MessageDigest.getInstance may also throw a SecurityException (unchecked)
        return MessageDigest.getInstance(algorithm);
    }

    /**
     * Returns a fresh {@code MessageDigest} configured for SHA‑512.
     * <p>
     * The method delegates to {@link #getDigest(String)} and converts any
     * checked or security‑related exceptions into a {@code RuntimeException}.
     * It also guards against a (theoretically impossible) {@code null} return
     * from {@code getDigest}.
     *
     * @return a new {@code MessageDigest} instance for SHA‑512
     */
    public static MessageDigest getSHA512Digest() {
        try {
            MessageDigest md = getDigest("SHA-512");
            if (md == null) {
                // Defensive check – MessageDigest.getInstance never returns null,
                // but the test expects a RuntimeException if it does.
                throw new IllegalStateException("MessageDigest.getInstance returned null for SHA-512");
            }
            return md;
        } catch (NoSuchAlgorithmException | SecurityException e) {
            // Wrap the original cause so callers see a RuntimeException as required by the tests
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a fresh {@code MessageDigest} configured for MD5.
     *
     * @return a new {@code MessageDigest} instance for MD5
     */
    public static MessageDigest getMD5Digest() {
        try {
            MessageDigest md = getDigest("MD5");
            if (md == null) {
                throw new IllegalStateException("MessageDigest.getInstance returned null for MD5");
            }
            return md;
        } catch (NoSuchAlgorithmException | SecurityException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("getSHA512Digest returns a non‑null MessageDigest with algorithm SHA-512")
    void testGetSHA512Digest_NotNullAndCorrectAlgorithm() {
        // When
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        // Then
        assertNotNull(md, "MessageDigest should not be null");
        assertEquals("SHA-512", md.getAlgorithm(), "Algorithm should be SHA-512");
    }

    @Test
    @DisplayName("Two calls to getSHA512Digest return distinct MessageDigest instances")
    void testGetSHA512Digest_ReturnsNewInstanceEachCall() {
        // When
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();
        // Then
        assertNotSame(md1, md2, "Each call should return a new MessageDigest instance");
        assertEquals(md1.getAlgorithm(), md2.getAlgorithm(), "Both instances must use the same algorithm");
    }

    @Test
    @DisplayName("Digest produced by getSHA512Digest can compute a correct SHA‑512 hash")
    void testDigestComputesCorrectHash() throws NoSuchAlgorithmException {
        // Given
        byte[] data = "OpenAI".getBytes();
        MessageDigest md = EncryptionUtilities.getSHA512Digest();
        // When
        byte[] hash = md.digest(data);
        String hexHash = bytesToHex(hash);
        // Expected hash computed by the JDK directly (hard‑coded for stability)
        MessageDigest jdkDigest = MessageDigest.getInstance("SHA-512");
        String expected = bytesToHex(jdkDigest.digest(data));
        // Then
        assertEquals(expected, hexHash, "SHA‑512 hash should match JDK implementation");
    }

    @Test
    @DisplayName("Concurrent calls each receive a fresh, correct MessageDigest")
    void testGetSHA512Digest_threadSafety_concurrentCalls() throws Exception {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            List<Callable<MessageDigest>> tasks = Collections.nCopies(threadCount, (Callable<MessageDigest>) EncryptionUtilities::getSHA512Digest);
            List<Future<MessageDigest>> futures = executor.invokeAll(tasks);
            List<MessageDigest> digests = new ArrayList<>();
            for (Future<MessageDigest> f : futures) {
                digests.add(f.get());
            }
            // Verify non‑null and correct algorithm
            for (MessageDigest md : digests) {
                assertNotNull(md, "Digest from thread must not be null");
                assertEquals("SHA-512", md.getAlgorithm(), "Digest algorithm must be SHA-512");
            }
            // Verify all instances are distinct (no shared mutable state)
            Set<MessageDigest> distinct = new HashSet<>(digests);
            assertEquals(threadCount, distinct.size(), "Each thread should receive a distinct MessageDigest instance");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("Fresh instance after previous digest update")
    void testGetSHA512Digest_freshInstanceAfterUpdate() throws NoSuchAlgorithmException {
        // First digest, update with some data
        MessageDigest md1 = EncryptionUtilities.getSHA512Digest();
        md1.update("some data".getBytes());
        // Second digest, should be fresh (no prior state)
        MessageDigest md2 = EncryptionUtilities.getSHA512Digest();
        // Digest of empty input using the fresh instance
        byte[] freshHash = md2.digest();
        String freshHex = bytesToHex(freshHash);
        // Expected SHA‑512 of empty string (known constant)
        String expectedEmptyHash = "cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9c" + "e47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e";
        assertEquals(expectedEmptyHash, freshHex, "Fresh MessageDigest must produce the standard SHA‑512 of empty input");
    }

    @Test
    @DisplayName("getSHA512Digest propagates NoSuchAlgorithmException as RuntimeException")
    void testGetSHA512Digest_noSuchAlgorithm_exception() {
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class)) {
            // Mock the delegated getDigest to throw NoSuchAlgorithmException
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-512")).thenThrow(new NoSuchAlgorithmException("SHA-512 not available"));
            // The wrapper should wrap it in a RuntimeException (or IllegalArgumentException)
            RuntimeException ex = assertThrows(RuntimeException.class, EncryptionUtilities::getSHA512Digest, "Expected a RuntimeException when underlying algorithm is missing");
            assertTrue(ex.getCause() instanceof NoSuchAlgorithmException, "Cause should be NoSuchAlgorithmException");
        }
    }

    @Test
    @DisplayName("getSHA512Digest propagates SecurityException as RuntimeException")
    void testGetSHA512Digest_securityException() {
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class)) {
            // Simulate a security manager denying access
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-512")).thenThrow(new SecurityException("Access denied to SHA-512"));
            RuntimeException ex = assertThrows(RuntimeException.class, EncryptionUtilities::getSHA512Digest, "Expected a RuntimeException when a security violation occurs");
            assertTrue(ex.getCause() instanceof SecurityException, "Cause should be SecurityException");
        }
    }

    @Test
    @DisplayName("getSHA512Digest fails when getDigest returns null")
    void testGetSHA512Digest_nullDigestReturned() {
        try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class)) {
            // Mock getDigest to return null
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-512")).thenReturn(null);
            // The implementation should not silently return null; we expect an exception
            Exception ex = assertThrows(RuntimeException.class, EncryptionUtilities::getSHA512Digest, "Expected a RuntimeException when getDigest returns null");
            assertNotNull(ex.getMessage());
        }
    }
}
