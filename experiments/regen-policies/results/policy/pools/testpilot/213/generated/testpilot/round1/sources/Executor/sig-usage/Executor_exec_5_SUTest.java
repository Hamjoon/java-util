package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link Executor#exec(String, String[], File)} method.
 * The test creates a temporary working directory, runs the "pwd" command
 * inside that directory and verifies that the exit code is zero,
 * the standard output matches the directory path, and no error output is produced.
 */
public class Executor_exec_5_SUTest {

    @Test
    public void testExec() throws Exception {
        // Arrange: create a temporary directory to act as the working directory
        Path tempDirPath = Files.createTempDirectory("executor-test-");
        File workDir = tempDirPath.toFile();

        // Ensure the temporary directory is removed after the test
        try {
            Executor executor = new Executor();

            // Act: execute the "pwd" command (print working directory) in the temporary directory
            int exitCode = executor.exec("pwd", null, workDir);

            // Assert: the command should succeed (exit code 0)
            assertEquals("The exit code should be 0 for a successful command", 0, exitCode);

            // The standard output should be the absolute path of the working directory (trimmed of newline)
            String stdout = executor.getOut().trim();
            assertEquals("The stdout should contain the working directory path",
                    workDir.getAbsolutePath(), stdout);

            // There should be no error output
            String stderr = executor.getError().trim();
            assertTrue("The stderr should be empty for a successful command", stderr.isEmpty());
        } finally {
            // Cleanup: delete the temporary directory recursively
            Files.walk(tempDirPath)
                 .map(Path::toFile)
                 .sorted((a, b) -> b.compareTo(a)) // delete children before parent
                 .forEach(File::delete);
        }
    }
}
