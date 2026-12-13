package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object...)}.
 */
public class ReflectionUtils_call_17_SBTest {

    /** Simple class used for reflective calls. */
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void explode() {
            throw new IllegalStateException("Boom");
        }
    }

    @Test
    public void testCall() {
        // ----- successful reflective invocation -----
        Sample sample = new Sample();
        Object result = ReflectionUtils.call(sample, "greet", new Object[]{"World"});
        assertEquals("Hello World", result);

        // ----- reflective invocation that throws an exception -----
        try {
            ReflectionUtils.call(sample, "explode", new Object[]{});
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // Verify that the RuntimeException wraps the original cause
            assertThat(e.getMessage(),
                    Matchers.containsString("Exception thrown inside reflectively called method"));
            assertNotNull("Cause should not be null", e.getCause());
            assertTrue("Cause should be IllegalStateException",
                    e.getCause() instanceof IllegalStateException);
            assertEquals("Boom", e.getCause().getMessage());
        }
    }
}
