package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SystemUtilities_createTempDirectory_Test{

    /** Holds the directory created by a test so it can be cleaned up afterwards. */
    private File createdTempDir;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        createdTempDir = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove the temporary directory that was created during the test, if any.
        if (createdTempDir != null && createdTempDir.exists()) {
            try {
                // Delete the directory recursively (it should be empty, but be safe).
                Path dirPath = createdTempDir.toPath();
                Files.walk(dirPath)
                        .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parent
                        .forEach(p -> {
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

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    void testCreateTempDirectoryCreatesDirectoryWithPrefix() throws IOException {
        String prefix = "myTempPrefix_";

        // Invoke the method under test.
        createdTempDir = SystemUtilities.createTempDirectory(prefix);

        // Verify the directory was created correctly.
        assertNotNull(createdTempDir, "Returned File should not be null");
        assertTrue(createdTempDir.exists(), "Directory should exist on the file system");
        assertTrue(createdTempDir.isDirectory(), "Returned File should be a directory");
        assertTrue(createdTempDir.getName().startsWith(prefix),
                "Directory name should start with the supplied prefix");
    }

    @Test
    void testCreateTempDirectoryWithNullPrefixThrowsException() {
        // Passing a null prefix should result in a NullPointerException from Files.createTempDirectory.
        assertThrows(NullPointerException.class,
                () -> SystemUtilities.createTempDirectory(null),
                "Calling createTempDirectory with null should throw NullPointerException");
    }
}