package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.security.MessageDigest;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getDigest_Test {

    /**
     * Provides a collection of valid algorithm names together with the canonical
     * algorithm name that {@link MessageDigest#getAlgorithm()} should return.
     */
    private static Stream<Arguments> validAlgorithmProvider() {
        return Stream.of(Arguments.of("MD5", "MD5"), Arguments.of("SHA-256", "SHA-256"), Arguments.of("SHA-1", "SHA-1"), Arguments.of("SHA-512", "SHA-512"), // case‑insensitive input – MessageDigest normalises to upper‑case
        Arguments.of("md5", "MD5"));
    }

    /**
     * Supplies a range of invalid inputs.  For each case we specify:
     * <ul>
     *   <li>the algorithm string passed to {@code getDigest}</li>
     *   <li>the type of exception we expect (IllegalArgumentException or NullPointerException)</li>
     *   <li>the fragment that must appear in the exception message (null for NPE)</li>
     * </ul>
     */
    private static Stream<Arguments> invalidAlgorithmProvider() {
        return Stream.of(// Unsupported algorithm name
        Arguments.of("FOO", IllegalArgumentException.class, "FOO"), // Empty string – not a valid name
        Arguments.of("", IllegalArgumentException.class, ""), // Whitespace‑padded name – not recognised
        Arguments.of(" MD5 ", IllegalArgumentException.class, " MD5 "), // Null input – MessageDigest.getInstance(null) throws NPE directly
        Arguments.of(null, NullPointerException.class, null), // Excessively long, bogus name
        Arguments.of("SHA-256-EXTENDED-ALGORITHM-NAME-THAT-IS-Excessively-Long-For-Testing-Purposes", IllegalArgumentException.class, "SHA-256-EXTENDED-ALGORITHM-NAME-THAT-IS-Excessively-Long-For-Testing-Purposes"), // Internal whitespace
        Arguments.of("SHA 256", IllegalArgumentException.class, "SHA 256"), // Leading tab character
        Arguments.of("\tMD5", IllegalArgumentException.class, "\tMD5"), // Trailing newline character
        Arguments.of("MD5\n", IllegalArgumentException.class, "MD5\n"), // Underscore instead of dash
        Arguments.of("SHA_256", IllegalArgumentException.class, "SHA_256"));
    }

    @Test
    void getDigest_WithValidAlgorithm_ReturnsMessageDigest() {
        // given
        String algorithm = "MD5";
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotNull(digest, "MessageDigest should not be null for a valid algorithm");
        assertEquals(algorithm, digest.getAlgorithm(), "Returned MessageDigest should use the requested algorithm");
    }

    @Test
    void getDigest_WithAnotherValidAlgorithm_ReturnsMessageDigest() {
        // given
        String algorithm = "SHA-256";
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotNull(digest);
        assertEquals(algorithm, digest.getAlgorithm());
    }

    @Test
    void getDigest_WithInvalidAlgorithm_ThrowsIllegalArgumentException() {
        // given
        String invalidAlgorithm = "NON-EXISTENT-ALG";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.getDigest(invalidAlgorithm));
        assertTrue(ex.getMessage().contains(invalidAlgorithm), "Exception message should contain the requested algorithm name");
    }

    @ParameterizedTest(name = "[Valid] algorithm=''{0}'' → expected=''{1}''")
    @MethodSource("validAlgorithmProvider")
    void getDigest_ValidAlgorithms(String algorithm, String expectedAlgorithm) {
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotNull(digest, "Digest must not be null for a supported algorithm");
        assertEquals(expectedAlgorithm, digest.getAlgorithm(), "Algorithm name returned by MessageDigest does not match expected");
    }

    @ParameterizedTest(name = "[Invalid] algorithm=''{0}'' → expects {1}")
    @MethodSource("invalidAlgorithmProvider")
    void getDigest_InvalidAlgorithms(String algorithm, Class<? extends Throwable> expectedException, String expectedMessageFragment) {
        if (expectedException == NullPointerException.class) {
            // Null input should propagate a NPE from MessageDigest.getInstance
            assertThrows(NullPointerException.class, () -> EncryptionUtilities.getDigest(algorithm), "Expected NullPointerException for null algorithm");
        } else {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.getDigest(algorithm), "Expected IllegalArgumentException for algorithm: " + algorithm);
            assertTrue(ex.getMessage().contains(expectedMessageFragment), () -> "Exception message should contain the problematic algorithm name: " + expectedMessageFragment);
        }
    }
}
