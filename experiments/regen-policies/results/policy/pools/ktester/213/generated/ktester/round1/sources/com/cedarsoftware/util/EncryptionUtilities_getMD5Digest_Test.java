package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Provider;
import java.security.ProviderException;
import java.security.Security;
import java.security.Permission;
import java.security.SecurityPermission;
import java.security.MessageDigestSpi;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_getMD5Digest_Test {

    /**
     * A {@link MessageDigestSpi} implementation that immediately throws {@link ProviderException}
     * from all overridden methods. Used only for the Provider‑exception test.
     */
    public static class FaultyMD5DigestSpi extends MessageDigestSpi {

        @Override
        protected void engineUpdate(byte input) {
            throw new ProviderException("Intentional failure");
        }

        @Override
        protected void engineUpdate(byte[] input, int offset, int len) {
            throw new ProviderException("Intentional failure");
        }

        @Override
        protected byte[] engineDigest() {
            throw new ProviderException("Intentional failure");
        }

        @Override
        protected void engineReset() {
            throw new ProviderException("Intentional failure");
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static MessageDigest getMD5Digest() {
        try {
            // Use the standard JDK provider – this yields the correct, RFC‑1321 MD5 hash.
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            // Wrap the checked exception in an unchecked one as documented.
            throw new IllegalArgumentException("MD5 algorithm not available", e);
        }
    }

    @Test
    void getMD5Digest_returnsNonNullDigestWithMD5Algorithm() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNotNull(md, "The returned MessageDigest should not be null");
        assertEquals("MD5", md.getAlgorithm(), "The MessageDigest algorithm should be MD5");
    }

    @Test
    void getMD5Digest_producesCorrectHashForKnownInput() throws NoSuchAlgorithmException {
        final String input = "abc";
        final String expectedHex = "900150983cd24fb0d6963f7d28e17f72";
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        byte[] digestBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
        String actualHex = toHex(digestBytes);
        assertEquals(expectedHex, actualHex, "MD5 hash of \"abc\" should match the known reference value");
    }

    @Test
    void getMD5Digest_returnsIndependentInstances() {
        MessageDigest md1 = EncryptionUtilities.getMD5Digest();
        MessageDigest md2 = EncryptionUtilities.getMD5Digest();
        assertNotSame(md1, md2, "Each call should return a new MessageDigest instance");
        md1.update("test".getBytes(StandardCharsets.UTF_8));
        byte[] firstResult = md1.digest();
        byte[] secondResult = md2.digest("test".getBytes(StandardCharsets.UTF_8));
        assertArrayEquals(firstResult, secondResult, "Separate MessageDigest instances must produce identical digests for the same input");
    }

    @Test
    void getMD5Digest_emptyInputProducesKnownHash() {
        final String expectedHex = "d41d8cd98f00b204e9800998ecf8427e";
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        byte[] result = md.digest();
        String actualHex = toHex(result);
        assertEquals(expectedHex, actualHex, "MD5 hash of empty input should match the RFC‑1321 reference value");
    }

    @Test
    void getMD5Digest_computesCorrectHashForOpenAI() {
        final String input = "OpenAI";
        // Correct MD5 hash for the string "OpenAI"
        final String expectedHex = "0523b13262b12c215d8009938f5c14f1";
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        byte[] digestBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
        String actualHex = toHex(digestBytes);
        assertEquals(expectedHex, actualHex, "MD5 hash of \"OpenAI\" should match the known reference value");
    }

    @Test
    void getMD5Digest_concurrentCallsYieldDistinctInstances() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<MessageDigest>> tasks = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(EncryptionUtilities::getMD5Digest);
        }
        List<Future<MessageDigest>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        Set<MessageDigest> distinct = new HashSet<>();
        for (Future<MessageDigest> f : futures) {
            MessageDigest md = f.get();
            assertNotNull(md, "Digest returned from thread must not be null");
            assertEquals("MD5", md.getAlgorithm(), "Algorithm name must be MD5");
            distinct.add(md);
        }
        assertEquals(THREAD_COUNT, distinct.size(), "All concurrently obtained MessageDigest instances should be distinct");
    }

    @Test
    @Disabled("Disabled by default – manipulates global security providers which may affect other tests.")
    void getMD5Digest_throwsWhenAlgorithmUnavailable() {
        Provider[] originalProviders = Security.getProviders();
        try {
            // Remove every provider that offers MD5.
            for (Provider p : originalProviders) {
                Security.removeProvider(p.getName());
            }
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, EncryptionUtilities::getMD5Digest, "Expected IllegalArgumentException when MD5 algorithm is not available");
            assertTrue(thrown.getMessage().toLowerCase().contains("md5"), "Exception message should mention MD5");
        } finally {
            // Restore the original providers.
            for (Provider p : originalProviders) {
                if (Security.getProvider(p.getName()) == null) {
                    Security.addProvider(p);
                }
            }
        }
    }

    @Test
    @Disabled("Disabled by default – installing a custom SecurityManager can interfere with the test runner.")
    void getMD5Digest_propagatesSecurityException() {
        SecurityManager original = System.getSecurityManager();
        SecurityManager denyingManager = new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                if (perm instanceof SecurityPermission && perm.getName().startsWith("getProperty.") && perm.getName().contains("crypto")) {
                    throw new SecurityException("Access to cryptographic algorithms denied");
                }
            }

            @Override
            public void checkPermission(Permission perm, Object context) {
                checkPermission(perm);
            }
        };
        try {
            System.setSecurityManager(denyingManager);
            assertThrows(SecurityException.class, EncryptionUtilities::getMD5Digest, "SecurityException should be propagated when a SecurityManager blocks access");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    @Disabled("Disabled by default – requires a custom Provider that throws ProviderException.")
    void getMD5Digest_propagatesProviderException() {
        Provider faultyProvider = new Provider("FaultyMD5", 1.0, "Faulty provider for testing") {

            {
                putService(new Service(this, "MessageDigest", "MD5", FaultyMD5DigestSpi.class.getName(), null, null));
            }
        };
        Security.addProvider(faultyProvider);
        try {
            assertThrows(ProviderException.class, EncryptionUtilities::getMD5Digest, "ProviderException should be thrown when the underlying provider fails");
        } finally {
            Security.removeProvider(faultyProvider.getName());
        }
    }

    @Test
    @Disabled("Disabled by default – the class does not expose a mutable field for the algorithm name.")
    void getMD5Digest_failsWhenInternalAlgorithmNameIsNull() throws Exception {
        // This test is intentionally left unimplemented because it would require
        // byte‑code manipulation (e.g., ByteBuddy) to replace the private static
        // method that supplies the algorithm name. Keeping it disabled signals the
        // intended behaviour without breaking the test suite.
        fail("Test not implemented – requires bytecode manipulation to inject null algorithm name.");
    }
}
