package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link Executor#exec(String[], String[], File)}.
 */
public class Executor_exec_6_SDUTest {

    @Test
    public void testExec() throws IOException {
        // --------------------------------------------------------------------
        // 1. Simple command without env or working directory
        // --------------------------------------------------------------------
        Executor execSimple = new Executor();
        String[] cmdEcho = {"echo", "hello-world"};
        int exitSimple = execSimple.exec(cmdEcho, null, null);
        assertEquals("Exit code for simple echo should be 0", 0, exitSimple);
        // echo adds a newline; trim to compare
        assertEquals("Output of simple echo should match", "hello-world", execSimple.getOut().trim());
        assertEquals("Error stream should be empty for simple echo", "", execSimple.getError().trim());

        // --------------------------------------------------------------------
        // 2. Command with custom environment variable
        //    Use 'printenv' (available on Unix-like systems) to read the variable.
        // --------------------------------------------------------------------
        Executor execEnv = new Executor();
        String[] cmdPrintEnv = {"printenv", "MY_TEST_VAR"};
        String[] env = {"MY_TEST_VAR=executor-test"};
        int exitEnv = execEnv.exec(cmdPrintEnv, env, null);
        assertEquals("Exit code for printenv should be 0", 0, exitEnv);
        assertEquals("Environment variable should be echoed back",
                "executor-test", execEnv.getOut().trim());
        assertEquals("Error stream should be empty for printenv", "", execEnv.getError().trim());

        // --------------------------------------------------------------------
        // 3. Command executed in a specific (temporary) working directory
        // --------------------------------------------------------------------
        File tempDir = Files.createTempDirectory("exec-test-dir").toFile();
        try {
            Executor execDir = new Executor();
            // 'pwd' prints the current working directory
            String[] cmdPwd = {"pwd"};
            int exitDir = execDir.exec(cmdPwd, null, tempDir);
            assertEquals("Exit code for pwd should be 0", 0, exitDir);
            // The output may contain a trailing newline; trim before comparison
            assertEquals("Working directory reported by pwd should match the temp dir",
                    tempDir.getAbsolutePath(), execDir.getOut().trim());
            assertEquals("Error stream should be empty for pwd", "", execDir.getError().trim());
        } finally {
            // Cleanup the temporary directory
            tempDir.delete();
        }

        // --------------------------------------------------------------------
        // 4. Combined test: env + working directory
        // --------------------------------------------------------------------
        File anotherTemp = Files.createTempDirectory("exec-test-dir2").toFile();
        try {
            Executor execCombined = new Executor();
            // Use a shell to echo the env var; this works on Unix-like systems.
            String[] cmdShell = {"sh", "-c", "echo $MY_COMBINED_VAR"};
            String[] combinedEnv = {"MY_COMBINED_VAR=combined"};
            int exitCombined = execCombined.exec(cmdShell, combinedEnv, anotherTemp);
            assertEquals("Exit code for combined test should be 0", 0, exitCombined);
            assertEquals("Combined env var should be printed",
                    "combined", execCombined.getOut().trim());
            assertEquals("Error stream should be empty for combined test", "", execCombined.getError().trim());
        } finally {
            anotherTemp.delete();
        }
    }
}
