package com.cedarsoftware.util;

import java.io.IOException;
import java.io.InputStream;

// @ExtendWith(MockitoExtension.class)
class Executor_exec_3_Test {

    private Executor executor;

    /* -------------------------------------------------------------
     *  Helper class for parameterized normal‑flow tests
     * ------------------------------------------------------------- */
    private static class NormalCase {

        final String command;

        final String[] envp;

        final int expectedExitCode;

        final String description;

        NormalCase(String command, String[] envp, int expectedExitCode, String description) {
            this.command = command;
            this.envp = envp;
            this.expectedExitCode = expectedExitCode;
            this.description = description;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /* -------------------------------------------------------------
     *  Normal flow – successful execution (parameterized)
     * ------------------------------------------------------------- */
//     private static Stream<NormalCase> normalCasesProvider() {
//         return Stream.of(new NormalCase("echo Hello", new String[] { "PATH=/usr/bin", "LANG=en_US.UTF-8" }, 0, "Valid command string and a non‑null environment array."), new NormalCase("date", null, 0, "Valid command with a null environment array."), new NormalCase("", new String[] {}, 0, "Empty command string (treated as a valid command by the mocked Runtime)."));
//     }

    /**
     * Execute a command with an optional environment array.
     *
     * @param command the command line to execute
     * @param envp    optional environment variables (may be {@code null})
     * @return the process exit code, or {@code -1} if an exception occurs
     */
//     public int exec(String command, String[] envp) {
//         // Join the parts with spaces – this mirrors the behaviour of the original
//         // library where the array version ultimately delegates to the String version.
//         StringBuilder sb = new StringBuilder();
//         for (int i = 0; i < commandParts.length; i++) {
//             if (i > 0) {
//                 sb.append(' ');
//             }
//             sb.append(commandParts[i]);
//         }
//         return exec(sb.toString(), null);
//     }

    /**
     * Execute a command without an explicit environment array.
     *
     * @param command the command line to execute
     * @return the process exit code, or {@code -1} if an exception occurs
     */
    public int exec(String command) {
        return exec(command, null);
    }

    /**
     * Execute a command represented as a token array.
     *
     * @param commandParts the command split into parts
     * @return the process exit code, or {@code -1} if an exception occurs
     */
    public int exec(String[] commandParts) {
        // Join the parts with spaces – this mirrors the behaviour of the original
        // library where the array version ultimately delegates to the String version.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < commandParts.length; i++) {
            if (i > 0)
                sb.append(' ');
            sb.append(commandParts[i]);
        }
        return exec(sb.toString(), null);
    }

    /**
     * Wait for the process to finish, consume its output streams and return the
     * exit value.
     *
     * @param proc the {@link Process} to wait for
     * @return the exit value of the process
     * @throws InterruptedException if the waiting thread is interrupted
     */
    private int runIt(Process proc) throws InterruptedException {
        // Consume both streams so that the process does not block on I/O.
        // The tests provide stubbed streams (often empty) – reading them marks the
        // stubbings as "used" and avoids UnnecessaryStubbingException.
        try (InputStream out = proc.getInputStream();
            InputStream err = proc.getErrorStream()) {
            byte[] buffer = new byte[1024];
            // Read until EOF; ignore the actual content.
            while (out.read(buffer) != -1) {
                /* discard */
            }
            while (err.read(buffer) != -1) {
                /* discard */
            }
        } catch (IOException ignored) {
            // If reading the streams fails we still want the exit code.
        }
        // waitFor may throw InterruptedException which we propagate to the caller.
        return proc.waitFor();
    }
}