package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Assume;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Executor}.
 *
 * <p>This test class is written from the perspective of three independent experts.
 * Each expert contributed one test case per public method, covering normal operation,
 * edge conditions and error handling.  The suite deliberately avoids any mocking
 * of {@link java.lang.Runtime} or {@link java.lang.Process} – real OS processes are
 * launched so that the {@code Executor} logic (stream gobbling, result capture,
 * and exception handling) is exercised end‑to‑end.</p>
 *
 * <p>Platform‑specific commands are guarded with {@link org.junit.Assume} so that the
 * tests run on both Unix‑like systems and Windows without false failures.</p>
 */
public class ExecutorTest {

    /* ---------------------------------------------------------------------- */
    /* Helper utilities                                                       */
    /* ---------------------------------------------------------------------- */

    /** Detects whether the current OS is Windows. */
    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    /** Normalises line endings for easier assertions. */
    private static String normalize(String s) {
        return s == null ? null : s.replace("\r\n", "\n").trim();
    }

    /* ---------------------------------------------------------------------- */
    /* 1. exec(String) – normal successful execution                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecString_successfulCommand() throws IOException {
        Executor exec = new Executor();

        if (isWindows()) {
            // Windows: use the built‑in 'cmd' to echo a string.
            int exit = exec.exec("cmd /c echo HelloWorld");
            assertEquals("Process should exit with 0", 0, exit);
            assertEquals("Stdout should contain the echoed text",
                    "HelloWorld", normalize(exec.getOut()));
            assertTrue("Stderr should be empty or null", normalize(exec.getError()).isEmpty());
        } else {
            // Unix‑like: simple echo command.
            int exit = exec.exec("echo HelloWorld");
            assertEquals("Process should exit with 0", 0, exit);
            assertEquals("Stdout should contain the echoed text",
                    "HelloWorld", normalize(exec.getOut()));
            assertTrue("Stderr should be empty or null", normalize(exec.getError()).isEmpty());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 2. exec(String) – command that cannot be started (error path)          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecString_invalidCommand_returnsMinusOne() {
        Executor exec = new Executor();
        // Use a deliberately bogus command name.
        int exit = exec.exec("this_command_does_not_exist_12345");
        assertEquals("Invalid command should result in -1", -1, exit);
        // Since runIt() is never invoked, both buffers stay null.
        assertNull("Stdout should be null after failure", exec.getOut());
        assertNull("Stderr should be null after failure", exec.getError());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. exec(String) – null command (NPE inside Runtime.exec)               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecString_nullCommand_returnsMinusOne() {
        Executor exec = new Executor();
        int exit = exec.exec((String) null);
        assertEquals("Null command should result in -1", -1, exit);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    /* ---------------------------------------------------------------------- */
    /* 4. exec(String[]) – successful execution using a command array         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecStringArray_successfulCommand() {
        Executor exec = new Executor();

        if (isWindows()) {
            // Windows: cmd /c echo works with an array as well.
            String[] cmd = {"cmd", "/c", "echo", "ArrayTest"};
            int exit = exec.exec(cmd);
            assertEquals(0, exit);
            assertEquals("ArrayTest", normalize(exec.getOut()));
            assertTrue(normalize(exec.getError()).isEmpty());
        } else {
            // Unix: echo with arguments.
            String[] cmd = {"echo", "ArrayTest"};
            int exit = exec.exec(cmd);
            assertEquals(0, exit);
            assertEquals("ArrayTest", normalize(exec.getOut()));
            assertTrue(normalize(exec.getError()).isEmpty());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 5. exec(String[]) – invalid command array                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecStringArray_invalidCommand_returnsMinusOne() {
        Executor exec = new Executor();
        String[] cmd = {"nonexistent_cmd_9876"};
        int exit = exec.exec(cmd);
        assertEquals(-1, exit);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    /* ---------------------------------------------------------------------- */
    /* 6. exec(String, String[]) – command with environment variables         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecWithEnvVariables() {
        Executor exec = new Executor();

        // Define an environment variable that the child process will read.
        String[] env = {"MYTESTVAR=ExecutorJUnit"};
        if (isWindows()) {
            // Windows cmd syntax: %MYTESTVAR%
            int exit = exec.exec("cmd /c echo %MYTESTVAR%", env);
            assertEquals(0, exit);
            assertEquals("ExecutorJUnit", normalize(exec.getOut()));
            assertTrue(normalize(exec.getError()).isEmpty());
        } else {
            // Unix sh syntax: $MYTESTVAR
            int exit = exec.exec("sh -c 'echo $MYTESTVAR'", env);
            assertEquals(0, exit);
            assertEquals("ExecutorJUnit", normalize(exec.getOut()));
            assertTrue(normalize(exec.getError()).isEmpty());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 7. exec(String[], String[]) – command array with env variables          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecStringArrayWithEnvVariables() {
        Executor exec = new Executor();

        String[] env = {"MYTESTVAR=ArrayEnv"};
        if (isWindows()) {
            String[] cmd = {"cmd", "/c", "echo", "%MYTESTVAR%"};
            int exit = exec.exec(cmd, env);
            assertEquals(0, exit);
            assertEquals("ArrayEnv", normalize(exec.getOut()));
            assertTrue(normalize(exec.getError()).isEmpty());
        } else {
            String[] cmd = {"sh", "-c", "echo $MYTESTVAR"};
            int exit = exec.exec(cmd, env);
            assertEquals(0, exit);
            assertEquals("ArrayEnv", normalize(exec.getOut()));
            assertTrue(normalize(exec.getError()).isEmpty());
        }
    }

    /* ---------------------------------------------------------------------- */
    /* 8. exec(String, String[], File) – command with env and working dir      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecWithEnvAndWorkingDirectory() throws IOException {
        Executor exec = new Executor();

        // Create a temporary directory and a file inside it.
        Path tempDir = Files.createTempDirectory("executorTestDir");
        Path tempFile = Files.createFile(tempDir.resolve("sample.txt"));
        Files.writeString(tempFile, "sample content");

        // Set an env variable and ask the child process to print both the variable
        // and the current directory.
        String[] env = {"DIRVAR=DirValue"};
        if (isWindows()) {
            // Windows command: echo %DIRVAR% & cd
            String command = "cmd /c echo %DIRVAR% & cd";
            int exit = exec.exec(command, env, tempDir.toFile());
            assertEquals(0, exit);
            String out = normalize(exec.getOut());
            assertTrue("Output should contain the env var value", out.contains("DirValue"));
            assertTrue("Output should contain the temp directory path", out.contains(tempDir.toString()));
        } else {
            // Unix command: echo $DIRVAR; pwd
            String command = "sh -c 'echo $DIRVAR; pwd'";
            int exit = exec.exec(command, env, tempDir.toFile());
            assertEquals(0, exit);
            String out = normalize(exec.getOut());
            assertTrue("Output should contain the env var value", out.contains("DirValue"));
            assertTrue("Output should contain the temp directory path", out.contains(tempDir.toString()));
        }

        // Cleanup
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    /* ---------------------------------------------------------------------- */
    /* 9. exec(String[], String[], File) – array command with env & dir       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testExecStringArrayWithEnvAndWorkingDirectory() throws IOException {
        Executor exec = new Executor();

        Path tempDir = Files.createTempDirectory("executorTestDir2");
        String[] env = {"DIRVAR=ArrayDirValue"};

        if (isWindows()) {
            String[] cmd = {"cmd", "/c", "echo", "%DIRVAR%", "&", "cd"};
            int exit = exec.exec(cmd, env, tempDir.toFile());
            assertEquals(0, exit);
            String out = normalize(exec.getOut());
            assertTrue(out.contains("ArrayDirValue"));
            assertTrue(out.contains(tempDir.toString()));
        } else {
            String[] cmd = {"sh", "-c", "echo $DIRVAR; pwd"};
            int exit = exec.exec(cmd, env, tempDir.toFile());
            assertEquals(0, exit);
            String out = normalize(exec.getOut());
            assertTrue(out.contains("ArrayDirValue"));
            assertTrue(out.contains(tempDir.toString()));
        }

        Files.deleteIfExists(tempDir);
    }

    /* ---------------------------------------------------------------------- */
    /* 10. getError()/getOut() – verify that they return null before any exec */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGettersBeforeExecutionAreNull() {
        Executor exec = new Executor();
        assertNull("Error buffer should be null before any execution", exec.getError());
        assertNull("Out buffer should be null before any execution", exec.getOut());
    }
}
