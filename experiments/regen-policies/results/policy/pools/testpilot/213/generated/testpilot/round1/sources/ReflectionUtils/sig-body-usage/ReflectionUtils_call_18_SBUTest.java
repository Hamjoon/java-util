package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReflectionUtils_call_18_SBUTest {

    // Simple class used for reflection calls
    private static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void explode() {
            throw new IllegalArgumentException("boom");
        }
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // Successful invocation
        Object greeting = ReflectionUtils.call(sample, "greet", "World");
        assertEquals("Hello World", greeting);

        // Invocation that throws an exception – should be wrapped in RuntimeException
        try {
            ReflectionUtils.call(sample, "explode");
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalArgumentException
            assertThat(e.getCause(), Matchers.instanceOf(IllegalArgumentException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
