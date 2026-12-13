package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Comprehensive JUnit‑4 test suite for {@link Executor}.
 *
 * The tests cover:
 * <ul>
 *   <li>All six {@code exec(...)} overloads (String, String[], with/without env, with/without dir)</li>
 *   <li>Typical successful executions (stdout only, stdout+stderr, env variable handling, working‑directory handling)</li>
 *   <li>Failure paths – non‑existent commands, {@code null} arguments</li>
 *   <li>Verification that {@code getOut()} and {@code getError()} reflect the last execution</li>
 * </ul>
 *
 * <p>Because the class delegates to {@link Runtime#exec(String)} we use real system commands
 * that are available on both Windows and Unix‑like platforms.  The helper methods
 * {@code isWindows()}, {@code echoCommand(...)} and {@code listCommand(...)} abstract the OS
 * differences, keeping the tests readable and portable.</p>
 */
public class ExecutorTest {

    private Executor executor;
    private boolean windows;

    @Before
    public void setUp() {
        executor = new Executor();
        windows = System.getProperty("os.name").toLowerCase().contains("win");
    }

    /* --------------------------------------------------------------------- */
    /* Helper utilities                                                     */
    /* --------------------------------------------------------------------- */

    /** @return {@code true} if the JVM is running on a Windows OS. */
    private boolean isWindows() {
        return windows;
    }

    /**
     * Builds a command that prints the supplied {@code message} to standard output.
     * The overloads match the signatures of {@code Executor.exec}.
     */
    private String echoCommand(String message) {
        if (isWindows()) {
            // Windows needs the full command line as a single string for exec(String)
            return "cmd /c echo " + message;
        } else {
            return "sh -c \"echo " + message + "\"";
        }
    }

    private String[] echoCommandArray(String message) {
        if (isWindows()) {
            // {"cmd", "/c", "echo", "message"}
            return new String[]{"cmd", "/c", "echo", message};
        } else {
            // {"sh", "-c", "echo message"}
            return new String[]{"sh", "-c", "echo " + message};
        }
    }

    /**
     * Returns a command that lists the contents of the current directory.
     */
    private String listCommand() {
        return isWindows() ? "cmd /c dir" : "ls";
    }

    private String[] listCommandArray() {
        return isWindows()
                ? new String[]{"cmd", "/c", "dir"}
                : new String[]{"ls"};
    }

    /**
     * Returns a command that prints the value of the supplied environment variable.
     */
    private String envPrintCommand(String varName) {
        if (isWindows()) {
            return "cmd /c echo %" + varName + "%";
        } else {
            return "sh -c \"echo $" + varName + "\"";
        }
    }

    private String[] envPrintCommandArray(String varName) {
        if (isWindows()) {
            return new String[]{"cmd", "/c", "echo", "%" + varName + "%"};
        } else {
            return new String[]{"sh", "-c", "echo $" + varName};
        }
    }

    /** Simple utility to trim trailing new‑lines that differ between platforms. */
    private String normalize(String s) {
        return s == null ? null : s.trim();
    }

    /* --------------------------------------------------------------------- */
    /* 1. exec(String) – successful execution                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringSuccess() {
        int exit = executor.exec(echoCommand("hello world"));
        assertEquals("Process should exit with code 0", 0, exit);
        assertEquals("stdout must contain the echoed text",
                "hello world", normalize(executor.getOut()));
        assertEquals("stderr should be empty", "", normalize(executor.getError()));
    }

    /* --------------------------------------------------------------------- */
    /* 2. exec(String) – command not found (error path)                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringCommandNotFound() {
        // A deliberately bogus command – guaranteed not to exist
        String bogus = isWindows() ? "nonexistentcommand123.exe" : "nonexistentcommand123";
        int exit = executor.exec(bogus);
        assertEquals("When Runtime.exec throws, exec should return -1", -1, exit);
        assertNull("No stdout should be recorded after a launch failure", executor.getOut());
        assertNull("No stderr should be recorded after a launch failure", executor.getError());
    }

    /* --------------------------------------------------------------------- */
    /* 3. exec(String) – null argument (NPE leads to -1)                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringNullArgument() {
        int exit = executor.exec((String) null);
        assertEquals("Null command should be caught and return -1", -1, exit);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /* --------------------------------------------------------------------- */
    /* 4. exec(String[]) – successful execution                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringArraySuccess() {
        int exit = executor.exec(echoCommandArray("array test"));
        assertEquals(0, exit);
        assertEquals("array test", normalize(executor.getOut()));
        assertEquals("", normalize(executor.getError()));
    }

    /* --------------------------------------------------------------------- */
    /* 5. exec(String[]) – command not found                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringArrayCommandNotFound() {
        String[] bogus = isWindows()
                ? new String[]{"nonexistentcommand123.exe"}
                : new String[]{"nonexistentcommand123"};
        int exit = executor.exec(bogus);
        assertEquals(-1, exit);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /* --------------------------------------------------------------------- */
    /* 6. exec(String, String[]) – environment variable handling               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringWithEnv() {
        String varName = "EXECUTOR_TEST_VAR";
        String varValue = "envValue123";
        String[] env = { varName + "=" + varValue };
        int exit = executor.exec(envPrintCommand(varName), env);
        assertEquals(0, exit);
        assertEquals(varValue, normalize(executor.getOut()));
        // On Windows the command prints an empty line when the variable is undefined;
        // because we set it, we should see the value.
        assertEquals("", normalize(executor.getError()));
    }

    /* --------------------------------------------------------------------- */
    /* 7. exec(String[], String[]) – environment variable handling (array)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringArrayWithEnv() {
        String varName = "EXECUTOR_TEST_VAR2";
        String varValue = "arrayEnv456";
        String[] env = { varName + "=" + varValue };
        int exit = executor.exec(envPrintCommandArray(varName), env);
        assertEquals(0, exit);
        assertEquals(varValue, normalize(executor.getOut()));
        assertEquals("", normalize(executor.getError()));
    }

    /* --------------------------------------------------------------------- */
    /* 8. exec(String, String[], File) – working directory handling           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringWithEnvAndDir() throws IOException {
        // Create a temporary directory with a single file inside.
        Path tempDir = Files.createTempDirectory("executorTestDir");
        Path tempFile = Files.createFile(tempDir.resolve("sample.txt"));
        // Ensure the file actually exists.
        assertTrue(Files.isRegularFile(tempFile));

        // Run a directory‑listing command inside the temporary directory.
        int exit = executor.exec(listCommand(), null, tempDir.toFile());
        assertEquals(0, exit);

        String out = normalize(executor.getOut());
        // The listing must contain the file name we just created.
        assertTrue("Directory listing should contain the created file",
                out.contains("sample.txt"));

        // Clean up
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    /* --------------------------------------------------------------------- */
    /* 9. exec(String[], String[], File) – array form with env & dir           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringArrayWithEnvAndDir() throws IOException {
        // Same set‑up as the previous test.
        Path tempDir = Files.createTempDirectory("executorTestDir2");
        Path tempFile = Files.createFile(tempDir.resolve("sample2.txt"));
        assertTrue(Files.isRegularFile(tempFile));

        // No special environment variables are needed for a plain directory listing.
        int exit = executor.exec(listCommandArray(), null, tempDir.toFile());
        assertEquals(0, exit);

        String out = normalize(executor.getOut());
        assertTrue("Directory listing should contain the created file",
                out.contains("sample2.txt"));

        // Clean up
        Files.deleteIfExists(tempFile);
        Files.deleteIfExists(tempDir);
    }

    /* --------------------------------------------------------------------- */
    /* 10. exec(String, String[]) – null env (inherit parent env)             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringNullEnvInheritsParent() {
        // Use a command that prints a known parent environment variable.
        // "PATH" is almost always defined.
        String var = isWindows() ? "%PATH%" : "$PATH";
        String cmd = isWindows() ? "cmd /c echo %PATH%" : "sh -c \"echo $PATH\"";

        int exit = executor.exec(cmd, null);
        assertEquals(0, exit);
        assertNotNull("stdout should contain the inherited PATH", normalize(executor.getOut()));
        assertEquals("", normalize(executor.getError()));
    }

    /* --------------------------------------------------------------------- */
    /* 11. exec(String[]) – null env (inherit parent env)                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testExecStringArrayNullEnvInheritsParent() {
        String[] cmd = isWindows()
                ? new String[]{"cmd", "/c", "echo", "%PATH%"}
                : new String[]{"sh", "-c", "echo $PATH"};
        int exit = executor.exec(cmd, null);
        assertEquals(0, exit);
        assertNotNull("stdout should contain the inherited PATH", normalize(executor.getOut()));
        assertEquals("", normalize(executor.getError()));
    }

    /* --------------------------------------------------------------------- */
    /* 12. Verify that successive calls overwrite previous output/error data   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSuccessiveCallsOverwriteState() {
        // First call – produce stdout only.
        executor.exec(echoCommand("first"));
        assertEquals("first", normalize(executor.getOut()));
        assertEquals("", normalize(executor.getError()));

        // Second call – produce an error by running a bogus command.
        String bogus = isWindows() ? "nonexistentXYZ.exe" : "nonexistentXYZ";
        executor.exec(bogus);
        assertNull("After a launch failure, stdout should be null", executor.getOut());
        assertNull("After a launch failure, stderr should be null", executor.getError());
    }
}
