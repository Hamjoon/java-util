package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Executor_exec_2_SDUTest {

    @Test
    public void testExec() {
        // The Java executable is guaranteed to be on the PATH when the tests run,
        // because the JVM itself is started by it. Using "java -version" is a
        // lightweight command that exits quickly and returns 0 on success.
        String[] cmd = {"java", "-version"};

        Executor exec = new Executor();
        int exitCode = exec.exec(cmd);

        // Verify that the process started and completed successfully.
        assertEquals("Expected exit code 0 for a successful java -version call", 0, exitCode);

        // java -version writes its output to the error stream; ensure that something
        // recognizable appears there. The exact format may vary between JDK versions,
        // but the word "version" should always be present.
        String errorOutput = exec.getError();
        assertNotNull("Error output should not be null", errorOutput);
        assertThat("Error output should contain the word 'version'",
                errorOutput.toLowerCase(), containsString("version"));

        // The standard output should be empty for java -version.
        String standardOutput = exec.getOut();
        assertNotNull("Standard output should not be null", standardOutput);
        assertTrue("Standard output should be empty for java -version", standardOutput.isEmpty());
    }
}
