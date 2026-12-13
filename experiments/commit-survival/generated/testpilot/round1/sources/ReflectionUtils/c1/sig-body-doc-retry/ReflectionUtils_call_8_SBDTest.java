package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, Method, Object[])}.
 */
public class ReflectionUtils_call_8_SBDTest {

    // Simple bean used for the various reflective calls.
    public static class TestBean {
        public String concat(String a, String b) {
            return a + b;
        }

        private String privateMethod() {
            return "private";
        }

        public void throwsException() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        TestBean bean = new TestBean();

        // --------------------------------------------------------------------
        // 1. Successful reflective call
        // --------------------------------------------------------------------
        Method concatMethod = TestBean.class.getMethod("concat", String.class, String.class);
        Object successResult = ReflectionUtils.call(bean, concatMethod, "a", "b");
        assertEquals("ab", successResult);

        // --------------------------------------------------------------------
        // 2. Null Method argument → IllegalArgumentException
        // --------------------------------------------------------------------
        try {
            // Cast null to Method to disambiguate the overloaded call() methods.
            ReflectionUtils.call(bean, (Method) null, "a");
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("null Method passed to ReflectionUtils.call()"));
        }

        // --------------------------------------------------------------------
        // 3. Null bean argument → IllegalArgumentException
        // --------------------------------------------------------------------
        try {
            ReflectionUtils.call(null, concatMethod, "a", "b");
            fail("Expected IllegalArgumentException for null bean");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot call [concat()] on a null object."));
        }

        // --------------------------------------------------------------------
        // 4. IllegalAccessException wrapped in RuntimeException
        // --------------------------------------------------------------------
        Method privateMethod = TestBean.class.getDeclaredMethod("privateMethod");
        try {
            ReflectionUtils.call(bean, privateMethod);
            fail("Expected RuntimeException caused by IllegalAccessException");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("IllegalAccessException occurred attempting to reflectively call method"));
            assertTrue(e.getCause() instanceof IllegalAccessException);
        }

        // --------------------------------------------------------------------
        // 5. InvocationTargetException wrapped in RuntimeException
        // --------------------------------------------------------------------
        Method throwsMethod = TestBean.class.getMethod("throwsException");
        try {
            ReflectionUtils.call(bean, throwsMethod);
            fail("Expected RuntimeException caused by the target exception");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Exception thrown inside reflectively called method"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
