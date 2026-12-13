package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, Method, Object...)}.
 */
public class ReflectionUtils_call_17_SBDTest {

    // Simple class used for reflective calls
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void doNothing() {
            // intentionally empty
        }

        private String secret() {
            return "secret";
        }

        public void throwsException() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // ----- Successful call with return value -----
        Method greetMethod = Sample.class.getMethod("greet", String.class);
        Object greetResult = ReflectionUtils.call(sample, greetMethod, "World");
        assertEquals("Hello World", greetResult);

        // ----- Successful call to void method (should return null) -----
        Method doNothingMethod = Sample.class.getMethod("doNothing");
        Object voidResult = ReflectionUtils.call(sample, doNothingMethod);
        assertNull(voidResult);

        // ----- IllegalAccessException wrapped in RuntimeException -----
        Method secretMethod = Sample.class.getDeclaredMethod("secret"); // private method, not accessible
        try {
            ReflectionUtils.call(sample, secretMethod);
            fail("Expected RuntimeException due to IllegalAccessException");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), Matchers.containsString("IllegalAccessException"));
            // cause should be IllegalAccessException
            assertTrue(e.getCause() instanceof IllegalAccessException);
        }

        // ----- InvocationTargetException wrapped in RuntimeException -----
        Method throwsMethod = Sample.class.getMethod("throwsException");
        try {
            ReflectionUtils.call(sample, throwsMethod);
            fail("Expected RuntimeException due to method throwing an exception");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), Matchers.containsString("Exception thrown inside reflectively called method"));
            // cause should be the original IllegalStateException
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }

        // ----- Null method argument -----
        try {
            ReflectionUtils.call(sample, (Method) null);
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null Method passed"));
        }

        // ----- Null instance argument -----
        try {
            ReflectionUtils.call(null, greetMethod, "test");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot call"));
        }
    }
}
