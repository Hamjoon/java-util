package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.hamcrest.CoreMatchers;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object...)}.
 */
public class ReflectionUtils_call_17_SBUTest {

    /** Simple class with a variety of methods used for reflection testing. */
    public static class TestClass {
        public String concat(String a, String b) {
            return a + b;
        }

        public int add(int x, int y) {
            return x + y;
        }

        // overloaded method – one argument
        public String over(String a) {
            return "single:" + a;
        }

        // overloaded method – two arguments
        public String over(String a, String b) {
            return "double:" + a + "," + b;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() {
        TestClass instance = new TestClass();

        // 1. Simple string concatenation
        Object concatResult = ReflectionUtils.call(instance, "concat", "Hello", "World");
        assertEquals("HelloWorld", concatResult);

        // 2. Integer addition (autoboxing works)
        Object addResult = ReflectionUtils.call(instance, "add", 2, 3);
        assertEquals(5, addResult);

        // 3. Overloaded method – single‑argument version
        Object overOneResult = ReflectionUtils.call(instance, "over", "alpha");
        assertEquals("single:alpha", overOneResult);

        // 4. Overloaded method – two‑argument version
        Object overTwoResult = ReflectionUtils.call(instance, "over", "beta", "gamma");
        assertEquals("double:beta,gamma", overTwoResult);

        // 5. Exception handling – the underlying exception should be wrapped in a RuntimeException
        try {
            ReflectionUtils.call(instance, "explode");
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // The cause must be the original IllegalStateException
            assertThat(e.getCause(), CoreMatchers.instanceOf(IllegalStateException.class));
            assertEquals("boom", e.getCause().getMessage());
        }

        // 6. Verify that a non‑existent method results in a RuntimeException from ReflectionUtils#getMethod
        try {
            ReflectionUtils.call(instance, "nonExistentMethod");
            fail("Expected RuntimeException for missing method");
        } catch (RuntimeException e) {
            // The message from ReflectionUtils#getMethod includes the method name
            assertThat(e.getMessage(), containsString("nonExistentMethod"));
        }
    }
}
