package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

public class ReflectionUtils_call_17_SBUTest {

    @Test
    public void testCall() throws Exception {
        // ----- successful invocation -----
        Sample sample = new Sample();
        Method concatMethod = ReflectionUtils.getMethod(Sample.class, "concat", String.class, int.class);
        Object concatResult = ReflectionUtils.call(sample, concatMethod, "num", 5);
        assertEquals("num5", concatResult);

        // ----- null Method argument -----
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(sample, (Method) null, "ignore");
            fail("Expected IllegalArgumentException when Method is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null Method passed"));
        }

        // ----- null instance argument -----
        try {
            ReflectionUtils.call(null, concatMethod, "ignore");
            fail("Expected IllegalArgumentException when instance is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot call [concat()] on a null object."));
        }

        // ----- method that throws an exception -----
        Method explodeMethod = ReflectionUtils.getMethod(Sample.class, "explode");
        try {
            ReflectionUtils.call(sample, explodeMethod);
            fail("Expected RuntimeException wrapping the method's IllegalStateException");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), Matchers.containsString("Exception thrown inside reflectively called method"));
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }

    // Helper class used for reflection tests
    public static class Sample {
        public String concat(String s, int i) {
            return s + i;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }
}
