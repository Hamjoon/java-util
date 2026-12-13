package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import static org.junit.Assert.*;

public class Executor_exec_4_SBTest {

    @Test
    public void testExec() {
        Executor executor = new Executor();

        // ---- happy path: a command that should succeed and return exit code 0 ----
        // "java -version" is available on any JDK/JRE installation and exits with 0.
        String[] goodCmd = {"java", "-version"};
        int goodResult = executor.exec(goodCmd, null);
        assertEquals("Executor should return 0 for a successful command", 0, goodResult);

        // ---- error path: passing a null command array should trigger the catch block ----
        // Cast the nulls to String[] to disambiguate the overloaded exec methods.
        int errorResult = executor.exec((String[]) null, (String[]) null);
        assertEquals("Executor should return -1 when an exception occurs", -1, errorResult);
    }
}
