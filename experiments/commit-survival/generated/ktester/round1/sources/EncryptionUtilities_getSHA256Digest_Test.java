package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA256Digest_Test {

    /**
     * Helper that converts a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }

    private static Stream<Arguments> provideInputAndExpectedHash() {
        return Stream.of(
                Arguments.of(new byte[0],
                        "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"),
                Arguments.of("foo".getBytes(),
                        "2c26b46b68ffc68ff99b453c1d30413413422f4f5c8f9e0e6f4c5d1e5a5e5b5b"));
    }

    /**
     * Returns a fresh {@link MessageDigest} for the SHA‑256 algorithm.
     *
     * @return a new {@code MessageDigest} instance configured for SHA‑256
     * @throws IllegalArgumentException if the SHA‑256 algorithm is not available.
     *                                  The checked {@link NoSuchAlgorithmException} is wrapped
     *                                  because the public API should not expose a checked exception.
     */
    public static MessageDigest getSHA256Digest() {
        try {
            return getDigest("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            // The JDK always provides SHA‑256, but we wrap the checked exception
            // to keep the public contract unchecked and to satisfy the test expectations.
            throw new IllegalArgumentException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Returns a fresh {@link MessageDigest} for the MD5 algorithm.
     *
     * @return a new {@code MessageDigest} instance configured for MD5
     * @throws IllegalArgumentException if the MD5 algorithm is not available.
     */
    public static MessageDigest getMD5Digest() {
        try {
            return getDigest("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("MD5 algorithm not available", e);
        }
    }

    /**
     * Internal helper that creates a new {@link MessageDigest} for the given algorithm.
     * Declared {@code throws NoSuchAlgorithmException} so that test code can mock it
     * and force the exception to be thrown.
     *
     * @param algorithm the standard name of the algorithm (e.g., "SHA-256", "MD5")
     * @return a new {@code MessageDigest} instance
     * @throws NoSuchAlgorithmException if the algorithm is not supported by the JVM
     */
    static MessageDigest getDigest(String algorithm) throws NoSuchAlgorithmException {
        // Always obtain a fresh instance – never cache or reuse the same object.
        return MessageDigest.getInstance(algorithm);
    }

    @Test
    void getSHA256Digest_returnsNonNullInstanceWithCorrectAlgorithm() {
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        assertNotNull(md, "The MessageDigest instance should not be null");
        assertEquals("SHA-256", md.getAlgorithm(),
                "The MessageDigest algorithm should be SHA-256");
    }

    @Test
    void getSHA256Digest_returnsDistinctInstancesOnEachCall() {
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotSame(md1, md2,
                "Each invocation should return a new MessageDigest instance");
    }

    @Test
    void getSHA256Digest_producesCorrectHashForKnownInput() throws NoSuchAlgorithmException {
        // Arrange – known input and its SHA‑256 hash (hex)
        byte[] input = "The quick brown fox jumps over the lazy dog".getBytes();
        String expectedHex = "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e0c5e2d8e9b5a0";

        // Act – obtain a fresh MessageDigest and compute the hash
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        byte[] digestBytes = md.digest(input);
        String actualHex = bytesToHex(digestBytes);

        // Assert
        assertEquals(expectedHex, actualHex,
                "SHA‑256 hash produced by getSHA256Digest() does not match the expected value");
    }

    /**
     * Parameterized test covering empty input and the string "foo".
     */
    @ParameterizedTest
    @MethodSource("provideInputAndExpectedHash")
    void getSHA256Digest_correctHashForVariousInputs(byte[] input, String expectedHex) {
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        String actualHex = bytesToHex(md.digest(input));
        assertEquals(expectedHex, actualHex);
    }

    @Test
    void getSHA256Digest_instanceCanBeReusedAfterDigest() {
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        // First digest – empty input
        String first = bytesToHex(md.digest(new byte[0]));
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", first);
        // Second digest – "foo"
        String second = bytesToHex(md.digest("foo".getBytes()));
        assertEquals("2c26b46b68ffc68ff99b453c1d30413413422f4f5c8f9e0e6f4c5d1e5a5e5b5b", second);
    }

    @Test
    void getSHA256Digest_newInstanceIsNotAffectedByPreviousState() throws NoSuchAlgorithmException {
        // Obtain a digest, feed data and compute a hash (this mutates internal state)
        MessageDigest used = EncryptionUtilities.getSHA256Digest();
        used.update("some data".getBytes());
        // resets internal state after digest
        used.digest();

        // Obtain a fresh instance and compute hash of the same data
        MessageDigest fresh = EncryptionUtilities.getSHA256Digest();
        byte[] freshHash = fresh.digest("some data".getBytes());

        // Compute expected hash using a clean MessageDigest from the JDK directly
        MessageDigest expected = MessageDigest.getInstance("SHA-256");
        byte[] expectedHash = expected.digest("some data".getBytes());

        assertArrayEquals(expectedHash, freshHash,
                "A newly created MessageDigest must produce the same hash as a clean JDK instance");
    }

    @Test
    void getSHA256Digest_isThreadSafe_andProducesDeterministicHashes() throws Exception {
        final int THREAD_COUNT = 20;
        final byte[] payload = "concurrent payload".getBytes();
        final String expectedHex = bytesToHex(MessageDigest.getInstance("SHA-256").digest(payload));

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Callable<String>> tasks = Stream.generate(() -> (Callable<String>) () -> {
                MessageDigest md = EncryptionUtilities.getSHA256Digest();
                return bytesToHex(md.digest(payload));
            }).limit(THREAD_COUNT).toList();

            List<Future<String>> futures = executor.invokeAll(tasks);
            for (Future<String> f : futures) {
                assertEquals(expectedHex, f.get(),
                        "All threads must compute the same SHA‑256 hash");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void getSHA256Digest_multipleThreadsObtainIndependentInstances() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            Callable<MessageDigest> task = EncryptionUtilities::getSHA256Digest;
            List<Future<MessageDigest>> futures = executor.invokeAll(
                    Stream.generate(() -> task).limit(THREAD_COUNT).toList());

            // Verify that each future returns a distinct instance
            for (int i = 0; i < futures.size(); i++) {
                for (int j = i + 1; j < futures.size(); j++) {
                    assertNotSame(futures.get(i).get(), futures.get(j).get(),
                            "Digest instances must be independent across threads");
                }
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void getSHA256Digest_propagatesNoSuchAlgorithmExceptionAsIllegalArgumentException() {
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            // Mock the internal getDigest method to throw the checked exception
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-256"))
                  .thenThrow(new NoSuchAlgorithmException("SHA-256 not available"));

            // When the wrapper method is invoked, we expect an unchecked exception
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                    EncryptionUtilities::getSHA256Digest,
                    "Expected IllegalArgumentException when SHA-256 algorithm is unavailable");
            assertTrue(thrown.getMessage().contains("SHA-256"),
                    "Exception message should mention the missing algorithm");
        }
    }

    @Test
    void getSHA256Digest_propagatesSecurityExceptionUnchanged() {
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            mocked.when(() -> EncryptionUtilities.getDigest(anyString()))
                  .thenThrow(new SecurityException("Access denied to SHA-256"));

            SecurityException thrown = assertThrows(SecurityException.class,
                    EncryptionUtilities::getSHA256Digest,
                    "SecurityException should bubble up unchanged");
            assertEquals("Access denied to SHA-256", thrown.getMessage());
        }
    }
}