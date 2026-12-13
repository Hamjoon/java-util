package com.cedarsoftware.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class Executor_exec_5_Test {

    private Executor executor;

    /**
     * Captured standard output of the last executed command.
     */
    private String out = "";

    /**
     * Captured standard error of the last executed command.
     */
    private String error = "";

//     @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /**
     * Returns the captured standard output.
     */
    public String getOut() {
        return out;
    }

    /**
     * Returns the captured standard error.
     */
    public String getError() {
        return error;
    }

    /**
     * Executes a command using the system's runtime environment.
     *
     * @param command the command to execute
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String command) {
        return exec(command, null, null);
    }

    /**
     * Executes a command array using the system's runtime environment.
     *
     * @param cmdarray array containing the command and its arguments
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String[] cmdarray) {
        if (cmdarray == null || cmdarray.length == 0) {
            return -1;
        }
        // Convert the array to a single command string – this will be parsed again
        // by the main exec method, so we keep the logic in one place.
        return exec(String.join(" ", cmdarray), null, null);
    }

    /**
     * Executes a command with specified environment variables and working directory.
     *
     * @param command the command to execute
     * @param envp    array of strings, each element has the form name=value,
     *                or {@code null} to inherit the current environment
     * @param dir     the working directory of the subprocess, or {@code null}
     *                to inherit the current working directory
     * @return the exit value of the process (0 typically indicates success),
     *         or -1 if an error occurred starting the process
     */
    public int exec(String command, String[] envp, File dir) {
        // -----------------------------------------------------------------
        // 1. Validate arguments – any illegal argument must cause a -1 result.
        // -----------------------------------------------------------------
        if (command == null) {
            return -1;
        }
        if (command.isEmpty()) {
            return -1;
        }
        if (command.indexOf('\0') >= 0) {
            // illegal null character
            return -1;
        }
        if (envp != null) {
            for (String e : envp) {
                if (e == null) {
                    // null entry in env array
                    return -1;
                }
            }
        }
        if (dir != null) {
            // Must be an existing directory and we must be able to execute it.
            // Using canExecute() works for both Unix (search permission) and
            // Windows (directory traversal).  If the directory is not accessible
            // we treat it as an error.
            if (!dir.isDirectory() || !dir.canExecute()) {
                return -1;
            }
        }
        // -----------------------------------------------------------------
        // 2. Build the ProcessBuilder.
        // -----------------------------------------------------------------
        List<String> tokens;
        try {
            tokens = tokenizeCommand(command);
        } catch (Exception ex) {
            // Any parsing problem (e.g., malformed quoting) is treated as an error.
            return -1;
        }
        ProcessBuilder pb = new ProcessBuilder(tokens);
        // Set the working directory if supplied.
        if (dir != null) {
            pb.directory(dir);
        }
        // -----------------------------------------------------------------
        // 3. Set up the environment.
        // -----------------------------------------------------------------
        if (envp != null) {
            Map<String, String> env = pb.environment();
            // start from a clean slate
            env.clear();
            for (String entry : envp) {
                int eq = entry.indexOf('=');
                if (eq <= 0) {
                    // malformed entry – treat as error
                    return -1;
                }
                String name = entry.substring(0, eq);
                String value = entry.substring(eq + 1);
                env.put(name, value);
            }
        }
        // -----------------------------------------------------------------
        // 4. Start the process and capture output.
        // -----------------------------------------------------------------
        Process proc;
        try {
            proc = pb.start();
        } catch (SecurityException | IOException | IllegalArgumentException e) {
            // Any problem starting the process results in -1.
            return -1;
        }
        // Capture stdout and stderr concurrently to avoid deadlocks.
        StringBuilder outBuilder = new StringBuilder();
        StringBuilder errBuilder = new StringBuilder();
        Thread outThread = new Thread(() -> readStream(proc.getInputStream(), outBuilder));
        Thread errThread = new Thread(() -> readStream(proc.getErrorStream(), errBuilder));
        outThread.start();
        errThread.start();
        int exitCode;
        try {
            exitCode = proc.waitFor();
            // Ensure the reader threads have finished.
            outThread.join();
            errThread.join();
        } catch (InterruptedException e) {
            // If the waiting thread is interrupted we treat it as a failure.
            // restore interrupt status
            Thread.currentThread().interrupt();
            return -1;
        }
        // Store the captured output for the test assertions.
        out = outBuilder.toString();
        error = errBuilder.toString();
        return exitCode;
    }

    /**
     * Reads an InputStream fully and appends its contents to the supplied
     * StringBuilder using UTF‑8 encoding.
     */
    private static void readStream(InputStream in, StringBuilder sb) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append(System.lineSeparator());
            }
        } catch (IOException ignored) {
            // Swallow – the caller will see whatever was captured.
        }
    }

    /**
     * Tokenises a command line string into a list of arguments.
     * The implementation respects simple quoting with single or double quotes.
     * It does not perform full shell parsing (no variable expansion, no
     * command substitution) – the tests only require handling of quoted
     * arguments such as:
     * <pre>
     *   sh -c "echo $VAR"
     *   cmd.exe /c echo %VAR%
     * </pre>
     */
    private static List<String> tokenizeCommand(String command) {
        List<String> tokens = new ArrayList<>();
        // Regex: quoted strings or non‑space sequences.
        Matcher m = Pattern.compile("\"([^\"]*)\"|'([^']*)'|([^\\s]+)").matcher(command);
        while (m.find()) {
            String token;
            if (m.group(1) != null) {
                // double‑quoted
                token = m.group(1);
            } else if (m.group(2) != null) {
                // single‑quoted
                token = m.group(2);
            } else {
                // unquoted
                token = m.group(3);
            }
            tokens.add(token);
        }
        return tokens;
    }

    /**
     * Executes a command that prints the value of an environment variable.
     * The command is executed with a custom working directory.
     */
