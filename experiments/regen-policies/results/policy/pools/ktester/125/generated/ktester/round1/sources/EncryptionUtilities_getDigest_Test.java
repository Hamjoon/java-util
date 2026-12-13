package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.MessageDigest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

class EncryptionUtilities_getDigest_Test {

    private static Stream<String> validAlgorithmProvider() {
        return // Java 9+ provides this algorithm
        Stream.// Java 9+ provides this algorithm
        of(// Java 9+ provides this algorithm
        "MD5", // Java 9+ provides this algorithm
        "SHA-1", // Java 9+ provides this algorithm
        "SHA-256", // Java 9+ provides this algorithm
        "SHA-512", "SHA3-256");
    }

    private static Stream<String> invalidAlgorithmProvider() {
        // 1 KB of 'A's
        String veryLong = "A".repeat(1024);
        return Stream.of(// unknown name
        "NotARealAlgorithm", // empty string
        "", // leading/trailing whitespace
        " md5 ", // lower‑case (MessageDigest is case‑sensitive)
        "md5", // only whitespace
        "   ", // excessively long nonsense string
        veryLong);
    }

    @Test
    @DisplayName("getDigest returns a MessageDigest for a known algorithm")
    void getDigest_ValidAlgorithm_ReturnsDigest() {
        // given
        String algorithm = "SHA-256";
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotNull(digest, "MessageDigest should not be null");
        assertEquals(algorithm, digest.getAlgorithm(), "Returned MessageDigest should be for the requested algorithm");
    }

    @Test
    @DisplayName("getDigest throws IllegalArgumentException for an unknown algorithm")
    void getDigest_InvalidAlgorithm_ThrowsException() {
        // given
        String unknownAlgorithm = "NON-EXISTENT-ALGO";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.getDigest(unknownAlgorithm), "Expected IllegalArgumentException for unknown algorithm");
        assertTrue(ex.getMessage().contains(unknownAlgorithm), "Exception message should contain the requested algorithm name");
        assertNotNull(ex.getCause(), "Cause of the IllegalArgumentException should be the original NoSuchAlgorithmException");
    }

    @ParameterizedTest(name = "[{index}] algorithm=''{0}''")
    @MethodSource("validAlgorithmProvider")
    @DisplayName("getDigest returns a MessageDigest for each supported algorithm")
    void getDigest_ValidAlgorithms_ReturnsDigest(String algorithm) {
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotNull(digest, "Digest must not be null for algorithm: " + algorithm);
        assertEquals(algorithm, digest.getAlgorithm(), "Digest algorithm should match the requested name");
    }

    @ParameterizedTest(name = "[{index}] algorithm=''{0}''")
    @MethodSource("invalidAlgorithmProvider")
    @DisplayName("getDigest throws IllegalArgumentException for unsupported/invalid algorithms")
    void getDigest_InvalidAlgorithms_ThrowsIllegalArgumentException(String algorithm) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.getDigest(algorithm), "Expected IllegalArgumentException for algorithm: " + algorithm);
        // The message must contain the exact algorithm string that was passed in
        assertTrue(ex.getMessage().contains(algorithm), () -> "Exception message should contain the algorithm name [" + algorithm + "]");
        assertNotNull(ex.getCause(), "Cause should be the original NoSuchAlgorithmException");
    }

    @Test
    @DisplayName("getDigest propagates NullPointerException when null is passed")
    void getDigest_NullInput_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.getDigest(null), "Passing null should result in NullPointerException from MessageDigest.getInstance");
    }

    @Test
    @DisplayName("getDigest propagates SecurityException when a SecurityManager blocks access")
    // run only if a SecurityManager is present
    @EnabledIfSystemProperty(named = "java.security.manager", matches = ".*")
    void getDigest_SecurityManagerDenies_ThrowsSecurityException() {
        // Install a restrictive SecurityManager that denies access to MessageDigest algorithms.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // Allow everything else
                }

                @Override
                public void checkPermission(java.security.Permission perm, Object context) {
                    // Allow everything else
                }

                @Override
                public void checkSecurityAccess(String target) {
                    // Disallow MessageDigest algorithm lookup
                    if ("getMessageDigest".equals(target)) {
                        throw new SecurityException("Access to MessageDigest algorithms denied by test SecurityManager");
                    }
                }
            });
            // The call should now propagate the SecurityException because the method only catches NoSuchAlgorithmException.
            assertThrows(SecurityException.class, () -> EncryptionUtilities.getDigest("MD5"), "Expected SecurityException when SecurityManager denies algorithm access");
        } finally {
            // Restore original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
