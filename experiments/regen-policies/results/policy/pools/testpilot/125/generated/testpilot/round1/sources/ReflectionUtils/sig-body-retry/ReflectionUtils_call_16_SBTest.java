package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#call(Object, Method, Object...)}.
 */
public class ReflectionUtils_call_16_SBTest {

    // Simple helper class with methods to be invoked via reflection.
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // --------------------------------------------------------------------
        // 1) Successful invocation
        // --------------------------------------------------------------------
        Method greetMethod = Sample.class.getMethod("greet", String.class);
        Object result = ReflectionUtils.call(sample, greetMethod, "World");
        assertEquals("Hello World", result);

        // --------------------------------------------------------------------
        // 2) Null Method argument -> IllegalArgumentException with class name
        // --------------------------------------------------------------------
        try {
            // Cast null to Method to disambiguate the overloaded call() methods.
            ReflectionUtils.call(sample, (Method) null);
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            String expectedMsgPart = "null Method passed to ReflectionUtils.call() on instance of type: " + Sample.class.getName();
            assertThat(e.getMessage(), Matchers.containsString(expectedMsgPart));
        }

        // --------------------------------------------------------------------
        // 3) Null instance argument -> IllegalArgumentException with method name
        // --------------------------------------------------------------------
        try {
            ReflectionUtils.call(null, greetMethod, "World");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            String expectedMsgPart = "Cannot call [greet()] on a null object.";
            assertThat(e.getMessage(), Matchers.containsString(expectedMsgPart));
        }

        // --------------------------------------------------------------------
        // 4) Method that throws an exception -> RuntimeException wrapping the cause
        // --------------------------------------------------------------------
        Method explodeMethod = Sample.class.getMethod("explode");
        try {
            ReflectionUtils.call(sample, explodeMethod);
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            // The outer RuntimeException should contain the original IllegalStateException as its cause.
            assertThat(e.getMessage(), Matchers.containsString("Exception thrown inside reflectively called method: explode"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
