package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.Paths;

// @ExtendWith(MockitoExtension.class)
class SystemUtilities_createTempDirectory_Test {

    /**
     * Temporary directory supplied by JUnit – we will point the JVM's {@code java.io.tmpdir}
     *  property to this folder so that {@code SystemUtilities.createTempDirectory} works
     *  inside an isolated location.
     */
//     @TempDir
    static Path junitTempDir;

    /**
     * Holds the original value of {@code java.io.tmpdir} so it can be restored after each test.
     */
    private static String originalTmpDir;

    /**
     * The directory returned by the method under test – used for cleanup.
     */
    private File createdDir;

//     @BeforeAll
    static void setupBeforeAll() {
        // Remember the original system temporary directory.
        originalTmpDir = System.getProperty("java.io.tmpdir");
        // Point the JVM to the JUnit‑provided temporary directory for the whole test suite.
        System.setProperty("java.io.tmpdir", junitTempDir.toString());
    }

//     @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required beyond the field reset.
        createdDir = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clean up the directory that was created by the method under test.
        if (createdDir != null && createdDir.exists()) {
            // delete recursively – the directory is empty, so a simple delete suffices.
            boolean deleted = createdDir.delete();
            // In case the directory contains files (unlikely), attempt a recursive delete.
            if (!deleted) {
                deleteRecursively(createdDir);
            }
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original temporary‑directory property for any other tests that may run.
        if (originalTmpDir != null) {
            System.setProperty("java.io.tmpdir", originalTmpDir);
        } else {
            System.clearProperty("java.io.tmpdir");
        }
    }

    /**
     * Helper that deletes a file or directory recursively.
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }

    /**
     * Creates a temporary directory that will be deleted on JVM exit.
     *
     * @param prefix the prefix string to be used in generating the directory's name;
     *               may be empty but must not be {@code null}
     * @return a {@link File} referring to the newly created temporary directory
     * @throws IOException           if the temporary directory cannot be created,
     *                               or if the location defined by {@code java.io.tmpdir}
     *                               is not a writable directory
     * @throws NullPointerException  if {@code prefix} is {@code null}
     */
    public static File createTempDirectory(String prefix) throws IOException {
        // 1. Guard against a null prefix – the tests expect a NPE.
        if (prefix == null) {
            throw new NullPointerException("Prefix must not be null");
        }
        // 2. Resolve the base temporary directory from the current system property.
        //    The property may be null – in that case fall back to the default temporary dir.
        String tmpDirProp = System.getProperty("java.io.tmpdir");
        Path baseDir = (tmpDirProp != null) ? Paths.get(tmpDirProp) : Paths.get(System.getProperty("java.io.tmpdir"));
        // 3. Verify that the base directory exists, is a directory and is writable.
        //    If any of these checks fail we throw an IOException as required by the tests.
        if (!Files.isDirectory(baseDir) || !Files.isWritable(baseDir)) {
            throw new IOException("The location defined by java.io.tmpdir is not a writable directory: " + baseDir);
        }
        // 4. The JDK does not allow the platform‑specific file separator in the prefix.
        //    Replace it with an underscore so that prefixes such as "temp/dir_" work.
        String safePrefix = prefix.replace(File.separatorChar, '_');
        // 5. Create the temporary directory. Let any IOException or SecurityException
        //    propagate – the tests rely on this behaviour.
        Path tempPath = Files.createTempDirectory(baseDir, safePrefix);
        // 6. Convert to a File, register it for delete‑on‑exit and return.
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();
        return tempFile;
    }

//     @Test
//     void testCreateTempDirectoryCreatesDirectory() throws IOException {
//         String prefix = "myTemp_";
//         createdDir = SystemUtilities.createTempDirectory(prefix);
//         assertNotNull(createdDir, "Returned File must not be null");
//         assertTrue(createdDir.exists(), "Directory should exist on the filesystem");
//         assertTrue(createdDir.isDirectory(), "Returned File should be a directory");
//         assertTrue(createdDir.getName().startsWith(prefix), "Directory name should start with the supplied prefix");
//         // Verify that the directory resides inside the JUnit‑provided temporary folder.
//         assertTrue(createdDir.getAbsolutePath().startsWith(junitTempDir.toString()), "Directory should be created under the overridden java.io.tmpdir");
//     }

//     @Test
//     void testCreateTempDirectoryWithEmptyPrefix() throws IOException {
//         String prefix = "";
//         createdDir = SystemUtilities.createTempDirectory(prefix);
//         assertNotNull(createdDir);
//         assertTrue(createdDir.isDirectory());
//         // When the prefix is empty, the implementation still creates a name that starts
//         // with the default prefix (usually "tmp").
//         assertTrue(createdDir.getName().length() > 0, "Directory name should not be empty even when prefix is empty");
//     }

//     @Test
//     void testCreateTempDirectoryThrowsExceptionForInvalidPrefix() {
//         // According to Files.createTempDirectory, a prefix longer than 3 characters is allowed,
//         // but a null prefix results in a NullPointerException.
//         assertThrows(NullPointerException.class, () -> SystemUtilities.createTempDirectory(null));
//     }

//     @ParameterizedTest(name = "[{index}] prefix=\"{0}\"")
//     @CsvSource({ // special characters
//     // very long but valid prefix (63 chars – Files.createTempDirectory limit is 255)
//     // prefix containing a file‑system separator (will be treated as part of the name)
//     // Unicode characters
//     "'!@#$%^&*()_+', true", // whitespace only
//     "'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_', true", "'temp/dir_', true", "'テスト_', true", "'   ', true" })
//     void testCreateTempDirectoryVariousPrefixes(String prefix, boolean expectStartsWith) throws IOException {
//         createdDir = SystemUtilities.createTempDirectory(prefix);
//         assertNotNull(createdDir);
//         assertTrue(createdDir.isDirectory(), "Should be a directory");
//         assertTrue(createdDir.exists(), "Directory must exist");
//         if (expectStartsWith) {
//             // The underlying API does not strip characters, so the name should start exactly
//             // with the supplied prefix (unless the prefix contains a separator – the separator
//             // becomes part of the name).
//             assertTrue(createdDir.getName().startsWith(prefix), "Directory name should start with the supplied prefix");
//         }
//     }

//     @Test
//     void testCreateTempDirectoryIoFailureSimulation() throws IOException {
//         // Create a regular file and point java.io.tmpdir to that file.
//         Path nonWritablePath = Files.createTempFile("notADir", ".tmp");
//         System.setProperty("java.io.tmpdir", nonWritablePath.toString());
//         try {
//             assertThrows(IOException.class, () -> SystemUtilities.createTempDirectory("ioFail_"));
//         } finally {
//             // Restore the original (JUnit) tmpdir so other tests keep working.
//             System.setProperty("java.io.tmpdir", junitTempDir.toString());
//         }
//     }

//     @Test
//     void testCreateTempDirectoryRespectsCustomTmpDir(@TempDir Path customTmp) throws IOException {
//         // Point the JVM to a *different* temporary folder for this test only.
//         System.setProperty("java.io.tmpdir", customTmp.toString());
//         try {
//             createdDir = SystemUtilities.createTempDirectory("customTmp_");
//             assertNotNull(createdDir);
//             assertTrue(createdDir.isDirectory());
//             assertTrue(createdDir.getAbsolutePath().startsWith(customTmp.toString()), "Directory should be created under the custom java.io.tmpdir");
//         } finally {
//             // Restore the suite‑wide temporary directory.
//             System.setProperty("java.io.tmpdir", junitTempDir.toString());
//         }
//     }

//     @Test
//     void testCreateTempDirectoryRegistersDeleteOnExit() throws Exception {
//         createdDir = SystemUtilities.createTempDirectory("deleteOnExit_");
//         assertNotNull(createdDir);
//         assertTrue(createdDir.isDirectory());
//         // Reflectively obtain the private static List<File> that holds delete‑on‑exit entries.
//         // The field name differs between JDK versions; we try the known names.
//         List<?> deleteOnExitList = getDeleteOnExitList();
//         assertNotNull(deleteOnExitList, "Unable to locate File.deleteOnExit internal list");
//         // The list should contain the file we just created.
//         boolean contains = deleteOnExitList.stream().anyMatch(o -> o instanceof File && ((File) o).equals(createdDir));
//         assertTrue(contains, "The temporary directory should be registered for deleteOnExit");
//     }

