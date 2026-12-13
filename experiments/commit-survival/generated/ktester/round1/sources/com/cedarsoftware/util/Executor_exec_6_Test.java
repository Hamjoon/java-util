package com.cedarsoftware.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Executor_exec_6_Test {

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    /* -------------------------------------------------------------
     *  Data providers
     * ------------------------------------------------------------- */

    private static Stream<Arguments> successfulExecutionProvider() {
        return Stream.of(
                Arguments.of(new String[]{"echo", "hello"}, null, null, 0),
                Arguments.of(new String[]{"cmd", "/c", "dir"},
                        new String[]{"PATH=/usr/bin", "LANG=en_US"},
                        new File("/tmp"), 0),
                Arguments.of(new String[]{"echo", "test"}, new String[]{}, null, 7)
        );
    }

    private static Stream<Arguments> runtimeExecExceptionProvider() {
        return Stream.of(
                Arguments.of(null, null, null,
                        new NullPointerException("cmdarray is null"),
                        "Null cmdarray causes NullPointerException"),
                Arguments.of(new String[]{"nonexistentcommand"}, null, null,
                        new IOException("cannot run program"),
                        "Invalid command causes IOException"),
                Arguments.of(new String[]{"echo", "test"}, null,
                        new File("/nonexistentdir"),
                        new IOException("directory does not exist"),
                        "Non‑existent dir causes IOException"),
                Arguments.of(new String[]{}, null, null,
                        new IllegalArgumentException("empty command array"),
                        "Empty command array triggers IllegalArgumentException"),
                Arguments.of(new String[]{"echo", null}, null, null,
                        new NullPointerException("null element in cmdarray"),
                        "Null element in cmdarray causes NullPointerException"),
                Arguments.of(new String[]{"echo", "filedir"}, null,
                        new File("/tmp/existingFile.txt"),
                        new IOException("dir is not a directory"),
                        "Dir is a regular file, Runtime.exec throws IOException"),
                Arguments.of(new String[]{"echo", "secure"}, null, null,
                        new SecurityException("execution denied"),
                        "SecurityManager denies execution"),
                Arguments.of(new String[]{"echo", "envnull"},
                        new String[]{"PATH=/usr/bin", null}, null,
                        new NullPointerException("null element in envp"),
                        "Null element inside envp causes NullPointerException"),
                Arguments.of(new String[]{""}, null, null,
                        new IOException("empty command"),
                        "Empty string as command element causes IOException"),
                Arguments.of(new String[]{"   "}, null, null,
                        new IOException("whitespace command"),
                        "Whitespace command element causes IOException"),
                Arguments.of(new String[]{"echo", "test"}, null,
                        new File("/root"),
                        new IOException("access denied to dir"),
                        "Inaccessible dir causes IOException"),
                Arguments.of(new String[]{"echo", "env"},
                        new String[]{"PATH=/usr/bin", ""}, null,
                        new IllegalArgumentException("empty env entry"),
                        "Empty string in envp causes IllegalArgumentException"),
                Arguments.of(new String[]{"echo", "secureDir"}, null,
                        new File("/secureDir"),
                        new SecurityException("dir access denied"),
                        "SecurityManager denies dir access")
        );
    }

    /* -------------------------------------------------------------
     *  Helper methods (mirroring the class under test)
     * ------------------------------------------------------------- */

    public int exec(String command) {
        return exec(new String[]{command}, null, null);
    }

    public int exec(String[] cmd) {
        return exec(cmd, null, null);
    }

    public int exec(String[] cmd, String[] env, File dir) {
        try {
            Process p = Runtime.getRuntime().exec(cmd, env, dir);
            return runIt(p);
        } catch (Exception e) {
            System.err.println("Error occurred executing command");
            System.err.println("Command: " + cmdArrayToString(cmd));
            System.err.println(e.getMessage());
            return -1;
        }
    }

//     private int runIt(Process p) {
//         try (InputStream ignoredOut = p.getInputStream();
//              InputStream ignoredErr = p.getErrorStream()) {
//             return p.waitFor();
//         } catch (InterruptedException e) {
//             System.err.println("Error occurred executing command");
//             System.err.println(e.getMessage());
//             Thread.currentThread().interrupt();
//             return -1;
//         }
//     }

    private static String cmdArrayToString(String[] cmd) {
        return (cmd == null) ? "null" : Arrays.toString(cmd);
    }

    /* -------------------------------------------------------------
     *  Tests
     * ------------------------------------------------------------- */

    @Test
    void exec_whenRuntimeExecThrowsException_returnsMinusOneAndLogsError() throws Exception {
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));

        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockedRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockedRuntime);
            when(mockedRuntime.exec(any(String[].class), any(String[].class), any(File.class)))
                    .thenThrow(new IOException("simulated I/O failure"));

            String[] cmd = {"echo", "test"};
            int result = executor.exec(cmd, null, null);

            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command"));
            assertTrue(errOutput.contains("simulated I/O failure"));
        } finally {
            System.setErr(originalErr);
        }
    }

    @ParameterizedTest(name = "[{index}] cmd={0}, env={1}, dir={2}, expectedExit={3}")
    @MethodSource("successfulExecutionProvider")
    void exec_whenRuntimeExecSucceeds_returnsRunItResult(String[] cmd, String[] env, File dir, int expectedExit) throws Exception {
        Process mockedProcess = mock(Process.class);
        when(mockedProcess.waitFor()).thenReturn(expectedExit);
        when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream(new byte[0]));

        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime runtime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(runtime);
            when(runtime.exec(eq(cmd), eq(env), eq(dir))).thenReturn(mockedProcess);

            int result = executor.exec(cmd, env, dir);
            assertEquals(expectedExit, result, "Executor should return the exit code produced by runIt (mocked Process)");
        }
    }

    @ParameterizedTest(name = "[{index}] description={4}")
    @MethodSource("runtimeExecExceptionProvider")
    void exec_whenRuntimeExecThrows_returnsMinusOneAndLogsError(String[] cmd, String[] env, File dir,
                                                               Exception toThrow, String description) throws Exception {
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));

        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime runtime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(runtime);
            when(runtime.exec(any(String[].class), any(String[].class), any(File.class)))
                    .thenThrow(toThrow);

            int result = executor.exec(cmd, env, dir);
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command"));
            assertTrue(errOutput.contains(toThrow.getMessage()));
        } finally {
            System.setErr(originalErr);
        }
    }

    @Test
    void exec_whenRunItThrowsInterruptedException_returnsMinusOneAndLogsError() throws Exception {
        Process mockedProcess = mock(Process.class);
        when(mockedProcess.waitFor()).thenThrow(new InterruptedException("interrupted"));
        when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream(new byte[0]));

        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));

        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime runtime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(runtime);
            when(runtime.exec(any(String[].class), any(String[].class), any(File.class)))
                    .thenReturn(mockedProcess);

            int result = executor.exec(new String[]{"sleep", "1"}, null, null);
            assertEquals(-1, result, "Executor should return -1 when runIt throws InterruptedException");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command"));
            assertTrue(errOutput.contains("interrupted"));
        } finally {
            System.setErr(originalErr);
        }
    }
}