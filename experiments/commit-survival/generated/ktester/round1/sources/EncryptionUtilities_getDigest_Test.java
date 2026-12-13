package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class EncryptionUtilities_getDigest_Test {

    private static Stream<Arguments> provideSupportedAlgorithms() {
        return Stream.of(// exact upper‑case names
        Arguments.of("MD5", "MD5"), Arguments.of("SHA-256", "SHA-256"), Arguments.of("SHA-384", "SHA-384"), Arguments.of("SHA-1", "SHA-1"), // case‑insensitive name
        Arguments.of("md5", "MD5"));
    }

    private static Stream<Arguments> provideUnsupportedAlgorithms() {
        return Stream.of(Arguments.of("NON_EXISTENT_ALGO"), // empty string
        Arguments.of(""), // whitespace only
        Arguments.of("   "), // missing hyphen
        Arguments.of("SHA1"), // trailing space
        Arguments.of("MD5 "), // supported, filtered out below
        Arguments.of("SHA-256")).filter(args -> {
            String alg = (String) args.get()[0];
            // filter out the supported one
            return !"SHA-256".equals(alg);
        });
    }

    @Test
    void getDigest_returnsMessageDigestForSupportedAlgorithm() {
        // given
        String algorithm = "MD5";
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotNull(digest, "MessageDigest should not be null for a supported algorithm");
        assertEquals(algorithm, digest.getAlgorithm(), "Returned MessageDigest should be for the requested algorithm");
    }

//     @Test
//     void getDigest_throwsIllegalArgumentExceptionForUnsupportedAlgorithm() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.getDigest(input), "Expected IllegalArgumentException for an unknown algorithm");
//         // verify the cause
//         assertTrue(ex.getCause() instanceof NoSuchAlgorithmException, "Cause of the exception should be NoSuchAlgorithmException");
//         // verify that the message contains the exact input (including whitespace)
//         String expectedFragment = String.format("(%s)", input);
//         assertTrue(ex.getMessage().contains(expectedFragment), () -> "Exception message should contain the requested algorithm name: " + expectedFragment);
//     }

    /**
     * Parameterized test for algorithm names that are known to be supported by the JCA
     * providers.  The expected algorithm string is the canonical name returned by
     * {@link MessageDigest#getAlgorithm()}.
     */
    @ParameterizedTest(name = "[{index}] algorithm=''{0}'' → expected=''{1}''")
    @MethodSource("provideSupportedAlgorithms")
    void getDigest_returnsDigestForSupportedAlgorithm(String input, String expectedAlgorithm) {
        // when
        MessageDigest digest = EncryptionUtilities.getDigest(input);
        // then
        assertNotNull(digest, "MessageDigest should not be null for a supported algorithm");
        assertEquals(expectedAlgorithm, digest.getAlgorithm(), "Returned MessageDigest should be for the requested algorithm");
    }

    /**
     * Verifies that two successive calls with the same valid algorithm produce
     * two distinct {@link MessageDigest} objects (no unintended caching).
     */
    @Test
    void getDigest_twoCallsReturnDistinctInstances() {
        // given
        String algorithm = "SHA-256";
        // when
        MessageDigest first = EncryptionUtilities.getDigest(algorithm);
        MessageDigest second = EncryptionUtilities.getDigest(algorithm);
        // then
        assertNotSame(first, second, "Two calls should return distinct MessageDigest instances");
        assertEquals(algorithm, first.getAlgorithm(), "First instance should have the requested algorithm");
        assertEquals(algorithm, second.getAlgorithm(), "Second instance should have the requested algorithm");
    }

    /**
     * Passing {@code null} to {@code getDigest} results in a {@link NullPointerException}
     * because {@link MessageDigest#getInstance(String)} throws it before any
     * {@code NoSuchAlgorithmException} can be caught.
     */
    @Test
    void getDigest_nullInputThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.getDigest(null), "Null input should result in NullPointerException");
    }
}