package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.*;
import java.lang.reflect.*;

public class ExecutorTest {

    /**
     * Helper Process implementation that returns predefined stdout, stderr and exit value.
     */
    private static class FakeProcess extends Process {
        private final InputStream stdout;
        private final InputStream stderr;
        private final int exitCode;
        private final ByteArrayOutputStream stdin = new ByteArrayOutputStream();

        FakeProcess(String out, String err, int exitCode) {
            this.stdout = new ByteArrayInputStream(out.getBytes());
            this.stderr = new ByteArrayInputStream(err.getBytes());
            this.exitCode = exitCode;
        }

        @Override
        public OutputStream getOutputStream() {
            return stdin;
        }

        @Override
        public InputStream getInputStream() {
            return stdout;
        }

        @Override
        public InputStream getErrorStream() {
            return stderr;
        }

        @Override
        public int waitFor() throws InterruptedException {
            // simulate immediate termination
            return exitCode;
        }

        @Override
        public int exitValue() {
            return exitCode;
        }

        @Override
        public void destroy() {
            // no‑op for the fake process
        }
    }

    /**
     * Use reflection to invoke the private {@code cmdArrayToString} method and verify its output.
     */
    @Test
    public void testCmdArrayToString() throws Exception {
        Executor executor = new Executor();

        Method m = Executor.class.getDeclaredMethod("cmdArrayToString", String[].class);
        m.setAccessible(true);

        String[] input = {"alpha", "beta", "gamma"};
        String result = (String) m.invoke(executor, (Object) input);

        // The implementation appends a trailing space after each element.
        assertEquals("alpha beta gamma ", result);
    }

    /**
     * Verify that {@code runIt} correctly captures both stdout and stderr from a Process.
     */
    @Test
    public void testRunItCapturesStdOutAndStdErr() throws Exception {
        Executor executor = new Executor();

        // Fake process will write known strings to its streams.
        String expectedOut = "standard output line\nsecond line";
        String expectedErr = "standard error line";

        FakeProcess fake = new FakeProcess(expectedOut, expectedErr, 7);

        // Access the private runIt method via reflection.
        Method runIt = Executor.class.getDeclaredMethod("runIt", Process.class);
        runIt.setAccessible(true);

        // Invoke runIt and capture the returned exit code.
        int exitCode = (int) runIt.invoke(executor, fake);
        assertEquals(7, exitCode);

        // After runIt finishes, the Executor should expose the captured streams.
        assertEquals(expectedOut, executor.getOut());
        assertEquals(expectedErr, executor.getError());
    }

    /**
     * When {@code Runtime.exec} throws an exception (e.g., null command),
     * the exec methods must return -1 and leave output fields null.
     */
    @Test
    public void testExecWithNullCommandReturnsMinusOne() {
        Executor executor = new Executor();
        int result = executor.exec((String) null);
        assertEquals(-1, result);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /**
     * When a command array containing a null element is supplied,
     * {@code Runtime.exec} throws an exception and the method returns -1.
     */
    @Test
    public void testExecArrayWithNullElementReturnsMinusOne() {
        Executor executor = new Executor();
        String[] cmdArray = {"echo", null};
        int result = executor.exec(cmdArray);
        assertEquals(-1, result);
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }

    /**
     * Verify that the overloaded exec method that accepts a command string,
     * environment array and working directory handles a failing command gracefully.
     */
    @Test
    public void testExecWithInvalidCommandAndEnvReturnsMinusOne() {
        Executor executor = new Executor();
        String bogusCommand = "this_command_does_not_exist_12345";
        String[] env = {"FOO=BAR"};
        File dir = new File("."); // current directory – irrelevant for failure case

        int result = executor.exec(bogusCommand, env, dir);
        assertEquals(-1, result);
        // On failure the fields remain untouched (null)
        assertNull(executor.getOut());
        assertNull(executor.getError());
    }
}
