package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.security.Provider;
import java.util.ArrayList;
import java.util.List;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA256Digest_Test {

    /**
     * The MessageDigest instance obtained from the method under test.
     */
    private MessageDigest digest;

    @BeforeEach
    void setupBeforeEach() {
        // Obtain a fresh instance before each test to avoid cross‑test contamination.
        digest = EncryptionUtilities.getSHA256Digest();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the garbage collector and makes the intent clear.
        digest = null;
    }

    /**
     * Helper to convert a byte array to a lower‑case hex string.
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Test
    @DisplayName("getSHA256Digest returns a non‑null MessageDigest with algorithm SHA-256")
    void testDigestIsNotNullAndHasCorrectAlgorithm() {
        assertNotNull(digest, "The returned MessageDigest should not be null");
        assertEquals("SHA-256", digest.getAlgorithm(), "The MessageDigest algorithm should be SHA-256");
    }

    @Test
    @DisplayName("MessageDigest produced by getSHA256Digest correctly hashes known data")
    void testDigestProducesCorrectHash() throws NoSuchAlgorithmException {
        // Known SHA‑256 hash for the UTF‑8 string "test"
        final String expectedHex = "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08";
        byte[] input = "test".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] actualBytes = digest.digest(input);
        String actualHex = toHex(actualBytes);
        assertEquals(expectedHex, actualHex, "SHA‑256 hash of \"test\" should match the expected value");
    }

    @Test
    @DisplayName("Multiple calls to getSHA256Digest return independent instances")
    void testMultipleCallsReturnIndependentInstances() {
        MessageDigest secondDigest = EncryptionUtilities.getSHA256Digest();
        // The two instances should not be the same object
        assertNotSame(digest, secondDigest, "Each call should return a new MessageDigest instance");
        // Verify both work correctly (they should produce identical hashes)
        byte[] data = "independent".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        String firstHex = toHex(digest.digest(data));
        String secondHex = toHex(secondDigest.digest(data));
        assertEquals(firstHex, secondHex, "Both MessageDigest instances must produce the same hash for identical input");
    }

    @Test
    @DisplayName("MessageDigest instance hashes empty input to the standard SHA‑256 value")
    void testEmptyInputHash() {
        // SHA‑256 of an empty byte array (standard value)
        final String expectedHex = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        // no prior update → empty input
        byte[] actual = digest.digest();
        assertEquals(expectedHex, toHex(actual), "SHA‑256 of empty input must match the standard empty‑string hash");
    }

    @Test
    @DisplayName("Digest resets automatically after a digest() call")
    void testDigestResetBehavior() {
        // First digest on empty input
        byte[] first = digest.digest();
        // Second digest without any new update – should be identical
        byte[] second = digest.digest();
        assertArrayEquals(first, second, "Two successive digest() calls without updates must yield identical results");
        // Also verify the length matches SHA‑256 output size
        assertEquals(32, first.length, "SHA‑256 output must be exactly 32 bytes long");
    }

    @Test
    @DisplayName("MessageDigest.getProvider() returns a non‑null Provider with a name")
    void testProviderNonNull() {
        Provider provider = digest.getProvider();
        assertNotNull(provider, "Provider should not be null");
        assertNotNull(provider.getName(), "Provider name should not be null");
        assertFalse(provider.getName().trim().isEmpty(), "Provider name should not be empty");
    }

    @Test
    @DisplayName("Digest length for SHA‑256 is exactly 32 bytes")
    void testDigestLength() {
        // empty input
        byte[] result = digest.digest();
        assertEquals(32, result.length, "SHA‑256 digest length must be 32 bytes (256 bits)");
    }

    @Test
    @DisplayName("Method throws IllegalArgumentException when SHA‑256 algorithm is unavailable")
    void testAlgorithmUnavailableThrows() {
        // Use Mockito's static mocking to force getDigest to throw the expected exception.
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, CALLS_REAL_METHODS)) {
            // Configure the static mock: when getDigest("SHA-256") is called, throw IllegalArgumentException.
            mocked.when(() -> EncryptionUtilities.getDigest("SHA-256")).thenThrow(new IllegalArgumentException("SHA-256 not available"));
            // Now invoke the method under test and verify the exception is propagated.
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, EncryptionUtilities::getSHA256Digest, "Expected IllegalArgumentException when SHA-256 algorithm is missing");
            assertTrue(ex.getMessage().contains("SHA-256"), "Exception message should mention SHA-256");
        }
    }
}
