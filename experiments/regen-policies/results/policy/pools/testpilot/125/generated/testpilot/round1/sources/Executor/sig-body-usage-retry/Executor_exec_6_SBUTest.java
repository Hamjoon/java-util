package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThat;
import org.hamcrest.Matchers;

import java.io.File;
import java.io.IOException;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 * The test runs a very small shell/command that prints a known string
 * and verifies that the exit code, standard output and environment handling
 * work as expected.
 */
public class Executor_exec_6_SBUTest {

    @Test
    public void testExec() throws IOException, InterruptedException {
        // Determine platform‑specific command to print a string and an env variable.
        boolean windows = System.getProperty("os.name").toLowerCase().contains("win");
        String[] cmd;
        String[] env = {"FOO=BAR"};
        String expectedOutput;

        if (windows) {
            // Windows: use cmd.exe to echo a literal string and the env variable.
            // The command prints two lines: "hello" and the value of %FOO%.
            cmd = new String[]{"cmd.exe", "/c", "echo hello && echo %FOO%"};
            // cmd.exe adds a trailing carriage return; we trim later.
            expectedOutput = "hello\r\nBAR";
        } else {
            // Unix‑like: use sh -c to echo a literal string and the env variable.
            cmd = new String[]{"sh", "-c", "echo hello; echo $FOO"};
            expectedOutput = "hello\nBAR";
        }

        // Use the system temporary directory as a safe working directory.
        File workDir = new File(System.getProperty("java.io.tmpdir"));
        assertTrue("Work directory must exist", workDir.isDirectory());

        // Execute the command.
        Executor exec = new Executor();
        int exitCode = exec.exec(cmd, env, workDir);

        // Verify the process completed successfully.
        assertEquals("Process should exit with code 0", 0, exitCode);

        // Retrieve and normalise the captured output.
        String out = exec.getOut();
        // The Executor implementation may include a trailing newline; trim for comparison.
        out = out.trim();

        // Verify that both the literal string and the environment variable appear.
        assertThat("Standard output should contain the expected lines",
                out, Matchers.equalToIgnoringWhiteSpace(expectedOutput));

        // Ensure that no error output was produced.
        String err = exec.getError();
        assertTrue("Error stream should be empty", err == null || err.isEmpty());
    }
}
