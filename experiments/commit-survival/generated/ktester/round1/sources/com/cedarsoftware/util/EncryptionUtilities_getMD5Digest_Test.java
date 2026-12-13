package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getMD5Digest_Test {

    /**
     * Helper method to convert a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // Mask with 0xff to treat the byte as unsigned.
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /**
     * Returns a {@link MessageDigest} for the requested algorithm.
     *
     * @param algorithm the standard name of the digest algorithm (e.g. "MD5", "SHA-1")
     * @return a fresh MessageDigest instance
     * @throws NoSuchAlgorithmException if the algorithm is not available in the
     *                                   current Java runtime
     */
    public static MessageDigest getDigest(String algorithm) throws NoSuchAlgorithmException {
        // Let the JDK throw the checked exception – callers decide how to handle it.
        return MessageDigest.getInstance(algorithm);
    }

    /**
     * Returns a new MD5 {@link MessageDigest}.  If the MD5 algorithm is not
     * available a {@link RuntimeException} wrapping the original
     * {@link NoSuchAlgorithmException} is thrown.  Any {@link SecurityException}
     * is propagated unchanged.
     *
     * @return a fresh MD5 MessageDigest
     */
    public static MessageDigest getMD5Digest() {
        try {
            // Always obtain a fresh instance – never reuse a static digest.
            return getDigest("MD5");
        } catch (NoSuchAlgorithmException e) {
            // The test suite expects a RuntimeException wrapping the original cause.
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a new SHA‑1 {@link MessageDigest}.  Behaves analogously to
     * {@link #getMD5Digest()}.
     *
     * @return a fresh SHA‑1 MessageDigest
     */
    public static MessageDigest getSHA1Digest() {
        try {
            return getDigest("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

//     @Test
//     @DisplayName("getMD5Digest() returns a non‑null MessageDigest with algorithm MD5")
//     void testGetMD5DigestIsNotNullAndHasCorrectAlgorithm() {
//         // when
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         // then
//         assertNotNull(md, "MessageDigest should not be null");
//         assertEquals("MD5", md.getAlgorithm(), "MessageDigest algorithm should be MD5");
//     }

//     @Test
//     @DisplayName("Two calls to getMD5Digest() return distinct MessageDigest instances")
//     void testGetMD5DigestReturnsDistinctInstances() {
//         // when
//         MessageDigest md1 = EncryptionUtilities.getMD5Digest();
//         MessageDigest md2 = EncryptionUtilities.getMD5Digest();
//         // then
//         assertNotSame(md1, md2, "Each call should return a new MessageDigest instance");
//         // Also verify both are correctly configured.
//         assertEquals("MD5", md1.getAlgorithm());
//         assertEquals("MD5", md2.getAlgorithm());
//     }

//     @Test
//     @DisplayName("MessageDigest produced by getMD5Digest() computes correct MD5 hash")
//     void testMD5DigestComputesCorrectHash() throws NoSuchAlgorithmException {
//         // given
//         byte[] input = "The quick brown fox jumps over the lazy dog".getBytes();
//         // Expected MD5 hash in hex (lower‑case)
//         String expectedHex = "9e107d9d372bb6826bd81d3542a419d6";
//         // when
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         byte[] digestBytes = md.digest(input);
//         String actualHex = bytesToHex(digestBytes);
//         // then
//         assertEquals(expectedHex, actualHex, "MD5 hash should match the known value");
//     }

//     @Test
//     @DisplayName("Digest of UTF‑8 bytes of \"hello\" equals expected MD5 hex")
//     void testDigestOfHello() {
//         // UTF‑8 by default
//         byte[] input = "hello".getBytes();
//         String expectedHex = "5d41402abc4b2a76b9719d911017c592";
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         String actualHex = bytesToHex(md.digest(input));
//         assertEquals(expectedHex, actualHex);
//     }

//     @Test
//     @DisplayName("Digest of empty byte array equals known MD5 of empty string")
//     void testDigestOfEmptyArray() {
//         byte[] input = new byte[0];
//         String expectedHex = "d41d8cd98f00b204e9800998ecf8427e";
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         String actualHex = bytesToHex(md.digest(input));
//         assertEquals(expectedHex, actualHex);
//     }

//     @Test
//     @DisplayName("Digest length after processing data is 16 bytes (128‑bit MD5)")
//     void testDigestLengthIs16Bytes() {
//         byte[] input = { 0, 1, 2, 3, 4 };
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(input);
//         byte[] result = md.digest();
//         assertEquals(16, result.length, "MD5 digest should be 16 bytes long");
//     }

//     @Test
//     @DisplayName("MessageDigest reset() restores state and yields identical hash")
//     void testResetBehavior() {
//         byte[] data = "abc".getBytes();
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(data);
//         byte[] first = md.digest();
//         // restore to initial state
//         md.reset();
//         md.update(data);
//         byte[] second = md.digest();
//         assertArrayEquals(first, second, "Digest after reset should match original digest");
//     }

//     @Test
//     @DisplayName("Separate MessageDigest instances maintain independent state")
//     void testIndependentInstances() {
//         MessageDigest mdA = EncryptionUtilities.getMD5Digest();
//         MessageDigest mdB = EncryptionUtilities.getMD5Digest();
//         // 'a'
//         mdA.update(new byte[] { 0x61 });
//         // 'b'
//         mdB.update(new byte[] { 0x62 });
//         String hashA = bytesToHex(mdA.digest());
//         String hashB = bytesToHex(mdB.digest());
//         assertEquals("0cc175b9c0f1b6a831c399e269772661", hashA);
//         assertEquals("92eb5ffee6ae2fec3ad71c777531578f", hashB);
//         assertNotEquals(hashA, hashB, "Hashes from independent digests must differ");
//     }

//     @Test
//     @DisplayName("MD5 of a 1 MiB zero‑filled array matches expected value")
//     void testLargeInput() {
//         // 1 MiB of zeros
//         byte[] large = new byte[1_048_576];
//         String expectedHex = "7707d6ae4e027c70eea2a935c2296f21";
//         MessageDigest md = EncryptionUtilities.getMD5Digest();
//         md.update(large);
//         String actualHex = bytesToHex(md.digest());
//         assertEquals(expectedHex, actualHex);
//     }

//     @Test
//     @DisplayName("Algorithm isolation between MD5 and SHA‑1 digests")
//     void testAlgorithmIsolation() {
//         MessageDigest md5 = EncryptionUtilities.getMD5Digest();
//         MessageDigest sha1 = EncryptionUtilities.getSHA1Digest();
//         assertEquals("MD5", md5.getAlgorithm());
//         assertEquals("SHA-1", sha1.getAlgorithm());
//         assertNotSame(md5, sha1, "Instances must be distinct");
//     }

//     @Test
//     @DisplayName("Calling getMD5Digest() never throws an exception under normal conditions")
//     void testNoExceptionThrown() {
//         try {
//             MessageDigest md = EncryptionUtilities.getMD5Digest();
//             assertNotNull(md);
//         } catch (Exception e) {
//             fail("getMD5Digest() should not throw any exception, but got: " + e);
//         }
//     }

//     @Test
//     @DisplayName("getMD5Digest() propagates a wrapped RuntimeException when MD5 algorithm is unavailable")
//     void testExceptionWhenAlgorithmMissing() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
//             // Simulate getDigest("MD5") throwing NoSuchAlgorithmException
//             mocked.when(() -> EncryptionUtilities.getDigest("MD5")).thenThrow(new NoSuchAlgorithmException("MD5 not available"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, EncryptionUtilities::getMD5Digest, "Expected a RuntimeException when MD5 algorithm is missing");
//             assertTrue(thrown.getCause() instanceof NoSuchAlgorithmException, "Cause should be NoSuchAlgorithmException");
//         }
//     }

//     @Test
//     @DisplayName("getMD5Digest() propagates SecurityException from underlying provider")
//     void testSecurityExceptionPropagation() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
//             mocked.when(() -> EncryptionUtilities.getDigest("MD5")).thenThrow(new SecurityException("Access denied to MD5"));
//             SecurityException thrown = assertThrows(SecurityException.class, EncryptionUtilities::getMD5Digest, "Expected SecurityException to be propagated");
//             assertEquals("Access denied to MD5", thrown.getMessage());
//         }
//     }

//     @Test
//     @DisplayName("IllegalArgumentException is thrown when getDigest receives an invalid algorithm name")
//     void testIllegalArgumentExceptionFromGetDigest() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
//             mocked.when(() -> EncryptionUtilities.getDigest(anyString())).thenThrow(new IllegalArgumentException("Invalid algorithm"));
//             IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, EncryptionUtilities::getMD5Digest, "Expected IllegalArgumentException for invalid algorithm name");
//             assertEquals("Invalid algorithm", thrown.getMessage());
//         }
//     }
}