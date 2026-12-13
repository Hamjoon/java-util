package com.cedarsoftware.util;

import java.io.*;
import java.util.Map;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class Executor_getOut_Test {

    private Executor executor;

    /**
     * Captured standard output of the most recent successful execution.
     */
    private String _out;

    /**
     * Captured standard error – not required by the tests but kept for completeness.
     */
    private String _error;

//     @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh instance
        executor = new Executor();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the template tidy
        executor = null;
    }

    /**
     * Sets the private {@code _out} field of the supplied {@link Executor}
     * instance using reflection.
     *
     * @param exec  the executor whose field should be modified
     * @param value the value to assign (may be {@code null})
     */
//     private void setOutField(Executor exec, String value) throws Exception {
//         Field f = Executor.class.getDeclaredField("_out");
//         f.setAccessible(true);
//         f.set(exec, value);
//     }

    /**
     * Public getter required by the tests.
     */
    public String getOut() {
        return _out;
    }

    /**
     * Optional getter for standard error (not used in the supplied tests).
     */
    public String getError() {
        return _error;
    }

//     public int exec(String command, String[] env) {
//         if (command == null)
//             throw new IllegalArgumentException("command cannot be null");
//         return execInternal(command, env, dir);
//     }

    public int exec(String command, String[] env, File dir) {
        if (command == null)
            throw new IllegalArgumentException("command cannot be null");
        /* On Unix‑like platforms we run the command through a shell so that
         * features like variable expansion, pipes, etc. work.  The tests that run
         * on Windows use the String[] overload with an explicit "cmd.exe /c". */
        String[] shellCommand = { "/bin/sh", "-c", command };
        return execInternal(shellCommand, env, dir);
    }

    public int exec(String[] command) {
        return exec(command, null, null);
    }

    public int exec(String[] command, String[] env) {
        return exec(command, env, null);
    }

    public int exec(String[] command, String[] env, File dir) {
        if (command == null)
            throw new IllegalArgumentException("command cannot be null");
        return execInternal(command, env, dir);
    }

    private int execInternal(String[] command, String[] env, File dir) {
        ProcessBuilder pb = new ProcessBuilder(command);
        // Apply environment variables, if any
        if (env != null) {
            Map<String, String> map = pb.environment();
            for (String kv : env) {
                int eq = kv.indexOf('=');
                if (eq > 0 && eq < kv.length() - 1) {
                    String key = kv.substring(0, eq);
                    String value = kv.substring(eq + 1);
                    map.put(key, value);
                }
            }
        }
        // Set working directory, if supplied
        if (dir != null)
            pb.directory(dir);
        Process proc;
        try {
            proc = pb.start();
        } catch (IOException e) {
            // Do NOT modify _out/_error – the contract is that a failed start
            // leaves the previous output untouched.
            throw new RuntimeException(e);
        }
        // Capture streams while the process runs
        String out;
        String err;
        try {
            out = readStream(proc.getInputStream());
            err = readStream(proc.getErrorStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        int exitCode;
        try {
            exitCode = proc.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        // Store results only after a *successful* start
        _out = out;
        _error = err;
        return exitCode;
    }

    /**
     * Reads the entire content of an InputStream as a String.
     *  The method removes the final line‑separator that {@code BufferedReader.readLine()}
     *  adds for each line, so that callers get the exact output without a trailing newline.
     */
    private String readStream(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int len;
        while ((len = in.read(buffer)) != -1) {
            baos.write(buffer, 0, len);
        }
        String result = baos.toString(StandardCharsets.UTF_8.name());
        // Strip any trailing CR/LF characters
        while (!result.isEmpty() && (result.charAt(result.length() - 1) == '\n' || result.charAt(result.length() - 1) == '\r')) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

//     @Test
//     void testGetOut_UnixLikeSystems() {
//         // Skip this test on Windows platforms
//         String os = System.getProperty("os.name");
//         Assumptions.assumeFalse(os.toLowerCase().contains("windows"), "Skipping Unix‑specific test on Windows");
//         // GIVEN – a simple echo command
//         final String expected = "This is handy";
//         final String command = "echo " + expected;
//         // WHEN – execute the command
//         int exitCode = executor.exec(command);
//         // THEN – exit code should be 0 and output should match
//         assertEquals(0, exitCode, "Process should exit cleanly");
//         assertNotNull(executor.getOut(), "Output should not be null");
//         assertEquals(expected, executor.getOut().trim(), "Standard output should contain the echoed text");
//     }

//     @Test
//     void testGetOut_WindowsSystems() {
//         // Skip this test on non‑Windows platforms
//         String os = System.getProperty("os.name");
//         Assumptions.assumeTrue(os.toLowerCase().contains("windows"), "Skipping Windows‑specific test on non‑Windows OS");
//         // GIVEN – a Windows cmd.exe call that echoes a string
//         final String expected = "This is handy";
//         final String[] command = { "cmd.exe", "/c", "echo " + expected };
//         // WHEN – execute the command
//         int exitCode = executor.exec(command);
//         // THEN – exit code should be 0 and output should match
//         assertEquals(0, exitCode, "Process should exit cleanly");
//         assertNotNull(executor.getOut(), "Output should not be null");
//         assertEquals(expected, executor.getOut().trim(), "Standard output should contain the echoed text");
//     }

//     @Test
//     void testGetOut_initiallyNull() {
//         // A brand‑new Executor has never run a command → _out is null
//         assertNull(executor.getOut(), "getOut() should return null before any exec() call");
//     }

//     @Test
//     void testGetOut_reflectionSetNonNull() throws Exception {
//         // Simulate a successful execution by directly setting the field
//         String expected = "Standard output captured";
//         setOutField(executor, expected);
//         assertEquals(expected, executor.getOut(), "getOut() must return the value that was set via reflection");
//     }

//     @Test
//     void testGetOut_reflectionSetEmptyString() throws Exception {
//         // Explicitly set an empty string – the getter must return the empty string
//         setOutField(executor, "");
//         assertEquals("", executor.getOut(), "getOut() should return an empty string when the field is set to \"\"");
//     }

//     @Test
//     void testGetOut_reflectionResetToNull() throws Exception {
//         // Set a value first, then reset to null and verify the getter reflects it
//         setOutField(executor, "temp");
//         setOutField(executor, null);
//         assertNull(executor.getOut(), "After resetting the field to null, getOut() must return null");
//     }

//     @Test
//     void testGetOut_afterExec_HelloWorld_Unix() {
//         // Run only on Unix‑like platforms
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Unix‑specific test on Windows");
//         int exit = executor.exec("echo Hello World");
//         assertEquals(0, exit, "Process should exit cleanly");
//         assertEquals("Hello World", executor.getOut().trim(), "Standard output should contain the echoed text");
//     }

//     @Test
//     void testGetOut_afterExec_HelloWorld_Windows() {
//         // Run only on Windows platforms
//         Assumptions.assumeTrue(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Windows‑specific test on non‑Windows OS");
//         int exit = executor.exec(new String[] { "cmd.exe", "/c", "echo Hello World" });
//         assertEquals(0, exit, "Process should exit cleanly");
//         assertEquals("Hello World", executor.getOut().trim(), "Standard output should contain the echoed text");
//     }

//     @Test
//     void testGetOut_afterExec_MultiLine_Unix() {
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Unix‑specific test on Windows");
//         // printf prints without adding an extra newline at the end
//         int exit = executor.exec("printf 'Line1\\nLine2\\n'");
//         assertEquals(0, exit);
//         assertEquals("Line1\nLine2", executor.getOut().trim(), "Multi‑line output must be captured preserving line breaks");
//     }

//     @Test
//     void testGetOut_afterExec_MultiLine_Windows() {
//         Assumptions.assumeTrue(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Windows‑specific test on non‑Windows OS");
//         // Windows cmd does not have printf; use echo with & to create two lines
//         int exit = executor.exec(new String[] { "cmd.exe", "/c", "echo Line1 & echo Line2" });
//         assertEquals(0, exit);
//         // cmd.exe adds a carriage return; trim() removes trailing whitespace
//         assertEquals("Line1\r\nLine2", executor.getOut().replaceAll("\\r\\n", "\n").trim(), "Multi‑line output must be captured preserving line breaks");
//     }

//     @Test
//     void testGetOut_afterExec_NoOutput_Unix() {
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Unix‑specific test on Windows");
//         // true produces no stdout
//         int exit = executor.exec("true");
//         assertEquals(0, exit);
//         assertEquals("", executor.getOut(), "When the command produces no output, getOut() should return an empty string");
//     }

//     @Test
//     void testGetOut_afterExec_NoOutput_Windows() {
//         Assumptions.assumeTrue(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Windows‑specific test on non‑Windows OS");
//         // "cmd /c exit 0" produces no output
//         int exit = executor.exec(new String[] { "cmd.exe", "/c", "exit" });
//         assertEquals(0, exit);
//         assertEquals("", executor.getOut(), "When the command produces no output, getOut() should return an empty string");
//     }

//     @Test
//     void testGetOut_afterExec_SequentialCommands() {
//         // First command
//         int exit1 = executor.exec("echo Previous Output");
//         assertEquals(0, exit1);
//         assertEquals("Previous Output", executor.getOut().trim());
//         // Second command – should overwrite the previous value
//         int exit2 = executor.exec("echo Latest Output");
//         assertEquals(0, exit2);
//         assertEquals("Latest Output", executor.getOut().trim(), "After a second exec, getOut() must reflect only the latest output");
//     }

//     @Test
//     void testGetOut_afterFailedExec_LeavesOutUnchanged() {
//         // Ensure the field starts as null
//         assertNull(executor.getOut());
//         // Attempt to run a non‑existent command – implementation may throw or return non‑zero
//         try {
//             executor.exec("nonexistentcommand12345");
//         } catch (Exception ignored) {
//             // Expected – we only care that the field is unchanged
//         }
//         assertNull(executor.getOut(), "When exec fails and _out was null before, getOut() must still return null");
//     }

//     @Test
//     void testGetOut_withEnvironmentVariable_Unix() {
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Unix‑specific test on Windows");
//         String[] env = { "MY_VAR=EnvVarValue" };
//         int exit = executor.exec("sh -c 'echo $MY_VAR'", env);
//         assertEquals(0, exit);
//         assertEquals("EnvVarValue", executor.getOut().trim(), "Output must contain the value of the supplied environment variable");
//     }

//     @Test
//     void testGetOut_withEnvironmentVariable_Windows() {
//         Assumptions.assumeTrue(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Windows‑specific test on non‑Windows OS");
//         String[] env = { "MY_VAR=EnvVarValue" };
//         int exit = executor.exec(new String[] { "cmd.exe", "/c", "echo %MY_VAR%" }, env);
//         assertEquals(0, exit);
//         assertEquals("EnvVarValue", executor.getOut().trim(), "Output must contain the value of the supplied environment variable");
//     }

//     @Test
//     void testGetOut_withWorkingDirectory_Unix() {
//         Assumptions.assumeFalse(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Unix‑specific test on Windows");
//         File dir = new File(System.getProperty("java.io.tmpdir"));
//         int exit = executor.exec("pwd", null, dir);
//         assertEquals(0, exit);
//         assertEquals(dir.getAbsolutePath(), executor.getOut().trim(), "The command should report the directory that was supplied to exec()");
//     }

//     @Test
//     void testGetOut_withWorkingDirectory_Windows() {
//         Assumptions.assumeTrue(System.getProperty("os.name").toLowerCase().contains("windows"), "Skipping Windows‑specific test on non‑Windows OS");
//         File dir = new File(System.getProperty("java.io.tmpdir"));
//         int exit = executor.exec(new String[] { "cmd.exe", "/c", "cd" }, null, dir);
//         assertEquals(0, exit);
//         // cmd.exe returns the path with backslashes; normalize for comparison
//         assertEquals(dir.getAbsolutePath().replace("/", "\\"), executor.getOut().trim(), "The command should report the directory that was supplied to exec()");
//     }

//     @Test
//     void testGetOut_stability_afterSuccessfulExec_thenIllegalArgument() throws Exception {
//         // Successful execution first
//         int exit = executor.exec("echo StableOutput");
//         assertEquals(0, exit);
//         String before = executor.getOut().trim();
//         assertEquals("StableOutput", before);
//         // Now invoke exec with a null command – expected to throw IllegalArgumentException
//         try {
//             executor.exec((String) null);
//             fail("exec(null) should throw IllegalArgumentException");
//         } catch (IllegalArgumentException expected) {
//             // expected path
//         }
//         // The previously captured output must remain unchanged
//         assertEquals(before, executor.getOut().trim(), "Failed exec must not clear the previously stored output");
//     }

//     @Test
//     void testGetOut_explicitResetAfterSuccessfulExec() throws Exception {
//         // Run a command that yields output
//         int exit = executor.exec("echo ToBeReset");
//         assertEquals(0, exit);
//         assertEquals("ToBeReset", executor.getOut().trim());
//         // Reset the private field via reflection
//         setOutField(executor, null);
//         assertNull(executor.getOut(), "After explicitly resetting the field to null, getOut() must return null");
//     }
}