package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.File;
import java.lang.reflect.Method;

/**
 * Comprehensive JUnit‑4 test suite for {@link Executor}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public {@code exec(...)} overloads (successful execution, failure handling, null arguments).</li>
 *   <li>Result retrieval via {@code getOut()} and {@code getError()}.</li>
 *   <li>Initial state of the executor (no command executed yet).</li>
 *   <li>Private helper {@code cmdArrayToString(...)} via reflection.</li>
 * </ul>
 *
 * The tests use the {@code java} command itself because it is guaranteed to be available
 * on any JDK‑based test environment. {@code java -version} writes its version information
 * to {@code stderr}, which lets us verify that {@code getError()} captures data correctly
 * while {@code getOut()} remains empty.
 */
public class ExecutorTest {

    /**
     * Verify that a newly created {@code Executor} returns {@code null}
     * for both output and error streams before any command is run.
     */
    @Test
    public void initialStateIsNull() {
        Executor exec = new Executor();
        assertNull("stdout should be null before execution", exec.getOut());
        assertNull("stderr should be null before execution", exec.getError());
    }

    /**
     * Execute a simple command using the {@code String} overload.
     * The command {@code java -version} writes its version string to stderr.
     */
    @Test
    public void execStringSuccess() {
        Executor exec = new Executor();
        int exit = exec.exec("java -version");
        assertEquals("java -version should exit with 0", 0, exit);

        // stdout is expected to be empty for this command
        assertThat(exec.getOut(), anyOf(isEmptyOrNullString(), is("")));

        // stderr should contain the word "version"
        assertNotNull("stderr should not be null", exec.getError());
        assertThat(exec.getError().toLowerCase(), containsString("version"));
    }

    /**
     * Execute the same command using the {@code String[]} overload.
     */
    @Test
    public void execStringArraySuccess() {
        Executor exec = new Executor();
        String[] cmd = {"java", "-version"};
        int exit = exec.exec(cmd);
        assertEquals("java -version (array) should exit with 0", 0, exit);

        assertThat(exec.getOut(), anyOf(isEmptyOrNullString(), is("")));
        assertNotNull(exec.getError());
        assertThat(exec.getError().toLowerCase(), containsString("version"));
    }

    /**
     * Execute a command with a custom environment variable.
     * The variable is echoed back via a small Java process that prints the value.
     */
    @Test
    public void execWithEnvp() {
        Executor exec = new Executor();

        // Build a command that prints the value of MY_TEST_VAR using the Java launcher.
        // The command prints the variable to stdout, making verification easy.
        String javaHome = System.getProperty("java.home");
        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";
        String[] cmd = {javaBin, "-cp", System.getProperty("java.class.path"),
                        "com.cedarsoftware.util.ExecutorTest$PrintEnv"};

        String[] envp = {"MY_TEST_VAR=ExecutorTestValue"};
        int exit = exec.exec(cmd, envp);
        assertEquals(0, exit);
        assertThat(exec.getOut(), containsString("MY_TEST_VAR=ExecutorTestValue"));
        // java -cp ... PrintEnv does not write to stderr
        assertThat(exec.getError(), anyOf(isEmptyOrNullString(), is("")));
    }

    /**
     * Helper class used by {@link #execWithEnvp()}.
     * It prints all environment variables to stdout.
     */
    public static class PrintEnv {
        public static void main(String[] args) {
            String value = System.getenv("MY_TEST_VAR");
            System.out.println("MY_TEST_VAR=" + value);
        }
    }

    /**
     * Execute a command with a working directory.
     * The command prints the current working directory, which we verify.
     */
    @Test
    public void execWithWorkingDirectory() {
        Executor exec = new Executor();

        // Use the same PrintEnv class but let it print the user.dir property.
        String javaHome = System.getProperty("java.home");
        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";
        String[] cmd = {javaBin, "-cp", System.getProperty("java.class.path"),
                        "com.cedarsoftware.util.ExecutorTest$PrintCwd"};

        File dir = new File(System.getProperty("java.io.tmpdir"));
        int exit = exec.exec(cmd, null, dir);
        assertEquals(0, exit);
        assertThat(exec.getOut(), containsString(dir.getAbsolutePath()));
    }

    /**
     * Helper class used by {@link #execWithWorkingDirectory()}.
     * It prints the current working directory.
     */
    public static class PrintCwd {
        public static void main(String[] args) {
            System.out.println(System.getProperty("user.dir"));
        }
    }

    /**
     * Verify that passing {@code null} as the command string results in
     * the expected error handling (return -1, no output captured).
     */
    @Test
    public void execNullCommand() {
        Executor exec = new Executor();
        int exit = exec.exec((String) null);
        assertEquals("null command should return -1", -1, exit);
        // After a failed exec the fields remain null (they are set only on success)
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    /**
     * Verify that passing {@code null} as the command array results in
     * the expected error handling.
     */
    @Test
    public void execNullArray() {
        Executor exec = new Executor();
        int exit = exec.exec((String[]) null);
        assertEquals(-1, exit);
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    /**
     * Verify that an obviously invalid command yields a return value of -1.
     */
    @Test
    public void execInvalidCommand() {
        Executor exec = new Executor();
        int exit = exec.exec("nonexistent_command_12345");
        assertEquals(-1, exit);
        // No output should be captured because the process never started.
        assertNull(exec.getOut());
        assertNull(exec.getError());
    }

    /**
     * Directly test the private {@code cmdArrayToString} helper via reflection.
     * Ensures that the method concatenates elements separated by a single space
     * and adds a trailing space.
     */
    @Test
    public void cmdArrayToStringReflection() throws Exception {
        Executor exec = new Executor();
        Method m = Executor.class.getDeclaredMethod("cmdArrayToString", String[].class);
        m.setAccessible(true);
        String[] input = {"java", "-version", "-Xmx64m"};
        String result = (String) m.invoke(exec, (Object) input);
        assertEquals("java -version -Xmx64m ", result);
    }
}
