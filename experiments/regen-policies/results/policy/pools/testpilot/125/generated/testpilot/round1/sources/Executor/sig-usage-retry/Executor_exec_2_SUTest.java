package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Executor_exec_2_SUTest {

    @Test
    public void testExec() {
        Executor exec = new Executor();

        // ----- Valid command -------------------------------------------------
        // java -version is available on any JDK/JRE and returns exit code 0.
        String[] goodCmd = {"java", "-version"};
        int exitCode = exec.exec(goodCmd);
        assertEquals("Exit code should be 0 for java -version", 0, exitCode);

        String err = exec.getError();
        assertNotNull("Error stream must not be null", err);
        // java -version writes its version info to stderr.  Different JDKs may
        // use "java version" or "openjdk version" as the prefix.
        assertThat("Error output should contain the java version string",
                err,
                Matchers.anyOf(
                        Matchers.containsString("java version"),
                        Matchers.containsString("openjdk version")
                ));

        String out = exec.getOut();
        // No normal output is expected.
        assertTrue("Standard output should be empty for java -version",
                out == null || out.trim().isEmpty());

        // ----- Invalid command -----------------------------------------------
        // Use a command that does not exist; the exit code should be non‑zero
        // and the error message should indicate the problem.
        String[] badCmd = {"nonexistentcommand12345"};
        int badExit = exec.exec(badCmd);
        assertNotEquals("Exit code should be non‑zero for an unknown command", 0, badExit);

        String badErr = exec.getError();
        assertNotNull("Error stream for bad command must not be null", badErr);
        // Different OSes produce different messages; accept any of the common ones.
        assertThat("Error output for bad command should mention a missing command",
                badErr,
                Matchers.anyOf(
                        Matchers.containsString("not found"),
                        Matchers.containsString("cannot find"),
                        Matchers.containsString("No such file"),
                        Matchers.containsString("is not recognized")
                ));
    }
}
