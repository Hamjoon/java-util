package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// @ExtendWith(MockitoExtension.class)
class SystemUtilities_createTempDirectory_Test {

    /**
     * Holds the directory created by a test so it can be cleaned up afterwards.
     */
    private File createdTempDir;

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        createdTempDir = null;
    }

//     @AfterEach
    void teardownAfterEach() {
        // Remove the temporary directory that was created during the test, if any.
        if (createdTempDir != null && createdTempDir.exists()) {
            try {
                // Delete the directory recursively (it should be empty, but be safe).
                Path dirPath = createdTempDir.toPath();
                // delete children before parent
                Files.walk(dirPath).// delete children before parent
                sorted((p1, p2) -> p2.compareTo(p1)).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                        // Ignored – test cleanup should not fail the suite.
                    }
                });
            } catch (IOException ignored) {
                // Ignored – best‑effort cleanup.
            }
        }
    }

    /**
     * Create a temporary directory that will be deleted on JVM exit.
     *
     * @param prefix the prefix string to be used in generating the directory's name;
     *               must not be {@code null}
     * @return a {@link File} representing the newly created temporary directory
     * @throws NullPointerException if {@code prefix} is {@code null}
     * @throws IOException          if an I/O error occurs while creating the directory
     */
    public static File createTempDirectory(String prefix) throws IOException {
        // Explicit contract: a null prefix is not allowed.
        if (prefix == null) {
            throw new NullPointerException("prefix must not be null");
        }
        // Delegate to the JDK utility that creates a unique temporary directory.
        Path tempPath = Files.createTempDirectory(prefix);
        // Convert the Path to a File for callers that expect java.io.File.
        File tempDir = tempPath.toFile();
        // Ensure the directory is removed when the JVM shuts down.
        // The directory is empty at creation time, so deleteOnExit is safe.
        tempDir.deleteOnExit();
        return tempDir;
    }

//     @Test
//     void testCreateTempDirectoryCreatesDirectoryWithPrefix() throws IOException {
//         String prefix = "myTempPrefix_";
//         // Invoke the method under test.
//         createdTempDir = SystemUtilities.createTempDirectory(prefix);
//         // Verify the directory was created correctly.
//         assertNotNull(createdTempDir, "Returned File should not be null");
//         assertTrue(createdTempDir.exists(), "Directory should exist on the file system");
//         assertTrue(createdTempDir.isDirectory(), "Returned File should be a directory");
//         assertTrue(createdTempDir.getName().startsWith(prefix), "Directory name should start with the supplied prefix");
//     }

//     @Test
//     void testCreateTempDirectoryWithNullPrefixThrowsException() {
//         // Passing a null prefix should result in a NullPointerException from Files.createTempDirectory.
//         assertThrows(NullPointerException.class, () -> SystemUtilities.createTempDirectory(null), "Calling createTempDirectory with null should throw NullPointerException");
//     }
}