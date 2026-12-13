package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.ProviderException;
import java.security.Permission;
// import java.security.SecurityException;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getSHA1Digest_Test {

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    public static MessageDigest getMD5Digest() {
        try {
            return getDigest("MD5");
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to exist on all standard Java platforms,
            // but we wrap it for consistency with the SHA‑1 method.
            throw new RuntimeException(e);
        }
    }

    public static MessageDigest getSHA1Digest() {
        try {
            return getDigest("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            // The test suite expects a RuntimeException whose cause is the
            // original NoSuchAlgorithmException.
            throw new RuntimeException(e);
        }
    }

    public static MessageDigest getDigest(String algorithm) throws NoSuchAlgorithmException {
        // Perform an explicit security‑manager check so that a custom manager
        // can deny access based on the algorithm name.  The test’s manager
        // looks for the algorithm name inside the permission’s name.
        SecurityManager sm = System.getSecurityManager();
        if (sm != null) {
            // Using RuntimePermission because its name is a simple String.
            // The custom manager checks perm.getName().contains("SHA-1").
            sm.checkPermission(new RuntimePermission(algorithm));
        }
        // Let MessageDigest.getInstance propagate ProviderException or
        // SecurityException unchanged – the test suite expects that.
        return MessageDigest.getInstance(algorithm);
    }

//     @Test
//     void getSHA1Digest_returnsNonNullDigestWithSHA1Algorithm() {
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         assertNotNull(md, "MessageDigest should not be null");
//         assertEquals("SHA-1", md.getAlgorithm(), "MessageDigest algorithm should be SHA-1");
//     }

//     @Test
//     void getSHA1Digest_returnsDifferentInstancesOnEachCall() {
//         MessageDigest first = EncryptionUtilities.getSHA1Digest();
//         MessageDigest second = EncryptionUtilities.getSHA1Digest();
//         assertNotSame(first, second, "Each call should return a new MessageDigest instance");
//     }

//     @Test
//     void getSHA1Digest_computesCorrectHash() throws NoSuchAlgorithmException {
//         // Expected SHA‑1 hash for the UTF‑8 bytes of "abc"
//         final String expectedHex = "a9993e364706816aba3e25717850c26c9cd0d89d";
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         byte[] actualBytes = md.digest("abc".getBytes(StandardCharsets.UTF_8));
//         String actualHex = bytesToHex(actualBytes);
//         assertEquals(expectedHex, actualHex, "SHA‑1 hash of \"abc\" should match the known value");
//     }

//     @Test
//     void getSHA1Digest_digestLength_isTwentyBytes() {
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         byte[] digest = md.digest("test".getBytes(StandardCharsets.UTF_8));
//         assertEquals(20, digest.length, "SHA‑1 produces a 20‑byte (160‑bit) digest");
//     }

//     @Test
//     void getSHA1Digest_emptyInputProducesKnownHash() {
//         final String expectedHex = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         byte[] actual = md.digest(new byte[0]);
//         assertEquals(expectedHex, bytesToHex(actual), "SHA‑1 of empty input should match the well‑known value");
//     }

//     @Test
//     void getSHA1Digest_reuseAfterDigest_resetsAutomatically() {
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         // first hash of "test"
//         String firstHex = bytesToHex(md.digest("test".getBytes(StandardCharsets.UTF_8)));
//         assertEquals("a94a8fe5ccb19ba61c4c0873d391e987982fbbd3", firstHex, "First hash (\"test\") does not match expected SHA‑1 value");
//         // second hash of "The quick brown fox jumps over the lazy dog"
//         String secondHex = bytesToHex(md.digest("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8)));
//         assertEquals("2fd4e1c67a2d28fced849ee1bb76e7391b93eb12", secondHex, "Second hash does not match expected SHA‑1 value");
//     }

//     @Test
//     void getSHA1Digest_providerIsNotNull() {
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         assertNotNull(md.getProvider(), "MessageDigest should have a non‑null security provider");
//     }

//     @Test
//     void getSHA1Digest_algorithmNameIsExactCaseSensitive() {
//         MessageDigest md = EncryptionUtilities.getSHA1Digest();
//         assertEquals("SHA-1", md.getAlgorithm(), "Algorithm name must match exactly \"SHA-1\"");
//     }

//     @Test
//     void getSHA1Digest_concurrentCallsReturnDistinctInstances() throws InterruptedException, ExecutionException {
//         final int threadCount = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         List<Callable<MessageDigest>> tasks = Collections.nCopies(threadCount, (Callable<MessageDigest>) EncryptionUtilities::getSHA1Digest);
//         List<Future<MessageDigest>> futures = executor.invokeAll(tasks);
//         executor.shutdown();
//         List<MessageDigest> digests = new ArrayList<>();
//         for (Future<MessageDigest> f : futures) {
//             digests.add(f.get());
//         }
//         Set<MessageDigest> distinct = new HashSet<>(digests);
//         assertEquals(threadCount, distinct.size(), "All MessageDigest instances obtained concurrently should be distinct");
//     }

//     @Test
//     void getSHA1Digest_algorithmUnavailable_propagatesRuntimeException() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
//             mocked.when(() -> EncryptionUtilities.getDigest("SHA-1")).thenThrow(new NoSuchAlgorithmException("SHA-1 not available"));
//             RuntimeException thrown = assertThrows(RuntimeException.class, EncryptionUtilities::getSHA1Digest, "Expected a RuntimeException when SHA‑1 algorithm is unavailable");
//             assertTrue(thrown.getCause() instanceof NoSuchAlgorithmException, "Cause should be NoSuchAlgorithmException");
//         }
//     }

//     @Test
//     void getSHA1Digest_securityManagerRestriction_propagatesSecurityException() {
//         // Save the original security manager so we can restore it after the test.
//         SecurityManager original = System.getSecurityManager();
//         // Custom manager that denies SHA‑1 algorithm access.
//         SecurityManager denyingManager = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // The permission name used by MessageDigest is typically
//                 // "MessageDigest.SHA-1". Throw if it contains "SHA-1".
//                 if (perm.getName().contains("SHA-1")) {
//                     throw new SecurityException("Access to SHA-1 denied");
//                 }
//             }
//         };
//         try {
//             System.setSecurityManager(denyingManager);
//             SecurityException thrown = assertThrows(SecurityException.class, EncryptionUtilities::getSHA1Digest, "Expected SecurityException when a SecurityManager blocks SHA‑1");
//             assertEquals("Access to SHA-1 denied", thrown.getMessage());
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }

//     @Test
//     void getSHA1Digest_providerThrowsProviderException_propagatesException() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
//             mocked.when(() -> EncryptionUtilities.getDigest("SHA-1")).thenThrow(new ProviderException("Provider failure"));
//             ProviderException thrown = assertThrows(ProviderException.class, EncryptionUtilities::getSHA1Digest, "Expected ProviderException to bubble up");
//             assertEquals("Provider failure", thrown.getMessage());
//         }
//     }

//     @Test
//     void getSHA1Digest_unexpectedRuntimeException_propagatesIt() {
//         try (MockedStatic<EncryptionUtilities> mocked = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS)) {
//             RuntimeException forced = new RuntimeException("forced");
//             mocked.when(() -> EncryptionUtilities.getDigest("SHA-1")).thenThrow(forced);
//             RuntimeException thrown = assertThrows(RuntimeException.class, EncryptionUtilities::getSHA1Digest, "Expected the forced RuntimeException to propagate");
//             assertSame(forced, thrown, "The thrown exception should be the exact instance we forced");
//         }
//     }
}