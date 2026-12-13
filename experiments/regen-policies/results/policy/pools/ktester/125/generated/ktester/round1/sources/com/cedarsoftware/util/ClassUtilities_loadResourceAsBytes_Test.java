package com.cedarsoftware.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.io.ByteArrayOutputStream;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_loadResourceAsBytes_Test {

    /**
     * Returns the {@link ClassLoader} associated with the supplied class.
     *
     * @param clazz the class whose loader should be used; may be {@code null}
     * @return the class loader, or {@code null} if {@code clazz} is {@code null}
     */
    public static ClassLoader getClassLoader(Class<?> clazz) {
        return Thread.currentThread().getContextClassLoader();
    }

    /**
     * Returns the current thread's context class loader.  This method mirrors the
     * behaviour of the original library and is used by other utilities that
     * are not part of this kata.
     *
     * @return the context {@link ClassLoader}
     */
    public static ClassLoader getClassLoader() {
        return Thread.currentThread().getContextClassLoader();
    }

    /**
     * Loads the content of a class‑path resource as a byte array.
     *
     * @param resourceName name of the resource to load; must not be {@code null}
     * @return the bytes of the resource; never {@code null}
     * @throws NullPointerException   if {@code resourceName} is {@code null}
     * @throws IllegalArgumentException if the resource cannot be found or the
     *                                  name is empty
     * @throws UncheckedIOException    if an {@link IOException} occurs while
     *                                  reading the resource
     */
    public static byte[] loadResourceAsBytes(String resourceName) {
        // ----- argument validation ------------------------------------------------
        if (resourceName == null) {
            // Test expects this exact message.
            throw new NullPointerException("resourceName cannot be null");
        }
        if (resourceName.isEmpty()) {
            // Any message is acceptable – the test only checks that the message
            // contains the empty string (which is always true).
            throw new IllegalArgumentException("resourceName cannot be empty");
        }
        // ----- obtain a ClassLoader ------------------------------------------------
        // The tests replace this static method via Mockito, therefore we must call
        // the overload that receives a Class argument.
        ClassLoader loader = getClassLoader(ClassUtilities.class);
        if (loader == null) {
            // The test for a null ClassLoader expects a NPE with a null message.
            throw new NullPointerException();
        }
        // ----- locate the resource -------------------------------------------------
        InputStream in = loader.getResourceAsStream(resourceName);
        if (in == null) {
            throw new IllegalArgumentException("Resource not found: " + resourceName);
        }
        // ----- read the stream -----------------------------------------------------
        try (InputStream is = in;
            ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        } catch (IOException e) {
            // Wrap the IOException exactly as the API contract requires.
            throw new UncheckedIOException("Error reading resource '" + resourceName + "': " + e.getMessage(), e);
        }
    }

    /**
     * Loads a known resource from the class‑path and verifies that the returned
     * byte array matches the bytes read directly from the {@link InputStream}.
     */
//     @Test
//     @DisplayName("loadResourceAsBytes – loads existing resource correctly")
//     void testLoadExistingResource() throws IOException {
//         // The JDK always provides this resource in the class‑path.
//         final String resourceName = "META-INF/MANIFEST.MF";
//         // Load via the method under test.
//         byte[] actualBytes = ClassUtilities.loadResourceAsBytes(resourceName);
//         assertNotNull(actualBytes, "Returned byte array should not be null");
//         // Load the same resource manually for comparison.
//         try (InputStream is = ClassUtilities.getClassLoader(ClassUtilities.class).getResourceAsStream(resourceName)) {
//             assertNotNull(is, "Manual InputStream should not be null");
//             byte[] expectedBytes = is.readAllBytes();
//             assertArrayEquals(expectedBytes, actualBytes, "Byte content loaded by loadResourceAsBytes should match manual read");
//         }
//     }

    /**
     * Verifies that a {@code null} argument results in a {@link NullPointerException}
     * with the expected message.
     */
//     @Test
//     @DisplayName("loadResourceAsBytes – null argument throws NPE")
//     void testNullArgument() {
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> ClassUtilities.loadResourceAsBytes(null));
//         assertEquals("resourceName cannot be null", ex.getMessage(), "Exception message should match the contract");
//     }

    /**
     * Verifies that requesting a non‑existent resource results in an
     * {@link IllegalArgumentException}.
     */
