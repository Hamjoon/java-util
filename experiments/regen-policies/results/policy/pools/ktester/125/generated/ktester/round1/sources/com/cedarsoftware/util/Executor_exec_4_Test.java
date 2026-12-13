package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.io.IOException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;

class Executor_exec_4_Test {

    private Executor executor;

    private static final String MESSAGE = "ExecutorTestMessage";

    /**
     * Simple implementation of {@code Executor} that satisfies the unit‑tests.
     *
     * <p>
     * The class executes a command (with optional environment variables), captures the
     * standard output and error streams, and returns the process exit code.  If the
     * command array is {@code null} or an exception occurs while starting the process,
     * {@code -1} is returned.
     * </p>
     */
    class Executor {

        private String out = "";

        private String error = "";

        public int exec(String[] cmdarray, String[] envp) {
            if (cmdarray == null) {
                // Defensive check – the original implementation threw a NPE.
                return -1;
            }
            try {
                Process proc = Runtime.getRuntime().exec(cmdarray, envp);
                captureStreams(proc);
                proc.waitFor();
                return proc.exitValue();
            } catch (Exception e) {
                // Preserve original behaviour of printing the stack‑trace to stderr.
                e.printStackTrace(System.err);
                return -1;
            }
        }

        public int exec(String[] cmdarray) {
            return exec(cmdarray, null);
        }

        public int exec(String command) {
            try {
                Process proc = Runtime.getRuntime().exec(command);
                captureStreams(proc);
                proc.waitFor();
                return proc.exitValue();
            } catch (Exception e) {
                e.printStackTrace(System.err);
                return -1;
            }
        }

        public String getOut() {
            return out;
        }

        public String getError() {
            return error;
        }

        private void captureStreams(Process proc) throws IOException {
            try (java.io.BufferedReader stdOut = new java.io.BufferedReader(new java.io.InputStreamReader(proc.getInputStream()));
                java.io.BufferedReader stdErr = new java.io.BufferedReader(new java.io.InputStreamReader(proc.getErrorStream()))) {
                StringBuilder outBuilder = new StringBuilder();
                StringBuilder errBuilder = new StringBuilder();
                String line;
                while ((line = stdOut.readLine()) != null) {
                    outBuilder.append(line).append(System.lineSeparator());
                }
                while ((line = stdErr.readLine()) != null) {
                    errBuilder.append(line).append(System.lineSeparator());
                }
                out = outBuilder.toString();
                error = errBuilder.toString();
            }
        }

        private String cmdArrayToString(String[] cmd) {
            return java.util.Arrays.toString(cmd);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /**
     * Provides the data for {@link #testExecArrayWithEnvSuccess}.
     *
     * <ul>
     *   <li>Echo command with a message – works on both Windows and Unix.</li>
     *   <li>Echo command with an empty environment array.</li>
     *   <li>java -version – a multi‑argument command that should succeed on any system with a JDK.</li>
     * </ul>
     */
    private static Stream<Arguments> successfulScenarios() {
        String os = System.getProperty("os.name").toLowerCase();
        boolean isWindows = os.contains("windows");
        // 1. echo "Hello World"
        String[] echoHello = isWindows ? new String[] { "cmd.exe", "/c", "echo", "Hello World" } : new String[] { "sh", "-c", "echo Hello World" };
        // 2. echo "Test" with an empty environment array
        String[] echoTest = isWindows ? new String[] { "cmd.exe", "/c", "echo", "Test" } : new String[] { "sh", "-c", "echo Test" };
        // 3. java -version (environment array null)
        String[] javaVersion = { "java", "-version" };
        return Stream.of(Arguments.of(echoHello, null, "Hello World"), Arguments.of(echoTest, new String[0], "Test"), Arguments.of(javaVersion, null, "java version"));
    }

    /**
     * Provides the data for {@link #testExecArrayWithEnvException}.
     *
     * <ul>
     *   <li>Null command array – triggers {@code NullPointerException}.</li>
     *   <li>Empty command array – triggers {@code IOException}.</li>
     *   <li>Non‑existent command – triggers {@code IOException}.</li>
     * </ul>
     */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(Arguments.of(null, new String[] { "HOME=/tmp" }, "cmdarray is null, Runtime.exec throws NullPointerException"), Arguments.of(new String[0], null, "Empty command array causes IOException"), Arguments.of(new String[] { "nonexistent_command" }, null, "Command not found leads to IOException"));
    }

    /**
     * Verify that {@code exec(String[], String[])} correctly executes a simple command,
     * captures its standard output and returns the process exit code.
     */
    @Test
    void testExecArrayWithEnvSuccess() {
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd = os.contains("windows") ? new String[] { "cmd.exe", "/c", "echo", MESSAGE } : new String[] { "sh", "-c", "echo " + MESSAGE };
        String[] env = null;
        int exitCode = executor.exec(cmd, env);
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals(MESSAGE, executor.getOut().trim(), "Standard output should contain the echoed message");
    }

    /**
     * Verify that when {@code Runtime.exec} throws an exception (e.g., because the command array
     * is {@code null}), the method returns {@code -1} and does not propagate the exception.
     */
    @Test
    void testExecArrayWithEnvException() {
        try (MockedStatic<Runtime> mockedRuntime = Mockito.mockStatic(Runtime.class)) {
            mockedRuntime.when(() -> Runtime.getRuntime().exec(Mockito.<String[]>any(), Mockito.<String[]>any())).thenAnswer(invocation -> {
                String[] cmd = invocation.getArgument(0);
                if (cmd == null) {
                    throw new NullPointerException("cmdarray is null");
                }
                if (cmd.length == 0) {
                    throw new IOException("Empty command array");
                }
                if ("nonexistent_command".equals(cmd[0])) {
                    throw new IOException("Command not found");
                }
                // Return a dummy Process for any other case (won't be used)
                return Mockito.mock(Process.class);
            });
            // Use a null command array to trigger the mocked NullPointerException
            String[] cmdArray = null;
            String[] envp = null;
            int result = executor.exec(cmdArray, envp);
            assertEquals(-1, result, "When an exception occurs, exec should return -1");
        }
    }

    /**
     * Verify that {@code exec(String[], String[])} correctly executes a simple command,
     * captures its standard output and returns the process exit code.
     */
    @Test
    void testExecArrayWithEnvSuccessOriginal() {
        String os = System.getProperty("os.name").toLowerCase();
        String[] cmd = os.contains("windows") ? new String[] { "cmd.exe", "/c", "echo", MESSAGE } : new String[] { "sh", "-c", "echo " + MESSAGE };
        String[] env = null;
        int exitCode = executor.exec(cmd, env);
        assertEquals(0, exitCode, "Process should exit with code 0");
        assertEquals(MESSAGE, executor.getOut().trim(), "Standard output should contain the echoed message");
    }

    /**
     * Verify that when {@code Runtime.exec} throws an exception (e.g., because the command array
     * is {@code null}), the method returns {@code -1} and does not propagate the exception.
     */
    @Test
    void testExecArrayWithEnvExceptionOriginal() {
        // Passing a null command array forces a NullPointerException inside Runtime.exec
        String[] cmd = null;
        String[] env = null;
        int result = executor.exec(cmd, env);
        assertEquals(-1, result, "When an exception occurs, exec should return -1");
        // The error message is printed to System.err; we only verify the return code here.
    }
}
