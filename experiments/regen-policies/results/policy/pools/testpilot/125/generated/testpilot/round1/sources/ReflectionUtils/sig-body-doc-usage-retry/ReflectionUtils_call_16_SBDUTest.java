package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_16_SBDUTest {

    // Simple class used for reflection calls
    public static class Sample {
        public String concat(String s, int i) {
            return s + i;
        }

        public void throwException() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        // ----- successful invocation -----
        Sample sample = new Sample();
        Method concatMethod = Sample.class.getMethod("concat", String.class, int.class);
        Object concatResult = ReflectionUtils.call(sample, concatMethod, "num", 5);
        assertEquals("num5", concatResult);

        // ----- null Method argument -----
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(sample, (Method) null, "ignored");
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

        // ----- method that throws an exception (InvocationTargetException) -----
        Method exceptionMethod = Sample.class.getMethod("throwException");
        try {
            ReflectionUtils.call(sample, exceptionMethod);
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Exception thrown inside reflectively called method"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