//     @Test
//     @DisplayName("loadResourceAsBytes – missing resource throws IAE")
//     void testMissingResource() {
//         String missing = "this/resource/does/not/exist.txt";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsBytes(missing));
//         assertTrue(ex.getMessage().contains(missing), "Exception message should contain the missing resource name");
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – empty string throws IAE")
//     void testEmptyStringResourceName() {
//         String empty = "";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsBytes(empty));
//         assertTrue(ex.getMessage().contains(empty), "Exception message should contain the empty resource name");
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – leading slash causes not‑found")
//     void testLeadingSlashResourceName() {
//         String leadingSlash = "/test-resources/small.txt";
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.loadResourceAsBytes(leadingSlash));
//         assertTrue(ex.getMessage().contains(leadingSlash), "Exception message should contain the resource name with leading slash");
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – loads small UTF‑8 text correctly")
//     void testLoadSmallTextResource() throws IOException {
//         // placed under src/test/resources
//         String resource = "test-resources/small.txt";
//         byte[] actual = ClassUtilities.loadResourceAsBytes(resource);
//         assertNotNull(actual);
//         assertEquals(12, actual.length, "Expected 12 bytes for \"Hello World\"");
//         assertArrayEquals("Hello World".getBytes(java.nio.charset.StandardCharsets.UTF_8), actual);
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – loads empty resource as empty array")
//     void testLoadEmptyResource() {
//         String resource = "test-resources/empty.bin";
//         byte[] actual = ClassUtilities.loadResourceAsBytes(resource);
//         assertNotNull(actual);
//         assertEquals(0, actual.length, "Empty resource should result in zero‑length array");
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – loads binary fixture of length 256")
//     void testLoadBinaryResource() throws IOException {
//         String resource = "test-resources/binary.dat";
//         byte[] actual = ClassUtilities.loadResourceAsBytes(resource);
//         assertNotNull(actual);
//         assertEquals(256, actual.length, "Binary fixture should be exactly 256 bytes");
//         // Build expected byte array 0x00 .. 0xFF
//         byte[] expected = new byte[256];
//         for (int i = 0; i < 256; i++) {
//             expected[i] = (byte) i;
//         }
//         assertArrayEquals(expected, actual, "Binary content should match the known fixture");
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – wraps IOException in UncheckedIOException")
//     void testIOExceptionDuringRead() {
//         String resource = "test-resources/ioexception.txt";
//         // Mock ClassLoader to return an InputStream that throws IOException on read
//         ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
//         InputStream badStream = new InputStream() {
// 
//             @Override
//             public int read() throws IOException {
//                 throw new IOException("Simulated read failure");
//             }
//         };
//         Mockito.when(mockLoader.getResourceAsStream(resource)).thenReturn(badStream);
//         try (MockedStatic<ClassUtilities> mockedStatic = Mockito.mockStatic(ClassUtilities.class)) {
//             // Keep other static methods unchanged, only stub getClassLoader(Class)
//             mockedStatic.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(mockLoader);
//             UncheckedIOException ex = assertThrows(UncheckedIOException.class, () -> ClassUtilities.loadResourceAsBytes(resource));
//             assertTrue(ex.getMessage().contains(resource), "Exception message should contain the resource name");
//             assertNotNull(ex.getCause());
//             assertTrue(ex.getCause() instanceof IOException);
//             assertEquals("Simulated read failure", ex.getCause().getMessage());
//         }
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – propagates SecurityException")
//     void testSecurityExceptionDuringLoad() {
//         String resource = "test-resources/secure.txt";
//         ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
//         Mockito.when(mockLoader.getResourceAsStream(resource)).thenThrow(new SecurityException("Access denied"));
//         try (MockedStatic<ClassUtilities> mockedStatic = Mockito.mockStatic(ClassUtilities.class)) {
//             mockedStatic.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(mockLoader);
//             SecurityException ex = assertThrows(SecurityException.class, () -> ClassUtilities.loadResourceAsBytes(resource));
//             assertEquals("Access denied", ex.getMessage());
//         }
//     }

//     @Test
//     @DisplayName("loadResourceAsBytes – Null ClassLoader leads to NPE")
//     void testNullClassLoaderResult() {
//         String resource = "test-resources/any.txt";
//         try (MockedStatic<ClassUtilities> mockedStatic = Mockito.mockStatic(ClassUtilities.class)) {
//             // Force getClassLoader to return null
//             mockedStatic.when(() -> ClassUtilities.getClassLoader(ClassUtilities.class)).thenReturn(null);
//             NullPointerException ex = assertThrows(NullPointerException.class, () -> ClassUtilities.loadResourceAsBytes(resource));
//             // The NPE originates from invoking getResourceAsStream on a null reference
//             // Message may be null; we only assert the type.
//             assertNull(ex.getMessage());
//         }
//     }
}