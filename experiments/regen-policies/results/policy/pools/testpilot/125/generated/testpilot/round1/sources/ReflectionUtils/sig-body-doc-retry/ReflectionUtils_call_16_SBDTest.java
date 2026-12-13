package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, Method, Object[])}.
 */
public class ReflectionUtils_call_16_SBDTest {

    // Simple class with various methods to exercise the ReflectionUtils.call logic.
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        private int secret() {
            return 42;
        }

        public void throwsChecked() throws Exception {
            throw new Exception("checked");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // --------------------------------------------------------------------
        // 1. Successful invocation of a public method with arguments.
        // --------------------------------------------------------------------
        Method greetMethod = Sample.class.getMethod("greet", String.class);
        Object greetResult = ReflectionUtils.call(sample, greetMethod, "World");
        assertEquals("Hello World", greetResult);

        // --------------------------------------------------------------------
        // 2. IllegalArgumentException when the Method argument is null.
        // --------------------------------------------------------------------
        try {
            // Cast null to Method to disambiguate the overloaded call() methods.
            ReflectionUtils.call(sample, (Method) null, "ignored");
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("null Method"));
        }

        // --------------------------------------------------------------------
        // 3. IllegalArgumentException when the instance argument is null.
        // --------------------------------------------------------------------
        try {
            ReflectionUtils.call(null, greetMethod, "ignored");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot call"));
        }

        // --------------------------------------------------------------------
        // 4. RuntimeException wrapping IllegalAccessException for a private method.
        // --------------------------------------------------------------------
        Method secretMethod = Sample.class.getDeclaredMethod("secret");
        try {
            ReflectionUtils.call(sample, secretMethod);
            fail("Expected RuntimeException due to IllegalAccessException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(IllegalAccessException.class));
            assertThat(e.getMessage(), containsString("IllegalAccessException"));
        }

        // --------------------------------------------------------------------
        // 5. RuntimeException wrapping the target exception from a method that throws.
        // --------------------------------------------------------------------
        Method throwsCheckedMethod = Sample.class.getMethod("throwsChecked");
        try {
            ReflectionUtils.call(sample, throwsCheckedMethod);
            fail("Expected RuntimeException due to target exception");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(Exception.class));
            assertEquals("checked", e.getCause().getMessage());
            assertThat(e.getMessage(), containsString("Exception thrown inside reflectively called method"));
        }
    }
}
