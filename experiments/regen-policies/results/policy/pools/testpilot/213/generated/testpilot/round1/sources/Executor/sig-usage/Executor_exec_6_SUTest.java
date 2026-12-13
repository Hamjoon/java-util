package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link Executor#exec(String[], String[], File)} method.
 */
public class Executor_exec_6_SUTest {

    @Test
    public void testExec() throws IOException, InterruptedException {
        // Create a temporary working directory
        Path workDir = Files.createTempDirectory("execTestDir");
        try {
            // Determine platform and create a simple script that prints "test"
            boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
            Path script;
            String[] cmd;
            if (isWindows) {
                script = workDir.resolve("test.bat");
                Files.write(script, ("@echo off\r\n" + "echo test\r\n").getBytes());
                // No need to set executable on Windows
                cmd = new String[]{"cmd", "/c", script.toAbsolutePath().toString()};
            } else {
                script = workDir.resolve("test.sh");
                Files.write(script, ("#!/bin/sh\n" + "echo test\n").getBytes());
                script.toFile().setExecutable(true);
                cmd = new String[]{"sh", script.toAbsolutePath().toString()};
            }

            // Execute the script using Executor
            Executor executor = new Executor();
            int exitCode = executor.exec(cmd, null, workDir.toFile());

            // Capture output and error streams
            String out = executor.getOut();
            String err = executor.getError();

            // Verify successful execution
            assertEquals("Process should exit with code 0", 0, exitCode);
            assertTrue("Standard output should contain the word 'test'", out.trim().equals("test"));
            assertTrue("Standard error should be empty", err == null || err.isEmpty());
        } finally {
            // Cleanup temporary files
            Files.walk(workDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