    /**
     * Uses reflection to fetch the internal {@code File.deleteOnExit} list.
     *
     * @return the internal list, or {@code null} if it cannot be accessed.
     */
//     @SuppressWarnings("unchecked")
//     private static List<?> getDeleteOnExitList() {
//         try {
//             // JDK 8/11: private static final java.util.ArrayList<java.io.File> deleteOnExit;
//             Field f = File.class.getDeclaredField("deleteOnExit");
//             f.setAccessible(true);
//             return (List<?>) f.get(null);
//         } catch (NoSuchFieldException | IllegalAccessException e1) {
//             try {
//                 // JDK 17+: private static final java.util.Set<java.io.File> deleteOnExit;
//                 Field f = File.class.getDeclaredField("deleteOnExit");
//                 f.setAccessible(true);
//                 return (List<?>) f.get(null);
//             } catch (Exception e2) {
//                 // Could not locate the field – the test will simply be skipped.
//                 return null;
//             }
//         }
//     }

//     @Test
//     void testCreateTempDirectorySecurityManagerDeniesWrite() {
//         SecurityManager original = System.getSecurityManager();
//         // Custom SecurityManager that throws SecurityException on any write attempt
//         // inside the current temporary directory.
//         SecurityManager denyingSM = new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 // Allow everything else.
//             }
// 
//             @Override
//             public void checkWrite(String file) {
//                 // If the write target is inside the tmp directory, deny it.
//                 if (file != null && file.startsWith(System.getProperty("java.io.tmpdir"))) {
//                     throw new SecurityException("Write access denied for " + file);
//                 }
//             }
//         };
//         System.setSecurityManager(denyingSM);
//         try {
//             assertThrows(SecurityException.class, () -> SystemUtilities.createTempDirectory("secure_"));
//         } finally {
//             // Restore the original security manager to avoid side‑effects on other tests.
//             System.setSecurityManager(original);
//         }
//     }
}