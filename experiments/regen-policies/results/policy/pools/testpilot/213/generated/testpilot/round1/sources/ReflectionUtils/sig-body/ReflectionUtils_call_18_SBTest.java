package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.CoreMatchers;

/**
 * Tests for {@link ReflectionUtils#call(Object, String, Object[])}.
 */
public class ReflectionUtils_call_18_SBTest {

    // Simple class used for reflection calls
    static class Dummy {
        public String concat(String a, String b) {
            return a + b;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() {
        Dummy dummy = new Dummy();

        // Successful invocation with return value
        Object result = ReflectionUtils.call(dummy, "concat", new Object[]{"Hello, ", "World!"});
        assertEquals("Hello, World!", result);

        // Invocation of a method that throws an exception – should be wrapped in RuntimeException
        try {
            ReflectionUtils.call(dummy, "explode", new Object[0]);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalStateException
            assertThat(e.getCause(), CoreMatchers.instanceOf(IllegalStateException.class));
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
