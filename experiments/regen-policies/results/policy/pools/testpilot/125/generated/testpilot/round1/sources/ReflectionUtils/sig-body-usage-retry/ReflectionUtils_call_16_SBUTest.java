package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_16_SBUTest {

    // Simple class used for reflection calls
    public static class Sample {
        public String concat(String s, int i) {
            return s + i;
        }

        public void throwUnchecked() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample sample = new Sample();

        // ----- successful invocation -----
        Method concatMethod = ReflectionUtils.getMethod(Sample.class, "concat", String.class, int.class);
        Object concatResult = ReflectionUtils.call(sample, concatMethod, "hello", 7);
        assertEquals("hello7", concatResult);

        // ----- null Method argument -----
        try {
            // Cast null to Method to disambiguate the overloaded call() methods
            ReflectionUtils.call(sample, (Method) null, "test");
            fail("Expected IllegalArgumentException for null Method");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("null Method passed to ReflectionUtils.call()"));
            // also verify class name appears in the message
            assertThat(e.getMessage(),
                    Matchers.containsString(sample.getClass().getName()));
        }

        // ----- null instance argument -----
        try {
            ReflectionUtils.call(null, concatMethod, "test", 1);
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot call [concat()] on a null object."));
        }

        // ----- method that throws an exception -----
        Method throwingMethod = ReflectionUtils.getMethod(Sample.class, "throwUnchecked");
        try {
            ReflectionUtils.call(sample, throwingMethod);
            fail("Expected RuntimeException wrapping the method's exception");
        } catch (RuntimeException e) {
            // Verify the wrapper message
            assertThat(e.getMessage(),
                    Matchers.containsString("Exception thrown inside reflectively called method: throwUnchecked()"));
            // Verify the original cause is preserved
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