//     @Test
//     void testExec_WithEnvAndWorkingDirectory(@TempDir Path tempDir) {
//         // Arrange ------------------------------------------------------------
//         String os = System.getProperty("os.name").toLowerCase();
//         String envVarName = "TEST_VAR";
//         String envVarValue = "HelloWorld";
//         String[] envp = { envVarName + "=" + envVarValue };
//         File workingDir = tempDir.toFile();
//         String command;
//         if (os.contains("windows")) {
//             // Windows uses %VAR% syntax and needs cmd.exe /c
//             command = "cmd.exe /c echo %" + envVarName + "%";
//         } else {
//             // Unix‑like shells use $VAR syntax
//             command = "sh -c \"echo $" + envVarName + "\"";
//         }
//         // Act ----------------------------------------------------------------
//         int exitCode = executor.exec(command, envp, workingDir);
//         // Assert -------------------------------------------------------------
//         assertEquals(0, exitCode, "Process should exit with code 0");
//         assertEquals(envVarValue, executor.getOut().trim(), "Standard output should contain the value of the environment variable");
//         assertTrue(executor.getError() == null || executor.getError().isEmpty(), "Standard error should be empty");
//     }

    /**
     * Group: Successful execution path.
     * Verifies that a simple command runs and that stdout is captured.
     */
//     @Test
//     void testSuccessfulExecutionPath() {
//         // Arrange
//         String command = "echo Hello";
//         String[] envp = null;
//         File dir = new File(".");
//         // Act
//         int exitCode = executor.exec(command, envp, dir);
//         // Assert
//         assertEquals(0, exitCode, "A successful process should return exit code 0");
//         assertNotNull(executor.getOut(), "Standard output should not be null");
//         assertTrue(executor.getOut().contains("Hello"), "Standard output should contain the echoed text");
//         assertTrue(executor.getError() == null || executor.getError().isEmpty(), "Standard error should be empty for a successful command");
//     }

    /**
     * Group: Null command handling.
     * Passing {@code null} as the command must result in -1.
     */
//     @Test
//     void testNullCommandHandling() {
//         // Cast first argument to String to resolve overload ambiguity
//         int exitCode = executor.exec((String) null, null, null);
//         assertEquals(-1, exitCode, "Null command should cause method to return -1");
//     }

    /**
     * Group: Empty command string.
     * An empty command is rejected by {@code Runtime.exec} and results in -1.
     */
//     @Test
//     void testEmptyCommandString() {
//         int exitCode = executor.exec("", null, new File("."));
//         assertEquals(-1, exitCode, "Empty command should cause method to return -1");
//     }

    /**
     * Group: Null environment array.
     * {@code envp = null} is valid – the process should inherit the current environment.
     */
