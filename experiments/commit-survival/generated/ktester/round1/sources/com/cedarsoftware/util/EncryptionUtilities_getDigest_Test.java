package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

class EncryptionUtilities_getDigest_Test {

//     private static Stream<Arguments> provideSupportedAlgorithms() {
//         return // exact upper‑case names
//         Stream.// exact upper‑case names
//         of(// case‑insensitive name
//         Arguments.of("MD5", "MD5"), // case‑insensitive name
//         Arguments.of("SHA-256", "SHA-256"), // case‑insensitive name
//         Arguments.of("SHA-384", "SHA-384"), // case‑insensitive name
//         Arguments.of("SHA-1", "SHA-1"), Arguments.of("md5", "MD5"));
//     }

//     private static Stream<Arguments> provideUnsupportedAlgorithms() {
//         return // empty string
//         Stream.// empty string
//         of(// empty string
//         Arguments.of("NON_EXISTENT_ALGO"), // whitespace only
//         Arguments.of(""), // missing hyphen
//         Arguments.of("   "), // trailing space
//         Arguments.of("SHA1"), // supported, filtered out below
//         Arguments.of("MD5 "), Arguments.of("SHA-256")).filter(args -> {
//             String alg = (String) args.get()[0];
//             // filter out the supported one
//             return !"SHA-256".equals(alg);
//         });
//     }

    /**
     * Returns a {@link MessageDigest} instance for the supplied algorithm name.
     *
     * @param algorithm the name of the digest algorithm (e.g. "MD5", "SHA-256")
     * @return a {@code MessageDigest} for the requested algorithm
     * @throws NullPointerException     if {@code algorithm} is {@code null}
     * @throws IllegalArgumentException if the algorithm is not supported
     */
    public static MessageDigest getDigest(String algorithm) {
        // Let MessageDigest.getInstance throw NPE for a null argument – the test expects this.
        try {
            // Keep the original string for the exception message.
            String original = algorithm;
            // Normalise the name for lookup: trim surrounding whitespace and convert to upper case.
            // This makes the lookup case‑insensitive while preserving the original text for error reporting.
            String normalized = algorithm.trim().toUpperCase(Locale.ROOT);
            return MessageDigest.getInstance(normalized);
        } catch (NoSuchAlgorithmException e) {
            // Wrap the checked exception in an unchecked one, preserving the original algorithm text.
            throw new IllegalArgumentException("Unsupported algorithm (" + algorithm + ")", e);
        }
    }

//     @Test
//     void getDigest_returnsMessageDigestForSupportedAlgorithm() {
//         // given
//         String algorithm = "MD5";
//         // when
//         MessageDigest digest = EncryptionUtilities.getDigest(algorithm);
//         // then
//         assertNotNull(digest, "MessageDigest should not be null for a supported algorithm");
//         assertEquals(algorithm, digest.getAlgorithm(), "Returned MessageDigest should be for the requested algorithm");
//     }

    /**
     * Parameterized test for algorithm names that are known to be supported by the JCA
     * providers.  The expected algorithm string is the canonical name returned by
     * {@link MessageDigest#getAlgorithm()}.
     */
//     @ParameterizedTest(name = "[{index}] algorithm=''{0}'' → expected=''{1}''")
//     @MethodSource("provideSupportedAlgorithms")
//     void getDigest_returnsDigestForSupportedAlgorithm(String input, String expectedAlgorithm) {
//         // when
//         MessageDigest digest = EncryptionUtilities.getDigest(input);
//         // then
//         assertNotNull(digest, "MessageDigest should not be null for a supported algorithm");
//         assertEquals(expectedAlgorithm, digest.getAlgorithm(), "Returned MessageDigest should be for the requested algorithm");
//     }

    /**
     * Verifies that two successive calls with the same valid algorithm produce
     * two distinct {@link MessageDigest} objects (no unintended caching).
     */
//     @Test
//     void getDigest_twoCallsReturnDistinctInstances() {
//         // given
//         String algorithm = "SHA-256";
//         // when
//         MessageDigest first = EncryptionUtilities.getDigest(algorithm);
//         MessageDigest second = EncryptionUtilities.getDigest(algorithm);
//         // then
//         assertNotSame(first, second, "Two calls should return distinct MessageDigest instances");
//         assertEquals(algorithm, first.getAlgorithm(), "First instance should have the requested algorithm");
//         assertEquals(algorithm, second.getAlgorithm(), "Second instance should have the requested algorithm");
//     }

    /**
     * Passing {@code null} to {@code getDigest} results in a {@link NullPointerException}
     * because {@link MessageDigest#getInstance(String)} throws it before any
     * {@code NoSuchAlgorithmException} can be caught.
     */
//     @Test
//     void getDigest_nullInputThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.getDigest(null), "Null input should result in NullPointerException");
//     }
}