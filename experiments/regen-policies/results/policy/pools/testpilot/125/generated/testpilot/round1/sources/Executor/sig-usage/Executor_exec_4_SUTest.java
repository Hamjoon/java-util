package com.cedarsoftware.util;

import com.cedarsoftware.util.Executor;
import org.junit.Test;
import org.junit.Assume;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class Executor_exec_4_SUTest {

    @Test
    public void testExec() throws Exception {
        // This test is only reliable on POSIX‑compatible systems that provide /bin/sh and echo.
        String os = System.getProperty("os.name").toLowerCase();
        Assume.assumeTrue("Test requires a Unix-like OS", !(os.contains("win")));

        Executor exec = new Executor();

        // 1. Simple command without environment variables
        String[] cmdSimple = {"echo", "hello"};
        int exitSimple = exec.exec(cmdSimple, null);
        assertThat("Simple command should exit with 0", exitSimple, is(0));
        assertThat("Simple command output should contain 'hello'", exec.getOut().trim(), is("hello"));
        assertThat("Simple command should have no error output", exec.getError().trim(), isEmptyString());

        // 2. Command with a custom environment variable
        String[] env = {"FOO=bar"};
        // Use a shell to expand the environment variable
        String[] cmdEnv = {"sh", "-c", "echo $FOO"};
        int exitEnv = exec.exec(cmdEnv, env);
        assertThat("Env command should exit with 0", exitEnv, is(0));
        assertThat("Env command output should be the value of FOO", exec.getOut().trim(), is("bar"));
        assertThat("Env command should have no error output", exec.getError().trim(), isEmptyString());
    }
}
