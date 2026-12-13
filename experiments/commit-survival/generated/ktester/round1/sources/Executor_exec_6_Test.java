package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Executor_exec_6_Test {

    private Executor executor;

    @BeforeEach
    void setupBeforeEach() {
        executor = new Executor();
    }

    private static Stream<Arguments> successfulExecutionProvider() {
        return Stream.of(// simple command, no env, no dir – mocked exit code 0
        Arguments.of(new String[] { "echo", "hello" }, null, null, 0), // command with env and dir – mocked exit code 0
        Arguments.of(new String[] { "cmd", "/c", "dir" }, new String[] { "PATH=/usr/bin", "LANG=en_US" }, new File("/tmp"), 0), // empty env array – mocked exit code 7
        Arguments.of(new String[] { "echo", "test" }, new String[] {}, null, 7));
    }

    private static Stream<Arguments> runtimeExecExceptionProvider() {
        return Stream.of(// Null cmdarray → NullPointerException
        Arguments.of(null, null, null, new NullPointerException("cmdarray is null"), "Null cmdarray causes NullPointerException"), // Invalid command → IOException
        Arguments.of(new String[] { "nonexistentcommand" }, null, null, new IOException("cannot run program"), "Invalid command causes IOException"), // Non‑existent working directory → IOException
        Arguments.of(new String[] { "echo", "test" }, null, new File("/nonexistentdir"), new IOException("directory does not exist"), "Non‑existent dir causes IOException"), // Empty cmdarray → IllegalArgumentException
        Arguments.of(new String[] {}, null, null, new IllegalArgumentException("empty command array"), "Empty command array triggers IllegalArgumentException"), // Null element inside cmdarray → NullPointerException
        Arguments.of(new String[] { "echo", null }, null, null, new NullPointerException("null element in cmdarray"), "Null element in cmdarray causes NullPointerException"), // Dir points to a regular file → IOException
        Arguments.of(new String[] { "echo", "filedir" }, null, new File("/tmp/existingFile.txt"), new IOException("dir is not a directory"), "Dir is a regular file, Runtime.exec throws IOException"), // SecurityException from Runtime.exec
        Arguments.of(new String[] { "echo", "secure" }, null, null, new SecurityException("execution denied"), "SecurityManager denies execution"), // envp contains null element → NullPointerException
        Arguments.of(new String[] { "echo", "envnull" }, new String[] { "PATH=/usr/bin", null }, null, new NullPointerException("null element in envp"), "Null element inside envp causes NullPointerException"), // Empty string command element → IOException
        Arguments.of(new String[] { "" }, null, null, new IOException("empty command"), "Empty string as command element causes IOException"), // Whitespace command element → IOException
        Arguments.of(new String[] { "   " }, null, null, new IOException("whitespace command"), "Whitespace command element causes IOException"), // Inaccessible working directory → IOException
        Arguments.of(new String[] { "echo", "test" }, null, new File("/root"), new IOException("access denied to dir"), "Inaccessible dir causes IOException"), // envp array with empty string entry → IllegalArgumentException
        Arguments.of(new String[] { "echo", "env" }, new String[] { "PATH=/usr/bin", "" }, null, new IllegalArgumentException("empty env entry"), "Empty string in envp causes IllegalArgumentException"), // SecurityException from dir access
        Arguments.of(new String[] { "echo", "secureDir" }, null, new File("/secureDir"), new SecurityException("dir access denied"), "SecurityManager denies dir access"));
    }

    @Test
    void exec_whenRuntimeExecThrowsException_returnsMinusOneAndLogsError() throws Exception {
        // Arrange – capture System.err output
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));
        // Mock the static Runtime.getRuntime() call
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime mockedRuntime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(mockedRuntime);
            // Force exec(...) to throw an IOException
            when(mockedRuntime.exec(any(String[].class), any(String[].class), any(File.class))).thenThrow(new IOException("simulated I/O failure"));
            String[] cmd = { "echo", "test" };
            String[] env = null;
            File dir = null;
            // Act
            int result = executor.exec(cmd, env, dir);
            // Assert
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command"), "Error message should be printed to System.err");
            assertTrue(errOutput.contains("simulated I/O failure"), "Original exception message should be printed to System.err");
        } finally {
            // Restore original System.err
            System.setErr(originalErr);
        }
    }

    /* -------------------------------------------------------------
     *  Successful execution path
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] cmd={0}, env={1}, dir={2}, expectedExit={3}")
    @MethodSource("successfulExecutionProvider")
    void exec_whenRuntimeExecSucceeds_returnsRunItResult(String[] cmd, String[] env, File dir, int expectedExit) throws Exception {
        // Mock a Process that pretends to finish with the desired exit code
        Process mockedProcess = mock(Process.class);
        when(mockedProcess.waitFor()).thenReturn(expectedExit);
        when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        // Mock Runtime.getRuntime().exec to return the mocked Process
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime runtime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(runtime);
            when(runtime.exec(eq(cmd), eq(env), eq(dir))).thenReturn(mockedProcess);
            int result = executor.exec(cmd, env, dir);
            assertEquals(expectedExit, result, "Executor should return the exit code produced by runIt (mocked Process)");
        }
    }

    /* -------------------------------------------------------------
     *  Exception handling path – Runtime.exec throws
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] description={4}")
    @MethodSource("runtimeExecExceptionProvider")
    void exec_whenRuntimeExecThrows_returnsMinusOneAndLogsError(String[] cmd, String[] env, File dir, Exception toThrow, String description) throws Exception {
        // Capture System.err
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime runtime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(runtime);
            when(runtime.exec(any(String[].class), any(String[].class), any(File.class))).thenThrow(toThrow);
            int result = executor.exec(cmd, env, dir);
            assertEquals(-1, result, "Executor should return -1 when Runtime.exec throws");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command"), "Error message should be printed to System.err");
            assertTrue(errOutput.contains(toThrow.getMessage()), "Original exception message should be printed to System.err");
        } finally {
            System.setErr(originalErr);
        }
    }

    /* -------------------------------------------------------------
     *  Exception path – runIt throws InterruptedException
     * ------------------------------------------------------------- */
    @Test
    void exec_whenRunItThrowsInterruptedException_returnsMinusOneAndLogsError() throws Exception {
        // Mock a Process whose waitFor() throws InterruptedException
        Process mockedProcess = mock(Process.class);
        when(mockedProcess.waitFor()).thenThrow(new InterruptedException("interrupted"));
        when(mockedProcess.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        when(mockedProcess.getErrorStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
        // Capture System.err
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        PrintStream originalErr = System.err;
        System.setErr(new PrintStream(errContent));
        try (MockedStatic<Runtime> runtimeMock = mockStatic(Runtime.class)) {
            Runtime runtime = mock(Runtime.class);
            runtimeMock.when(Runtime::getRuntime).thenReturn(runtime);
            when(runtime.exec(any(String[].class), any(String[].class), any(File.class))).thenReturn(mockedProcess);
            int result = executor.exec(new String[] { "sleep", "1" }, null, null);
            assertEquals(-1, result, "Executor should return -1 when runIt throws InterruptedException");
            String errOutput = errContent.toString();
            assertTrue(errOutput.contains("Error occurred executing command"), "Error message should be printed to System.err");
            assertTrue(errOutput.contains("interrupted"), "InterruptedException message should be printed to System.err");
        } finally {
            System.setErr(originalErr);
        }
    }
}
