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
public class ReflectionUtils_call_8_SDTest {

    // Simple target class used for reflection calls.
    public static class TestTarget {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void fail() {
            throw new IllegalStateException("failure");
        }
    }

    @Test
    public void testCall() throws Exception {
        // Arrange
        TestTarget target = new TestTarget();

        // ---- Successful call ----
        Method greetMethod = TestTarget.class.getMethod("greet", String.class);
        Object greetResult = ReflectionUtils.call(target, greetMethod, new Object[]{"World"});
        assertEquals("Hello World", greetResult);

        // ---- Exception handling ----
        Method failMethod = TestTarget.class.getMethod("fail");
        try {
            ReflectionUtils.call(target, failMethod, null);
            fail("Expected RuntimeException to be thrown");
        } catch (RuntimeException e) {
            // The original exception should be the cause.
            assertThat(e.getCause(), Matchers.instanceOf(IllegalStateException.class));
            assertEquals("failure", e.getCause().getMessage());
        }
    }
}