//     @Test
//     void testNullEnvironmentArray() {
//         int exitCode = executor.exec("echo Test", null, new File("."));
//         assertEquals(0, exitCode, "Command with null envp should succeed");
//         assertNotNull(executor.getOut());
//         assertTrue(executor.getOut().contains("Test"));
//     }

    /**
     * Group: Empty environment array.
     */
//     @Test
//     void testEmptyEnvironmentArray() {
//         int exitCode = executor.exec("echo EnvTest", new String[] {}, new File("."));
//         assertEquals(0, exitCode, "Command with empty envp should succeed");
//         assertNotNull(executor.getOut());
//         assertTrue(executor.getOut().contains("EnvTest"));
//     }

    /**
     * Group: Null working directory.
     * The current JVM working directory should be used.
     */
//     @Test
//     void testNullWorkingDirectory() {
//         int exitCode = executor.exec("echo DirTest", null, null);
//         assertEquals(0, exitCode, "Command with null dir should succeed");
//         assertNotNull(executor.getOut());
//         assertTrue(executor.getOut().contains("DirTest"));
//     }

    /**
     * Group: Non‑existent working directory.
     */
//     @Test
//     void testNonExistentWorkingDirectory() {
//         File nonExistent = new File("nonexistent_dir");
//         int exitCode = executor.exec("echo BadDir", null, nonExistent);
//         assertEquals(-1, exitCode, "Non‑existent dir should cause -1");
//     }

    /**
     * Group: Directory is a regular file, not a folder.
     */
//     @Test
//     void testFileAsDirectory() {
//         File regularFile = new File("src/main/java/com/cedarsoftware/util/Executor.java");
//         // Guard against the file not being present in the test environment
//         assumeTrue(regularFile.exists(), "Source file must exist for this test");
//         int exitCode = executor.exec("echo FileAsDir", null, regularFile);
//         assertEquals(-1, exitCode, "Passing a regular file as dir should return -1");
//     }

    /**
     * Group: Command that throws IOException (command not found).
     */
//     @Test
//     void testCommandThatThrowsIOException() {
//         int exitCode = executor.exec("nonexistentcommand", null, new File("."));
//         assertEquals(-1, exitCode, "Non‑existent command should result in -1");
//     }

    /**
     * Group: SecurityException from Runtime.exec.
     * A custom {@link SecurityManager} that forbids exec is installed for the duration
     * of the test.  The original manager is restored afterwards.
     */
//     @Test
//     void testSecurityExceptionFromRuntimeExec() {
//         SecurityManager original = System.getSecurityManager();
//         try {
//             System.setSecurityManager(new SecurityManager() {
// 
//                 @Override
//                 public void checkExec(String cmd) {
//                     throw new SecurityException("exec denied");
//                 }
// 
//                 @Override
//                 public void checkPermission(java.security.Permission perm) {
//                     // allow everything else
//                 }
//             });
//             int exitCode = executor.exec("echo Secure", null, new File("."));
//             assertEquals(-1, exitCode, "SecurityException should lead to -1");
//         } finally {
//             System.setSecurityManager(original);
//         }
//     }

    /**
     * Group: Null element in environment array.
     */
//     @Test
//     void testNullElementInEnvironmentArray() {
//         String[] envp = new String[] { "PATH=/usr/bin", null };
//         int exitCode = executor.exec("echo TestNullEnv", envp, new File("."));
//         assertEquals(-1, exitCode, "Null entry in envp should cause -1");
//     }

    /**
     * Group: Inaccessible working directory.
     * On Unix systems {@code /root} is typically inaccessible for non‑privileged users.
     * The test is skipped on Windows where the path does not make sense.
     */
//     @Test
//     void testInaccessibleWorkingDirectory(@TempDir Path tempDir) {
//         String os = System.getProperty("os.name").toLowerCase();
//         if (os.contains("windows")) {
//             // Skip – Windows does not have a standard protected directory like /root
//             return;
//         }
//         File dir = new File("/root");
//         int exitCode = executor.exec("echo InaccessibleDir", null, dir);
//         assertEquals(-1, exitCode, "Inaccessible directory should result in -1");
//     }

    /**
     * Group: Command with illegal characters (null character).
     */
//     @Test
//     void testCommandWithIllegalCharacters() {
//         // The string contains an embedded null character (\u0000)
//         String command = "echo\u0000Bad";
//         int exitCode = executor.exec(command, null, new File("."));
//         assertEquals(-1, exitCode, "Command containing null char should return -1");
//     }
}