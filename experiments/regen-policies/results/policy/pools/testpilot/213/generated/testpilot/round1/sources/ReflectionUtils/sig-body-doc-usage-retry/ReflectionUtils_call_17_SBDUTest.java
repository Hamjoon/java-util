package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_17_SBDUTest {

    @Test
    public void testCall() throws Exception {
        // ----- successful invocation -----
        Sample sample = new Sample();
        Method concatMethod = ReflectionUtils.getMethod(Sample.class, "concat", String.class, int.class);
        Object concatResult = ReflectionUtils.call(sample, concatMethod, "hi", 3);
        assertEquals("hi3", concatResult);

        // ----- null Method argument -----
        try {
            // Cast null to Method to avoid ambiguity with the overload that takes a String method name
            ReflectionUtils.call(sample, (Method) null, "x");
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null Method"));
        }

        // ----- null instance argument -----
        try {
            ReflectionUtils.call(null, concatMethod, "x", 1);
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot call"));
        }

        // ----- IllegalAccessException (private method) -----
        Method privateMethod = ReflectionUtils.getMethod(Sample.class, "privateMethod");
        try {
            ReflectionUtils.call(sample, privateMethod);
            fail("Expected RuntimeException caused by IllegalAccessException");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), Matchers.containsString("IllegalAccessException"));
        }

        // ----- InvocationTargetException (method throws) -----
        Method throwingMethod = ReflectionUtils.getMethod(Sample.class, "throwingMethod");
        try {
            ReflectionUtils.call(sample, throwingMethod);
            fail("Expected RuntimeException caused by method's exception");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), Matchers.containsString("Exception thrown inside"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    // Helper class used for reflection tests
    public static class Sample {
        public String concat(String s, int i) {
            return s + i;
        }

        private void privateMethod() {
            // intentionally left blank
        }

        public void throwingMethod() {
            throw new IllegalStateException("boom");
        }
    }
}
