package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object[])}.
 */
public class ReflectionUtils_call_9_SBDTest {

    /** Simple bean used for reflective calls. */
    public static class TestBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        public int add(int a, int b) {
            return a + b;
        }

        public void fail() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() {
        TestBean bean = new TestBean();

        // ---- successful invocation with a single argument ----
        Object result1 = ReflectionUtils.call(bean, "greet", "World");
        assertThat(result1, Matchers.instanceOf(String.class));
        assertEquals("Hello World", result1);

        // ---- successful invocation with two primitive arguments (auto‑boxing) ----
        Object result2 = ReflectionUtils.call(bean, "add", 3, 4);
        assertThat(result2, Matchers.instanceOf(Integer.class));
        assertEquals(7, result2);

        // ---- second call to the same method to ensure caching does not break functionality ----
        Object result3 = ReflectionUtils.call(bean, "greet", "JUnit");
        assertEquals("Hello JUnit", result3);

        // ---- invocation of a method that throws an exception ----
        try {
            ReflectionUtils.call(bean, "fail");
            fail("Expected RuntimeException wrapping IllegalStateException");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalStateException
            assertThat(e.getCause(), Matchers.instanceOf(IllegalStateException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
