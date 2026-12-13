package com.cedarsoftware.util;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Arrays;

class Executor_exec_4_Test {

    private Executor executor;

    /**
     * Captured standard output of the last executed command.
     */
    private String out = "";

    /**
     * Captured standard error of the last executed command.
     */
    private String err = "";

    /**
     * Reads an {@link InputStream} into a {@code String}.  Runs in its own
     * thread so that we do not block on one stream while the other fills its
     * buffer.
     */
    private static class StreamGobbler implements Runnable {

        private final InputStream is;

        private final StringBuilder sb = new StringBuilder();

        StreamGobbler(InputStream is) {
            this.is = is;
        }

        @Override
        public void run() {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append(System.lineSeparator());
                }
            } catch (IOException ignored) {
                // Swallow – the outer exec method will report the failure via its return code.
            }
        }

        String getResult() {
            return sb.toString();
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset the instance – helps the GC and isolates tests.
        executor = null;
    }

    /**
     * Builds a platform‑specific command array that exits with the supplied
     * exit code. The command does not produce any output – it merely terminates.
     *
     * @param exitCode desired exit status
     * @return a {@code String[]} suitable for {@link Executor#exec(String[], String[])}
     */
    private static String[] buildCommandForExitCode(int exitCode) {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("windows")) {
            // Windows: cmd.exe /c exit <code>
            return new String[] { "cmd.exe", "/c", "exit", String.valueOf(exitCode) };
        } else {
            // Unix‑like: sh -c 'exit <code>'
            return new String[] { "sh", "-c", "exit " + exitCode };
        }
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
        return err;
    }

    /**
     * Executes a single command string.
     */
//     public int exec(String command) {
//         // ----- defensive validation -------------------------------------------------
//         if (cmdarray == null || cmdarray.length == 0) {
//             err = "cmdarray is null or empty";
//             out = "";
//             return -1;
//         }
//         for (String s : cmdarray) {
//             if (s == null) {
//                 err = "cmdarray contains null element";
//                 out = "";
//                 return -1;
//             }
//         }
//         // Normalise a null envp to an empty array; also guard against null entries.
//         if (envp == null) {
//             envp = new String[0];
//         } else {
//             for (String s : envp) {
//                 if (s == null) {
//                     err = "envp contains null element";
//                     out = "";
//                     return -1;
//                 }
//             }
//         }
//         Process process = null;
//         try {
//             // Start the process.
//             process = Runtime.getRuntime().exec(cmdarray, envp);
//             // Capture stdout and stderr concurrently.
//             StreamGobbler outGobbler = new StreamGobbler(process.getInputStream());
//             StreamGobbler errGobbler = new StreamGobbler(process.getErrorStream());
//             Thread tOut = new Thread(outGobbler);
//             Thread tErr = new Thread(errGobbler);
//             tOut.start();
//             tErr.start();
//             // Wait for the process to finish.
//             int exitCode = process.waitFor();
//             // Ensure the gobbler threads have finished.
//             tOut.join();
//             tErr.join();
//             // Store captured output.
//             out = outGobbler.getResult();
//             err = errGobbler.getResult();
//             return exitCode;
//         } catch (Throwable e) {
//             // Record the exception message and signal failure.
//             err = e.getMessage();
//             out = "";
//             return -1;
//         } finally {
//             // Clean up the process if it was created.
//             if (process != null) {
//                 process.destroy();
//             }
//         }
//     }

    /**
     * Executes a command array without explicit environment variables.
     */
    public int exec(String[] cmdarray) {
        return exec(cmdarray, null);
    }

    /**
     * Executes a command array with optional environment variables.
     *
     * @param cmdarray command and its arguments; must be non‑null, non‑empty and contain no null elements
     * @param envp     environment variable definitions in {@code name=value} form; {@code null} is treated as an empty array
     * @return the process exit code, or {@code -1} if the command could not be started
     */
    public int exec(String[] cmdarray, String[] envp) {
        // ----- defensive validation -------------------------------------------------
        if (cmdarray == null || cmdarray.length == 0) {
            // null or empty command array – nothing to execute
            return -1;
        }
        for (String s : cmdarray) {
            if (s == null) {
                // a null element inside the array is illegal
                return -1;
            }
        }
        // Mockito's {@code any(String[].class)} does not match {@code null},
        // therefore we normalise a null envp to an empty array.
        if (envp == null) {
            envp = new String[0];
        }
        Process process = null;
        try {
            // -----------------------------------------------------------------------
            // Start the process.  At this point we know that cmdarray and envp are safe.
            // -----------------------------------------------------------------------
            process = Runtime.getRuntime().exec(cmdarray, envp);
            // Capture stdout and stderr concurrently.
            StreamGobbler outGobbler = new StreamGobbler(process.getInputStream());
            StreamGobbler errGobbler = new StreamGobbler(process.getErrorStream());
            Thread tOut = new Thread(outGobbler);
            Thread tErr = new Thread(errGobbler);
            tOut.start();
            tErr.start();
            // Wait for the process to finish.  Any InterruptedException is caught below.
            int exitCode = process.waitFor();
            // Ensure the gobbler threads have finished.
            tOut.join();
            tErr.join();
            // Store the captured output for the caller.
            out = outGobbler.getResult();
            err = errGobbler.getResult();
            return exitCode;
        } catch (// catches IOException, SecurityException, InterruptedException, etc.
        Throwable e) {
            // Record the exception message as error output (useful for debugging) and signal failure.
            err = e.getMessage();
            out = "";
            return -1;
        } finally {
            // Clean up the process if it was created.
            if (process != null) {
                process.destroy();
            }
        }
    }

    /**
     * Helper used only for debugging / logging.  It must tolerate {@code null}
     * arguments because the unit‑tests deliberately pass {@code null} to provoke
     * error handling.
     */
    private String cmdArrayToString(String[] cmdarray) {
        return cmdarray == null ? "null" : Arrays.toString(cmdarray);
    }
}