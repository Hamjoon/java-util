package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Formatter;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA256Digest_Test {

    /**
     * ---------- Helper utilities ---------- **
     */
    private static String toHex(byte[] bytes) {
        try (Formatter formatter = new Formatter()) {
            for (byte b : bytes) {
                formatter.format("%02x", b);
            }
            return formatter.toString();
        }
    }

    @Test
    @DisplayName("getSHA256Digest() returns a non‑null MessageDigest with algorithm SHA-256")
    void testDigestIsNotNullAndHasCorrectAlgorithm() {
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        assertNotNull(md, "The returned MessageDigest should not be null");
        assertEquals("SHA-256", md.getAlgorithm(), "The MessageDigest algorithm should be SHA-256");
    }

    @Test
    @DisplayName("Two calls to getSHA256Digest() return distinct MessageDigest instances")
    void testTwoCallsReturnDistinctInstances() {
        MessageDigest md1 = EncryptionUtilities.getSHA256Digest();
        MessageDigest md2 = EncryptionUtilities.getSHA256Digest();
        assertNotSame(md1, md2, "Each call should return a new MessageDigest instance");
        // Verify they behave independently
        md1.update("first".getBytes());
        md2.update("second".getBytes());
        String hash1 = toHex(md1.digest());
        String hash2 = toHex(md2.digest());
        assertNotEquals(hash1, hash2, "Independent digests should produce different results after different updates");
    }

    @Test
    @DisplayName("Digest produced by getSHA256Digest() matches Java's built‑in SHA‑256 digest")
    void testDigestProducesCorrectHash() throws NoSuchAlgorithmException {
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes();
        // Expected hash using the standard JDK MessageDigest
        MessageDigest expectedDigest = MessageDigest.getInstance("SHA-256");
        byte[] expectedBytes = expectedDigest.digest(data);
        String expectedHex = toHex(expectedBytes);
        // Actual hash using the utility method under test
        MessageDigest actualDigest = EncryptionUtilities.getSHA256Digest();
        byte[] actualBytes = actualDigest.digest(data);
        String actualHex = toHex(actualBytes);
        assertEquals(expectedHex, actualHex, "Hash produced by EncryptionUtilities.getSHA256Digest() should match the standard SHA-256 hash");
    }

    @Test
    @DisplayName("Digest produced by getSHA256Digest() matches the known SHA‑256 hash of \"abc\"")
    void testDigestProducesCorrectHashForKnownInput() {
        byte[] data = "abc".getBytes();
        // Expected hash (pre‑computed)
        String expectedHex = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        byte[] actualBytes = md.digest(data);
        String actualHex = toHex(actualBytes);
        assertEquals(expectedHex, actualHex, "Hash produced by EncryptionUtilities.getSHA256Digest() should match the known SHA‑256 hash of \"abc\"");
    }

    @Test
    @DisplayName("getSHA256Digest() re‑throws IllegalArgumentException when SHA‑256 algorithm is unavailable")
    void testDigestThrowsIllegalArgumentExceptionWhenAlgorithmMissing() {
        // Mock the static MessageDigest.getInstance method to throw NoSuchAlgorithmException
        try (MockedStatic<MessageDigest> mocked = mockStatic(MessageDigest.class)) {
            mocked.when(() -> MessageDigest.getInstance("SHA-256")).thenThrow(new NoSuchAlgorithmException("SHA-256 not available"));
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, EncryptionUtilities::getSHA256Digest, "Expected getSHA256Digest() to wrap NoSuchAlgorithmException in IllegalArgumentException");
            assertTrue(thrown.getMessage().contains("SHA-256"), "Exception message should mention SHA-256");
        }
    }

    @Test
    @DisplayName("Concurrent calls to getSHA256Digest() all produce the correct hash")
    void testConcurrentDigestCallsProduceCorrectHash() throws Exception {
        final int THREAD_COUNT = 10;
        final byte[] payload = "concurrency-test".getBytes();
        final String expectedHex = toHex(MessageDigest.getInstance("SHA-256").digest(payload));
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> {
                MessageDigest md = EncryptionUtilities.getSHA256Digest();
                byte[] digest = md.digest(payload);
                return toHex(digest);
            });
        }
        List<Future<String>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        for (Future<String> future : futures) {
            // will re‑throw if the task failed
            String result = future.get();
            assertEquals(expectedHex, result, "All concurrent threads must obtain the same SHA‑256 hash");
        }
    }
}